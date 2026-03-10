package xyz.xenondevs.nova.addon.nucleartech.registry

import xyz.xenondevs.nova.addon.nucleartech.NuclearTech.registerRecipeType
import xyz.xenondevs.nova.addon.nucleartech.recipe.CentrifugeRecipe
import xyz.xenondevs.nova.addon.nucleartech.recipe.CentrifugeRecipeDeserializer
import xyz.xenondevs.nova.addon.nucleartech.recipe.ChemicalProcessorRecipe
import xyz.xenondevs.nova.addon.nucleartech.recipe.ChemicalProcessorRecipeDeserializer
import xyz.xenondevs.nova.addon.nucleartech.recipe.CrusherRecipe
import xyz.xenondevs.nova.addon.nucleartech.recipe.CrusherRecipeDeserializer
import xyz.xenondevs.nova.addon.nucleartech.recipe.group.CentrifugeRecipeGroup
import xyz.xenondevs.nova.addon.nucleartech.recipe.group.ChemicalProcessorRecipeGroup
import xyz.xenondevs.nova.addon.nucleartech.recipe.group.CrusherRecipeGroup
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.POST_WORLD)
object RecipeTypes {

    val CRUSHER = registerRecipeType("crusher", CrusherRecipe::class, CrusherRecipeGroup, CrusherRecipeDeserializer)
    val CHEMICAL_PROCESSOR = registerRecipeType("chemical_processor", ChemicalProcessorRecipe::class, ChemicalProcessorRecipeGroup, ChemicalProcessorRecipeDeserializer)
    val CENTRIFUGE = registerRecipeType("centrifuge", CentrifugeRecipe::class, CentrifugeRecipeGroup, CentrifugeRecipeDeserializer)

}
