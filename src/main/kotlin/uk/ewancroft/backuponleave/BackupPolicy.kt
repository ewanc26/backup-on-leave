package uk.ewancroft.backuponleave

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Pure decisions and string building, kept free of server types so they can be unit-tested. */
object BackupPolicy {
	private const val MILLIS_PER_MINUTE = 60_000L

	/**
	 * Whether a leave-triggered backup should run now: the server must be running,
	 * nobody online, and the minimum interval since the last backup must have passed.
	 */
	fun shouldBackupOnLeave(
		isRunning: Boolean,
		playerCount: Int,
		lastBackupMillis: Long?,
		nowMillis: Long,
		minIntervalMinutes: Int,
	): Boolean {
		if (!isRunning || playerCount != 0) return false
		if (lastBackupMillis == null || minIntervalMinutes <= 0) return true
		return nowMillis - lastBackupMillis >= minIntervalMinutes * MILLIS_PER_MINUTE
	}

	/** Prefix followed by the formatted timestamp, e.g. `auto-leave-20261129-183627`. */
	fun backupName(prefix: String, formatter: DateTimeFormatter, now: LocalDateTime): String =
		prefix + now.format(formatter)

	/** Replaces `{name}` in the command template with the backup name. */
	fun renderCommand(template: String, name: String): String = template.replace("{name}", name)
}
