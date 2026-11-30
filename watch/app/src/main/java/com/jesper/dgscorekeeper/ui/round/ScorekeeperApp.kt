package com.jesper.dgscorekeeper.ui.round

import androidx.compose.runtime.Composable

@Composable
internal fun ScorekeeperApp(
    state: RoundUiState,
    onStart: () -> Unit,
    onOpenSetup: () -> Unit,
    onLookup: () -> Unit,
    onSelectLayout: (Int) -> Unit,
    onPlayerCount: (Int) -> Unit,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSave: (() -> Unit)?,
) {
    when (val screen = state.screen) {
        RoundScreen.Menu -> {
            MenuScreen(onStart = onOpenSetup)
        }

        RoundScreen.Setup -> RoundSetupScreen(state, onLookup, onSelectLayout, onPlayerCount, onStart, onPrevious)

        is RoundScreen.Hole -> {
            HoleScreen(
                holeNumber = state.round.layout.holes[screen.index].number,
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
                saveStatus = state.saveStatus,
                onSave = onSave,
                onNext = onNext,
                onPrevious = onPrevious,
            )
        }
    }
}
