package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitTask
import kotlin.random.Random

class RandomEnchantEvent : ServerEvent {
    override val key = "random-enchants"
    override val title: Component = Component.text("Рандом чары")
    override val durationTicks: Long = 600L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        val task = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
            Bukkit.getOnlinePlayers().forEach { p ->
                val item: ItemStack = p.inventory.itemInMainHand
                if (!item.type.isAir) {
                    val ench = Enchantment.values().random(Random)
                    item.addUnsafeEnchantment(ench, 1)
                }
            }
        }, 0L, 40L)
        tasks.add(task)
        return RunningEvent(tasks)
    }
}

