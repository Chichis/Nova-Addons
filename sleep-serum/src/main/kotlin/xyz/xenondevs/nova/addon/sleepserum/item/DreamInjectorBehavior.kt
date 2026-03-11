package xyz.xenondevs.nova.addon.sleepserum.item

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.block.Action
import org.bukkit.inventory.ItemStack
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import xyz.xenondevs.nova.addon.sleepserum.registry.Items
import xyz.xenondevs.nova.util.addPrioritized
import xyz.xenondevs.nova.world.item.behavior.ItemBehavior
import xyz.xenondevs.nova.world.player.WrappedPlayerInteractEvent
import xyz.xenondevs.nova.world.player.swingHandEventless

object DreamInjectorBehavior : ItemBehavior {

    private const val SLOWNESS_DURATION_TICKS = 20 * 60
    private const val NAUSEA_DURATION_TICKS = 20 * 10

    override fun handleInteract(player: Player, itemStack: ItemStack, action: Action, wrappedEvent: WrappedPlayerInteractEvent) {
        if (wrappedEvent.actionPerformed || !action.isRightClick)
            return

        val hand = wrappedEvent.event.hand ?: return
        val heldItem = player.inventory.getItem(hand) ?: return

        heldItem.amount -= 1
        player.inventory.addPrioritized(hand, Items.SYRINGE.createItemStack())
        player.swingHandEventless(hand)

        val world = player.world
        world.fullTime = world.fullTime - (world.fullTime % 24000L) + 24000L

        player.addPotionEffect(PotionEffect(PotionEffectType.SLOWNESS, SLOWNESS_DURATION_TICKS, 0, true, true, true))
        player.addPotionEffect(PotionEffect(PotionEffectType.NAUSEA, NAUSEA_DURATION_TICKS, 0, true, true, true))
        player.sendActionBar(Component.translatable("item.sleep_serum.filled_syringe.use"))

        wrappedEvent.event.isCancelled = true
        wrappedEvent.actionPerformed = true
    }

}
