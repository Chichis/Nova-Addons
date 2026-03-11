package xyz.xenondevs.nova.addon.pulsearmory

import xyz.xenondevs.nova.addon.Addon
import xyz.xenondevs.nova.update.ProjectDistributor

object PulseArmory : Addon() {

    override val projectDistributors = listOf(ProjectDistributor.hangar("xenondevs/Pulse-Armory"))

}
