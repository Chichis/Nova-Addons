package xyz.xenondevs.nova.addon.pulsearmory.model

data class WeaponProfile(
    val itemId: String,
    val ammoId: String,
    val weaponClass: WeaponClass,
    val displayName: String,
    val tier: String,
    val rarity: String,
    val damage: Double,
    val fireDelayTicks: Long,
    val spread: Double,
    val range: Double,
    val magazineSize: Int,
    val reloadTicks: Long,
    val pellets: Int,
    val enabled: Boolean,
    val actionBarFormat: String
)
