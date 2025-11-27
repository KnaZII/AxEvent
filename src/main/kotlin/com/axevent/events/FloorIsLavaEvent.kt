package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.scheduler.BukkitTask

class FloorIsLavaEvent : ServerEvent {
    override val key = "floor-lava"
    override val title: Component = Component.text("Земля это лава")
    override val durationTicks: Long = 1200L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        val task = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
            Bukkit.getOnlinePlayers().forEach { p ->
                val b = p.location.clone().add(0.0, -1.0, 0.0).block
                if (b.type.isSolid) {
                    p.fireTicks = 60
                }
            }
        }, 0L, 10L)
        tasks.add(task)
        return RunningEvent(tasks)
    }
}

