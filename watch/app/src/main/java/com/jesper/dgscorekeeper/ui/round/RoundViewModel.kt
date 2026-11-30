package com.jesper.dgscorekeeper.ui.round

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.jesper.dgscorekeeper.data.SampleCourseSource
import com.jesper.dgscorekeeper.round.Round

class RoundViewModel(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val savedState = RoundSavedState(savedStateHandle)
    var uiState by mutableStateOf(savedState.restore(newRound()))
        private set

    fun openSetup() {
        if (uiState.screen == RoundScreen.Menu) update(uiState.copy(screen = RoundScreen.Setup))
    }

    fun setPlayerCount(count: Int) {
        if (uiState.screen == RoundScreen.Setup) {
            update(uiState.copy(round = uiState.round.withPlayerCount(count)))
        }
    }

    fun startRound() {
        if (uiState.screen == RoundScreen.Setup) update(uiState.copy(screen = RoundScreen.Hole(0)))
    }

    fun increaseScore(player: Int = 0) = changeScore(player, 1)
    fun decreaseScore(player: Int = 0) = changeScore(player, -1)

    fun next() {
        val nextScreen = when (val screen = uiState.screen) {
            RoundScreen.Menu, RoundScreen.Setup -> {
                return
            }

            is RoundScreen.Hole -> {
                if (screen.index == uiState.round.layout.holes.lastIndex) {
                    RoundScreen.Summary
                } else {
                    RoundScreen.Hole(screen.index + 1)
                }
            }

            RoundScreen.Summary -> {
                update(RoundUiState(newRound()))
                return
            }
        }

        val nextState = uiState.copy(screen = nextScreen)
        update(nextState)
    }

    fun previous() {
        val previousScreen = when (val screen = uiState.screen) {
            RoundScreen.Setup -> RoundScreen.Menu
            RoundScreen.Menu -> {
                return
            }

            is RoundScreen.Hole -> {
                if (screen.index == 0) {
                    RoundScreen.Setup
                } else {
                    RoundScreen.Hole(screen.index - 1)
                }
            }

            RoundScreen.Summary -> {
                RoundScreen.Hole(uiState.round.layout.holes.lastIndex)
            }
        }

        val nextState = uiState.copy(screen = previousScreen)
        update(nextState)
    }

    private fun changeScore(player: Int, amount: Int) {
        val screen = uiState.screen
        if (screen !is RoundScreen.Hole) return
        update(uiState.copy(round = uiState.round.changeScore(player, screen.index, amount)))
    }

    private fun update(state: RoundUiState) {
        uiState = state
        savedState.save(state)
    }

    private fun newRound(): Round {
        val course = SampleCourseSource.course()
        return Round(course, course.layouts.single())
    }
}
