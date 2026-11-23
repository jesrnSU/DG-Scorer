package com.jesper.dgscorekeeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.wear.compose.material.MaterialTheme
import com.jesper.dgscorekeeper.round.RoundViewModel
import com.jesper.dgscorekeeper.ui.ScorekeeperApp
import com.jesper.dgscorekeeper.round.RoundUiState
import com.jesper.dgscorekeeper.round.uploadTestRound

class MainActivity : ComponentActivity() {
    private val roundViewModel: RoundViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apiBaseUrl = if (BuildConfig.DEBUG) intent.getStringExtra("test_api_url") else null
        val username = if (BuildConfig.DEBUG) intent.getStringExtra("test_username") else null
        val testUpload: (suspend (RoundUiState) -> Int)? =
            if (apiBaseUrl.isNullOrBlank() || username.isNullOrBlank()) {
                null
            } else {
                { round -> uploadTestRound(apiBaseUrl, username, round) }
            }

        setContent {
            MaterialTheme {
                ScorekeeperApp(
                    state = roundViewModel.uiState,
                    onOpenSetup = roundViewModel::openSetup,
                    onPlayerCount = roundViewModel::setPlayerCount,
                    onStart = roundViewModel::startRound,
                    onIncrease = roundViewModel::increaseScore,
                    onDecrease = roundViewModel::decreaseScore,
                    onNext = roundViewModel::next,
                    onPrevious = roundViewModel::previous,
                    testUpload = testUpload,
                )
            }
        }
    }
}
