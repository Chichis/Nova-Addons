package xyz.xenondevs.nova.addon.nucleartech.recipe

import xyz.xenondevs.nova.serialization.json.serializer.ConversionRecipeDeserializer

object CrusherRecipeDeserializer : ConversionRecipeDeserializer<CrusherRecipe>() {
    override fun createRecipe(json: com.google.gson.JsonObject, key: net.kyori.adventure.key.Key, input: org.bukkit.inventory.RecipeChoice, result: org.bukkit.inventory.ItemStack, time: Int) =
        CrusherRecipe(key, input, result, time)
}

object ChemicalProcessorRecipeDeserializer : ConversionRecipeDeserializer<ChemicalProcessorRecipe>() {
    override fun createRecipe(json: com.google.gson.JsonObject, key: net.kyori.adventure.key.Key, input: org.bukkit.inventory.RecipeChoice, result: org.bukkit.inventory.ItemStack, time: Int) =
        ChemicalProcessorRecipe(key, input, result, time)
}

object CentrifugeRecipeDeserializer : ConversionRecipeDeserializer<CentrifugeRecipe>() {
    override fun createRecipe(json: com.google.gson.JsonObject, key: net.kyori.adventure.key.Key, input: org.bukkit.inventory.RecipeChoice, result: org.bukkit.inventory.ItemStack, time: Int) =
        CentrifugeRecipe(key, input, result, time)
}
