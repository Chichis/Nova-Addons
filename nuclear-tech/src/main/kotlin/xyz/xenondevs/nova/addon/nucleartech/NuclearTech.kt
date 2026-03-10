package xyz.xenondevs.nova.addon.nucleartech

import xyz.xenondevs.nova.addon.Addon
import xyz.xenondevs.nova.update.ProjectDistributor

object NuclearTech : Addon() {

    override val projectDistributors = listOf(ProjectDistributor.hangar("xenondevs/Nuclear-Tech"))

}
