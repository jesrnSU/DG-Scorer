package com.jesper.dgscorekeeper.ui.round

import androidx.compose.runtime.Composable
import com.jesper.dgscorekeeper.data.remote.RoundUploadResult
import com.jesper.dgscorekeeper.round.Round

@Composable
internal fun ScorekeeperApp(
    state: RoundUiState,
    onStart: () -> Unit,
    onOpenSetup: () -> Unit,
    onPlayerCount: (Int) -> Unit,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    testUpload: (suspend (Round) -> RoundUploadResult)? = null,
) {
    when (val screen = state.screen) {
        RoundScreen.Menu -> {
            MenuScreen(onStart = onOpenSetup)
        }

        RoundScreen.Setup -> RoundSetupScreen(state, onPlayerCount, onStart, onPrevious)

        is RoundScreen.Hole -> {
            HoleScreen(
                holeNumber = screen.index + 1,
                scores = state.round.scoresForHole(screen.index),
                hole = state.round.layout.holes[screen.index],
                onIncrease = onIncrease,
                onDecrease = onDecrease,
                onNext = onNext,
                onPrevious = onPrevious,
            )
        }
        RoundScreen.Summary -> {
            SummaryScreen(
                totals = state.round.totals,
                testUpload = testUpload?.let { upload -> { upload(state.round) } },
                onNext = onNext,
                onPrevious = onPrevious,
            )
        }
    }
}
