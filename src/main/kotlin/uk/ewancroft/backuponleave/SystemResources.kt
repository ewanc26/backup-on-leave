package uk.ewancroft.backuponleave

import java.lang.management.ManagementFactory
import java.nio.file.Files
import java.nio.file.Path

/** Readings of the machine the server runs on. Each returns null when it can't be measured. */
object SystemResources {
	/** Percentage of the disk holding [path] that is still free. */
	fun freeDiskPercent(path: Path): Double? = try {
		val store = Files.getFileStore(path)
		if (store.totalSpace <= 0L) null
		else store.usableSpace.toDouble() * 100.0 / store.totalSpace.toDouble()
	} catch (e: Exception) {
		null
	}

	/** One-minute system load average divided by the number of CPU cores. */
	fun loadPerCore(): Double? {
		val load = ManagementFactory.getOperatingSystemMXBean().systemLoadAverage
		if (load < 0.0) return null
		return load / Runtime.getRuntime().availableProcessors()
	}
}
