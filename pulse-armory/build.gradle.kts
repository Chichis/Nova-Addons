import org.gradle.jvm.tasks.Jar

plugins {
    id("addons.common-conventions")
}

version = "0.1.0"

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
}

pluginPublish {
    hangar("Pulse-Armory") {
        gameVersions(libs.versions.minecraft.get())
        requiredDependency("Nova")
        requiredDependency("Machines")
    }
}

