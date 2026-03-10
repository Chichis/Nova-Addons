package xyz.xenondevs.nova.addon.nucleartech.registry

import xyz.xenondevs.nova.addon.nucleartech.NuclearTech.equipment
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.PRE_PACK)
object Equipment {

    val HAZMAT = equipment("hazmat") {
        humanoid {
            layer {
                texture("hazmat")
            }
        }
        humanoidLeggings {
            layer {
                texture("hazmat")
            }
        }
    }

}
