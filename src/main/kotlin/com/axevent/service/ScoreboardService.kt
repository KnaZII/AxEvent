package com.axevent.service

import org.bukkit.Bukkit
import org.bukkit.scoreboard.DisplaySlot
import org.bukkit.scoreboard.Objective
import org.bukkit.scoreboard.Scoreboard
import org.bukkit.scoreboard.Team

class ScoreboardService {
    private val manager = Bukkit.getScoreboardManager()
    private val board: Scoreboard = manager.newScoreboard
    private val objective: Objective = board.registerNewObjective("axevent", "dummy", "§l§d⟡ AxEvent ⟡")
    private val entries = listOf("§0", "§1", "§2", "§3", "§4")
    private val teams: List<Team> = entries.mapIndexed { i, e ->
        val t = board.registerNewTeam("ax_line_$i")
        t.addEntry(e)
        t
    }
    init {
        objective.displaySlot = DisplaySlot.SIDEBAR
        entries.forEachIndexed { idx, e -> objective.getScore(e).score = entries.size - idx }
    }
    fun applyAll() {
        Bukkit.getOnlinePlayers().forEach { p -> if (p.scoreboard != board) p.scoreboard = board }
    }
    fun renderCountdown(seconds: Int, status: String, reveal: Boolean, eventName: String?) {
        val s = seconds.coerceAtLeast(0)
        val name = if (reveal && eventName != null) eventName else "Скрыто"
        val lines = listOf(
            "§8━━━━━━━━━━━━━━━━",
            "§fСчетчик: §b$s§fс",
            "§fСтатус: §a$status",
            "§fСобытие: §d$name",
            "§7Онлайн: §b${Bukkit.getOnlinePlayers().size}"
        )
        updateLines(lines)
        applyAll()
    }
    private fun updateLines(lines: List<String>) {
        val used = lines.take(entries.size)
        used.forEachIndexed { i, l ->
            val t = teams[i]
            t.prefix = l
            objective.getScore(entries[i]).score = used.size - i
        }
        for (i in used.size until entries.size) {
            teams[i].prefix = ""
            Bukkit.getScoreboardManager().mainScoreboard.resetScores(entries[i])
            board.resetScores(entries[i])
        }
    }
}
