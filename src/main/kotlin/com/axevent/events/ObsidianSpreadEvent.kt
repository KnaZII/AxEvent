package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.scheduler.BukkitTask

class ObsidianSpreadEvent : ServerEvent {
    override val key = "obsidian-spread"
    override val title: Component = Component.text("ОБСИДИАН")
    override val durationTicks: Long = 600L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        val task = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
            Bukkit.getOnlinePlayers().forEach { p ->
                val base = p.location.block
                transform(base)
                neighbors(base).forEach { transform(it) }
            }
        }, 0L, 5L)
        tasks.add(task)
        return RunningEvent(tasks)
    }

    private fun neighbors(b: Block): List<Block> {
        val w = b.world
        val x = b.x
        val y = b.y
        val z = b.z
        return listOf(
            w.getBlockAt(x + 1, y, z),
            w.getBlockAt(x - 1, y, z),
            w.getBlockAt(x, y, z + 1),
            w.getBlockAt(x, y, z - 1),
            w.getBlockAt(x, y - 1, z)
        )
    }

    private fun transform(b: Block) {
        if (b.type != Material.AIR) b.type = Material.OBSIDIAN
    }
}

