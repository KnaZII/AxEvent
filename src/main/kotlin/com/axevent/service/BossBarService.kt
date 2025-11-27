package com.axevent.service

import org.bukkit.Bukkit
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.boss.BossBar
import org.bukkit.plugin.java.JavaPlugin

class BossBarService(private val plugin: JavaPlugin) {
    private val bar: BossBar = Bukkit.createBossBar("AxEvent", BarColor.PURPLE, BarStyle.SEGMENTED_10)
    fun setCountdown(secondsTotal: Int, secondsLeft: Int, title: String) {
        val p = if (secondsTotal <= 0) 0.0 else secondsLeft.coerceAtLeast(0).toDouble() / secondsTotal.toDouble()
        bar.progress = p.coerceIn(0.0, 1.0)
        bar.setTitle(title)
        Bukkit.getOnlinePlayers().forEach { if (!bar.players.contains(it)) bar.addPlayer(it) }
    }
    fun clear() {
        bar.removeAll()
    }
}

