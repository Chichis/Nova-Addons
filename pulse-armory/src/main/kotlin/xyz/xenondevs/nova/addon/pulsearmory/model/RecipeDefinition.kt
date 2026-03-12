package xyz.xenondevs.nova.addon.pulsearmory.model

enum class RecipeType {
    SHAPED,
    SHAPELESS
}

data class RecipeDefinition(
    val id: String,
    val type: RecipeType,
    val resultItemId: String,
    val resultAmount: Int,
    val shape: List<String>,
    val shapedIngredients: Map<Char, String>,
    val shapelessIngredients: List<String>
)
