package xyz.xenondevs.nova.addon.nucleartech.registry

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.inventory.CraftingInventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice.ExactChoice
import org.bukkit.inventory.ShapedRecipe
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.util.item.ItemUtils
import xyz.xenondevs.nova.util.registerEvents

@Init(stage = InitStage.POST_WORLD)
object CraftingRecipes : Listener {

    private val customRecipes = listOf(
        shapedResult(
            Items.CRUSHER.createItemStack(),
            "ipi", "gmg", "iii",
            'i' to vanilla(Material.IRON_INGOT),
            'p' to vanilla(Material.PISTON),
            'g' to custom(xyz.xenondevs.nova.addon.machines.registry.Items.IRON_GEAR.createItemStack()),
            'm' to custom(xyz.xenondevs.nova.addon.machines.registry.Items.BASIC_MACHINE_FRAME.createItemStack())
        ),
        shapedResult(
            Items.CHEMICAL_PROCESSOR.createItemStack(),
            "gqg", "bmb", "gig",
            'g' to vanilla(Material.GLASS),
            'q' to vanilla(Material.QUARTZ),
            'b' to vanilla(Material.BUCKET),
            'i' to vanilla(Material.IRON_INGOT),
            'm' to custom(xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME.createItemStack())
        ),
        shapedResult(
            Items.CENTRIFUGE.createItemStack(),
            "igi", "mrm", "igi",
            'i' to vanilla(Material.IRON_INGOT),
            'g' to vanilla(Material.GOLD_INGOT),
            'r' to vanilla(Material.REDSTONE_BLOCK),
            'm' to custom(xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME.createItemStack())
        ),
        shapedResult(
            Items.REACTOR_CASING.createItemStack(),
            "iii", "i i", "iii",
            'i' to vanilla(Material.IRON_INGOT)
        ),
        shapedResult(
            Items.HEAT_VENT.createItemStack(),
            "ici", "c c", "ici",
            'i' to vanilla(Material.COPPER_INGOT),
            'c' to custom(Items.REACTOR_CASING.createItemStack())
        ),
        shapedResult(
            Items.CONTROL_ROD.createItemStack(),
            " i ", "ici", " i ",
            'i' to vanilla(Material.IRON_INGOT),
            'c' to vanilla(Material.COPPER_BLOCK)
        ),
        shapedResult(
            Items.REACTOR_CORE.createItemStack(),
            "ucu", "crc", "unu",
            'u' to custom(Items.ENRICHED_URANIUM.createItemStack()),
            'c' to custom(Items.REACTOR_CASING.createItemStack()),
            'r' to vanilla(Material.REDSTONE_BLOCK),
            'n' to vanilla(Material.NETHERITE_INGOT)
        ),
        shapedResult(
            Items.TURBINE_GENERATOR.createItemStack(),
            "iii", "rfr", "iii",
            'i' to vanilla(Material.IRON_INGOT),
            'r' to vanilla(Material.REDSTONE),
            'f' to custom(xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME.createItemStack())
        ),
        shapedResult(
            Items.FUEL_ROD.createItemStack(),
            " i ", "iui", " i ",
            'i' to vanilla(Material.IRON_INGOT),
            'u' to custom(Items.ENRICHED_URANIUM.createItemStack())
        ),
        shapedResult(
            Items.HAZMAT_HELMET.createItemStack(),
            "rrr", "r r", "   ",
            'r' to vanilla(Material.RABBIT_HIDE)
        ),
        shapedResult(
            Items.HAZMAT_CHESTPLATE.createItemStack(),
            "r r", "rrr", "rrr",
            'r' to vanilla(Material.RABBIT_HIDE)
        ),
        shapedResult(
            Items.HAZMAT_LEGGINGS.createItemStack(),
            "rrr", "r r", "r r",
            'r' to vanilla(Material.RABBIT_HIDE)
        ),
        shapedResult(
            Items.HAZMAT_BOOTS.createItemStack(),
            "   ", "r r", "r r",
            'r' to vanilla(Material.RABBIT_HIDE)
        )
    )

    init {
        registerEvents()
        registerCrusher()
        registerChemicalProcessor()
        registerCentrifuge()
        registerReactorCasing()
        registerHeatVent()
        registerControlRod()
        registerReactorCore()
        registerTurbineGenerator()
        registerFuelRod()
        registerHazmatSet()
    }

    @EventHandler
    fun handlePrepareCraft(event: PrepareItemCraftEvent) {
        val inventory = event.inventory
        val match = customRecipes.firstOrNull { it.matches(inventory.matrix) }
        if (match != null) {
            inventory.result = match.result.clone()
        } else if (isNuclearRecipeResult(inventory)) {
            inventory.result = null
        }
    }

