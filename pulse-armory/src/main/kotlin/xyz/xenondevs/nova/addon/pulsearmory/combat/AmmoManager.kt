package xyz.xenondevs.nova.addon.pulsearmory.combat

import org.bukkit.inventory.ItemStack
import xyz.xenondevs.nova.addon.pulsearmory.registry.ArmoryRegistry

object AmmoManager {

    fun countAmmo(contents: Array<ItemStack?>, ammoPrototype: ItemStack): Int {
        var amount = 0
        contents.filterNotNull().forEach { stack ->
            if (stack.isSimilar(ammoPrototype)) {
                amount += stack.amount
            }
        }
        return amount
    }

    fun consumeAmmo(contents: Array<ItemStack?>, ammoPrototype: ItemStack, amount: Int): Boolean {
        var remaining = amount
        if (remaining <= 0) return true
        for (slot in contents.indices) {
            val stack = contents[slot] ?: continue
            if (!stack.isSimilar(ammoPrototype)) continue
            val taken = minOf(stack.amount, remaining)
            stack.amount -= taken
            remaining -= taken
            if (stack.amount <= 0) {
                contents[slot] = null
            }
            if (remaining <= 0) return true
        }
        return false
    }

    fun isAmmo(itemId: String?): Boolean = itemId != null && itemId in ArmoryRegistry.ammoIds

}
