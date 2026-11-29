package uk.ewancroft.backuponleave

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import net.fabricmc.api.DedicatedServerModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.server.MinecraftServer
import org.slf4j.LoggerFactory

/**
 * Creates a world backup once the last player has left the server.
 *
 * `MinecraftServer.execute` runs tasks immediately when called on the server
 * thread, and disconnects happen on that thread, so the check cannot be queued
 * from the disconnect callback. Instead the callback only records that someone
 * left, and the check runs at the end of the tick, after the player has been
 * removed from the player list.
 */
object BackupOnLeave : DedicatedServerModInitializer {
	private val logger = LoggerFactory.getLogger("backup-on-leave")
	private val nameFormat = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

	@Volatile
	private var checkPending = false

	override fun onInitializeServer() {
		ServerPlayConnectionEvents.DISCONNECT.register { _, _ ->
			checkPending = true
		}
		ServerTickEvents.END_SERVER_TICK.register { server ->
			if (checkPending) {
				checkPending = false
				backupIfEmpty(server)
			}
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
