package com.axevent.command

import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter

class AxEventTab : TabCompleter {
    private val subs = listOf("setperiod", "setprenotify", "setreveal")
    private val secs = listOf("15", "30", "60", "120", "180")
    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): MutableList<String>? {
        if (!sender.hasPermission("axevent.admin")) return mutableListOf()
        return when (args.size) {
            1 -> subs.filter { it.startsWith(args[0], true) }.toMutableList()
            2 -> secs.filter { it.startsWith(args[1], true) }.toMutableList()
            else -> mutableListOf()
        }
    }
}

