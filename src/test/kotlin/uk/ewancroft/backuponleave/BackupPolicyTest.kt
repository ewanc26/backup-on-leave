package uk.ewancroft.backuponleave

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BackupPolicyTest {
	private val now = 10_000_000L

	@Test
	fun backsUpWhenRunningAndEmpty() {
		assertTrue(BackupPolicy.shouldBackupOnLeave(true, 0, null, now, 0))
	}

	@Test
	fun skipsWhenPlayersRemain() {
		assertFalse(BackupPolicy.shouldBackupOnLeave(true, 1, null, now, 0))
	}

	@Test
	fun skipsDuringShutdown() {
		assertFalse(BackupPolicy.shouldBackupOnLeave(false, 0, null, now, 0))
	}

	@Test
	fun cooldownBlocksBackupsTooSoon() {
		val lastBackup = now - 4 * 60_000L
		assertFalse(BackupPolicy.shouldBackupOnLeave(true, 0, lastBackup, now, 5))
	}

	@Test
	fun cooldownAllowsBackupOnceElapsed() {
		val lastBackup = now - 5 * 60_000L
		assertTrue(BackupPolicy.shouldBackupOnLeave(true, 0, lastBackup, now, 5))
	}

	@Test
	fun zeroIntervalNeverBlocks() {
		assertTrue(BackupPolicy.shouldBackupOnLeave(true, 0, now - 1, now, 0))
	}

	@Test
	fun backupNameUsesPrefixAndTimestamp() {
		val formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
		val name = BackupPolicy.backupName("auto-leave-", formatter, LocalDateTime.of(2026, 11, 29, 18, 36, 27))
		assertEquals("auto-leave-20261129-183627", name)
	}

	@Test
	fun renderReplacesEveryNamePlaceholder() {
		assertEquals("backup create x && echo x", BackupPolicy.renderCommand("backup create {name} && echo {name}", "x"))
	}
}
