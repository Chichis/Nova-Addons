@file:Suppress("unused")

package xyz.xenondevs.nova.addon.nucleartech.registry

import org.bukkit.inventory.EquipmentSlot
import xyz.xenondevs.nova.addon.nucleartech.NuclearTech.registerItem
import xyz.xenondevs.nova.addon.nucleartech.NuclearTech.item
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.world.item.behavior.Damageable
import xyz.xenondevs.nova.world.item.behavior.Enchantable
import xyz.xenondevs.nova.world.item.behavior.Equippable

@Init(stage = InitStage.PRE_PACK)
object Items {

    val CRUSHER = registerItem(Blocks.CRUSHER)
    val CHEMICAL_PROCESSOR = registerItem(Blocks.CHEMICAL_PROCESSOR)
    val CENTRIFUGE = registerItem(Blocks.CENTRIFUGE)
    val REACTOR_CORE = registerItem(Blocks.REACTOR_CORE)
    val TURBINE_GENERATOR = registerItem(Blocks.TURBINE_GENERATOR)
    val REACTOR_CASING = registerItem(Blocks.REACTOR_CASING)
    val HEAT_VENT = registerItem(Blocks.HEAT_VENT)
    val CONTROL_ROD = registerItem(Blocks.CONTROL_ROD)
    val URANIUM_ORE = registerItem(Blocks.URANIUM_ORE)
    val DEEPSLATE_URANIUM_ORE = registerItem(Blocks.DEEPSLATE_URANIUM_ORE)

    val RAW_URANIUM = registerItem("raw_uranium")
    val URANIUM_DUST = registerItem("uranium_dust")
    val URANIUM_HEXAFLUORIDE = registerItem("uranium_hexafluoride")
    val ENRICHED_URANIUM = registerItem("enriched_uranium")
    val FUEL_ROD = registerItem("fuel_rod")

    val HAZMAT_HELMET = item("hazmat_helmet") {
        behaviors(Equippable(Equipment.HAZMAT, EquipmentSlot.HEAD), Damageable(), Enchantable())
        maxStackSize(1)
    }
    val HAZMAT_CHESTPLATE = item("hazmat_chestplate") {
        behaviors(Equippable(Equipment.HAZMAT, EquipmentSlot.CHEST), Damageable(), Enchantable())
        maxStackSize(1)
    }
    val HAZMAT_LEGGINGS = item("hazmat_leggings") {
        behaviors(Equippable(Equipment.HAZMAT, EquipmentSlot.LEGS), Damageable(), Enchantable())
        maxStackSize(1)
    }
    val HAZMAT_BOOTS = item("hazmat_boots") {
        behaviors(Equippable(Equipment.HAZMAT, EquipmentSlot.FEET), Damageable(), Enchantable())
        maxStackSize(1)
    }

}
