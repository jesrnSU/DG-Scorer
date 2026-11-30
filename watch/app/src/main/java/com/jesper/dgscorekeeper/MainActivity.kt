package com.jesper.dgscorekeeper

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.wear.compose.material.MaterialTheme
import com.jesper.dgscorekeeper.data.location.currentWatchLocation
import com.jesper.dgscorekeeper.data.remote.RoundUploadHole
import com.jesper.dgscorekeeper.data.remote.RoundUploadRequest
import com.jesper.dgscorekeeper.data.remote.getNearbyCourse
import com.jesper.dgscorekeeper.data.remote.uploadRound
import com.jesper.dgscorekeeper.ui.round.LookupIssue
import com.jesper.dgscorekeeper.ui.round.RoundViewModel
import com.jesper.dgscorekeeper.ui.round.ScorekeeperApp
import java.io.IOException
import org.json.JSONException

class MainActivity : ComponentActivity() {
    private val roundViewModel: RoundViewModel by viewModels()
    private val apiBaseUrl: String? by lazy {
        if (BuildConfig.DEBUG) intent.getStringExtra("test_api_url")?.takeUnless(String::isBlank) else null
    }

    private val locationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val generation = roundViewModel.pendingLookup ?: return@registerForActivityResult
        if (grants.values.any { it }) {
            lookupCourse(generation)
        } else {
            roundViewModel.completeLookup(generation, null, LookupIssue.PermissionDenied)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val baseUrl = apiBaseUrl
        val username = if (BuildConfig.DEBUG) intent.getStringExtra("test_username") else null
        val saveRound: (() -> Unit)? = if (baseUrl != null && !username.isNullOrBlank()) {
            {
                roundViewModel.saveRound { round ->
                    val holes = round.layout.holes.zip(round.playerScores.first()) { hole, strokes ->
                        RoundUploadHole(hole.number, hole.par, strokes)
                    }
                    uploadRound(
                        baseUrl,
                        RoundUploadRequest(username, round.course.name, round.layout.name, holes),
                    ).saved
                }
            }
        } else {
            null
        }

        setContent {
            MaterialTheme {
                ScorekeeperApp(
                    state = roundViewModel.uiState,
                    onOpenSetup = ::openSetup,
                    onLookup = ::startLookup,
                    onSelectLayout = roundViewModel::selectLayout,
                    onPlayerCount = roundViewModel::setPlayerCount,
                    onStart = roundViewModel::startRound,
                    onIncrease = roundViewModel::increaseScore,
                    onDecrease = roundViewModel::decreaseScore,
                    onNext = roundViewModel::next,
                    onPrevious = roundViewModel::previous,
                    onSave = saveRound,
                )
            }
        }
    }

    private fun openSetup() {
        if (roundViewModel.uiState.hasStarted) roundViewModel.resumeRound() else startLookup()
    }

    private fun startLookup() {
        val generation = roundViewModel.beginLookup() ?: return
        val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        when {
            apiBaseUrl == null -> roundViewModel.completeLookup(generation, null, LookupIssue.NotConfigured)
            permissions.any { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED } -> lookupCourse(generation)
            else -> locationPermission.launch(permissions)
        }
    }

    private fun lookupCourse(generation: Int) {
        val baseUrl = apiBaseUrl ?: return
        val context = applicationContext
        roundViewModel.runLookup(generation) {
            try {
                val location = currentWatchLocation(context)
                    ?: return@runLookup null to LookupIssue.NoLocation
                val course = getNearbyCourse(baseUrl, location.latitude, location.longitude)
                course to if (course == null) LookupIssue.NoCourse else null
            } catch (_: IOException) {
                null to LookupIssue.RequestFailed
            } catch (_: JSONException) {
                null to LookupIssue.RequestFailed
            }
        }
    }
}