    @EventHandler
    fun handleCraftItem(event: CraftItemEvent) {
        val player = event.whoClicked as? Player ?: return
        val inventory = event.inventory as? CraftingInventory ?: return
        val match = customRecipes.firstOrNull { it.matches(inventory.matrix) } ?: return

        event.isCancelled = true

        if (event.isShiftClick) {
            val craftedAmount = maxCraftAmount(inventory, match)
            if (craftedAmount <= 0) return

            val result = match.result.clone().apply { amount *= craftedAmount }
            val leftovers = player.inventory.addItem(result)
            if (leftovers.isNotEmpty()) return

            consumeIngredients(inventory, craftedAmount)
        } else {
            val cursor = event.cursor
            val result = match.result.clone()
            if (!canPlaceOnCursor(cursor, result)) return

            if (cursor.isEmpty()) {
                player.setItemOnCursor(result)
            } else {
                cursor.amount += result.amount
                player.setItemOnCursor(cursor)
            }

            consumeIngredients(inventory, 1)
        }

        inventory.result = customRecipes.firstOrNull { it.matches(inventory.matrix) }?.result?.clone()
        player.updateInventory()
    }

    private fun canPlaceOnCursor(cursor: ItemStack?, result: ItemStack): Boolean {
        if (cursor.isEmpty()) return true
        if (cursor == null || !matchesNovaOrVanilla(cursor, result)) return false
        return cursor.amount + result.amount <= cursor.maxStackSize
    }

    private fun maxCraftAmount(inventory: CraftingInventory, recipe: MatrixRecipe): Int {
        var maxAmount = Int.MAX_VALUE
        for (row in 0..2) {
            for (column in 0..2) {
                val symbol = recipe.shape[row][column]
                if (symbol == ' ') continue
                val item = inventory.matrix[row * 3 + column] ?: return 0
                maxAmount = minOf(maxAmount, item.amount)
            }
        }
        return if (maxAmount == Int.MAX_VALUE) 0 else maxAmount
    }

    private fun consumeIngredients(inventory: CraftingInventory, crafts: Int) {
        val newMatrix = inventory.matrix.map { stack ->
            if (stack.isEmpty()) {
                stack
            } else {
                val remaining = stack!!.clone().apply { amount -= crafts }
                if (remaining.amount > 0) remaining else null
            }
        }.toTypedArray()
        inventory.matrix = newMatrix
    }

    private fun isNuclearRecipeResult(inventory: CraftingInventory): Boolean {
        val result = inventory.result ?: return false
        return customRecipes.any { matchesNovaOrVanilla(result, it.result) }
    }

    private fun registerCrusher() {
        recipe("crusher", Items.CRUSHER.createItemStack(), "ipi", "gmg", "iii") {
            setExact('m', xyz.xenondevs.nova.addon.machines.registry.Items.BASIC_MACHINE_FRAME.createItemStack())
            setIngredient('i', Material.IRON_INGOT)
            setIngredient('p', Material.PISTON)
            setExact('g', xyz.xenondevs.nova.addon.machines.registry.Items.IRON_GEAR.createItemStack())
        }
    }

    private fun registerChemicalProcessor() {
        recipe("chemical_processor", Items.CHEMICAL_PROCESSOR.createItemStack(), "gqg", "bmb", "gig") {
            setExact('m', xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME.createItemStack())
            setIngredient('g', Material.GLASS)
            setIngredient('q', Material.QUARTZ)
            setIngredient('b', Material.BUCKET)
            setIngredient('i', Material.IRON_INGOT)
        }
    }

    private fun registerCentrifuge() {
        recipe("centrifuge", Items.CENTRIFUGE.createItemStack(), "igi", "mrm", "igi") {
            setExact('m', xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME.createItemStack())
            setIngredient('i', Material.IRON_INGOT)
            setIngredient('g', Material.GOLD_INGOT)
            setIngredient('r', Material.REDSTONE_BLOCK)
        }
    }

    private fun registerReactorCasing() {
        recipe("reactor_casing", Items.REACTOR_CASING.createItemStack(), "iii", "i i", "iii") {
            setIngredient('i', Material.IRON_INGOT)
        }
    }

    private fun registerHeatVent() {
        recipe("heat_vent", Items.HEAT_VENT.createItemStack(), "ici", "c c", "ici") {
            setIngredient('i', Material.COPPER_INGOT)
            setExact('c', Items.REACTOR_CASING.createItemStack())
        }
    }

    private fun registerControlRod() {
        recipe("control_rod", Items.CONTROL_ROD.createItemStack(), " i ", "ici", " i ") {
            setIngredient('i', Material.IRON_INGOT)
            setIngredient('c', Material.COPPER_BLOCK)
        }
    }

