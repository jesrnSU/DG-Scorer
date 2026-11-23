package com.jesper.dgscorekeeper.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.wear.compose.material.Chip
import java.io.IOException
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.jesper.dgscorekeeper.R

@Composable
fun SummaryScreen(
    totals: List<Int>,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    testUpload: (suspend () -> Int)? = null,
) {
    val scope = rememberCoroutineScope()
    var uploading by remember { mutableStateOf(false) }
    var uploaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    ScreenLayout(
        title = stringResource(R.string.total_score),
        onNext = onNext.takeUnless { uploading },
        onPrevious = onPrevious.takeUnless { uploading },
    ) {
        totals.forEachIndexed { player, total ->
            Text(
                text = stringResource(R.string.player_total, player + 1, total),
                style = MaterialTheme.typography.title2,
                color = MaterialTheme.colors.onBackground,
            )
        }
        if (testUpload != null) {
            Chip(
                label = { Text("Send test round") },
                enabled = !uploading && !uploaded,
                onClick = {
                    uploading = true
                    message = "Sending…"
                    scope.launch {
                        try {
                            val status = testUpload()
                            uploaded = status == 201
                            message = if (uploaded) "Saved (HTTP 201)" else "HTTP $status"
                        } catch (error: IOException) {
                            message = error.localizedMessage ?: "Connection failed"
                        } finally {
                            uploading = false
                        }
                    }
                },
            )
            message?.let { Text(it, style = MaterialTheme.typography.caption2) }
        }
    }
}
