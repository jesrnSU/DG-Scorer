package com.jesper.dgscorekeeper.ui.round

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.jesper.dgscorekeeper.R
import com.jesper.dgscorekeeper.ui.ScreenLayout
import com.jesper.dgscorekeeper.round.HoleInfo
import com.jesper.dgscorekeeper.round.MIN_SCORE

private val holeNavigationWidth = 24.dp

@Composable
fun HoleScreen(
    holeNumber: Int,
    scores: List<Int>,
    hole: HoleInfo,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {
    val par = hole.par?.toString() ?: "?"
    val title = if (hole.lengthMeters == null) {
        stringResource(R.string.hole_details_without_length, holeNumber, par)
    } else {
        stringResource(R.string.compact_hole_details, holeNumber, hole.lengthMeters, par)
    }
    ScreenLayout(
        title = title,
        onNext = onNext,
        onPrevious = onPrevious,
        scrollable = false,
        compact = true,
        horizontalPadding = holeNavigationWidth,
        overlay = {
            HoleNavigationButton(
                chevron = "‹",
                label = stringResource(R.string.hole_navigation_back),
                onClick = onPrevious,
                modifier = Modifier.align(AbsoluteAlignment.CenterLeft),
            )
            HoleNavigationButton(
                chevron = "›",
                label = stringResource(R.string.hole_navigation_forward),
                onClick = onNext,
                modifier = Modifier.align(AbsoluteAlignment.CenterRight),
            )
        },
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            scores.chunked(2).forEachIndexed { row, players ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    players.forEachIndexed { column, score ->
                        val player = row * 2 + column
                        PlayerScore(
                            player = player,
                            score = score,
                            onIncrease = { onIncrease(player) },
                            onDecrease = { onDecrease(player) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (players.size == 1 && scores.size > 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HoleNavigationButton(
    chevron: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = holeNavigationWidth, height = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = chevron,
            modifier = Modifier.clearAndSetSemantics {},
            color = MaterialTheme.colors.primary,
            style = MaterialTheme.typography.title2,
        )
    }
}

@Composable
private fun PlayerScore(
    player: Int,
    score: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val decreaseLabel = stringResource(R.string.decrease_player_score, player + 1)
    val increaseLabel = stringResource(R.string.increase_player_score, player + 1)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Text(stringResource(R.string.player_number, player + 1), style = MaterialTheme.typography.caption2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                modifier = Modifier.size(28.dp).semantics { contentDescription = decreaseLabel },
                enabled = score > MIN_SCORE,
                onClick = onDecrease,
            ) { Text(stringResource(R.string.decrease_score)) }
            Text(score.toString(), style = MaterialTheme.typography.title3, maxLines = 1)
            Button(
                modifier = Modifier.size(28.dp).semantics { contentDescription = increaseLabel },
                onClick = onIncrease,
            ) { Text(stringResource(R.string.increase_score)) }
        }
    }
}
