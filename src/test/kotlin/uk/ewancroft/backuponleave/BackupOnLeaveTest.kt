package uk.ewancroft.backuponleave

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BackupOnLeaveTest {
	@Test
	fun backsUpWhenRunningAndEmpty() {
		assertTrue(BackupOnLeave.shouldBackup(isRunning = true, playerCount = 0))
	}

	@Test
	fun skipsWhenPlayersRemain() {
		assertFalse(BackupOnLeave.shouldBackup(isRunning = true, playerCount = 1))
	}

	@Test
	fun skipsDuringShutdown() {
		assertFalse(BackupOnLeave.shouldBackup(isRunning = false, playerCount = 0))
	}
}
