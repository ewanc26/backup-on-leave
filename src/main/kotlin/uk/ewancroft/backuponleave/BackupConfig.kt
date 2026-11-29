package uk.ewancroft.backuponleave

import java.nio.file.Files
import java.nio.file.Path
import java.time.format.DateTimeFormatter
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Settings for the mod, stored as JSON in `config/backup-on-leave.json`.
 *
 * Unknown keys are ignored, so newer versions can add settings without breaking
 * older config files. Invalid values are replaced by their defaults and reported
 * as warnings; see [sanitise].
 */
@Serializable
data class BackupConfig(
	/** Turns the mod off entirely when false. */
	val enabled: Boolean = true,
	/** Back up when the last player leaves. */
	val onLeave: Boolean = true,
	/** Back up when the server stops. */
	val onShutdown: Boolean = false,
	/** Server command to run. `{name}` is replaced with the backup name. */
	val command: String = "backup create {name}",
	/** Prefix for backup names made when the last player leaves. */
	val leaveNamePrefix: String = "auto-leave-",
	/** Prefix for backup names made when the server stops. */
	val shutdownNamePrefix: String = "auto-shutdown-",
	/** `java.time` pattern appended to the prefix for the timestamp. */
	val timestampFormat: String = "yyyyMMdd-HHmmss",
	/** Ticks to wait after the last player leaves before backing up. 20 ticks = 1 second. */
	val leaveDelayTicks: Int = 0,
	/** Minimum minutes between backups made by this mod. 0 means no limit. */
	val minIntervalMinutes: Int = 0,
	/** Check the machine before a leave-triggered backup and skip it if the server is stressed. Shutdown backups always run. */
	val resourceChecks: Boolean = true,
	/** Skip the backup when free space on the game disk is below this percentage. 0 disables the check. */
	val minFreeDiskPercent: Int = 10,
	/** Skip the backup when the 1-minute system load per CPU core is above this. 0 disables the check. */
	val maxLoadPerCore: Double = 1.0,
	/** Skip the backup when the server's average tick time is above this many milliseconds. 0 disables the check. Vanilla targets 50 ms. */
	val maxAverageTickMillis: Double = 45.0,
) {
	/** Returns a copy with invalid values replaced by defaults, and a message for each change. */
	fun sanitise(): Pair<BackupConfig, List<String>> {
		val defaults = BackupConfig()
		val warnings = mutableListOf<String>()
		var result = this

		if (!result.command.contains("{name}")) {
			warnings += "command must contain {name}; using default"
			result = result.copy(command = defaults.command)
		}
		if (result.command.isBlank()) {
			warnings += "command is blank; using default"
			result = result.copy(command = defaults.command)
		}
		if (!isValidPattern(result.timestampFormat)) {
			warnings += "timestampFormat '${result.timestampFormat}' is not a valid pattern; using default"
			result = result.copy(timestampFormat = defaults.timestampFormat)
		}
		if (!isSafeName(result.leaveNamePrefix)) {
			warnings += "leaveNamePrefix may only contain letters, digits, '-' and '_'; using default"
			result = result.copy(leaveNamePrefix = defaults.leaveNamePrefix)
		}
		if (!isSafeName(result.shutdownNamePrefix)) {
			warnings += "shutdownNamePrefix may only contain letters, digits, '-' and '_'; using default"
			result = result.copy(shutdownNamePrefix = defaults.shutdownNamePrefix)
		}
		if (result.leaveDelayTicks < 0) {
			warnings += "leaveDelayTicks must be 0 or more; using 0"
			result = result.copy(leaveDelayTicks = 0)
		}
		if (result.minIntervalMinutes < 0) {
			warnings += "minIntervalMinutes must be 0 or more; using 0"
			result = result.copy(minIntervalMinutes = 0)
		}
		if (result.minFreeDiskPercent !in 0..100) {
			warnings += "minFreeDiskPercent must be between 0 and 100; using ${defaults.minFreeDiskPercent}"
			result = result.copy(minFreeDiskPercent = defaults.minFreeDiskPercent)
		}
		if (result.maxLoadPerCore < 0.0) {
			warnings += "maxLoadPerCore must be 0 or more; using ${defaults.maxLoadPerCore}"
			result = result.copy(maxLoadPerCore = defaults.maxLoadPerCore)
		}
		if (result.maxAverageTickMillis < 0.0) {
			warnings += "maxAverageTickMillis must be 0 or more; using ${defaults.maxAverageTickMillis}"
			result = result.copy(maxAverageTickMillis = defaults.maxAverageTickMillis)
		}
		return result to warnings
	}

	/** Formatter for the timestamp part of backup names. Call only on a sanitised config. */
	fun timestampFormatter(): DateTimeFormatter = DateTimeFormatter.ofPattern(timestampFormat)

	companion object {
		private const val FILE_NAME = "backup-on-leave.json"
		private val json = Json {
			ignoreUnknownKeys = true
			prettyPrint = true
			// Write every setting, including defaults, so the file documents all options.
			encodeDefaults = true
		}

		/** Name of the config file inside the server's config folder. */
		fun fileIn(configDir: Path): Path = configDir.resolve(FILE_NAME)

		/**
		 * Reads the config at [path], writing a default file if none exists. Returns the
		 * sanitised settings and any warnings about values that were replaced.
		 */
		fun load(path: Path): Pair<BackupConfig, List<String>> {
			if (!Files.exists(path)) {
				Files.createDirectories(path.parent)
				Files.writeString(path, json.encodeToString(serializer(), BackupConfig()) + "\n")
				return BackupConfig() to emptyList()
			}
			val parsed = try {
				json.decodeFromString(serializer(), Files.readString(path))
			} catch (e: Exception) {
				return BackupConfig() to listOf("could not read $path (${e.message}); using defaults")
			}
			return parsed.sanitise()
		}

		internal fun isValidPattern(pattern: String): Boolean = try {
			DateTimeFormatter.ofPattern(pattern)
			true
		} catch (e: IllegalArgumentException) {
			false
		}

		internal fun isSafeName(prefix: String): Boolean =
			prefix.all { it.isLetterOrDigit() || it == '-' || it == '_' }
	}
}
