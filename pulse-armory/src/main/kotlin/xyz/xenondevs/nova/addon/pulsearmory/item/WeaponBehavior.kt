package xyz.xenondevs.nova.addon.pulsearmory.item

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import org.bukkit.event.block.Action
import org.bukkit.inventory.ItemStack
import xyz.xenondevs.nova.addon.pulsearmory.combat.WeaponManager
import xyz.xenondevs.nova.util.component.adventure.withoutPreFormatting
import xyz.xenondevs.nova.world.item.behavior.ItemBehavior
import xyz.xenondevs.nova.world.player.WrappedPlayerInteractEvent

object WeaponBehavior : ItemBehavior {

    override val defaultCompound = WeaponManager.defaultCompound

    override fun handleInteract(player: Player, itemStack: ItemStack, action: Action, wrappedEvent: WrappedPlayerInteractEvent) {
        if (wrappedEvent.actionPerformed) return
        val hand = wrappedEvent.event.hand ?: return
        val handled = when {
            action.isRightClick -> WeaponManager.tryShoot(player, itemStack, hand)
            action.isLeftClick -> WeaponManager.tryReload(player, itemStack)
            else -> false
        }
        if (handled) {
            wrappedEvent.event.isCancelled = true
            wrappedEvent.actionPerformed = true
        }
    }

    override fun modifyClientSideStack(player: Player?, server: ItemStack, client: ItemStack): ItemStack {
        val profile = WeaponManager.profile(server) ?: return client
        val lore = (client.lore() ?: emptyList()).toMutableList()
        lore += Component.text("Tier: ${profile.tier}", NamedTextColor.GRAY).withoutPreFormatting()
        lore += Component.text("Seltenheit: ${profile.rarity}", NamedTextColor.GRAY).withoutPreFormatting()
        lore += Component.text("Magazin: ${WeaponManager.ammo(server)}/${profile.magazineSize}", NamedTextColor.AQUA).withoutPreFormatting()
        lore += Component.text("Schaden: ${profile.damage}", NamedTextColor.GRAY).withoutPreFormatting()
        lore += Component.text("Feuerrate: ${profile.fireDelayTicks} Ticks", NamedTextColor.GRAY).withoutPreFormatting()
        lore += Component.text("Reichweite: ${profile.range}", NamedTextColor.GRAY).withoutPreFormatting()
        if (WeaponManager.isReloading(server)) {
            lore += Component.text("Status: Nachladen", NamedTextColor.YELLOW).withoutPreFormatting()
        }
        client.lore(lore)
        return client
    }

}
