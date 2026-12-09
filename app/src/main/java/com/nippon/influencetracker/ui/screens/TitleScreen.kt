package com.nippon.influencetracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nippon.influencetracker.ui.theme.BackgroundDarkTeal
import com.nippon.influencetracker.ui.theme.GoldMuted
import com.nippon.influencetracker.ui.theme.GoldPrimary
import com.nippon.influencetracker.ui.theme.SurfaceDarkTeal

@Composable
fun TitleScreen(
    hasActiveGame: Boolean,
    onStartClick: () -> Unit,
    onContinueClick: () -> Unit,
    onConfirmNewGame: () -> Unit
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val mainTitleText = "NIPPON"
    val subTitleText = "REGIONAL INFLUENCE TRACKER"

    val mainTitleStyle = TextStyle(
        color = GoldPrimary,
        fontSize = 68.sp,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        letterSpacing = 6.sp
    )

    val baseSubStyle = TextStyle(
        color = GoldPrimary,
        fontSize = 11.5.sp,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp
    )

    // Compute exact letterSpacing so "REGIONAL INFLUENCE TRACKER" matches the width of "NIPPON"
    val matchedSubStyle = remember(mainTitleStyle, baseSubStyle, density) {
        val mainWidth = textMeasurer.measure(mainTitleText, mainTitleStyle).size.width
        val subWidth = textMeasurer.measure(subTitleText, baseSubStyle).size.width
        val gaps = (subTitleText.length - 1).coerceAtLeast(1)
        val extraPx = (mainWidth - subWidth).coerceAtLeast(0).toFloat() / gaps
        val extraSp = with(density) { extraPx.toSp() }
        baseSubStyle.copy(letterSpacing = extraSp)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDarkTeal)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = mainTitleText,
                style = mainTitleStyle,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subTitleText,
                style = matchedSubStyle,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(44.dp))

            if (!hasActiveGame) {
                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = BackgroundDarkTeal
                    ),
                    modifier = Modifier
                        .widthIn(min = 230.dp)
                        .height(52.dp)
                ) {
                    Text(
                        text = "START A NEW GAME",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onContinueClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = BackgroundDarkTeal
                        ),
                        modifier = Modifier
                            .widthIn(min = 190.dp)
                            .height(52.dp)
                    ) {
                        Text(
                            text = "CONTINUE",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }

                    OutlinedButton(
                        onClick = { showConfirmDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GoldPrimary.copy(alpha = 0.92f),
                            contentColor = BackgroundDarkTeal
                        ),
                        modifier = Modifier
                            .widthIn(min = 210.dp)
                            .height(52.dp)
                    ) {
                        Text(
                            text = "START A NEW GAME",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }
        }

        Text(
            text = "This is a fan made app.\nAll rights to Nippon: Zaibatsu belong to their respective owners.",
            color = GoldMuted.copy(alpha = 0.75f),
            fontSize = 11.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showConfirmDialog) {
        Dialog(onDismissRequest = { showConfirmDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceDarkTeal,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(min = 280.dp, max = 380.dp)
                        .padding(horizontal = 28.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Start a New Game?",
                        color = GoldPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "This will clear the current game,\nare you sure?",
                        color = GoldPrimary.copy(alpha = 0.9f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showConfirmDialog = false },
                            colors = ButtonDefaults.textButtonColors(contentColor = GoldPrimary)
                        ) {
                            Text("Cancel", fontSize = 15.sp)
                        }
                        Button(
                            onClick = {
                                showConfirmDialog = false
                                onConfirmNewGame()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = BackgroundDarkTeal
                            )
                        ) {
                            Text("Yes", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
