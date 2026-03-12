package xyz.xenondevs.nova.addon.pulsearmory.registry

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice.ExactChoice
import org.bukkit.inventory.ShapedRecipe
import org.bukkit.inventory.ShapelessRecipe
import xyz.xenondevs.nova.addon.pulsearmory.combat.WeaponManager
import xyz.xenondevs.nova.addon.pulsearmory.config.AddonConfig
import xyz.xenondevs.nova.addon.pulsearmory.model.RecipeDefinition
import xyz.xenondevs.nova.addon.pulsearmory.model.RecipeType
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.POST_WORLD)
object CraftingRecipes {

    init {
        WeaponManager.init()
        registerConfiguredRecipes()
    }

    private fun registerConfiguredRecipes() {
        AddonConfig.recipeDefinitions().forEach { recipe ->
            when (recipe.type) {
                RecipeType.SHAPED -> registerShaped(recipe)
                RecipeType.SHAPELESS -> registerShapeless(recipe)
            }
        }
    }

    private fun registerShaped(recipe: RecipeDefinition) {
        val result = resolveItemStack(recipe.resultItemId, recipe.resultAmount) ?: return
        if (recipe.shape.size != 3) {
            Bukkit.getLogger().warning("Skipping shaped recipe ${recipe.id}: shape must have exactly 3 rows")
            return
        }

        val recipeKey = NamespacedKey.fromString("pulse_armory:${recipe.id}") ?: return
        Bukkit.removeRecipe(recipeKey)
        val shaped = ShapedRecipe(recipeKey, result).shape(recipe.shape[0], recipe.shape[1], recipe.shape[2])

        recipe.shapedIngredients.forEach { (char, token) ->
            applyShapedIngredient(shaped, char, token)
        }

        Bukkit.addRecipe(shaped)
    }

    private fun registerShapeless(recipe: RecipeDefinition) {
        val result = resolveItemStack(recipe.resultItemId, recipe.resultAmount) ?: return
        val recipeKey = NamespacedKey.fromString("pulse_armory:${recipe.id}") ?: return
        Bukkit.removeRecipe(recipeKey)
        val shapeless = ShapelessRecipe(recipeKey, result)

        recipe.shapelessIngredients.forEach { token ->
            applyShapelessIngredient(shapeless, token)
        }

        Bukkit.addRecipe(shapeless)
    }

    private fun applyShapedIngredient(recipe: ShapedRecipe, char: Char, token: String) {
        val material = resolveMaterial(token)
        if (material != null) {
            recipe.setIngredient(char, material)
            return
        }

        val itemStack = resolveItemStack(token)
        if (itemStack != null) {
            recipe.setIngredient(char, ExactChoice(itemStack))
            return
        }

        Bukkit.getLogger().warning("Unknown shaped ingredient '$token'")
    }

    private fun applyShapelessIngredient(recipe: ShapelessRecipe, token: String) {
        val material = resolveMaterial(token)
        if (material != null) {
            recipe.addIngredient(material)
            return
        }

        val itemStack = resolveItemStack(token)
        if (itemStack != null) {
            recipe.addIngredient(ExactChoice(itemStack))
            return
        }

        Bukkit.getLogger().warning("Unknown shapeless ingredient '$token'")
    }

    private fun resolveMaterial(token: String): Material? {
        val namespacedKey = NamespacedKey.fromString(token)
            ?: NamespacedKey.minecraft(token.substringAfter(':', token))
        return Registry.MATERIAL.get(namespacedKey)
            ?: runCatching { Material.valueOf(token.substringAfter(':', token).uppercase()) }.getOrNull()
    }

    private fun resolveItemStack(token: String, amount: Int = 1): ItemStack? {
        val key = if (':' in token) token else "pulse_armory:$token"
        val item = when (key) {
            "pulse_armory:light_cell" -> Items.LIGHT_CELL
            "pulse_armory:carbine_cell" -> Items.CARBINE_CELL
            "pulse_armory:scatter_capsule" -> Items.SCATTER_CAPSULE
            "pulse_armory:precision_cell" -> Items.PRECISION_CELL
            "pulse_armory:pulse_sidearm" -> Items.PULSE_SIDEARM
            "pulse_armory:arc_carbine" -> Items.ARC_CARBINE
            "pulse_armory:scatter_driver" -> Items.SCATTER_DRIVER
            "pulse_armory:plasma_dmr" -> Items.PLASMA_DMR
            "machines:copper_plate" -> xyz.xenondevs.nova.addon.machines.registry.Items.COPPER_PLATE
            "machines:iron_plate" -> xyz.xenondevs.nova.addon.machines.registry.Items.IRON_PLATE
            "machines:diamond_plate" -> xyz.xenondevs.nova.addon.machines.registry.Items.DIAMOND_PLATE
            "machines:basic_machine_frame" -> xyz.xenondevs.nova.addon.machines.registry.Items.BASIC_MACHINE_FRAME
            "machines:advanced_machine_frame" -> xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME
            "machines:elite_machine_frame" -> xyz.xenondevs.nova.addon.machines.registry.Items.ELITE_MACHINE_FRAME
            "machines:iron_gear" -> xyz.xenondevs.nova.addon.machines.registry.Items.IRON_GEAR
            "machines:copper_gear" -> xyz.xenondevs.nova.addon.machines.registry.Items.COPPER_GEAR
            "machines:diamond_gear" -> xyz.xenondevs.nova.addon.machines.registry.Items.DIAMOND_GEAR
            else -> null
        } ?: return null

        return item.createItemStack(amount)
    }

}
