package xyz.xenondevs.nova.addon.nucleartech.energy

data class ReactorStatus(
    val structureValid: Boolean,
    val turbineAttached: Boolean,
    val heatVentCount: Int
)

object NuclearEnergy {

    fun ventCooling(heatVents: Int, coolingPerVent: Int): Int = heatVents * coolingPerVent

    fun passiveCooling(baseCooling: Int, hasTurbine: Boolean): Int = if (hasTurbine) baseCooling else baseCooling / 2

}
