package xyz.xenondevs.nova.addon.nucleartech.recipe

import net.kyori.adventure.key.Key
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import xyz.xenondevs.nova.addon.nucleartech.registry.RecipeTypes
import xyz.xenondevs.nova.world.item.recipe.ConversionNovaRecipe

class CrusherRecipe(
    id: Key,
    input: RecipeChoice,
    result: ItemStack,
    time: Int
) : ConversionNovaRecipe(id, input, result, time) {
    override val type = RecipeTypes.CRUSHER
}

class ChemicalProcessorRecipe(
    id: Key,
    input: RecipeChoice,
    result: ItemStack,
    time: Int
) : ConversionNovaRecipe(id, input, result, time) {
    override val type = RecipeTypes.CHEMICAL_PROCESSOR
}

class CentrifugeRecipe(
    id: Key,
    input: RecipeChoice,
    result: ItemStack,
    time: Int
) : ConversionNovaRecipe(id, input, result, time) {
    override val type = RecipeTypes.CENTRIFUGE
}
