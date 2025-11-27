package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.scheduler.BukkitTask

class ChunkPurgeEvent : ServerEvent {
    override val key = "chunk-purge"
    override val title: Component = Component.text("Чанк удален")
    override val durationTicks: Long = 200L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        Bukkit.getOnlinePlayers().forEach { p ->
            val chunk = p.location.chunk
            val world = p.world
            val minY = world.minHeight
            val maxY = world.maxHeight
            val task = Bukkit.getScheduler().runTask(ctx.plugin, Runnable {
                for (y in minY until maxY) {
                    for (x in 0 until 16) {
                        for (z in 0 until 16) {
                            val bx = (chunk.x shl 4) + x
                            val bz = (chunk.z shl 4) + z
                            val b: Block = world.getBlockAt(bx, y, bz)
                            b.type = Material.AIR
                        }
                    }
                }
            })
            tasks.add(task)
        }
        return RunningEvent(tasks)
    }
}

