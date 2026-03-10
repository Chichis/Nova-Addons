package xyz.xenondevs.nova.addon.nucleartech.machine

import net.kyori.adventure.key.Key
import org.bukkit.inventory.ItemStack
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.collections.enumSetOf
import xyz.xenondevs.commons.provider.Provider
import xyz.xenondevs.commons.provider.mapNonNull
import xyz.xenondevs.invui.gui.Gui
import xyz.xenondevs.invui.inventory.event.ItemPreUpdateEvent
import xyz.xenondevs.nova.addon.machines.gui.ProgressArrowItem
import xyz.xenondevs.nova.addon.machines.util.energyConsumption
import xyz.xenondevs.nova.addon.machines.util.speedMultipliedValue
import xyz.xenondevs.nova.addon.simpleupgrades.gui.OpenUpgradesItem
import xyz.xenondevs.nova.addon.simpleupgrades.registry.UpgradeTypes
import xyz.xenondevs.nova.addon.simpleupgrades.storedEnergyHolder
import xyz.xenondevs.nova.addon.simpleupgrades.storedUpgradeHolder
import xyz.xenondevs.nova.ui.menu.EnergyBar
import xyz.xenondevs.nova.ui.menu.sideconfig.OpenSideConfigItem
import xyz.xenondevs.nova.ui.menu.sideconfig.SideConfigMenu
import xyz.xenondevs.nova.util.BlockSide
import xyz.xenondevs.nova.world.BlockPos
import xyz.xenondevs.nova.world.block.state.NovaBlockState
import xyz.xenondevs.nova.world.block.tileentity.NetworkedTileEntity
import xyz.xenondevs.nova.world.block.tileentity.menu.TileEntityMenuClass
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType.EXTRACT
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType.INSERT
import xyz.xenondevs.nova.world.item.recipe.ConversionNovaRecipe
import xyz.xenondevs.nova.world.item.recipe.NovaRecipe
import xyz.xenondevs.nova.world.item.recipe.RecipeManager
import xyz.xenondevs.nova.world.item.recipe.RecipeType
import kotlin.math.max

private val BLOCKED_SIDES = enumSetOf(BlockSide.FRONT)

data class LocalConversionRecipe(
    val result: ItemStack,
    val time: Int
)

abstract class AbstractConversionMachine(
    pos: BlockPos,
    blockState: NovaBlockState,
    data: Compound,
    energyCapacity: Provider<Long>,
    energyPerTickBase: Provider<Long>,
    speedBase: Provider<Int>,
    private val recipeType: RecipeType<out ConversionNovaRecipe>
) : NetworkedTileEntity(pos, blockState, data) {

    protected val inputInv = storedInventory("input", 1, ::handleInputUpdate)
    protected val outputInv = storedInventory("output", 1, ::handleOutputUpdate)
    protected val upgradeHolder = storedUpgradeHolder(UpgradeTypes.SPEED, UpgradeTypes.EFFICIENCY, UpgradeTypes.ENERGY)
    protected val energyHolder = storedEnergyHolder(energyCapacity, upgradeHolder, INSERT, BLOCKED_SIDES)
    protected val itemHolder = storedItemHolder(inputInv to INSERT, outputInv to EXTRACT, blockedSides = BLOCKED_SIDES)

    protected val energyPerTick by energyConsumption(energyPerTickBase, upgradeHolder)
    protected val processSpeed by speedMultipliedValue(speedBase, upgradeHolder)

    protected var timeLeft by storedValue("processTime") { 0 }
    protected var currentRecipe: ConversionNovaRecipe? by storedValue<Key>("currentRecipe").mapNonNull(
        { RecipeManager.getRecipe(recipeType, it) },
        NovaRecipe::id
    )
    private var fallbackRecipe: LocalConversionRecipe? = null

    protected abstract fun fallbackRecipeFor(input: ItemStack): LocalConversionRecipe?

    override fun handleTick() {
        if (energyHolder.energy < energyPerTick)
            return

        if (timeLeft == 0) {
            val inputItem = inputInv.getItem(0) ?: return
            val recipe = RecipeManager.getConversionRecipeFor(recipeType, inputItem)
            if (recipe != null && outputInv.canHold(recipe.result)) {
                inputInv.addItemAmount(SELF_UPDATE_REASON, 0, -1)
                currentRecipe = recipe
                fallbackRecipe = null
                timeLeft = recipe.time
            } else {
                val localRecipe = fallbackRecipeFor(inputItem)
                if (localRecipe != null && outputInv.canHold(localRecipe.result)) {
                    inputInv.addItemAmount(SELF_UPDATE_REASON, 0, -1)
                    currentRecipe = null
                    fallbackRecipe = localRecipe
                    timeLeft = localRecipe.time
                }
            }
        } else {
            timeLeft = max(0, timeLeft - processSpeed)
            energyHolder.energy -= energyPerTick
            if (timeLeft == 0) {
                currentRecipe?.let { outputInv.addItem(SELF_UPDATE_REASON, it.result) }
                fallbackRecipe?.let { outputInv.addItem(SELF_UPDATE_REASON, it.result) }
                currentRecipe = null
                fallbackRecipe = null
            }
            menuContainer.forEachMenu<ConversionMachineMenu> { it.updateProgress() }
        }
    }

    private fun handleInputUpdate(event: ItemPreUpdateEvent) {
        if (event.updateReason != SELF_UPDATE_REASON && event.newItem != null) {
            val recipe = RecipeManager.getConversionRecipeFor(recipeType, event.newItem!!)
            val localRecipe = fallbackRecipeFor(event.newItem!!)
            if (recipe == null && localRecipe == null) {
                event.isCancelled = true
            }
        }
    }

    private fun handleOutputUpdate(event: ItemPreUpdateEvent) {
        event.isCancelled = !event.isRemove && event.updateReason != SELF_UPDATE_REASON
    }

    @TileEntityMenuClass
    inner class ConversionMachineMenu : GlobalTileEntityMenu() {

        private val progressArrow = ProgressArrowItem()

        private val sideConfigGui = SideConfigMenu(
            this@AbstractConversionMachine,
            mapOf(
                itemHolder.getNetworkedInventory(inputInv) to "inventory.nova.input",
                itemHolder.getNetworkedInventory(outputInv) to "inventory.nova.output"
            ),
            ::openWindow
        )

        override val gui = Gui.builder()
            .setStructure(
                "1 - - - - - - - 2",
                "| s u # # # # e |",
                "| i # , # o # e |",
                "| # # # # # # e |",
                "3 - - - - - - - 4")
            .addIngredient('i', inputInv)
            .addIngredient('o', outputInv)
            .addIngredient(',', progressArrow)
            .addIngredient('s', OpenSideConfigItem(sideConfigGui))
            .addIngredient('u', OpenUpgradesItem(upgradeHolder))
            .addIngredient('e', EnergyBar(3, energyHolder))
            .build()

        init {
            updateProgress()
        }

        fun updateProgress() {
            val recipeTime = currentRecipe?.time ?: fallbackRecipe?.time ?: 0
            progressArrow.percentage = if (recipeTime == 0 || timeLeft == 0) 0.0 else (recipeTime - timeLeft).toDouble() / recipeTime.toDouble()
        }

    }

}
