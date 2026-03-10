package xyz.xenondevs.nova.addon.nucleartech.registry

import xyz.xenondevs.nova.addon.nucleartech.NuclearTech.guiTexture
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.PRE_PACK)
object GuiTextures {

    val RECIPE_CRUSHER = guiTexture("recipe_crusher") { path("gui/recipe/crusher") }
    val RECIPE_CHEMICAL_PROCESSOR = guiTexture("recipe_chemical_processor") { path("gui/recipe/chemical_processor") }
    val RECIPE_CENTRIFUGE = guiTexture("recipe_centrifuge") { path("gui/recipe/centrifuge") }

}
