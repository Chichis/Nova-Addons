package xyz.xenondevs.nova.addon.nucleartech.registry

import org.bukkit.Material
import xyz.xenondevs.nova.addon.nucleartech.NuclearTech.block
import xyz.xenondevs.nova.addon.nucleartech.NuclearTech.tileEntity
import xyz.xenondevs.nova.addon.nucleartech.block.UraniumOre
import xyz.xenondevs.nova.addon.nucleartech.machine.Centrifuge
import xyz.xenondevs.nova.addon.nucleartech.machine.ChemicalProcessor
import xyz.xenondevs.nova.addon.nucleartech.machine.Crusher
import xyz.xenondevs.nova.addon.nucleartech.machine.ReactorCore
import xyz.xenondevs.nova.addon.nucleartech.machine.TurbineGenerator
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.resources.builder.layout.block.BackingStateCategory
import xyz.xenondevs.nova.world.block.NovaBlock
import xyz.xenondevs.nova.world.block.NovaBlockBuilder
import xyz.xenondevs.nova.world.block.NovaTileEntityBlock
import xyz.xenondevs.nova.world.block.NovaTileEntityBlockBuilder
import xyz.xenondevs.nova.world.block.TileEntityConstructor
import xyz.xenondevs.nova.world.block.behavior.BlockDrops
import xyz.xenondevs.nova.world.block.behavior.BlockSounds
import xyz.xenondevs.nova.world.block.behavior.Breakable
import xyz.xenondevs.nova.world.block.behavior.TileEntityDrops
import xyz.xenondevs.nova.world.block.behavior.TileEntityInteractive
import xyz.xenondevs.nova.world.block.behavior.TileEntityLimited
import xyz.xenondevs.nova.world.block.sound.SoundGroup
import xyz.xenondevs.nova.world.block.state.property.DefaultScopedBlockStateProperties.FACING_HORIZONTAL
import xyz.xenondevs.nova.world.item.tool.VanillaToolCategories
import xyz.xenondevs.nova.world.item.tool.VanillaToolTiers

@Init(stage = InitStage.PRE_PACK)
object Blocks {

    private val STONE = Breakable(3.0, setOf(VanillaToolCategories.PICKAXE), VanillaToolTiers.WOOD, true, Material.IRON_BLOCK)
    private val ORE = Breakable(3.0, setOf(VanillaToolCategories.PICKAXE), VanillaToolTiers.STONE, true, Material.STONE)
    private val DEEPSLATE_ORE = Breakable(4.5, setOf(VanillaToolCategories.PICKAXE), VanillaToolTiers.STONE, true, Material.DEEPSLATE)
    private val REACTOR_METAL = Breakable(5.0, setOf(VanillaToolCategories.PICKAXE), VanillaToolTiers.WOOD, true, Material.NETHERITE_BLOCK)

    val CRUSHER = stateMachine("crusher", ::Crusher)
    val CHEMICAL_PROCESSOR = stateMachine("chemical_processor", ::ChemicalProcessor)
    val CENTRIFUGE = entityMachine("centrifuge", ::Centrifuge)
    val REACTOR_CORE = entityMachine("reactor_core", ::ReactorCore)
    val TURBINE_GENERATOR = stateMachine("turbine_generator", ::TurbineGenerator)

    val REACTOR_CASING = solid("reactor_casing") { behaviors(REACTOR_METAL, BlockSounds(SoundGroup.METAL), BlockDrops) }
    val HEAT_VENT = solid("heat_vent") { behaviors(REACTOR_METAL, BlockSounds(SoundGroup.METAL), BlockDrops) }
    val CONTROL_ROD = solid("control_rod") { behaviors(REACTOR_METAL, BlockSounds(SoundGroup.METAL), BlockDrops) }
    val URANIUM_ORE = solid("uranium_ore") { behaviors(UraniumOre, ORE, BlockSounds(SoundGroup.STONE)) }
    val DEEPSLATE_URANIUM_ORE = solid("deepslate_uranium_ore") { behaviors(UraniumOre, DEEPSLATE_ORE, BlockSounds(SoundGroup.DEEPSLATE)) }

    private fun stateMachine(name: String, ctor: TileEntityConstructor): NovaTileEntityBlock = tileEntity(name, ctor) {
        behaviors(TileEntityLimited, TileEntityDrops, TileEntityInteractive, STONE, BlockSounds(SoundGroup.STONE))
        stateProperties(FACING_HORIZONTAL)
        stateBacked(BackingStateCategory.NOTE_BLOCK, BackingStateCategory.MUSHROOM_BLOCK) { defaultModel.rotated() }
    }

    private fun entityMachine(name: String, ctor: TileEntityConstructor): NovaTileEntityBlock = tileEntity(name, ctor) {
        behaviors(TileEntityLimited, TileEntityDrops, TileEntityInteractive, STONE, BlockSounds(SoundGroup.STONE))
        stateProperties(FACING_HORIZONTAL)
        entityBacked { defaultModel.rotated() }
    }

    private fun solid(name: String, init: NovaBlockBuilder.() -> Unit): NovaBlock = block(name) {
        init()
        stateBacked(BackingStateCategory.NOTE_BLOCK, BackingStateCategory.MUSHROOM_BLOCK)
    }

}
