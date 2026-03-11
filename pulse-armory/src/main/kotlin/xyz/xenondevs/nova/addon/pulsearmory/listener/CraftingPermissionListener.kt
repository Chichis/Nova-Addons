package xyz.xenondevs.nova.addon.pulsearmory.listener

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.PrepareItemCraftEvent
import xyz.xenondevs.nova.addon.pulsearmory.combat.WeaponManager
import xyz.xenondevs.nova.addon.pulsearmory.registry.ArmoryRegistry
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.util.registerEvents

@Init(stage = InitStage.POST_WORLD)
object CraftingPermissionListener : Listener {

    init {
        registerEvents()
    }

    @EventHandler
    fun handlePrepare(event: PrepareItemCraftEvent) {
        val resultId = ArmoryRegistry.weaponId(event.inventory.result) ?: ArmoryRegistry.ammoId(event.inventory.result) ?: return
        val viewer = event.viewers.firstOrNull() as? Player ?: return
        if (!WeaponManager.hasCraftPermission(viewer, resultId)) {
            event.inventory.result = null
        }
    }

    @EventHandler
    fun handleCraft(event: CraftItemEvent) {
        val resultId = ArmoryRegistry.weaponId(event.currentItem) ?: ArmoryRegistry.ammoId(event.currentItem) ?: return
        val player = event.whoClicked as? Player ?: return
        if (!WeaponManager.hasCraftPermission(player, resultId)) {
            event.isCancelled = true
        }
    }

}
