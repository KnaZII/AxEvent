package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitTask
import org.bukkit.util.Vector

class FlightEvent : ServerEvent {
    override val key = "flight"
    override val title: Component = Component.text("ПОЛЕТ")
    override val durationTicks: Long = 200L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        Bukkit.getOnlinePlayers().forEach { p ->
            p.inventory.setItemInMainHand(ItemStack(Material.WATER_BUCKET, 1))
            val targetY = (p.location.y + 500.0).coerceAtMost(p.world.maxHeight.toDouble() - 1.0)
            var task: BukkitTask? = null
            task = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
                val pos = p.location
                if (pos.y >= targetY) {
                    task?.cancel()
                } else {
                    p.velocity = Vector(0.0, 2.4, 0.0)
                }
            }, 0L, 2L)
            tasks.add(task)
        }
        return RunningEvent(tasks)
    }
}

