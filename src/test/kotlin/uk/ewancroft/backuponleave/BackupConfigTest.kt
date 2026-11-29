package uk.ewancroft.backuponleave

import java.nio.file.Files
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BackupConfigTest {
	@Test
	fun validDefaultsProduceNoWarnings() {
		val (config, warnings) = BackupConfig().sanitise()
		assertEquals(BackupConfig(), config)
		assertTrue(warnings.isEmpty())
	}

	@Test
	fun commandWithoutNamePlaceholderFallsBack() {
		val (config, warnings) = BackupConfig(command = "backup create").sanitise()
		assertEquals(BackupConfig().command, config.command)
		assertEquals(1, warnings.size)
	}

	@Test
	fun invalidTimestampPatternFallsBack() {
		val (config, warnings) = BackupConfig(timestampFormat = "yyyy'unclosed").sanitise()
		assertEquals(BackupConfig().timestampFormat, config.timestampFormat)
		assertEquals(1, warnings.size)
	}

	@Test
	fun prefixWithSpacesFallsBack() {
		val (config, _) = BackupConfig(leaveNamePrefix = "auto leave ").sanitise()
		assertEquals(BackupConfig().leaveNamePrefix, config.leaveNamePrefix)
	}

	@Test
	fun negativeNumbersClampToZero() {
		val (config, warnings) = BackupConfig(leaveDelayTicks = -5, minIntervalMinutes = -1).sanitise()
		assertEquals(0, config.leaveDelayTicks)
		assertEquals(0, config.minIntervalMinutes)
		assertEquals(2, warnings.size)
	}

	@Test
	fun customValuesAreKept() {
		val custom = BackupConfig(
			enabled = true,
			onShutdown = true,
			command = "backup create {name}",
			leaveNamePrefix = "leave_",
			timestampFormat = "yyyy-MM-dd_HH-mm",
			leaveDelayTicks = 200,
			minIntervalMinutes = 10,
		)
		val (config, warnings) = custom.sanitise()
		assertEquals(custom, config)
		assertTrue(warnings.isEmpty())
	}

	@Test
	fun timestampFormatterUsesConfiguredPattern() {
		val formatter = BackupConfig(timestampFormat = "yyyy").timestampFormatter()
		assertEquals("2026", LocalDate.of(2026, 1, 1).format(formatter))
	}

	@Test
	fun disabledSwitchIsRespected() {
		assertFalse(BackupConfig(enabled = false).enabled)
	}

	@Test
	fun loadWritesDefaultFileWithEverySetting() {
		val dir = Files.createTempDirectory("backup-on-leave-test")
		val path = dir.resolve("backup-on-leave.json")
		val (config, warnings) = BackupConfig.load(path)
		val written = Files.readString(path)
		assertEquals(BackupConfig(), config)
		assertTrue(warnings.isEmpty())
		for (key in listOf("enabled", "onLeave", "onShutdown", "command", "leaveNamePrefix", "shutdownNamePrefix", "timestampFormat", "leaveDelayTicks", "minIntervalMinutes")) {
			assertTrue(written.contains("\"$key\""), "missing $key in written config")
		}
	}
}
