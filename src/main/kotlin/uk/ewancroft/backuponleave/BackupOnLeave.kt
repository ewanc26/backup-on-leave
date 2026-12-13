package uk.ewancroft.backuponleave

import java.time.LocalDateTime
import net.fabricmc.api.DedicatedServerModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.MinecraftServer
import org.slf4j.LoggerFactory
import uk.ewancroft.backuponleave.support.SupportNotice

/**
 * Creates world backups when the last player leaves, and optionally when the server stops.
 *
 * `MinecraftServer.execute` runs tasks immediately when called on the server thread, and
 * disconnects happen on that thread, so the leave check cannot be queued from the disconnect
 * callback. The callback only records that someone left, and the check runs at the end of a
 * tick, after the player has been removed from the player list.
 */
object BackupOnLeave : DedicatedServerModInitializer {
	private val logger = LoggerFactory.getLogger("backup-on-leave")

	private lateinit var config: BackupConfig
	private lateinit var formatter: java.time.format.DateTimeFormatter

	@Volatile
	private var leavePending = false
	private var ticksRemaining = 0
	private var lastBackupMillis: Long? = null

	override fun onInitializeServer() {
		val (loaded, warnings) = BackupConfig.load(BackupConfig.fileIn(FabricLoader.getInstance().configDir))
		warnings.forEach { logger.warn("config: {}", it) }
		SupportNotice.maybeLog(FabricLoader.getInstance().configDir.resolve("backup-on-leave").toFile(), { logger.info(it) })
		config = loaded
		formatter = config.timestampFormatter()

		if (!config.enabled) {
			logger.info("Disabled in config")
			return
		}

		if (config.onLeave) {
			ServerPlayConnectionEvents.DISCONNECT.register { _, _ ->
				leavePending = true
				ticksRemaining = config.leaveDelayTicks
			}
			ServerTickEvents.END_SERVER_TICK.register { server ->
				if (leavePending) {
					if (ticksRemaining > 0) {
						ticksRemaining--
					} else {
						leavePending = false
						backupOnLeave(server)
					}
				}
			}
		}

		if (config.onShutdown) {
			ServerLifecycleEvents.SERVER_STOPPING.register { server ->
				backup(server, config.shutdownNamePrefix)
			}
		}
	}

	private fun backupOnLeave(server: MinecraftServer) {
		val allowed = BackupPolicy.shouldBackupOnLeave(
			isRunning = server.isRunning,
			playerCount = server.playerCount,
			lastBackupMillis = lastBackupMillis,
			nowMillis = System.currentTimeMillis(),
			minIntervalMinutes = config.minIntervalMinutes,
		)
		if (!allowed) return

		if (config.resourceChecks) {
			val reason = BackupPolicy.resourceBlock(
				freeDiskPercent = SystemResources.freeDiskPercent(FabricLoader.getInstance().gameDir),
				minFreeDiskPercent = config.minFreeDiskPercent,
				loadPerCore = SystemResources.loadPerCore(),
				maxLoadPerCore = config.maxLoadPerCore,
				averageTickMillis = server.averageTickTimeNanos / 1_000_000.0,
				maxAverageTickMillis = config.maxAverageTickMillis,
			)
			if (reason != null) {
				logger.warn("Skipping leave backup: {}", reason)
				return
			}
		}
		backup(server, config.leaveNamePrefix)
	}

	private fun backup(server: MinecraftServer, prefix: String) {
		val name = BackupPolicy.backupName(prefix, formatter, LocalDateTime.now())
		val command = BackupPolicy.renderCommand(config.command, name)
		logger.info("Creating backup {} with '{}'", name, command)
		lastBackupMillis = System.currentTimeMillis()
		server.commands.performPrefixedCommand(server.createCommandSourceStack(), command)
	}
}
