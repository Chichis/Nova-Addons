package xyz.xenondevs.nova.addon.nucleartech.util

import org.bukkit.inventory.ItemStack
import xyz.xenondevs.nova.util.item.ItemUtils

object NovaItemMatchers {

    fun matches(item: ItemStack?, expected: ItemStack): Boolean {
        if (item == null) return false

        val itemId = ItemUtils.getId(item)
        val expectedId = ItemUtils.getId(expected)
        return when {
            itemId != null && expectedId != null -> itemId == expectedId
            else -> item.isSimilar(expected)
        }
    }

}
