package xyz.xenondevs.nova.addon.pulsearmory.config

import org.bukkit.configuration.file.YamlConfiguration
import xyz.xenondevs.nova.addon.pulsearmory.PulseArmory
import xyz.xenondevs.nova.addon.pulsearmory.model.WeaponClass
import xyz.xenondevs.nova.addon.pulsearmory.model.WeaponProfile
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.inputStream

object AddonConfig {

    private lateinit var rootConfig: YamlConfiguration
    private val weaponConfigs = HashMap<String, YamlConfiguration>()

    val adminPermission: String
        get() = rootConfig.getString("permissions.admin", "pulsearmory.admin")!!

    val effectParticles: Boolean
        get() = rootConfig.getBoolean("effects.particles", true)

    val effectSounds: Boolean
        get() = rootConfig.getBoolean("effects.sounds", true)

    val pveDamageMultiplier: Double
        get() = rootConfig.getDouble("damage-multipliers.pve", 1.0)

    val pvpDamageMultiplier: Double
        get() = rootConfig.getDouble("damage-multipliers.pvp", 0.85)

    fun init() {
        saveDefault("config.yml")
        saveDefault("configs/pulse_sidearm.yml")
        saveDefault("configs/arc_carbine.yml")
        saveDefault("configs/scatter_driver.yml")
        saveDefault("configs/plasma_dmr.yml")
        rootConfig = YamlConfiguration.loadConfiguration(rootPath("config.yml").toFile())
        weaponConfigs.clear()
        weaponConfigs["pulse_sidearm"] = loadWeapon("pulse_sidearm")
        weaponConfigs["arc_carbine"] = loadWeapon("arc_carbine")
        weaponConfigs["scatter_driver"] = loadWeapon("scatter_driver")
        weaponConfigs["plasma_dmr"] = loadWeapon("plasma_dmr")
    }

    fun usePermission(itemId: String): String = rootConfig.getString("permissions.use.$itemId", "pulsearmory.use.$itemId")!!

    fun craftPermission(itemId: String): String = rootConfig.getString("permissions.craft.$itemId", "pulsearmory.craft.$itemId")!!

    fun profile(itemId: String): WeaponProfile? {
        val cfg = weaponConfigs[itemId] ?: return null
        return WeaponProfile(
            itemId = itemId,
            ammoId = cfg.getString("ammo")!!,
            weaponClass = WeaponClass.valueOf(cfg.getString("class")!!.uppercase()),
            displayName = cfg.getString("display_name")!!,
            tier = cfg.getString("tier", "basic")!!,
            rarity = cfg.getString("rarity", "common")!!,
            damage = cfg.getDouble("damage"),
            fireDelayTicks = cfg.getLong("fire_delay_ticks"),
            spread = cfg.getDouble("spread"),
            range = cfg.getDouble("range"),
            magazineSize = cfg.getInt("magazine"),
            reloadTicks = cfg.getLong("reload_ticks"),
            pellets = cfg.getInt("pellets", 1),
            enabled = rootConfig.getBoolean("weapons.$itemId.enabled", cfg.getBoolean("enabled", true)),
            actionBarFormat = cfg.getString("action_bar", "{name} {ammo}/{mag} | {ammoType}")!!
        )
    }

    private fun loadWeapon(id: String): YamlConfiguration =
        YamlConfiguration.loadConfiguration(rootPath("configs/$id.yml").toFile())

    private fun saveDefault(path: String) {
        val target = rootPath(path)
        if (Files.exists(target)) return
        Files.createDirectories(target.parent)
        PulseArmory.javaClass.classLoader.getResourceAsStream(path)?.use { input ->
            Files.copy(input, target)
        }
    }

    private fun rootPath(path: String): Path = PulseArmory.dataFolder.resolve(path)

}
