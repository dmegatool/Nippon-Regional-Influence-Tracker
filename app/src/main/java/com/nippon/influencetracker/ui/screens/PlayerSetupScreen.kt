package com.nippon.influencetracker.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nippon.influencetracker.model.PlayerColor
import com.nippon.influencetracker.ui.theme.BackgroundDarkTeal
import com.nippon.influencetracker.ui.theme.GoldMuted
import com.nippon.influencetracker.ui.theme.GoldPrimary
import com.nippon.influencetracker.ui.theme.SurfaceDarkTeal

@Composable
fun PlayerSetupScreen(
    selectedColors: List<PlayerColor>,
    onToggleColor: (PlayerColor) -> Unit,
    onPlayClick: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val playerCountLabel = when (selectedColors.size) {
        0 -> "Select colors"
        1 -> "Solo"
        else -> "${selectedColors.size} Players"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDarkTeal)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header: Back arrow, Title, and Player Count indicator on the right
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = GoldPrimary
                )
            }

            Text(
                text = "PLAYERS & COLORS",
                color = GoldPrimary,
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.align(Alignment.Center)
            )

            Text(
                text = playerCountLabel,
                color = GoldPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
            )
        }

        // 4 Color Tiles centered in the screen
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerColor.entries.forEach { colorOption ->
                val isChecked = colorOption in selectedColors
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isChecked) colorOption.color
                                else colorOption.color.copy(alpha = 0.65f)
                            )
                            .then(
                                if (isChecked) {
                                    Modifier.border(
                                        width = 4.dp,
                                        color = GoldPrimary,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onToggleColor(colorOption) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecked) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "${colorOption.label} selected",
                                tint = colorOption.contentColor,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }

                    Text(
                        text = colorOption.label,
                        color = if (isChecked) GoldPrimary else GoldMuted,
                        fontSize = 14.sp,
                        fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Bar: Overseas Companies text aligned with the top back arrow + PLAY button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Overseas Companies automatically included",
                color = GoldMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 12.dp)
            )

            Button(
                onClick = onPlayClick,
                enabled = selectedColors.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = BackgroundDarkTeal,
                    disabledContainerColor = SurfaceDarkTeal,
                    disabledContentColor = GoldMuted.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .width(160.dp)
                    .height(48.dp)
            ) {
                Text(
                    text = "PLAY",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}
