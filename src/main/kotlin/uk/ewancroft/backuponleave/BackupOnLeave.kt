package uk.ewancroft.backuponleave

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import net.fabricmc.api.DedicatedServerModInitializer
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.server.MinecraftServer
import org.slf4j.LoggerFactory

/**
 * Creates a world backup once the last player has left the server.
 *
 * The disconnect event fires while the leaving player is still in the player
 * list, so the check is deferred to the next server tick.
 */
object BackupOnLeave : DedicatedServerModInitializer {
	private val logger = LoggerFactory.getLogger("backup-on-leave")
	private val nameFormat = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

	override fun onInitializeServer() {
		ServerPlayConnectionEvents.DISCONNECT.register { _, server ->
			server.execute { backupIfEmpty(server) }
		}
	}

	/** Back up only while the server is running and has nobody online. */
	internal fun shouldBackup(isRunning: Boolean, playerCount: Int): Boolean =
		isRunning && playerCount == 0

	private fun backupIfEmpty(server: MinecraftServer) {
		if (!shouldBackup(server.isRunning, server.playerCount)) {
			return
		}
		val name = "auto-leave-" + LocalDateTime.now().format(nameFormat)
		logger.info("Last player left; creating backup {}", name)
		// Simple Server Backups registers the `backup` command.
		server.commands.performPrefixedCommand(server.createCommandSourceStack(), "backup create $name")
	}
}
