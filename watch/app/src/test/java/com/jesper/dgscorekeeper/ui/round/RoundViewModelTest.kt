package com.jesper.dgscorekeeper.ui.round

import androidx.lifecycle.SavedStateHandle
import com.jesper.dgscorekeeper.data.SampleCourseSource
import com.jesper.dgscorekeeper.round.CourseInfo
import com.jesper.dgscorekeeper.round.CourseLayout
import com.jesper.dgscorekeeper.round.HoleInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
        openSetup(model)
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
        openSetup(model)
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
        openSetup(model)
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
        openSetup(model)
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
        openSetup(model)
        model.startRound()
        model.increaseScore()

        model.previous()

        assertEquals(RoundScreen.Setup, model.uiState.screen)
        assertEquals(4, model.uiState.round.playerScores.first()[0])

        val restoredModel = RoundViewModel(handle)
        assertEquals(RoundScreen.Setup, restoredModel.uiState.screen)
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
        openSetup(model)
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
        openSetup(model)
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

    @Test
    fun `plays and restores the visible layout using its actual holes`() {
        val handle = SavedStateHandle()
        val model = RoundViewModel(handle)
        val first = CourseLayout("Front", listOf(HoleInfo(null, 3, 1)))
        val second = CourseLayout("Short", listOf(HoleInfo(null, 4, 5), HoleInfo(null, 3, 6)))
        val course = CourseInfo("Nearby", listOf(first, second))
        model.completeLookup(checkNotNull(model.beginLookup()), course, null)
        model.selectLayout(1)
        model.startRound()
        model.increaseScore()
        model.previous()
        model.selectLayout(0)
        assertEquals(second, model.uiState.round.layout)
        model.startRound()
        model.next()
        model.next()
        assertEquals(RoundScreen.Summary, model.uiState.screen)
        assertEquals(listOf(7), model.uiState.round.totals)
        assertEquals(model.uiState, RoundViewModel(handle).uiState)
    }

    @Test
    fun `lookup failures choose an eighteen hole layout with unknown pars`() {
        val model = RoundViewModel(SavedStateHandle())
        val generation = checkNotNull(model.beginLookup())
        model.startRound()
        assertEquals(RoundScreen.Setup, model.uiState.screen)
        model.completeLookup(generation, null, LookupIssue.NoCourse)
        assertEquals(LookupIssue.NoCourse, model.uiState.lookupIssue)
        assertEquals(18, model.uiState.round.layout.holes.size)
        model.uiState.round.layout.holes.forEach { assertNull(it.par) }
    }

    @Test
    fun `ignores lookup results after leaving setup or starting a new lookup`() {
        val model = RoundViewModel(SavedStateHandle())
        val previous = checkNotNull(model.beginLookup())
        model.previous()
        val current = checkNotNull(model.beginLookup())
        model.completeLookup(previous, null, LookupIssue.NoCourse)
        assertEquals(current, model.pendingLookup)
    }

    private fun openSetup(model: RoundViewModel) {
        model.completeLookup(checkNotNull(model.beginLookup()), SampleCourseSource.course(), null)
    }
}
