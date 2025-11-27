package com.axevent.events

import com.axevent.core.EventContext
import com.axevent.core.RunningEvent
import com.axevent.core.ServerEvent
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.EntityType
import org.bukkit.entity.Zombie
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.LeatherArmorMeta
import org.bukkit.scheduler.BukkitTask
import kotlin.random.Random

class ZombieApocalypseEvent : ServerEvent {
    override val key = "zombie-apocalypse"
    override val title: Component = Component.text("Зомбиапокалипсис")
    override val durationTicks: Long = 200L
    override fun run(ctx: EventContext): RunningEvent {
        val tasks = mutableListOf<BukkitTask>()
        val task = Bukkit.getScheduler().runTask(ctx.plugin, Runnable {
            Bukkit.getOnlinePlayers().forEach { p ->
                repeat(50) {
                    val loc = offsetAround(p.location)
                    val z = p.world.spawn(loc, Zombie::class.java)
                    equipLeather(z)
                }
            }
        })
        tasks.add(task)
        return RunningEvent(tasks)
    }

    private fun offsetAround(base: Location): Location {
        val r = 8
        val dx = Random.nextInt(-r, r + 1)
        val dz = Random.nextInt(-r, r + 1)
        return base.clone().add(dx.toDouble(), 0.0, dz.toDouble())
    }

    private fun equipLeather(z: Zombie) {
        val colors = listOf(Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE, Color.PURPLE)
        val c = colors.random()
        fun armor(m: Material): ItemStack {
            val i = ItemStack(m)
            val meta = i.itemMeta as LeatherArmorMeta
            meta.setColor(c)
            i.itemMeta = meta
            return i
        }
        val eq = z.equipment
        eq.helmet = armor(Material.LEATHER_HELMET)
        eq.chestplate = armor(Material.LEATHER_CHESTPLATE)
        eq.leggings = armor(Material.LEATHER_LEGGINGS)
        eq.boots = armor(Material.LEATHER_BOOTS)
        eq.helmetDropChance = 0f
        eq.chestplateDropChance = 0f
        eq.leggingsDropChance = 0f
        eq.bootsDropChance = 0f
    }
}

