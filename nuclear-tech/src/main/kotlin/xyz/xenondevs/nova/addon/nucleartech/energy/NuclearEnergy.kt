package xyz.xenondevs.nova.addon.nucleartech.energy

data class ReactorStatus(
    val structureValid: Boolean,
    val turbineCount: Int,
    val heatVentCount: Int,
    val waterSourceCount: Int,
    val size: Int
)

object NuclearEnergy {

    fun ventCooling(heatVents: Int, coolingPerVent: Int): Int = heatVents * coolingPerVent

    fun passiveCooling(baseCooling: Int, turbineCount: Int): Int = if (turbineCount > 0) baseCooling else baseCooling / 2

    fun waterCooling(waterSources: Int, coolingPerSource: Int): Int = waterSources * coolingPerSource

}

