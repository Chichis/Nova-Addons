package xyz.xenondevs.nova.addon.nucleartech.machine

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.collections.enumSetOf
import xyz.xenondevs.commons.provider.Provider
import xyz.xenondevs.commons.provider.combinedProvider
import xyz.xenondevs.commons.provider.provider
import xyz.xenondevs.invui.gui.Gui
import xyz.xenondevs.invui.item.Item
import xyz.xenondevs.invui.inventory.event.ItemPreUpdateEvent
import xyz.xenondevs.nova.addon.machines.gui.ProgressBar
import xyz.xenondevs.nova.addon.nucleartech.energy.NuclearEnergy
import xyz.xenondevs.nova.addon.nucleartech.energy.ReactorStatus
import xyz.xenondevs.nova.addon.nucleartech.radiation.RadiationManager
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks.REACTOR_CORE
import xyz.xenondevs.nova.addon.nucleartech.registry.Items
import xyz.xenondevs.nova.addon.nucleartech.util.NovaItemMatchers
import xyz.xenondevs.nova.addon.simpleupgrades.gui.OpenUpgradesItem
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
import xyz.xenondevs.nova.world.item.DefaultGuiItems
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private val BLOCKED_SIDES = enumSetOf(BlockSide.FRONT)
private val ENERGY_CAPACITY = REACTOR_CORE.config.entry<Long>("capacity")
private val MAX_HEAT = REACTOR_CORE.config.entry<Int>("max_heat")
private val HEAT_PER_TICK = REACTOR_CORE.config.entry<Int>("heat_per_tick")
private val PASSIVE_COOLING = REACTOR_CORE.config.entry<Int>("passive_cooling")
private val COOLING_PER_VENT = REACTOR_CORE.config.entry<Int>("cooling_per_vent")
private val WATER_COOLING_PER_SOURCE = REACTOR_CORE.config.entry<Int>("water_cooling_per_source")
private val STEAM_THRESHOLD = REACTOR_CORE.config.entry<Int>("steam_threshold")
private val MAX_SIZE = REACTOR_CORE.config.entry<Int>("max_size")
private val RADIATION_RADIUS = REACTOR_CORE.config.entry<Int>("radiation_radius")
private val MELTDOWN_POWER = REACTOR_CORE.config.entry<Float>("meltdown_power")
private val FUEL_TIME = REACTOR_CORE.config.entry<Int>("fuel_time")

class ReactorCore(pos: BlockPos, blockState: NovaBlockState, data: Compound) : NetworkedTileEntity(pos, blockState, data) {

    private val fuelInv = storedInventory("fuel", 1, ::handleFuelUpdate)
    private val upgradeHolder = storedUpgradeHolder(UpgradeTypes.SPEED, UpgradeTypes.EFFICIENCY, UpgradeTypes.ENERGY)
    private val energyHolder = storedEnergyHolder(ENERGY_CAPACITY, upgradeHolder, EXTRACT, BLOCKED_SIDES)

    private val heatPerTick = combinedProvider(
        HEAT_PER_TICK,
        upgradeHolder.getValueProvider(UpgradeTypes.SPEED)
    ).map { (base, speed) -> (base * speed).roundToInt().coerceAtLeast(1) }
    private val passiveCooling = combinedProvider(
        PASSIVE_COOLING,
        upgradeHolder.getValueProvider(UpgradeTypes.EFFICIENCY)
    ).map { (base, efficiency) -> (base * efficiency).roundToInt().coerceAtLeast(1) }
    private val coolingPerVent = combinedProvider(
        COOLING_PER_VENT,
        upgradeHolder.getValueProvider(UpgradeTypes.EFFICIENCY)
    ).map { (base, efficiency) -> (base * efficiency).roundToInt().coerceAtLeast(1) }
    private val waterCoolingPerSource = combinedProvider(
        WATER_COOLING_PER_SOURCE,
        upgradeHolder.getValueProvider(UpgradeTypes.EFFICIENCY)
    ).map { (base, efficiency) -> (base * efficiency).roundToInt().coerceAtLeast(1) }
    private val fuelTime = combinedProvider(
        FUEL_TIME,
        upgradeHolder.getValueProvider(UpgradeTypes.SPEED),
        upgradeHolder.getValueProvider(UpgradeTypes.EFFICIENCY)
    ).map { (base, speed, efficiency) -> (base * efficiency / speed).roundToInt().coerceAtLeast(1) }

    private var fuelTimeLeft by storedValue("fuelTimeLeft") { 0 }
    private var heat by storedValue("heat") { 0 }
    private var structureCheckTicker by storedValue("structureTicker") { 0 }
    private var radiationTicker by storedValue("radiationTicker") { 0 }
    private var visualTicker by storedValue("visualTicker") { 0 }
    private var structureValid by storedValue("structureValid") { false }

