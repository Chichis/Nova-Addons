package xyz.xenondevs.nova.addon.pulsearmory.listener

import org.bukkit.event.Listener
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage

@Init(stage = InitStage.POST_WORLD)
object ReloadLifecycleListener : Listener
