package com.jesper.dgscorekeeper.ui.round

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class RoundViewModelTest {
    @Test
    fun `restores a legacy single-player draft with the default layout`() {
        val handle = SavedStateHandle(
            mapOf("scores" to IntArray(18) { 5 }, "page" to 7),
        )
        val state = RoundViewModel(handle).uiState

        assertEquals(RoundScreen.Hole(7), state.screen)
        assertEquals("Sample Disc Golf Course", state.round.course.name)
        assertEquals("Default", state.round.layout.name)
        assertEquals(18, state.round.layout.holes.size)
        assertEquals(1, state.round.playerCount)
        assertEquals(List(18) { 5 }, state.round.playerScores.first())
        assertEquals(List(3) { List(18) { 3 } }, state.round.playerScores.drop(1))
    }

    @Test
    fun `new round starts on hole one with eighteen default scores`() {
        val model = RoundViewModel(SavedStateHandle())
        assertEquals(RoundScreen.Menu, model.uiState.screen)
        model.openSetup()
        model.startRound()
        assertEquals(RoundScreen.Hole(0), model.uiState.screen)
        val expectedScores = List(18) {
            3
        }
        assertEquals(expectedScores, model.uiState.round.playerScores.first())
        assertEquals(54, model.uiState.round.totals.first())
    }

    @Test
    fun `scores belong to each hole and cannot fall below one`() {
        val model = RoundViewModel(SavedStateHandle())
        model.openSetup()
        model.startRound()
        repeat(5) {
            model.decreaseScore()
        }
        model.next()
        model.increaseScore()
        model.previous()
        assertEquals(1, model.uiState.round.playerScores.first()[0])
        assertEquals(4, model.uiState.round.playerScores.first()[1])
        assertEquals(53, model.uiState.round.totals.first())
    }

    @Test
    fun `summary allows returning to hole eighteen and advancing resets the round`() {
        val model = RoundViewModel(SavedStateHandle())
        model.openSetup()
        model.startRound()
        repeat(17) {
            model.next()
        }
        assertEquals(RoundScreen.Hole(17), model.uiState.screen)
        model.increaseScore()
        model.next()
        assertEquals(RoundScreen.Summary, model.uiState.screen)
        assertEquals(55, model.uiState.round.totals.first())
        model.previous()
        assertEquals(RoundScreen.Hole(17), model.uiState.screen)
        assertEquals(4, model.uiState.round.playerScores.first()[17])
        model.next()
        model.next()
        assertEquals(RoundViewModel(SavedStateHandle()).uiState, model.uiState)
        model.openSetup()
        model.startRound()
        assertEquals(RoundScreen.Hole(0), model.uiState.screen)
        val expectedScores = List(18) {
            3
        }
        assertEquals(expectedScores, model.uiState.round.playerScores.first())
    }

    @Test
    fun `previous from hole one returns to setup and preserves scores`() {
        val handle = SavedStateHandle()
        val model = RoundViewModel(handle)
        model.openSetup()
        model.startRound()
        model.increaseScore()

        model.previous()

        assertEquals(RoundScreen.Setup, model.uiState.screen)
        assertEquals(4, model.uiState.round.playerScores.first()[0])

        val restoredModel = RoundViewModel(handle)
        assertEquals(RoundScreen.Setup, restoredModel.uiState.screen)
        restoredModel.openSetup()
        restoredModel.startRound()
        assertEquals(RoundScreen.Hole(0), restoredModel.uiState.screen)
        assertEquals(4, restoredModel.uiState.round.playerScores.first()[0])
    }

    @Test
    fun `menu ignores score changes and swipes`() {
        val model = RoundViewModel(SavedStateHandle())
        model.increaseScore()
        model.decreaseScore()
        model.next()
        model.previous()
        assertEquals(RoundViewModel(SavedStateHandle()).uiState, model.uiState)
    }

    @Test
    fun `saved state restores hole scores and summary and records reset`() {
        val handle = SavedStateHandle()
        val model = RoundViewModel(handle)
        model.openSetup()
        model.startRound()
        model.increaseScore()
        model.next()
        assertEquals(model.uiState, RoundViewModel(handle).uiState)
        repeat(17) {
            model.next()
        }
        assertEquals(RoundScreen.Summary, RoundViewModel(handle).uiState.screen)
        model.next()
        assertEquals(RoundViewModel(SavedStateHandle()).uiState, RoundViewModel(handle).uiState)
    }
    @Test
    fun `setup bounds players and preserves independent scores`() {
        val handle = SavedStateHandle()
        val model = RoundViewModel(handle)
        model.startRound()
        assertEquals(RoundScreen.Menu, model.uiState.screen)
        model.openSetup()
        model.setPlayerCount(9)
        assertEquals(4, model.uiState.round.playerCount)
        model.setPlayerCount(0)
        assertEquals(1, model.uiState.round.playerCount)
        model.setPlayerCount(4)
        model.next()
        assertEquals(RoundScreen.Setup, model.uiState.screen)
        model.startRound()
        model.increaseScore(3)
        model.decreaseScore(1)
        model.increaseScore(4)
        assertEquals(listOf(3, 2, 3, 4), model.uiState.round.playerScores.map { it[0] })
        model.next()
        model.increaseScore(0)
        assertEquals(model.uiState, RoundViewModel(handle).uiState)
        assertEquals(listOf(55, 53, 54, 55), model.uiState.round.totals)
    }
}