    override fun handleTick() {
        structureCheckTicker++
        val status = reactorStatus()
        if (structureCheckTicker >= 40) {
            structureCheckTicker = 0
            structureValid = status.structureValid
        }

        if (!status.structureValid) {
            cool(status)
            emitHeatEffects(status)
            return
        }

        if (fuelTimeLeft <= 0 && consumeFuelRod()) {
            fuelTimeLeft = fuelTime.get()
        }

        if (fuelTimeLeft > 0) {
            fuelTimeLeft--
            heat += max(1, heatProduction(status) - activeCooling(status) / 2)
        } else {
            cool(status)
        }

        radiationTicker++
        if (radiationTicker >= 20) {
            radiationTicker = 0
            val maxHeat = effectiveMaxHeat(status)
            val severity = when {
                heat > maxHeat * 0.9 -> 4
                heat > maxHeat * 0.7 -> 3
                fuelTimeLeft > 0 -> 1
                else -> 0
            }
            RadiationManager.applyRadiation(pos.world, pos.location.add(0.5, 0.5, 0.5), RADIATION_RADIUS.get().toDouble(), severity)
        }

        visualTicker++
        if (visualTicker >= 10) {
            visualTicker = 0
            emitHeatEffects(status)
        }

        if (heat >= effectiveMaxHeat(status)) {
            meltdown()
        }
    }

    fun drawHeat(maxHeatToDraw: Int): Int {
        if (!structureValid) return 0
        val draw = minOf(maxHeatToDraw, heat)
        heat -= draw
        return draw
    }

    private fun handleFuelUpdate(event: ItemPreUpdateEvent) {
        event.isCancelled = event.newItem != null && !NovaItemMatchers.matches(event.newItem, Items.FUEL_ROD.createItemStack())
    }

    private fun consumeFuelRod(): Boolean {
        val item = fuelInv.getItem(0) ?: return false
        if (!NovaItemMatchers.matches(item, Items.FUEL_ROD.createItemStack())) return false
        fuelInv.addItemAmount(SELF_UPDATE_REASON, 0, -1)
        return true
    }

    private fun heatProduction(status: ReactorStatus): Int {
        val sizeScale = max(1, (status.size - 1) / 2)
        val turbineScale = max(1, status.turbineCount)
        return heatPerTick.get() * sizeScale * turbineScale
    }

    private fun activeCooling(status: ReactorStatus): Int {
        return NuclearEnergy.ventCooling(status.heatVentCount, coolingPerVent.get()) +
            NuclearEnergy.waterCooling(status.waterSourceCount, waterCoolingPerSource.get())
    }

    private fun effectiveMaxHeat(status: ReactorStatus): Int {
        val scale = max(1, (status.size - 1) / 2)
        return MAX_HEAT.get() * scale
    }

    private fun maxCoolingScale(): Int {
        val maxRadius = max(1, (MAX_SIZE.get() - 1) / 2)
        val maxVents = 8 * maxRadius
        val maxWater = 8 * (maxRadius + 1)
        return (maxVents * coolingPerVent.get()) + (maxWater * waterCoolingPerSource.get()) + passiveCooling.get()
    }

    private fun currentStatus(): ReactorStatus = reactorStatus()

    private fun heatPercentage(): Double {
        val status = currentStatus()
        return heat.toDouble() / effectiveMaxHeat(status).toDouble()
    }

    private fun coolingPercentage(): Double {
        val status = currentStatus()
        return (NuclearEnergy.passiveCooling(passiveCooling.get(), status.turbineCount) + activeCooling(status)).toDouble() / maxCoolingScale().toDouble()
    }

    private fun fuelPercentage(): Double = fuelTimeLeft.toDouble() / fuelTime.get().toDouble()

    private fun cool(status: ReactorStatus) {
        heat = max(0, heat - NuclearEnergy.passiveCooling(passiveCooling.get(), status.turbineCount) - activeCooling(status))
    }

    private fun reactorStatus(): ReactorStatus {
        val maxSize = MAX_SIZE.get().coerceAtLeast(3).let { if (it % 2 == 0) it - 1 else it }
        for (size in maxSize downTo 3 step 2) {
            val radius = (size - 1) / 2
            val ring = collectRing(radius) ?: continue
            if (!isBlock(offset(0, 1, 0), Blocks.CONTROL_ROD)) continue

            val turbineCount = listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST).count { face ->
                WorldDataManager.getTileEntity(pos.advance(face, radius + 1)) is TurbineGenerator
            }
            val waterSources = countCoolingWater(radius)
            return ReactorStatus(true, turbineCount, ring.heatVents, waterSources, size)
        }

