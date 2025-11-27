package com.axevent.core

import net.kyori.adventure.text.Component
import org.bukkit.scheduler.BukkitTask
import org.bukkit.plugin.java.JavaPlugin

data class RunningEvent(val tasks: MutableList<BukkitTask>) {
    fun cancel() {
        tasks.forEach { it.cancel() }
        tasks.clear()
    }
}

interface ServerEvent {
    val key: String
    val title: Component
    val durationTicks: Long
    fun run(ctx: EventContext): RunningEvent
}

data class EventContext(
    val plugin: JavaPlugin,
    val notifier: com.axevent.service.Notifier,
    val bossBar: com.axevent.service.BossBarService,
    val scoreboard: com.axevent.service.ScoreboardService
)
