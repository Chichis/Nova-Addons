package xyz.xenondevs.nova.addon.nucleartech.radiation

import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import xyz.xenondevs.nova.addon.nucleartech.registry.Items
import kotlin.math.max

object RadiationManager {

    private val hazmatHelmet by lazy { Items.HAZMAT_HELMET.createItemStack() }
    private val hazmatChestplate by lazy { Items.HAZMAT_CHESTPLATE.createItemStack() }
    private val hazmatLeggings by lazy { Items.HAZMAT_LEGGINGS.createItemStack() }
    private val hazmatBoots by lazy { Items.HAZMAT_BOOTS.createItemStack() }

    fun applyRadiation(world: World, center: Location, radius: Double, severity: Int) {
        if (severity <= 0)
            return

        world.getNearbyPlayers(center, radius).forEach { player ->
            val adjustedSeverity = max(0, severity - getShielding(player))
            if (adjustedSeverity <= 0)
                return@forEach

            player.addPotionEffect(PotionEffect(PotionEffectType.POISON, 60 + adjustedSeverity * 20, minOf(2, adjustedSeverity / 3), true, true, true))
            player.addPotionEffect(PotionEffect(PotionEffectType.WEAKNESS, 80 + adjustedSeverity * 20, minOf(1, adjustedSeverity / 4), true, true, true))
            if (adjustedSeverity >= 3) {
                player.addPotionEffect(PotionEffect(PotionEffectType.WITHER, 40 + adjustedSeverity * 10, 0, true, true, true))
                player.damage(0.5 * adjustedSeverity)
            }
        }
    }

    private fun getShielding(player: Player): Int {
        var shielding = 0
        if (matches(player.inventory.helmet, hazmatHelmet)) shielding++
        if (matches(player.inventory.chestplate, hazmatChestplate)) shielding++
        if (matches(player.inventory.leggings, hazmatLeggings)) shielding++
        if (matches(player.inventory.boots, hazmatBoots)) shielding++
        return shielding
    }

    private fun matches(current: ItemStack?, expected: ItemStack): Boolean = current != null && current.isSimilar(expected)

}
