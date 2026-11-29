package local.backuponleave;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs a world backup through the Simple Server Backups command once the last
 * player has left. The check is deferred to the next server tick, because the
 * disconnect event fires before the player has been removed from the list.
 */
public final class BackupOnLeave implements DedicatedServerModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("backup-on-leave");
	private static final DateTimeFormatter NAME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

	@Override
	public void onInitializeServer() {
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				server.execute(() -> backupIfEmpty(server)));
	}

	private static void backupIfEmpty(MinecraftServer server) {
		// Everyone is disconnected when the server stops; don't back up mid-shutdown.
		if (!server.isRunning()) {
			return;
		}
		if (server.getPlayerCount() > 0) {
			return;
		}
		String name = "auto-leave-" + LocalDateTime.now().format(NAME_FORMAT);
		LOGGER.info("Last player left; creating backup {}", name);
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "backup create " + name);
	}
}
