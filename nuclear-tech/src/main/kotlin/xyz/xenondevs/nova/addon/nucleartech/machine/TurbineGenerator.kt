package xyz.xenondevs.nova.addon.nucleartech.machine

import org.bukkit.block.BlockFace
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.collections.enumSetOf
import xyz.xenondevs.invui.gui.Gui
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks.TURBINE_GENERATOR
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

private val BLOCKED_SIDES = enumSetOf(BlockSide.FRONT)
private val ENERGY_CAPACITY = TURBINE_GENERATOR.config.entry<Long>("capacity")
private val HEAT_TO_ENERGY = TURBINE_GENERATOR.config.entry<Int>("heat_to_energy")
private val MAX_HEAT_INPUT = TURBINE_GENERATOR.config.entry<Int>("max_heat_input")

class TurbineGenerator(pos: BlockPos, blockState: NovaBlockState, data: Compound) : NetworkedTileEntity(pos, blockState, data) {

    private val upgradeHolder = storedUpgradeHolder(UpgradeTypes.ENERGY)
    private val energyHolder = storedEnergyHolder(ENERGY_CAPACITY, upgradeHolder, EXTRACT, BLOCKED_SIDES)

    override fun handleTick() {
        if (energyHolder.energy >= energyHolder.maxEnergy)
            return

        val reactor = findReactor() ?: return
        val heat = reactor.drawHeat(MAX_HEAT_INPUT.get())
        if (heat > 0)
            energyHolder.energy += heat.toLong() * HEAT_TO_ENERGY.get()
    }

    private fun findReactor(): ReactorCore? =
        listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST)
            .asSequence()
            .map { face -> WorldDataManager.getTileEntity(pos.advance(face).advance(face)) }
            .filterIsInstance<ReactorCore>()
            .firstOrNull()

    @TileEntityMenuClass
    inner class TurbineGeneratorMenu : GlobalTileEntityMenu() {

        override val gui = Gui.builder()
            .setStructure(
                "1 - - - - - - - 2",
                "| # # # e # # # |",
                "| # # # e # # # |",
                "| # # # e # # # |",
                "3 - - - - - - - 4")
            .addIngredient('e', EnergyBar(3, energyHolder))
            .build()

    }

}
