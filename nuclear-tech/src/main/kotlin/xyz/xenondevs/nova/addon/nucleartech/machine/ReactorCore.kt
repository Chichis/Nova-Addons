package xyz.xenondevs.nova.addon.nucleartech.machine

import org.bukkit.Material
import org.bukkit.block.BlockFace
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.collections.enumSetOf
import xyz.xenondevs.invui.gui.Gui
import xyz.xenondevs.invui.inventory.event.ItemPreUpdateEvent
import xyz.xenondevs.nova.addon.nucleartech.energy.NuclearEnergy
import xyz.xenondevs.nova.addon.nucleartech.energy.ReactorStatus
import xyz.xenondevs.nova.addon.nucleartech.radiation.RadiationManager
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks.REACTOR_CORE
import xyz.xenondevs.nova.addon.nucleartech.registry.Items
import xyz.xenondevs.nova.addon.simpleupgrades.registry.UpgradeTypes
import xyz.xenondevs.nova.addon.simpleupgrades.storedEnergyHolder
import xyz.xenondevs.nova.addon.simpleupgrades.storedUpgradeHolder
import xyz.xenondevs.nova.config.entry
import xyz.xenondevs.nova.ui.menu.EnergyBar
import xyz.xenondevs.nova.util.BlockSide
import xyz.xenondevs.nova.world.BlockPos
import xyz.xenondevs.nova.world.block.NovaBlock
import xyz.xenondevs.nova.world.block.state.NovaBlockState
import xyz.xenondevs.nova.world.block.tileentity.NetworkedTileEntity
import xyz.xenondevs.nova.world.block.tileentity.menu.TileEntityMenuClass
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType.EXTRACT
import xyz.xenondevs.nova.world.format.WorldDataManager
import kotlin.math.max

private val BLOCKED_SIDES = enumSetOf(BlockSide.FRONT)
private val ENERGY_CAPACITY = REACTOR_CORE.config.entry<Long>("capacity")
private val MAX_HEAT = REACTOR_CORE.config.entry<Int>("max_heat")
private val HEAT_PER_TICK = REACTOR_CORE.config.entry<Int>("heat_per_tick")
private val PASSIVE_COOLING = REACTOR_CORE.config.entry<Int>("passive_cooling")
private val COOLING_PER_VENT = REACTOR_CORE.config.entry<Int>("cooling_per_vent")
private val RADIATION_RADIUS = REACTOR_CORE.config.entry<Int>("radiation_radius")
private val MELTDOWN_POWER = REACTOR_CORE.config.entry<Float>("meltdown_power")
private val FUEL_TIME = REACTOR_CORE.config.entry<Int>("fuel_time")

class ReactorCore(pos: BlockPos, blockState: NovaBlockState, data: Compound) : NetworkedTileEntity(pos, blockState, data) {

    private val fuelInv = storedInventory("fuel", 1, ::handleFuelUpdate)
    private val upgradeHolder = storedUpgradeHolder(UpgradeTypes.ENERGY)
    private val energyHolder = storedEnergyHolder(ENERGY_CAPACITY, upgradeHolder, EXTRACT, BLOCKED_SIDES)

    private var fuelTimeLeft by storedValue("fuelTimeLeft") { 0 }
    private var heat by storedValue("heat") { 0 }
    private var structureCheckTicker by storedValue("structureTicker") { 0 }
    private var radiationTicker by storedValue("radiationTicker") { 0 }
    private var structureValid by storedValue("structureValid") { false }

