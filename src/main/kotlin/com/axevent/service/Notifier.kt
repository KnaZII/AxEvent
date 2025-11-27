package com.axevent.service

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.title.Title
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin

class Notifier(private val plugin: JavaPlugin) {
    private val mm = MiniMessage.miniMessage()
    fun broadcast(mmString: String) {
        val c = mm.deserialize(mmString)
        Bukkit.getOnlinePlayers().forEach { it.sendMessage(c) }
    }
    fun broadcastComponent(component: Component) {
        Bukkit.getOnlinePlayers().forEach { it.sendMessage(component) }
    }
    fun titleLine(text: String): Component {
        return mm.deserialize("<gradient:#ff00aa:#00e7ff><font:uniform><bold>" + text + "</bold></font></gradient>")
    }
    fun showTitle(top: String, bottom: String, fadeIn: Int, stay: Int, fadeOut: Int) {
        val t = Title.title(mm.deserialize("<font:uniform><bold>" + top + "</bold></font>"), mm.deserialize("<font:uniform>" + bottom + "</font>"))
        val tt = Title.Times.times(java.time.Duration.ofMillis((fadeIn * 50).toLong()), java.time.Duration.ofMillis((stay * 50).toLong()), java.time.Duration.ofMillis((fadeOut * 50).toLong()))
        Bukkit.getOnlinePlayers().forEach { it.showTitle(Title.title(t.title(), t.subtitle(), tt)) }
    }
}
