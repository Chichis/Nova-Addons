package xyz.xenondevs.nova.addon.pulsearmory.registry

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice.ExactChoice
import org.bukkit.inventory.ShapedRecipe
import org.bukkit.inventory.ShapelessRecipe
import xyz.xenondevs.nova.addon.pulsearmory.combat.WeaponManager
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.POST_WORLD)
object CraftingRecipes {

    init {
        WeaponManager.init()
        registerWeapons()
        registerAmmo()
    }

    private fun registerWeapons() {
        shaped("pulse_sidearm", Items.PULSE_SIDEARM.createItemStack(), " rc", " ip", "c  ") {
            setIngredient('r', Material.REDSTONE)
            setIngredient('i', Material.IRON_INGOT)
            setExact('c', xyz.xenondevs.nova.addon.machines.registry.Items.COPPER_PLATE.createItemStack())
            setExact('p', xyz.xenondevs.nova.addon.machines.registry.Items.IRON_PLATE.createItemStack())
        }

        shaped("arc_carbine", Items.ARC_CARBINE.createItemStack(), " gi", " fm", " cg") {
            setIngredient('g', Material.GLOWSTONE_DUST)
            setIngredient('i', Material.IRON_INGOT)
            setExact('f', xyz.xenondevs.nova.addon.machines.registry.Items.BASIC_MACHINE_FRAME.createItemStack())
            setExact('m', xyz.xenondevs.nova.addon.machines.registry.Items.IRON_GEAR.createItemStack())
            setExact('c', xyz.xenondevs.nova.addon.machines.registry.Items.COPPER_PLATE.createItemStack())
        }

        shaped("scatter_driver", Items.SCATTER_DRIVER.createItemStack(), " qg", " am", " cp") {
            setIngredient('q', Material.QUARTZ)
            setIngredient('g', Material.GUNPOWDER)
            setIngredient('a', Material.AMETHYST_SHARD)
            setExact('m', xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME.createItemStack())
            setExact('c', xyz.xenondevs.nova.addon.machines.registry.Items.COPPER_GEAR.createItemStack())
            setExact('p', xyz.xenondevs.nova.addon.machines.registry.Items.COPPER_PLATE.createItemStack())
        }

        shaped("plasma_dmr", Items.PLASMA_DMR.createItemStack(), " nd", " fm", " lg") {
            setIngredient('n', Material.NETHERITE_SCRAP)
            setIngredient('d', Material.DIAMOND)
            setIngredient('l', Material.LAPIS_LAZULI)
            setExact('f', xyz.xenondevs.nova.addon.machines.registry.Items.ELITE_MACHINE_FRAME.createItemStack())
            setExact('m', xyz.xenondevs.nova.addon.machines.registry.Items.DIAMOND_GEAR.createItemStack())
            setExact('g', xyz.xenondevs.nova.addon.machines.registry.Items.DIAMOND_PLATE.createItemStack())
        }
    }

    private fun registerAmmo() {
        shapeless("light_cell", Items.LIGHT_CELL.createItemStack(8), Material.REDSTONE, Material.COPPER_INGOT, Material.GLASS)
        shapeless("carbine_cell", Items.CARBINE_CELL.createItemStack(8), Material.REDSTONE, Material.IRON_INGOT, Material.GLOWSTONE_DUST)
        shapeless("scatter_capsule", Items.SCATTER_CAPSULE.createItemStack(6), Material.GUNPOWDER, Material.COPPER_INGOT, Material.AMETHYST_SHARD)
        shapeless("precision_cell", Items.PRECISION_CELL.createItemStack(4), Material.LAPIS_LAZULI, Material.DIAMOND, Material.REDSTONE)
    }

    private fun shaped(key: String, result: ItemStack, row1: String, row2: String, row3: String, configure: ShapedRecipe.() -> Unit) {
        val recipeKey = NamespacedKey.fromString("pulse_armory:$key") ?: return
        Bukkit.removeRecipe(recipeKey)
        val recipe = ShapedRecipe(recipeKey, result).shape(row1, row2, row3)
        recipe.configure()
        Bukkit.addRecipe(recipe)
    }

    private fun shapeless(key: String, result: ItemStack, vararg ingredients: Material) {
        val recipeKey = NamespacedKey.fromString("pulse_armory:$key") ?: return
        Bukkit.removeRecipe(recipeKey)
        val recipe = ShapelessRecipe(recipeKey, result)
        ingredients.forEach(recipe::addIngredient)
        Bukkit.addRecipe(recipe)
    }

    private fun ShapedRecipe.setExact(char: Char, itemStack: ItemStack) {
        setIngredient(char, ExactChoice(itemStack))
    }

}