    private fun registerReactorCore() {
        recipe("reactor_core", Items.REACTOR_CORE.createItemStack(), "ucu", "crc", "unu") {
            setExact('u', Items.ENRICHED_URANIUM.createItemStack())
            setExact('c', Items.REACTOR_CASING.createItemStack())
            setIngredient('r', Material.REDSTONE_BLOCK)
            setIngredient('n', Material.NETHERITE_INGOT)
        }
    }

    private fun registerTurbineGenerator() {
        recipe("turbine_generator", Items.TURBINE_GENERATOR.createItemStack(), "iii", "rfr", "iii") {
            setIngredient('i', Material.IRON_INGOT)
            setIngredient('r', Material.REDSTONE)
            setExact('f', xyz.xenondevs.nova.addon.machines.registry.Items.ADVANCED_MACHINE_FRAME.createItemStack())
        }
    }

    private fun registerFuelRod() {
        recipe("fuel_rod", Items.FUEL_ROD.createItemStack(), " i ", "iui", " i ") {
            setIngredient('i', Material.IRON_INGOT)
            setExact('u', Items.ENRICHED_URANIUM.createItemStack())
        }
    }

    private fun registerHazmatSet() {
        recipe("hazmat_helmet", Items.HAZMAT_HELMET.createItemStack(), "rrr", "r r", "   ") {
            setIngredient('r', Material.RABBIT_HIDE)
        }
        recipe("hazmat_chestplate", Items.HAZMAT_CHESTPLATE.createItemStack(), "r r", "rrr", "rrr") {
            setIngredient('r', Material.RABBIT_HIDE)
        }
        recipe("hazmat_leggings", Items.HAZMAT_LEGGINGS.createItemStack(), "rrr", "r r", "r r") {
            setIngredient('r', Material.RABBIT_HIDE)
        }
        recipe("hazmat_boots", Items.HAZMAT_BOOTS.createItemStack(), "   ", "r r", "r r") {
            setIngredient('r', Material.RABBIT_HIDE)
        }
    }

    private fun recipe(
        key: String,
        result: ItemStack,
        row1: String,
        row2: String,
        row3: String,
        configure: ShapedRecipe.() -> Unit
    ) {
        val namespacedKey = NamespacedKey.fromString("nuclear_tech:$key") ?: return
        Bukkit.removeRecipe(namespacedKey)
        val recipe = ShapedRecipe(namespacedKey, result).shape(row1, row2, row3)
        recipe.configure()
        Bukkit.addRecipe(recipe)
    }

    private fun ShapedRecipe.setExact(char: Char, itemStack: ItemStack) {
        setIngredient(char, ExactChoice(itemStack))
    }

    private fun vanilla(material: Material) = IngredientMatcher.Vanilla(material)
    private fun custom(itemStack: ItemStack) = IngredientMatcher.Custom(itemStack)

    private fun shapedResult(
        result: ItemStack,
        row1: String,
        row2: String,
        row3: String,
        vararg ingredients: Pair<Char, IngredientMatcher>
    ) = MatrixRecipe(result, arrayOf(row1, row2, row3), ingredients.toMap())

    private data class MatrixRecipe(
        val result: ItemStack,
        val shape: Array<String>,
        val ingredients: Map<Char, IngredientMatcher>
    ) {
        fun matches(matrix: Array<ItemStack?>): Boolean {
            if (matrix.size < 9) return false
            for (row in 0..2) {
                for (column in 0..2) {
                    val symbol = shape[row][column]
                    val item = matrix[row * 3 + column]
                    if (symbol == ' ') {
                        if (!item.isEmpty()) return false
                        continue
                    }

                    val matcher = ingredients[symbol] ?: return false
                    if (!matcher.matches(item)) return false
                }
            }
            return true
        }
    }

    private sealed interface IngredientMatcher {
        fun matches(item: ItemStack?): Boolean

        data class Vanilla(private val material: Material) : IngredientMatcher {
            override fun matches(item: ItemStack?): Boolean = item != null && item.type == material
        }

        data class Custom(private val expected: ItemStack) : IngredientMatcher {
            private val expectedId = ItemUtils.getId(expected)

            override fun matches(item: ItemStack?): Boolean = item != null && matchesNovaOrVanilla(item, expected, expectedId)
        }
    }

    private fun matchesNovaOrVanilla(item: ItemStack, expected: ItemStack, expectedId: String? = ItemUtils.getId(expected)): Boolean {
        val itemId = ItemUtils.getId(item)
        return when {
            expectedId != null && itemId != null -> itemId == expectedId
            else -> item.isSimilar(expected)
        }
    }

    private fun ItemStack?.isEmpty(): Boolean = this == null || this.type == Material.AIR

}
