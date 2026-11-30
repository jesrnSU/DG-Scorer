package com.jesper.dgscorekeeper.ui.round

import androidx.lifecycle.SavedStateHandle
import com.jesper.dgscorekeeper.round.MAX_PLAYERS
import com.jesper.dgscorekeeper.round.MIN_SCORE
import com.jesper.dgscorekeeper.round.Round

internal class RoundSavedState(private val handle: SavedStateHandle) {
    fun save(state: RoundUiState) {
        val page = when (val screen = state.screen) {
            RoundScreen.Setup -> -2
            RoundScreen.Menu -> -1
            is RoundScreen.Hole -> screen.index
            RoundScreen.Summary -> state.round.layout.holes.size
        }

        handle["scores"] = state.round.playerScores.flatten().toIntArray()
        handle["playerCount"] = state.round.playerCount
        handle["page"] = page
    }

    fun restore(defaultRound: Round): RoundUiState {
        val holeCount = defaultRound.layout.holes.size
        val screen = when (val page = handle.get<Int>("page") ?: -1) {
            in 0 until holeCount -> RoundScreen.Hole(page)
            -2 -> RoundScreen.Setup
            holeCount -> RoundScreen.Summary
            else -> RoundScreen.Menu
        }
        val round = defaultRound.withPlayerCount(handle.get<Int>("playerCount") ?: 1)
        return RoundUiState(round.copy(playerScores = restoreScores(round)), screen)
    }

    private fun restoreScores(round: Round): List<List<Int>> {
        val saved = handle.get<IntArray>("scores") ?: return round.playerScores
        if (saved.any { it < MIN_SCORE }) return round.playerScores

        val holeCount = round.layout.holes.size
        return when (saved.size) {
            holeCount * MAX_PLAYERS -> saved.toList().chunked(holeCount)
            holeCount -> listOf(saved.toList()) + round.playerScores.drop(1)
            else -> round.playerScores
        }
    }
}
