package com.jesper.dgscorekeeper.ui.round

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.jesper.dgscorekeeper.R
import com.jesper.dgscorekeeper.ui.ScreenLayout

@Composable
internal fun SummaryScreen(
    totals: List<Int>,
    saveStatus: SaveStatus,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSave: (() -> Unit)?,
) {
    val saving = saveStatus == SaveStatus.Saving
    val saved = saveStatus == SaveStatus.Saved
    BackHandler(enabled = saving) {}
    ScreenLayout(
        title = stringResource(R.string.total_score),
        onNext = onNext.takeUnless { saving },
        onPrevious = onPrevious.takeUnless { saving || saved },
    ) {
        totals.forEachIndexed { player, total ->
            Text(
                text = stringResource(R.string.player_total, player + 1, total),
                style = MaterialTheme.typography.title2,
                color = MaterialTheme.colors.onBackground,
            )
        }
        if (onSave != null) {
            Chip(
                label = { Text(stringResource(R.string.save_round)) },
                enabled = !saving && !saved,
                onClick = onSave,
            )
        }
        val message = when (saveStatus) {
            SaveStatus.Ready -> if (onSave == null) R.string.save_not_configured else null
            SaveStatus.Saving -> R.string.saving_round
            SaveStatus.Saved -> R.string.round_saved
            SaveStatus.Failed -> R.string.round_save_failed
        }
        message?.let { Text(stringResource(it), style = MaterialTheme.typography.caption2) }
    }
}
