package com.jesper.dgscorekeeper.ui.round

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesper.dgscorekeeper.data.SampleCourseSource
import com.jesper.dgscorekeeper.round.CourseInfo
import com.jesper.dgscorekeeper.round.Round
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class RoundViewModel(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val savedState = RoundSavedState(savedStateHandle)
    var uiState by mutableStateOf(savedState.restore(newRound()))
        private set

    private var lookupJob: Job? = null
    private var lookupGeneration = 0
    val pendingLookup: Int? get() = lookupGeneration.takeIf { uiState.isLookingUp }

    fun beginLookup(): Int? {
        if (uiState.hasStarted || uiState.isLookingUp) return null
        lookupGeneration++
        update(uiState.copy(screen = RoundScreen.Setup, isLookingUp = true, lookupIssue = null))
        return lookupGeneration
    }

    fun runLookup(generation: Int, findCourse: suspend () -> Pair<CourseInfo?, LookupIssue?>) {
        if (generation != pendingLookup || lookupJob?.isActive == true) return
        lookupJob = viewModelScope.launch {
            val (course, issue) = findCourse()
            completeLookup(generation, course, issue)
        }
    }

    fun completeLookup(generation: Int, course: CourseInfo?, issue: LookupIssue?) {
        if (generation != pendingLookup) return
        val resolvedCourse = course ?: SampleCourseSource.unknownCourse()
        val round = Round(resolvedCourse, resolvedCourse.layouts.first(), uiState.round.playerCount)
        update(uiState.copy(round = round, isLookingUp = false, lookupIssue = issue))
    }

    fun selectLayout(index: Int) {
        if (uiState.screen != RoundScreen.Setup || uiState.isLookingUp || uiState.hasStarted) return
        val round = uiState.round
        val layout = round.course.layouts.getOrNull(index) ?: return
        if (layout != round.layout) {
            update(uiState.copy(round = Round(round.course, layout, round.playerCount)))
        }
    }

    fun setPlayerCount(count: Int) {
        if (uiState.screen == RoundScreen.Setup) {
            update(uiState.copy(round = uiState.round.withPlayerCount(count)))
        }
    }

    fun startRound() {
        if (uiState.screen == RoundScreen.Setup && !uiState.isLookingUp) {
            update(uiState.copy(screen = RoundScreen.Hole(0), hasStarted = true))
        }
    }

    fun increaseScore(player: Int = 0) = changeScore(player, 1)
    fun decreaseScore(player: Int = 0) = changeScore(player, -1)

    fun next() {
        if (uiState.saveStatus == SaveStatus.Saving) return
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
        if (uiState.saveStatus == SaveStatus.Saving || uiState.saveStatus == SaveStatus.Saved) return
        if (uiState.screen == RoundScreen.Setup) {
            lookupJob?.cancel()
            lookupJob = null
            update(if (uiState.hasStarted) uiState.copy(screen = RoundScreen.Menu) else RoundUiState(newRound()))
            return
        }
        val previousScreen = when (val screen = uiState.screen) {
            RoundScreen.Setup -> return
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

    fun resumeRound() {
        if (uiState.screen == RoundScreen.Menu && uiState.hasStarted) {
            update(uiState.copy(screen = RoundScreen.Setup))
        }
    }

    fun saveRound(upload: suspend (Round) -> Boolean) {
        if (uiState.screen != RoundScreen.Summary ||
            uiState.saveStatus == SaveStatus.Saving || uiState.saveStatus == SaveStatus.Saved
        ) return

        val round = uiState.round
        update(uiState.copy(saveStatus = SaveStatus.Saving))
        viewModelScope.launch {
            val saved = try {
                upload(round)
            } catch (_: IOException) {
                false
            }
            update(uiState.copy(saveStatus = if (saved) SaveStatus.Saved else SaveStatus.Failed))
        }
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
