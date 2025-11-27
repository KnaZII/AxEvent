package com.axevent.command

import com.axevent.core.EventScheduler
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender

class AxEventCommand(private val scheduler: EventScheduler) : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (!sender.hasPermission("axevent.admin")) return true
        if (args.isEmpty()) return true
        when (args[0].lowercase()) {
            "setperiod" -> if (args.size >= 2) scheduler.updateSettings(period = args[1].toIntOrNull())
            "setprenotify" -> if (args.size >= 2) scheduler.updateSettings(preNotify = args[1].toIntOrNull())
            "setreveal" -> if (args.size >= 2) scheduler.updateSettings(reveal = args[1].toIntOrNull())
        }
        return true
    }
}

