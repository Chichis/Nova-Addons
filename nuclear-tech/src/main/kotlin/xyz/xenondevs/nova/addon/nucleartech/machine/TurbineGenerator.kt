package xyz.xenondevs.nova.addon.nucleartech.machine

import org.bukkit.block.BlockFace
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.collections.enumSetOf
import xyz.xenondevs.commons.provider.combinedProvider
import xyz.xenondevs.invui.gui.Gui
import xyz.xenondevs.nova.addon.machines.util.speedMultipliedValue
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks.REACTOR_CORE
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks.TURBINE_GENERATOR
import xyz.xenondevs.nova.addon.simpleupgrades.gui.OpenUpgradesItem
import xyz.xenondevs.nova.addon.simpleupgrades.registry.UpgradeTypes
import xyz.xenondevs.nova.addon.simpleupgrades.storedEnergyHolder
import xyz.xenondevs.nova.addon.simpleupgrades.storedUpgradeHolder
import xyz.xenondevs.nova.config.entry
import xyz.xenondevs.nova.ui.menu.EnergyBar
import xyz.xenondevs.nova.util.BlockSide
import xyz.xenondevs.nova.world.BlockPos
import xyz.xenondevs.nova.world.block.state.NovaBlockState
import xyz.xenondevs.nova.world.block.tileentity.NetworkedTileEntity
import xyz.xenondevs.nova.world.block.tileentity.menu.TileEntityMenuClass
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType.EXTRACT
import xyz.xenondevs.nova.world.format.WorldDataManager
import kotlin.math.roundToLong

private val BLOCKED_SIDES = enumSetOf(BlockSide.FRONT)
private val ENERGY_CAPACITY = TURBINE_GENERATOR.config.entry<Long>("capacity")
private val HEAT_TO_ENERGY = TURBINE_GENERATOR.config.entry<Int>("heat_to_energy")
private val MAX_HEAT_INPUT = TURBINE_GENERATOR.config.entry<Int>("max_heat_input")
private val MAX_REACTOR_SIZE = REACTOR_CORE.config.entry<Int>("max_size")

class TurbineGenerator(pos: BlockPos, blockState: NovaBlockState, data: Compound) : NetworkedTileEntity(pos, blockState, data) {

    private val upgradeHolder = storedUpgradeHolder(UpgradeTypes.SPEED, UpgradeTypes.EFFICIENCY, UpgradeTypes.ENERGY)
    private val energyHolder = storedEnergyHolder(ENERGY_CAPACITY, upgradeHolder, EXTRACT, BLOCKED_SIDES)

    private val maxHeatInput by speedMultipliedValue(MAX_HEAT_INPUT, upgradeHolder)
    private val energyPerHeat = combinedProvider(
        HEAT_TO_ENERGY,
        upgradeHolder.getValueProvider(UpgradeTypes.EFFICIENCY)
    ).map { (base, efficiency) -> (base * efficiency).roundToLong().coerceAtLeast(1L) }

    override fun handleTick() {
        if (energyHolder.energy >= energyHolder.maxEnergy)
            return

        val reactor = findReactor() ?: return
        val heat = reactor.drawHeat(maxHeatInput)
        if (heat > 0) {
            val produced = heat.toLong() * energyPerHeat.get()
            energyHolder.energy = minOf(energyHolder.maxEnergy, energyHolder.energy + produced)
        }
    }

    private fun findReactor(): ReactorCore? {
        val maxDistance = (MAX_REACTOR_SIZE.get() - 1) / 2 + 1
        return listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST)
            .asSequence()
            .flatMap { face -> (2..maxDistance).asSequence().map { distance -> WorldDataManager.getTileEntity(pos.advance(face, distance)) } }
            .filterIsInstance<ReactorCore>()
            .firstOrNull()
    }

    @TileEntityMenuClass
    inner class TurbineGeneratorMenu : GlobalTileEntityMenu() {

        override val gui = Gui.builder()
            .setStructure(
                "1 - - - - - - - 2",
                "| # # # e # # # |",
                "| # # u e # # # |",
                "| # # # e # # # |",
                "3 - - - - - - - 4")
            .addIngredient('u', OpenUpgradesItem(upgradeHolder))
            .addIngredient('e', EnergyBar(3, energyHolder))
            .build()

    }

}
