package xyz.xenondevs.nova.addon.pulsearmory.combat

import org.bukkit.Bukkit
import org.bukkit.FluidCollisionMode
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitTask
import org.bukkit.util.Vector
import xyz.xenondevs.commons.provider.provider
import xyz.xenondevs.nova.addon.pulsearmory.PulseArmory
import xyz.xenondevs.nova.addon.pulsearmory.config.AddonConfig
import xyz.xenondevs.nova.addon.pulsearmory.model.WeaponClass
import xyz.xenondevs.nova.addon.pulsearmory.model.WeaponProfile
import xyz.xenondevs.nova.addon.pulsearmory.registry.ArmoryRegistry
import xyz.xenondevs.nova.serialization.cbf.NamespacedCompound
import xyz.xenondevs.nova.util.Key
import xyz.xenondevs.nova.util.item.retrieveData
import xyz.xenondevs.nova.util.item.storeData
import xyz.xenondevs.nova.util.runTaskTimer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object WeaponManager {

    private val ammoKey = Key(PulseArmory, "ammo")
    private val weaponIdKey = Key(PulseArmory, "weapon_id")
    private val itemIdKey = Key(PulseArmory, "instance_id")
    private val shotAtKey = Key(PulseArmory, "shot_at")
    private val reloadEndsKey = Key(PulseArmory, "reload_ends")

    val defaultCompound = provider {
        NamespacedCompound().apply {
            this[ammoKey] = 0
            this[shotAtKey] = 0L
            this[reloadEndsKey] = 0L
        }
    }

    private val reloads = ConcurrentHashMap<UUID, ReloadSession>()
    private var ticker: BukkitTask? = null

    fun init() {
        AddonConfig.init()
        ticker?.cancel()
        ticker = runTaskTimer(1, 2) { tickReloads() }
    }

    fun profile(itemStack: ItemStack?): WeaponProfile? {
        val id = ArmoryRegistry.weaponId(itemStack) ?: return null
        return AddonConfig.profile(id)
    }

    fun isReloading(itemStack: ItemStack): Boolean {
        val itemId = itemStack.retrieveData<String>(itemIdKey) ?: return false
        return reloads.values.any { it.itemUuid == itemId }
    }

    fun ammo(itemStack: ItemStack): Int = itemStack.retrieveData<Int>(ammoKey) ?: 0

    fun tryShoot(player: Player, itemStack: ItemStack, hand: EquipmentSlot): Boolean {
        val profile = profile(itemStack) ?: return false
        if (!profile.enabled) {
            player.sendActionBar("Diese Waffe ist deaktiviert.")
            return true
        }
        if (!canUse(player, profile)) {
            player.sendActionBar("Keine Berechtigung fuer ${profile.displayName}.")
            return true
        }

        val itemUuid = ensureIdentity(itemStack, profile.itemId)
        if (reloads[player.uniqueId]?.itemUuid == itemUuid) {
            player.sendActionBar("Nachladen laeuft...")
            return true
        }

        val now = System.currentTimeMillis()
        val lastShot = itemStack.retrieveData<Long>(shotAtKey) ?: 0L
        if (now - lastShot < profile.fireDelayTicks * 50L) {
            return true
        }

        if (ammo(itemStack) <= 0) {
            startReload(player, itemStack, profile)
            return true
        }

        itemStack.storeData(shotAtKey, now)
        itemStack.storeData(ammoKey, ammo(itemStack) - 1)
        repeat(profile.pellets) { fireSingleTrace(player, profile) }
        if (AddonConfig.effectSounds) {
            player.world.playSound(player.location, shotSound(profile.weaponClass), 0.85f, shotPitch(profile.weaponClass))
        }
        if (AddonConfig.effectParticles) {
            player.world.spawnParticle(Particle.ELECTRIC_SPARK, player.eyeLocation.add(player.location.direction.multiply(0.6)), 8, 0.08, 0.08, 0.08, 0.01)
        }
        showStatus(player, itemStack, profile)
        player.swingHand(hand)
        return true
    }

    fun tryReload(player: Player, itemStack: ItemStack): Boolean {
        val profile = profile(itemStack) ?: return false
        if (!profile.enabled || !canUse(player, profile)) {
            return true
        }
        startReload(player, itemStack, profile)
        return true
    }

    fun showStatus(player: Player, itemStack: ItemStack, profile: WeaponProfile? = null) {
        val resolvedProfile = profile ?: profile(itemStack) ?: return
        val text = resolvedProfile.actionBarFormat
            .replace("{name}", resolvedProfile.displayName)
            .replace("{ammo}", ammo(itemStack).toString())
            .replace("{mag}", resolvedProfile.magazineSize.toString())
            .replace("{ammoType}", resolvedProfile.ammoId)
        player.sendActionBar(text)
    }

    fun hasCraftPermission(player: Player, itemId: String): Boolean =
        player.hasPermission(AddonConfig.adminPermission) || player.hasPermission(AddonConfig.craftPermission(itemId))

    private fun canUse(player: Player, profile: WeaponProfile): Boolean =
        player.hasPermission(AddonConfig.adminPermission) || player.hasPermission(AddonConfig.usePermission(profile.itemId))

    private fun startReload(player: Player, itemStack: ItemStack, profile: WeaponProfile) {
        val missing = profile.magazineSize - ammo(itemStack)
        if (missing <= 0) {
            showStatus(player, itemStack, profile)
            return
        }

        val ammoPrototype = ArmoryRegistry.ammoItem(profile.ammoId)?.createItemStack() ?: return
        val available = AmmoManager.countAmmo(player.inventory.contents, ammoPrototype)
        if (available <= 0) {
            player.sendActionBar("Keine ${profile.ammoId} im Inventar.")
            if (AddonConfig.effectSounds) {
                player.playSound(player.location, Sound.BLOCK_NOTE_BLOCK_BASS, 0.6f, 0.7f)
            }
            return
        }

        val itemUuid = ensureIdentity(itemStack, profile.itemId)
        val finishAt = System.currentTimeMillis() + profile.reloadTicks * 50L
        reloads[player.uniqueId] = ReloadSession(player.uniqueId, itemUuid, profile.itemId, finishAt)
        itemStack.storeData(reloadEndsKey, finishAt)
        player.sendActionBar("${profile.displayName} wird nachgeladen...")
        if (AddonConfig.effectSounds) {
            player.playSound(player.location, Sound.ITEM_ARMOR_EQUIP_CHAIN, 0.9f, 1.4f)
        }
    }

    private fun tickReloads() {
        val now = System.currentTimeMillis()
        val iterator = reloads.entries.iterator()
        while (iterator.hasNext()) {
            val (_, session) = iterator.next()
            if (session.finishAt > now) continue

            val player = Bukkit.getPlayer(session.playerId)
            if (player == null || !player.isOnline) {
                iterator.remove()
                continue
            }

            val itemStack = player.inventory.contents.firstOrNull { stack ->
                stack != null && stack.retrieveData<String>(itemIdKey) == session.itemUuid
            }
            val profile = AddonConfig.profile(session.weaponId)
            if (itemStack == null || profile == null) {
                iterator.remove()
                continue
            }

            val ammoPrototype = ArmoryRegistry.ammoItem(profile.ammoId)?.createItemStack()
            if (ammoPrototype == null) {
                iterator.remove()
                continue
            }
            val missing = profile.magazineSize - ammo(itemStack)
            val available = AmmoManager.countAmmo(player.inventory.contents, ammoPrototype)
            val loaded = minOf(missing, available)
            if (loaded <= 0) {
                player.sendActionBar("Nachladen abgebrochen: keine Munition mehr.")
                iterator.remove()
                continue
            }

            AmmoManager.consumeAmmo(player.inventory.contents, ammoPrototype, loaded)
            itemStack.storeData(ammoKey, ammo(itemStack) + loaded)
            itemStack.storeData(reloadEndsKey, 0L)
            if (AddonConfig.effectSounds) {
                player.playSound(player.location, Sound.ITEM_CROSSBOW_LOADING_END, 0.9f, 1.2f)
            }
            showStatus(player, itemStack, profile)
            iterator.remove()
        }
    }

    private fun fireSingleTrace(player: Player, profile: WeaponProfile) {
        val eye = player.eyeLocation
        val direction = applySpread(eye.direction.clone().normalize(), profile.spread)
        val entityHit = player.world.rayTraceEntities(eye, direction, profile.range, 0.25) {
            it is LivingEntity && it.uniqueId != player.uniqueId && !it.isInvulnerable
        }
        val blockHit = player.world.rayTraceBlocks(eye, direction, profile.range, FluidCollisionMode.NEVER, true)
        val entityDistance = entityHit?.hitPosition?.distance(eye.toVector()) ?: Double.MAX_VALUE
        val blockDistance = blockHit?.hitPosition?.distance(eye.toVector()) ?: Double.MAX_VALUE

        if (entityHit != null && entityDistance <= blockDistance) {
            val target = entityHit.hitEntity as? LivingEntity ?: return
            val multiplier = if (target is Player) AddonConfig.pvpDamageMultiplier else AddonConfig.pveDamageMultiplier
            target.damage(profile.damage * multiplier, player)
            if (AddonConfig.effectSounds) {
                player.playSound(player.location, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.55f, 1.5f)
            }
            if (AddonConfig.effectParticles) {
                player.world.spawnParticle(Particle.CRIT, target.location.add(0.0, target.height * 0.6, 0.0), 4, 0.15, 0.2, 0.15, 0.01)
            }
            return
        }

        if (AddonConfig.effectParticles) {
            val hit = blockHit?.hitPosition?.toLocation(player.world) ?: eye.clone().add(direction.multiply(profile.range))
            player.world.spawnParticle(Particle.END_ROD, hit, 1, 0.0, 0.0, 0.0, 0.0)
        }
    }

    private fun applySpread(direction: Vector, spread: Double): Vector {
        if (spread <= 0.0) return direction
        direction.x += (Math.random() - 0.5) * spread
        direction.y += (Math.random() - 0.5) * spread
        direction.z += (Math.random() - 0.5) * spread
        return direction.normalize()
    }

    private fun shotSound(weaponClass: WeaponClass): Sound = when (weaponClass) {
        WeaponClass.SIDEARM -> Sound.ENTITY_FIREWORK_ROCKET_BLAST
        WeaponClass.CARBINE -> Sound.ENTITY_FIREWORK_ROCKET_LARGE_BLAST
        WeaponClass.SCATTER -> Sound.ENTITY_GENERIC_EXPLODE
        WeaponClass.PRECISION -> Sound.ENTITY_FIREWORK_ROCKET_TWINKLE
    }

    private fun shotPitch(weaponClass: WeaponClass): Float = when (weaponClass) {
        WeaponClass.SIDEARM -> 1.6f
        WeaponClass.CARBINE -> 1.1f
        WeaponClass.SCATTER -> 0.85f
        WeaponClass.PRECISION -> 0.7f
    }

    private fun ensureIdentity(itemStack: ItemStack, weaponId: String): String {
        val existing = itemStack.retrieveData<String>(itemIdKey)
        if (existing != null) return existing
        val created = UUID.randomUUID().toString()
        itemStack.storeData(itemIdKey, created)
        itemStack.storeData(weaponIdKey, weaponId)
        return created
    }

    data class ReloadSession(
        val playerId: UUID,
        val itemUuid: String,
        val weaponId: String,
        val finishAt: Long
    )

}