    override fun handleTick() {
        structureCheckTicker++
        if (structureCheckTicker >= 40) {
            structureCheckTicker = 0
            structureValid = reactorStatus().structureValid
        }

        val status = reactorStatus()
        if (!status.structureValid) {
            cool(status)
            return
        }

        if (fuelTimeLeft <= 0 && consumeFuelRod())
            fuelTimeLeft = FUEL_TIME.get()

        if (fuelTimeLeft > 0) {
            fuelTimeLeft--
            heat += max(1, HEAT_PER_TICK.get() - NuclearEnergy.ventCooling(status.heatVentCount, COOLING_PER_VENT.get()) / 2)
        } else {
            cool(status)
        }

        radiationTicker++
        if (radiationTicker >= 20) {
            radiationTicker = 0
            val severity = when {
                heat > MAX_HEAT.get() * 0.9 -> 4
                heat > MAX_HEAT.get() * 0.7 -> 3
                fuelTimeLeft > 0 -> 1
                else -> 0
            }
            RadiationManager.applyRadiation(pos.world, pos.location.add(0.5, 0.5, 0.5), RADIATION_RADIUS.get().toDouble(), severity)
        }

        if (heat >= MAX_HEAT.get())
            meltdown()
    }

    fun drawHeat(maxHeatToDraw: Int): Int {
        if (!structureValid)
            return 0

        val draw = minOf(maxHeatToDraw, heat)
        heat -= draw
        return draw
    }

    private fun handleFuelUpdate(event: ItemPreUpdateEvent) {
        event.isCancelled = event.newItem != null && !event.newItem!!.isSimilar(Items.FUEL_ROD.createItemStack())
    }

    private fun consumeFuelRod(): Boolean {
        val item = fuelInv.getItem(0) ?: return false
        if (!item.isSimilar(Items.FUEL_ROD.createItemStack()))
            return false

        fuelInv.addItemAmount(SELF_UPDATE_REASON, 0, -1)
        return true
    }

    private fun cool(status: ReactorStatus) {
        heat = max(0, heat - NuclearEnergy.passiveCooling(PASSIVE_COOLING.get(), status.turbineAttached) - NuclearEnergy.ventCooling(status.heatVentCount, COOLING_PER_VENT.get()))
    }

    private fun reactorStatus(): ReactorStatus {
        val offsets = listOf(
            -1 to -1, 0 to -1, 1 to -1,
            -1 to 0, 1 to 0,
            -1 to 1, 0 to 1, 1 to 1
        )

        var vents = 0
        val ringValid = offsets.all { (dx, dz) ->
            when (WorldDataManager.getBlockState(offset(dx, 0, dz))?.block) {
                Blocks.REACTOR_CASING -> true
                Blocks.HEAT_VENT -> {
                    vents++
                    true
                }
                else -> false
            }
        }

        val controlRodValid = isBlock(offset(0, 1, 0), Blocks.CONTROL_ROD)
        val turbineAttached = listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST).any { face ->
            WorldDataManager.getTileEntity(pos.advance(face).advance(face)) is TurbineGenerator
        }

        return ReactorStatus(ringValid && controlRodValid && vents >= 2, turbineAttached, vents)
    }

    private fun offset(dx: Int, dy: Int, dz: Int): BlockPos {
        val block = pos.location.clone().add(dx.toDouble(), dy.toDouble(), dz.toDouble()).block
        return BlockPos(block.world, block.x, block.y, block.z)
    }

    private fun isBlock(pos: BlockPos, expected: NovaBlock): Boolean = WorldDataManager.getBlockState(pos)?.block == expected

    private fun meltdown() {
        RadiationManager.applyRadiation(pos.world, pos.location.add(0.5, 0.5, 0.5), (RADIATION_RADIUS.get() + 6).toDouble(), 6)
        pos.world.createExplosion(pos.location.add(0.5, 0.5, 0.5), MELTDOWN_POWER.get(), true, true)
        pos.block.type = Material.AIR
    }

    @TileEntityMenuClass
    inner class ReactorCoreMenu : GlobalTileEntityMenu() {

        override val gui = Gui.builder()
            .setStructure(
                "1 - - - - - - - 2",
                "| # # # e # # # |",
                "| # # # e i # # |",
                "| # # # e # # # |",
                "3 - - - - - - - 4")
            .addIngredient('i', fuelInv)
            .addIngredient('e', EnergyBar(3, energyHolder))
            .build()

    }

}
