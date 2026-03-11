package xyz.xenondevs.nova.addon.sleepserum

import xyz.xenondevs.nova.addon.Addon
import xyz.xenondevs.nova.update.ProjectDistributor

object SleepSerum : Addon() {

    override val projectDistributors = listOf(ProjectDistributor.hangar("xenondevs/Sleep-Serum"))

}
