package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.entity.BlockDisplay
import org.bukkit.entity.EntityType
import org.bukkit.scheduler.BukkitTask
import org.bukkit.util.Transformation
import org.joml.AxisAngle4f
import org.joml.Vector3f
import kotlin.random.Random

class MeteorsEvent : ServerEvent {
    override val key = "meteors"
    override val title: Component = Component.text("Метеориты")
    override val durationTicks: Long = 1200L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        val spawnTask = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
            Bukkit.getOnlinePlayers().forEach { p ->
                val w = p.world
                val base = p.location
                val dx = Random.nextInt(-15, 16)
                val dz = Random.nextInt(-15, 16)
                val start = Location(w, base.x + dx, base.y + 30.0, base.z + dz)
                spawnMeteor(ctx, w, start) { t -> tasks.add(t) }
            }
        }, 0L, 40L)
        tasks.add(spawnTask)
        return RunningEvent(tasks)
    }

    private fun spawnMeteor(ctx: EventContext, world: World, start: Location, track: (BukkitTask) -> Unit) {
        val meteor = world.spawn(start, BlockDisplay::class.java)
        meteor.block = Material.MAGMA_BLOCK.createBlockData()
        meteor.transformation = Transformation(Vector3f(), AxisAngle4f(0f, 0f, 1f, 0f), Vector3f(3f, 3f, 3f), AxisAngle4f(0f, 0f, 1f, 0f))
        var angle = 0f
        var taskRef: BukkitTask? = null
        taskRef = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
            angle += 0.2f
            meteor.transformation = Transformation(Vector3f(), AxisAngle4f(angle, 0f, 1f, 0f), Vector3f(3f, 3f, 3f), AxisAngle4f(angle, 0f, 1f, 0f))
            val loc = meteor.location
            loc.y -= 1.2
            meteor.teleport(loc)
            val below = loc.clone().add(0.0, -1.0, 0.0)
            if (!below.block.type.isAir) {
                val center = meteor.location
                meteor.remove()
                world.createExplosion(center, 4f, false, false)
                carveCrater(world, center, 4)
                spawnShards(ctx, world, center) { t -> track(t) }
                taskRef?.cancel()
            }
        }, 0L, 1L)
        track(taskRef)
    }

    private fun carveCrater(world: World, center: Location, radius: Int) {
        val r2 = radius * radius
        val minY = (center.y - radius).toInt()
        val maxY = (center.y + radius).toInt()
        for (x in -radius..radius) {
            for (y in minY..maxY) {
                for (z in -radius..radius) {
                    val dx = center.blockX + x
                    val dy = y
                    val dz = center.blockZ + z
                    val dy2 = y - center.blockY
                    val d = x * x + dy2 * dy2 + z * z
                    if (d <= r2) {
                        val b = world.getBlockAt(dx, dy, dz)
                        b.type = Material.AIR
                    }
                }
            }
        }
    }

    private fun spawnShards(ctx: EventContext, world: World, center: Location, track: (BukkitTask) -> Unit) {
        val count = Random.nextInt(4, 11)
        repeat(count) {
            val shard = world.spawn(center.clone().add(0.0, 1.0, 0.0), BlockDisplay::class.java)
            shard.block = Material.MAGMA_BLOCK.createBlockData()
            shard.transformation = Transformation(Vector3f(), AxisAngle4f(0f, 0f, 1f, 0f), Vector3f(1f, 1f, 1f), AxisAngle4f(0f, 0f, 1f, 0f))
            val vx = (Random.nextDouble() - 0.5) * 1.8
            val vz = (Random.nextDouble() - 0.5) * 1.8
            var vy = 1.6
            var taskRef: BukkitTask? = null
            taskRef = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
                val loc = shard.location
                loc.x += vx
                loc.z += vz
                loc.y += vy
                vy -= 0.15
                shard.teleport(loc)
                if (!loc.clone().add(0.0, -1.0, 0.0).block.type.isAir) {
                    shard.remove()
                    taskRef?.cancel()
                }
            }, 0L, 1L)
            track(taskRef)
        }
    }
}

