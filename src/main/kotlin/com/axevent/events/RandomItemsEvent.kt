package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitTask
import kotlin.random.Random

class RandomItemsEvent : ServerEvent {
    override val key = "random-items"
    override val title: Component = Component.text("РАНДОМ")
    override val durationTicks: Long = 600L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        val task = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
            Bukkit.getOnlinePlayers().forEach { p ->
                val items = Material.values().filter { it.isItem && !it.isAir }
                val m = items.random(Random)
                val amt = Random.nextInt(1, 65)
                p.inventory.setItemInMainHand(ItemStack(m, amt))
            }
        }, 0L, 20L)
        tasks.add(task)
        return RunningEvent(tasks)
    }
}

