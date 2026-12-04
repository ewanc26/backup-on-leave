plugins {
	kotlin("jvm") version "2.4.21"
	kotlin("plugin.serialization") version "2.4.21"
	id("net.fabricmc.fabric-loom") version "1.17.11"
}

version = project.property("mod_version") as String
group = project.property("maven_group") as String

base {
	archivesName.set(project.property("archives_base_name") as String)
}

val targetJavaVersion = 25

java {
	toolchain.languageVersion = JavaLanguageVersion.of(targetJavaVersion)
}

repositories {
	mavenCentral()
	maven("https://maven.fabricmc.net/")
}

dependencies {
	minecraft("com.mojang:minecraft:${project.property("minecraft_version")}")
	implementation("net.fabricmc:fabric-loader:${project.property("loader_version")}")
	implementation("net.fabricmc:fabric-language-kotlin:${project.property("kotlin_loader_version")}")
	implementation("net.fabricmc.fabric-api:fabric-api:${project.property("fabric_version")}")

	// Provided at runtime by fabric-language-kotlin, so not bundled into the mod.
	val serializationVersion = "1.13.0"
	compileOnly("org.jetbrains.kotlinx:kotlinx-serialization-json:$serializationVersion")
	testImplementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$serializationVersion")

	testImplementation(kotlin("test"))
}

kotlin {
	jvmToolchain(targetJavaVersion)
}

tasks.test {
	useJUnitPlatform()
}

tasks.processResources {
	inputs.property("version", project.version)
	inputs.property("minecraft_version", project.property("minecraft_version"))
	inputs.property("loader_version", project.property("loader_version"))
	inputs.property("kotlin_loader_version", project.property("kotlin_loader_version"))

	filesMatching("fabric.mod.json") {
		expand(
			"version" to project.version,
			"minecraft_version" to project.property("minecraft_version") as String,
			"loader_version" to project.property("loader_version") as String,
			"kotlin_loader_version" to project.property("kotlin_loader_version") as String,
		)
	}
}
