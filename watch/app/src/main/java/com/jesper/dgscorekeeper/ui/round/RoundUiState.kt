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

enum class LookupIssue { PermissionDenied, NoLocation, NoCourse, RequestFailed, NotConfigured }

enum class SaveStatus { Ready, Saving, Saved, Failed }

data class RoundUiState(
    val round: Round,
    val screen: RoundScreen = RoundScreen.Menu,
    val isLookingUp: Boolean = false,
    val lookupIssue: LookupIssue? = null,
    val hasStarted: Boolean = false,
    val saveStatus: SaveStatus = SaveStatus.Ready,
)