        return ReactorStatus(false, 0, 0, 0, 3)
    }

    private fun collectRing(radius: Int): RingCheckResult? {
        var vents = 0
        for (dx in -radius..radius) {
            for (dz in -radius..radius) {
                if (abs(dx) != radius && abs(dz) != radius) continue
                when (WorldDataManager.getBlockState(offset(dx, 0, dz))?.block) {
                    Blocks.REACTOR_CASING -> Unit
                    Blocks.HEAT_VENT -> vents++
                    else -> return null
                }
            }
        }

        val minRequiredVents = max(2, radius * 2)
        if (vents < minRequiredVents) return null
        return RingCheckResult(vents)
    }

    private fun countCoolingWater(radius: Int): Int {
        var count = 0
        val outer = radius + 1
        for (dx in -outer..outer) {
            for (dz in -outer..outer) {
                if (abs(dx) != outer && abs(dz) != outer) continue
                if (offset(dx, 0, dz).block.type == Material.WATER) count++
            }
        }
        return count
    }

    private fun emitHeatEffects(status: ReactorStatus) {
        val center = pos.location.add(0.5, 0.8, 0.5)
        val heatRatio = heat.toDouble() / effectiveMaxHeat(status).toDouble()

        if (heatRatio >= 0.85) {
            pos.world.spawnParticle(Particle.SMOKE, center, 12, 0.35, 0.2, 0.35, 0.01)
            pos.world.spawnParticle(Particle.LAVA, center, 3, 0.2, 0.1, 0.2, 0.0)
            pos.world.playSound(center, Sound.BLOCK_FIRE_AMBIENT, 0.5f, 0.8f)
        } else if (heatRatio >= 0.55) {
            pos.world.spawnParticle(Particle.SMOKE, center, 5, 0.2, 0.1, 0.2, 0.0)
        }

        if (status.waterSourceCount > 0 && heat >= STEAM_THRESHOLD.get()) {
            pos.world.spawnParticle(Particle.CLOUD, center, 8, 0.45, 0.15, 0.45, 0.02)
            pos.world.playSound(center, Sound.BLOCK_LAVA_EXTINGUISH, 0.35f, 1.3f)
        }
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

        private val heatProvider: Provider<Double> = provider { heatPercentage().coerceIn(0.0, 1.0) }
        private val coolingProvider: Provider<Double> = provider { coolingPercentage().coerceIn(0.0, 1.0) }
        private val statusItem = Item.builder()
            .setItemProvider { _: Player -> createStatusItem() }
            .build()

        override val gui = Gui.builder()
            .setStructure(
                "1 - - - - - - - 2",
                "| # h # e # c # |",
                "| u h i e s c # |",
                "| # h # e # c # |",
                "3 - - - - - - - 4")
            .addIngredient('u', OpenUpgradesItem(upgradeHolder))
            .addIngredient('i', fuelInv)
            .addIngredient('e', EnergyBar(3, energyHolder))
            .addIngredient('h', ProgressBar(3, "menu.nuclear_tech.reactor.heat", heatProvider))
            .addIngredient('c', ProgressBar(3, "menu.nuclear_tech.reactor.cooling", coolingProvider))
            .addIngredient('s', statusItem)
            .build()

        private fun createStatusItem() = run {
            val status = currentStatus()
            val heatColor = when {
                heatPercentage() >= 0.85 -> NamedTextColor.RED
                heatPercentage() >= 0.6 -> NamedTextColor.GOLD
                else -> NamedTextColor.YELLOW
            }
            val name = if (!status.structureValid) {
                Component.translatable("menu.nuclear_tech.reactor.status.invalid", NamedTextColor.RED)
            } else {
                Component.translatable("menu.nuclear_tech.reactor.status.online", NamedTextColor.GREEN)
            }
            DefaultGuiItems.INVISIBLE_ITEM.createClientsideItemBuilder()
                .setName(name)
                .setLore(listOf(
                    Component.translatable("menu.nuclear_tech.reactor.size_line", NamedTextColor.GRAY, Component.text(status.size), Component.text(status.size)),
                    Component.translatable("menu.nuclear_tech.reactor.heat_line", NamedTextColor.GRAY, Component.text(heat), Component.text(effectiveMaxHeat(status), heatColor)),
                    Component.translatable("menu.nuclear_tech.reactor.cooling_line", NamedTextColor.GRAY, Component.text(activeCooling(status) + NuclearEnergy.passiveCooling(passiveCooling.get(), status.turbineCount))),
                    Component.translatable("menu.nuclear_tech.reactor.water_line", NamedTextColor.GRAY, Component.text(status.waterSourceCount)),
                    Component.translatable("menu.nuclear_tech.reactor.turbines_line", NamedTextColor.GRAY, Component.text(status.turbineCount)),
                    Component.translatable("menu.nuclear_tech.reactor.vents_line", NamedTextColor.GRAY, Component.text(status.heatVentCount)),
                    Component.translatable("menu.nuclear_tech.reactor.fuel_line", NamedTextColor.GRAY, Component.text((fuelPercentage() * 100).toInt()))
                ))
        }

    }

    private data class RingCheckResult(val heatVents: Int)

}
