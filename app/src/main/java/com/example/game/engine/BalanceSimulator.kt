package com.example.game.engine

import com.example.game.model.GameConfig
import com.example.game.model.Side
import com.example.game.model.TurnPhase
import com.example.game.model.WinnerReason
import kotlin.random.Random

data class SimulationResult(
    val totalGames: Int,
    val j1Wins: Int,
    val j2Wins: Int,
    val round12Decided: Int,
    val averageRounds: Float,
    val breakdown: Map<WinnerReason, Int>,
) {
    val j1Percent: Float get() = if (totalGames == 0) 0f else j1Wins * 100f / totalGames
    val j2Percent: Float get() = if (totalGames == 0) 0f else j2Wins * 100f / totalGames
    val r12Percent: Float get() = if (totalGames == 0) 0f else round12Decided * 100f / totalGames
}

object BalanceSimulator {

    fun run(
        games: Int = 500,
        config: GameConfig = GameConfig(),
        seed: Long = 2026L,
    ): SimulationResult {
        val rng = Random(seed)
        val counts = mutableMapOf<WinnerReason, Int>()
        var j1Wins = 0
        var j2Wins = 0
        var r12 = 0
        var sumRounds = 0

        repeat(games) {
            var s = GameEngine.newMatch(config, rng)
            var guard = 0
            while (s.winner == null && guard < 120) {
                guard++
                s = when (s.phase) {
                    TurnPhase.ALTAR_ACTION -> GameAI.playJ1Turn(s, rng)
                    TurnPhase.EXTERNAL_CLASH -> GameAI.playJ2Turn(s, rng)
                    TurnPhase.FIREWALL_PROMPT -> GameAI.answerFirewallForAI(s, rng)
                    TurnPhase.RECLAMATION_CHOICE -> GameAI.answerSafeguardForAI(s, rng)
                    TurnPhase.GAME_OVER -> s
                }
            }
            val reason = s.winner ?: WinnerReason.J2_ROUND_12
            counts[reason] = (counts[reason] ?: 0) + 1
            if (reason == WinnerReason.J1_ROUND_12 || reason == WinnerReason.J2_ROUND_12) r12++
            if (reason.winner == Side.J1_ALTAR) j1Wins++ else j2Wins++
            sumRounds += s.round
        }

        return SimulationResult(
            totalGames = games,
            j1Wins = j1Wins,
            j2Wins = j2Wins,
            round12Decided = r12,
            averageRounds = if (games == 0) 0f else sumRounds.toFloat() / games,
            breakdown = counts,
        )
    }
}
