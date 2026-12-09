package com.nippon.influencetracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NipponColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = BackgroundDarkTeal,
    secondary = OverseasTeal,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = BackgroundDarkTeal,
    onBackground = GoldPrimary,
    surface = SurfaceDarkTeal,
    onSurface = GoldPrimary
)

@Composable
fun NipponInfluenceTrackerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NipponColorScheme,
        content = content
    )
}
