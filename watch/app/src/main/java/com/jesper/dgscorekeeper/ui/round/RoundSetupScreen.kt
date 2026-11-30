package com.jesper.dgscorekeeper.ui.round

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Text
import com.jesper.dgscorekeeper.R
import com.jesper.dgscorekeeper.round.MAX_PLAYERS
import com.jesper.dgscorekeeper.ui.ScreenLayout

@Composable
fun RoundSetupScreen(
    state: RoundUiState,
    onLookup: () -> Unit,
    onSelectLayout: (Int) -> Unit,
    onPlayerCount: (Int) -> Unit,
    onStart: () -> Unit,
    onPrevious: () -> Unit,
) {
    BackHandler(onBack = onPrevious)
    ScreenLayout(title = stringResource(R.string.round_setup)) {
        if (state.isLookingUp) {
            Text(stringResource(R.string.finding_course))
            return@ScreenLayout
        }

        val round = state.round
        Text(round.course.name, textAlign = TextAlign.Center)
        key(round.course, state.hasStarted) {
            val layouts = if (state.hasStarted) listOf(round.layout) else round.course.layouts
            val pager = rememberPagerState(initialPage = layouts.indexOf(round.layout)) { layouts.size }
            LaunchedEffect(pager, state.hasStarted) {
                if (!state.hasStarted) snapshotFlow { pager.settledPage }.collect(onSelectLayout)
            }
            HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth()) { page ->
                val layout = layouts[page]
                Text(
                    stringResource(R.string.layout_details, layout.name, layout.holes.size),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            val position = if (state.hasStarted) round.course.layouts.indexOf(round.layout) else pager.currentPage
            Text(stringResource(R.string.layout_position, position + 1, round.course.layouts.size))
            Chip(
                onClick = {
                    if (!state.hasStarted) onSelectLayout(pager.currentPage)
                    onStart()
                },
                enabled = !pager.isScrollInProgress,
                label = { Text(stringResource(R.string.start_round)) },
            )
        }
        Text(stringResource(R.string.players, round.playerCount))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(enabled = round.playerCount > 1, onClick = { onPlayerCount(round.playerCount - 1) }) {
                Text(stringResource(R.string.decrease_score))
            }
            Button(
                enabled = round.playerCount < MAX_PLAYERS,
                onClick = { onPlayerCount(round.playerCount + 1) },
            ) {
                Text(stringResource(R.string.increase_score))
            }
        }
        if (state.lookupIssue != null && !state.hasStarted) {
            val message = when (state.lookupIssue) {
                LookupIssue.PermissionDenied -> R.string.lookup_permission_denied
                LookupIssue.NoLocation -> R.string.lookup_no_location
                LookupIssue.NoCourse -> R.string.lookup_no_course
                LookupIssue.RequestFailed -> R.string.lookup_failed
                LookupIssue.NotConfigured -> R.string.lookup_not_configured
            }
            Text(stringResource(message), textAlign = TextAlign.Center)
            Chip(onClick = onLookup, label = { Text(stringResource(R.string.retry_lookup)) })
        }
    }
}
