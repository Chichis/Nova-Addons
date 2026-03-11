@file:Suppress("unused")

package xyz.xenondevs.nova.addon.sleepserum.registry

import xyz.xenondevs.nova.addon.sleepserum.SleepSerum.item
import xyz.xenondevs.nova.addon.sleepserum.SleepSerum.registerItem
import xyz.xenondevs.nova.addon.sleepserum.item.DreamInjectorBehavior
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.PRE_PACK)
object Items {

    val POPPY_EXTRACT = registerItem("poppy_extract")
    val DREAM_SERUM = registerItem("dream_serum")

    val SYRINGE = item("syringe") {
        maxStackSize(16)
    }

    val FILLED_SYRINGE = item("filled_syringe") {
        behaviors(DreamInjectorBehavior)
        maxStackSize(1)
    }

}
