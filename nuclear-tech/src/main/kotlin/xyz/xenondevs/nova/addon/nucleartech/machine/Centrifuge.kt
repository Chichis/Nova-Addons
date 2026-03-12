package xyz.xenondevs.nova.addon.nucleartech.machine

import org.bukkit.inventory.ItemStack
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.nova.addon.nucleartech.registry.Blocks.CENTRIFUGE
import xyz.xenondevs.nova.addon.nucleartech.registry.Items
import xyz.xenondevs.nova.addon.nucleartech.registry.RecipeTypes
import xyz.xenondevs.nova.addon.nucleartech.util.NovaItemMatchers
import xyz.xenondevs.nova.config.entry
import xyz.xenondevs.nova.world.BlockPos
import xyz.xenondevs.nova.world.block.state.NovaBlockState

private val MAX_ENERGY = CENTRIFUGE.config.entry<Long>("capacity")
private val ENERGY_PER_TICK = CENTRIFUGE.config.entry<Long>("energy_per_tick")
private val SPEED = CENTRIFUGE.config.entry<Int>("speed")

class Centrifuge(pos: BlockPos, blockState: NovaBlockState, data: Compound) : AbstractConversionMachine(
    pos,
    blockState,
    data,
    MAX_ENERGY,
    ENERGY_PER_TICK,
    SPEED,
    RecipeTypes.CENTRIFUGE
) {

    override fun fallbackRecipeFor(input: ItemStack): LocalConversionRecipe? {
        return if (NovaItemMatchers.matches(input, Items.URANIUM_HEXAFLUORIDE.createItemStack())) {
            LocalConversionRecipe(Items.ENRICHED_URANIUM.createItemStack(), 320)
        } else null
    }

}
