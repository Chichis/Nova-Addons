package xyz.xenondevs.nova.addon.pulsearmory.registry

import org.bukkit.inventory.ItemStack
import xyz.xenondevs.nova.util.item.novaItem

object ArmoryRegistry {

    val weaponIds = setOf("pulse_sidearm", "arc_carbine", "scatter_driver", "plasma_dmr")
    val ammoIds = setOf("light_cell", "carbine_cell", "scatter_capsule", "precision_cell")

    fun weaponItem(id: String) = when (id) {
        "pulse_sidearm" -> Items.PULSE_SIDEARM
        "arc_carbine" -> Items.ARC_CARBINE
        "scatter_driver" -> Items.SCATTER_DRIVER
        "plasma_dmr" -> Items.PLASMA_DMR
        else -> null
    }

    fun ammoItem(id: String) = when (id) {
        "light_cell" -> Items.LIGHT_CELL
        "carbine_cell" -> Items.CARBINE_CELL
        "scatter_capsule" -> Items.SCATTER_CAPSULE
        "precision_cell" -> Items.PRECISION_CELL
        else -> null
    }

    fun weaponId(itemStack: ItemStack?): String? = when (itemStack?.novaItem) {
        Items.PULSE_SIDEARM -> "pulse_sidearm"
        Items.ARC_CARBINE -> "arc_carbine"
        Items.SCATTER_DRIVER -> "scatter_driver"
        Items.PLASMA_DMR -> "plasma_dmr"
        else -> null
    }

    fun ammoId(itemStack: ItemStack?): String? = when (itemStack?.novaItem) {
        Items.LIGHT_CELL -> "light_cell"
        Items.CARBINE_CELL -> "carbine_cell"
        Items.SCATTER_CAPSULE -> "scatter_capsule"
        Items.PRECISION_CELL -> "precision_cell"
        else -> null
    }

}
