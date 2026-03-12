import org.gradle.jvm.tasks.Jar
import java.util.Properties

plugins {
    id("addons.common-conventions")
}

val versionFile = layout.projectDirectory.file("version.properties").asFile
val versionProperties = Properties().apply {
    if (versionFile.exists()) {
        versionFile.inputStream().use(::load)
    } else {
        setProperty("version", "1.0.0")
        versionFile.parentFile.mkdirs()
        versionFile.outputStream().use { output ->
            store(output, "Pulse Armory version")
        }
    }
}

version = versionProperties.getProperty("version", "1.0.0")

fun bumpPatchVersion(currentVersion: String): String {
    val parts = currentVersion.split('.').toMutableList()
    require(parts.size == 3) { "Version must follow major.minor.patch" }
    val patch = parts[2].toInt() + 1
    parts[2] = patch.toString()
    return parts.joinToString(".")
}

dependencies {
    implementation(project(":machines"))
}

addon {
    name = "Pulse_Armory"
    main = "xyz.xenondevs.nova.addon.pulsearmory.PulseArmory"
    version = project.version.toString()
    authors = listOf("Codex")
    dependency("Machines")
}

tasks.named<Jar>("addonJar") {
    archiveFileName.set("Pulse_Armory-${project.version}+Nova-0.22.jar")

    doLast {
        val nextVersion = bumpPatchVersion(project.version.toString())
        versionProperties.setProperty("version", nextVersion)
        versionFile.outputStream().use { output ->
            versionProperties.store(output, "Pulse Armory version")
        }
        logger.lifecycle("Pulse Armory next patch version prepared: $nextVersion")
    }
}

pluginPublish {
    hangar("Pulse-Armory") {
        gameVersions(libs.versions.minecraft.get())
        requiredDependency("Nova")
        requiredDependency("Machines")
    }
}
