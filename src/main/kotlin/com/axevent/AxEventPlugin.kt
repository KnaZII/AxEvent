package com.axevent

import com.axevent.core.EventContext
import com.axevent.core.EventScheduler
import com.axevent.events.ChunkPurgeEvent
import com.axevent.events.FlightEvent
import com.axevent.events.FloorIsLavaEvent
import com.axevent.events.MeteorsEvent
import com.axevent.events.ObsidianSpreadEvent
import com.axevent.events.RandomEnchantEvent
import com.axevent.events.RandomItemsEvent
import com.axevent.events.ZombieApocalypseEvent
import com.axevent.service.BossBarService
import com.axevent.service.Notifier
import com.axevent.service.ScoreboardService
import com.axevent.command.AxEventCommand
import org.bukkit.plugin.java.JavaPlugin

class AxEventPlugin : JavaPlugin() {
    private lateinit var notifier: Notifier
    private lateinit var bossBarService: BossBarService
    private lateinit var scheduler: EventScheduler
    private lateinit var scoreboard: ScoreboardService

    override fun onEnable() {
        notifier = Notifier(this)
        bossBarService = BossBarService(this)
        scoreboard = ScoreboardService()
        val context = EventContext(this, notifier, bossBarService, scoreboard)
        val events = listOf(
            ChunkPurgeEvent(),
            MeteorsEvent(),
            RandomEnchantEvent(),
            FloorIsLavaEvent(),
            ObsidianSpreadEvent(),
            FlightEvent(),
            RandomItemsEvent(),
            ZombieApocalypseEvent()
        )
        scheduler = EventScheduler(context, events)
        scheduler.start()
        getCommand("axevent")?.apply {
            setExecutor(AxEventCommand(scheduler))
            setTabCompleter(com.axevent.command.AxEventTab())
        }
    }

    override fun onDisable() {
        scheduler.stop()
        bossBarService.clear()
    }
}
