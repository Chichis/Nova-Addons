package xyz.xenondevs.nova.addon.nucleartech.recipe.group

import xyz.xenondevs.nova.addon.nucleartech.recipe.CentrifugeRecipe
import xyz.xenondevs.nova.addon.nucleartech.recipe.ChemicalProcessorRecipe
import xyz.xenondevs.nova.addon.nucleartech.recipe.CrusherRecipe
import xyz.xenondevs.nova.addon.nucleartech.registry.GuiTextures
import xyz.xenondevs.nova.addon.nucleartech.registry.Items
import xyz.xenondevs.nova.ui.menu.explorer.recipes.group.ConversionRecipeGroup

object CrusherRecipeGroup : ConversionRecipeGroup<CrusherRecipe>() {
    override val priority = 4
    override val icon = Items.CRUSHER.clientsideProvider
    override val texture = GuiTextures.RECIPE_CRUSHER
}

object ChemicalProcessorRecipeGroup : ConversionRecipeGroup<ChemicalProcessorRecipe>() {
    override val priority = 4
    override val icon = Items.CHEMICAL_PROCESSOR.clientsideProvider
    override val texture = GuiTextures.RECIPE_CHEMICAL_PROCESSOR
}

object CentrifugeRecipeGroup : ConversionRecipeGroup<CentrifugeRecipe>() {
    override val priority = 4
    override val icon = Items.CENTRIFUGE.clientsideProvider
    override val texture = GuiTextures.RECIPE_CENTRIFUGE
}
