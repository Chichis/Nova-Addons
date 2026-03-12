import java.util.Properties

plugins {
    id("addons.common-conventions")
}

val versionFile = project.layout.projectDirectory.file("version.properties").asFile
val versionProps = Properties().apply {
    versionFile.inputStream().use { load(it) }
}
val major = versionProps.getProperty("major").toInt()
val minor = versionProps.getProperty("minor").toInt()
val patch = versionProps.getProperty("patch").toInt()

version = "$major.$minor.$patch"

dependencies {
    implementation(project(":machines"))
    implementation(project(":simple-upgrades"))
}

addon {
    name = "Nuclear_Tech"
    main = "xyz.xenondevs.nova.addon.nucleartech.NuclearTech"
    version = project.version.toString()
    authors = listOf("OpenAI")
    dependency("Machines")
    dependency("Simple_Upgrades")
}

val bumpPatchVersion by tasks.registering {
    doLast {
        val nextPatch = patch + 1
        versionFile.writeText("major=$major\nminor=$minor\npatch=$nextPatch\n")
    }
}

tasks.named("addonJar") {
    finalizedBy(bumpPatchVersion)
}

pluginPublish {
    hangar("Nuclear-Tech") {
        gameVersions(libs.versions.minecraft.get())
        requiredDependency("Nova")
        requiredDependency("Machines")
        requiredDependency("Simple-Upgrades")
    }
}
