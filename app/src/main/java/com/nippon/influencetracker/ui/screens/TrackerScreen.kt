package com.nippon.influencetracker.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nippon.influencetracker.model.FactionInfo
import com.nippon.influencetracker.model.RegionState
import com.nippon.influencetracker.ui.theme.BackgroundDarkTeal
import com.nippon.influencetracker.ui.theme.GoldMuted
import kotlinx.coroutines.delay

@Composable
fun TrackerScreen(
    regions: List<RegionState>,
    onAdjustInfluence: (regionIndex: Int, entityId: String, delta: Int) -> Unit,
    onSortRegion: (regionIndex: Int) -> Unit,
    onBackToTitle: () -> Unit
) {
    BackHandler(onBack = onBackToTitle)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDarkTeal)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        regions.forEach { region ->
            RegionColumn(
                region = region,
                onAdjust = { entityId, delta ->
                    onAdjustInfluence(region.regionIndex, entityId, delta)
                },
                onSort = {
                    onSortRegion(region.regionIndex)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun RegionColumn(
    region: RegionState,
    onAdjust: (entityId: String, delta: Int) -> Unit,
    onSort: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Auto-sort descending after 3 seconds of inactivity in this region
    LaunchedEffect(region.lastModifiedMs) {
        if (region.lastModifiedMs > 0L) {
            delay(3_000L)
            onSort()
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "REGION ${region.regionIndex + 1}",
            color = GoldMuted.copy(alpha = 0.75f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.6.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val count = region.order.size.coerceAtLeast(1)
            val spacing = 8.dp
            val totalSpacing = spacing * (count - 1)
            // Fill the full available column height evenly (including 1-player = 2 buttons taking half each)
            val buttonHeight = ((maxHeight - totalSpacing) / count).coerceAtLeast(46.dp)

            val scoreFontSize = when (count) {
                2 -> 56.sp
                3 -> 46.sp
                4 -> 40.sp
                else -> 34.sp
            }
            val symbolFontSize = when (count) {
                2 -> 22.sp
                3 -> 20.sp
                4 -> 18.sp
                else -> 16.sp
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                items(
                    items = region.order,
                    key = { it }
                ) { entityId ->
                    val faction = FactionInfo.fromId(entityId) ?: return@items
                    val score = region.scores[entityId] ?: 0
                    InfluenceButton(
                        faction = faction,
                        score = score,
                        scoreFontSize = scoreFontSize,
                        symbolFontSize = symbolFontSize,
                        onDecrement = { onAdjust(entityId, -1) },
                        onIncrement = { onAdjust(entityId, +1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(buttonHeight)
                            .animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun InfluenceButton(
    faction: FactionInfo,
    score: Int,
    scoreFontSize: TextUnit,
    symbolFontSize: TextUnit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val textColor = faction.contentColor
    val subtleColor = textColor.copy(alpha = 0.45f)

    Surface(
        shape = shape,
        color = faction.color,
        shadowElevation = 2.dp,
        modifier = modifier.clip(shape)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Invisible split tap targets: left half (-1), right half (+1)
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(onClick = onDecrement)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(onClick = onIncrement)
                )
            }

            // Subtle '-' and '+' centered vertically on the edges
            Text(
                text = "−",
                color = subtleColor,
                fontSize = symbolFontSize,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 12.dp)
            )

            // Single centered score scaled by player count
            Text(
                text = score.toString(),
                color = textColor,
                fontSize = scoreFontSize,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = if (faction.isOverseas) 6.dp else 0.dp)
            )

            Text(
                text = "+",
                color = subtleColor,
                fontSize = symbolFontSize,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
            )

            if (faction.isOverseas) {
                Text(
                    text = "OVERSEAS COMPANIES",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 3.dp)
                )
            }
        }
    }
}
