package com.jesper.dgscorekeeper.ui.round

import com.jesper.dgscorekeeper.round.Round

sealed interface RoundScreen {
    data object Setup : RoundScreen

    data object Menu : RoundScreen

    data class Hole(
        val index: Int,
    ) : RoundScreen

    data object Summary : RoundScreen
}

data class RoundUiState(
    val round: Round,
    val screen: RoundScreen = RoundScreen.Menu,
)
