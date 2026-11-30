package com.jesper.dgscorekeeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.wear.compose.material.MaterialTheme
import com.jesper.dgscorekeeper.data.remote.RoundUploadHole
import com.jesper.dgscorekeeper.data.remote.RoundUploadRequest
import com.jesper.dgscorekeeper.data.remote.RoundUploadResult
import com.jesper.dgscorekeeper.data.remote.uploadTestRound
import com.jesper.dgscorekeeper.round.Round
import com.jesper.dgscorekeeper.ui.round.RoundViewModel
import com.jesper.dgscorekeeper.ui.round.ScorekeeperApp

class MainActivity : ComponentActivity() {
    private val roundViewModel: RoundViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apiBaseUrl = if (BuildConfig.DEBUG) intent.getStringExtra("test_api_url") else null
        val username = if (BuildConfig.DEBUG) intent.getStringExtra("test_username") else null
        val testUpload: (suspend (Round) -> RoundUploadResult)? =
            if (apiBaseUrl.isNullOrBlank() || username.isNullOrBlank()) {
                null
            } else {
                { round ->
                    val holes = round.playerScores.first().mapIndexed { index, strokes ->
                        RoundUploadHole(index + 1, round.layout.holes[index].par, strokes)
                    }
                    uploadTestRound(apiBaseUrl, RoundUploadRequest(username, round.course.name, holes))
                }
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
