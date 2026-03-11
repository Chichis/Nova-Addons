@file:Suppress("unused")

package xyz.xenondevs.nova.addon.pulsearmory.registry

import xyz.xenondevs.nova.addon.pulsearmory.PulseArmory.item
import xyz.xenondevs.nova.addon.pulsearmory.PulseArmory.registerItem
import xyz.xenondevs.nova.addon.pulsearmory.item.WeaponBehavior
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.PRE_PACK)
object Items {

    val LIGHT_CELL = registerItem("light_cell")
    val CARBINE_CELL = registerItem("carbine_cell")
    val SCATTER_CAPSULE = registerItem("scatter_capsule")
    val PRECISION_CELL = registerItem("precision_cell")

    val PULSE_SIDEARM = item("pulse_sidearm") {
        behaviors(WeaponBehavior)
        maxStackSize(1)
    }

    val ARC_CARBINE = item("arc_carbine") {
        behaviors(WeaponBehavior)
        maxStackSize(1)
    }

    val SCATTER_DRIVER = item("scatter_driver") {
        behaviors(WeaponBehavior)
        maxStackSize(1)
    }

    val PLASMA_DMR = item("plasma_dmr") {
        behaviors(WeaponBehavior)
        maxStackSize(1)
    }

}
