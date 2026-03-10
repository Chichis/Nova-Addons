plugins {
    id("addons.common-conventions")
}

version = "0.1.0"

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

pluginPublish {
    hangar("Nuclear-Tech") {
        gameVersions(libs.versions.minecraft.get())
        requiredDependency("Nova")
        requiredDependency("Machines")
        requiredDependency("Simple-Upgrades")
    }
}
