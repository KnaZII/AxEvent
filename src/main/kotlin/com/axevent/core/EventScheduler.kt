package com.axevent.core

import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.scheduler.BukkitTask
import kotlin.random.Random

class EventScheduler(private val ctx: EventContext, private val events: List<ServerEvent>) {
    private var periodSeconds = 120
    private var preNotifySeconds = 15
    private var revealSeconds = 5
    private var countdownTask: BukkitTask? = null
    private var startTask: BukkitTask? = null
    private var preTask: BukkitTask? = null
    private var current: RunningEvent? = null
    private var nextEpoch: Long = 0
    private var upcomingEvent: ServerEvent? = null
    private val mmName = { c: Component ->
        val t = c as? net.kyori.adventure.text.TextComponent
        t?.content() ?: "Событие"
    }

    fun start() {
        scheduleNext(System.currentTimeMillis() + periodSeconds * 1000)
        countdownTask = Bukkit.getScheduler().runTaskTimer(ctx.plugin, Runnable {
            val left = ((nextEpoch - System.currentTimeMillis()) / 1000).toInt()
            val reveal = left <= revealSeconds
            val name = if (reveal) upcomingEvent?.let { mmName(it.title) } else null
            val status = if (reveal) "Скоро" else "Ожидание"
            ctx.scoreboard.renderCountdown(left, status, reveal, name)
            if (reveal && left in 1..revealSeconds) ctx.notifier.showTitle("$left", "", 2, 10, 2)
        }, 0L, 20L)
    }

    fun stop() {
        countdownTask?.cancel()
        startTask?.cancel()
        preTask?.cancel()
        current?.cancel()
        countdownTask = null
        startTask = null
        preTask = null
        current = null
    }

    private fun scheduleNext(epochMillis: Long) {
        nextEpoch = epochMillis
        preTask?.cancel()
        startTask?.cancel()
        val delayTicks = ((epochMillis - System.currentTimeMillis()) / 50).coerceAtLeast(1).toLong()
        val preDelayTicks = ((epochMillis - System.currentTimeMillis() - preNotifySeconds * 1000) / 50).coerceAtLeast(1).toLong()
        val event = events[Random.nextInt(events.size)]
        upcomingEvent = event
        preTask = Bukkit.getScheduler().runTaskLater(ctx.plugin, Runnable {
            val left = ((nextEpoch - System.currentTimeMillis()) / 1000).toInt()
            ctx.scoreboard.renderCountdown(left, "Скоро", false, null)
        }, preDelayTicks)
        startTask = Bukkit.getScheduler().runTaskLater(ctx.plugin, Runnable {
            current?.cancel()
            ctx.scoreboard.renderCountdown((event.durationTicks / 20).toInt(), "Активно", true, mmName(event.title))
            val running = event.run(ctx)
            current = running
            Bukkit.getScheduler().runTaskLater(ctx.plugin, Runnable {
                running.cancel()
                val left = ((nextEpoch - System.currentTimeMillis()) / 1000).toInt()
                ctx.scoreboard.renderCountdown(left, "Ожидание", false, null)
            }, event.durationTicks)
            scheduleNext(System.currentTimeMillis() + periodSeconds * 1000)
        }, delayTicks)
    }

    fun updateSettings(period: Int? = null, preNotify: Int? = null, reveal: Int? = null) {
        period?.let { periodSeconds = it.coerceAtLeast(5) }
        preNotify?.let { preNotifySeconds = it.coerceIn(0, periodSeconds - 1) }
        reveal?.let { revealSeconds = it.coerceIn(1, periodSeconds) }
        preTask?.cancel()
        startTask?.cancel()
        nextEpoch = System.currentTimeMillis() + periodSeconds * 1000
        ctx.scoreboard.renderCountdown(periodSeconds, "Ожидание", false, null)
        ctx.notifier.showTitle("Настройки применены", "Период: ${periodSeconds}s", 2, 20, 2)
        val delayTicks = (periodSeconds * 20).toLong()
        val preDelayTicks = ((periodSeconds - preNotifySeconds).coerceAtLeast(0) * 20).toLong()
        val event = events[Random.nextInt(events.size)]
        upcomingEvent = event
        preTask = Bukkit.getScheduler().runTaskLater(ctx.plugin, Runnable {
            val left = ((nextEpoch - System.currentTimeMillis()) / 1000).toInt()
            ctx.scoreboard.renderCountdown(left, "Скоро", false, null)
        }, preDelayTicks)
        startTask = Bukkit.getScheduler().runTaskLater(ctx.plugin, Runnable {
            current?.cancel()
            ctx.scoreboard.renderCountdown((event.durationTicks / 20).toInt(), "Активно", true, mmName(event.title))
            val running = event.run(ctx)
            current = running
            Bukkit.getScheduler().runTaskLater(ctx.plugin, Runnable {
                running.cancel()
                val left = ((nextEpoch - System.currentTimeMillis()) / 1000).toInt()
                ctx.scoreboard.renderCountdown(left, "Ожидание", false, null)
            }, event.durationTicks)
            scheduleNext(System.currentTimeMillis() + periodSeconds * 1000)
        }, delayTicks)
    }
}
