package com.jesper.dgscorekeeper.ui.round

import androidx.lifecycle.SavedStateHandle
import com.jesper.dgscorekeeper.data.SampleCourseSource
import com.jesper.dgscorekeeper.round.CourseInfo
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

        handle["course"] = state.round.course
        handle["layoutName"] = state.round.layout.name
        handle["hasStarted"] = state.hasStarted
        handle["lookupIssue"] = (if (state.isLookingUp) LookupIssue.RequestFailed else state.lookupIssue)?.name
        handle["lookupInterrupted"] = state.isLookingUp
        handle["saved"] = state.saveStatus == SaveStatus.Saved
        handle["scores"] = state.round.playerScores.flatten().toIntArray()
        handle["playerCount"] = state.round.playerCount
        handle["page"] = page
    }

    fun restore(defaultRound: Round): RoundUiState {
        val interrupted = handle.get<Boolean>("lookupInterrupted") == true
        val course = if (interrupted) {
            SampleCourseSource.unknownCourse()
        } else {
            handle.get<CourseInfo>("course") ?: defaultRound.course
        }
        val layout = course.layouts.firstOrNull { it.name == handle.get<String>("layoutName") }
            ?: course.layouts.first()
        val holeCount = layout.holes.size
        val screen = when (val page = handle.get<Int>("page") ?: -1) {
            in 0 until holeCount -> RoundScreen.Hole(page)
            -2 -> RoundScreen.Setup
            holeCount -> RoundScreen.Summary
            else -> RoundScreen.Menu
        }
        val round = Round(course, layout).withPlayerCount(handle.get<Int>("playerCount") ?: 1)
        val scores = if (interrupted) round.playerScores else restoreScores(round)
        val hasStarted = handle.get<Boolean>("hasStarted")
            ?: (screen is RoundScreen.Hole || screen == RoundScreen.Summary || round.playerScores != scores)
        return RoundUiState(
            round = round.copy(playerScores = scores),
            screen = screen,
            lookupIssue = handle.get<String>("lookupIssue")?.let(LookupIssue::valueOf),
            hasStarted = hasStarted,
            saveStatus = if (handle.get<Boolean>("saved") == true) SaveStatus.Saved else SaveStatus.Ready,
        )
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
