plugins {
    id("addons.common-conventions")
}

version = "0.1.0"

addon {
    name = "Sleep_Serum"
    main = "xyz.xenondevs.nova.addon.sleepserum.SleepSerum"
    version = project.version.toString()
    authors = listOf("OpenAI")
}

pluginPublish {
    hangar("Sleep-Serum") {
        gameVersions(libs.versions.minecraft.get())
        requiredDependency("Nova")
    }
}
