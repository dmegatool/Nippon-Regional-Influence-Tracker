package com.nippon.influencetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nippon.influencetracker.ui.theme.GoldPrimary
import com.nippon.influencetracker.ui.theme.TokenDarkTeal

/**
 * Pointy-ended X-shaped influence token (rotated 45-degree cross, no outward arrows)
 * in a darker shade than the background, with a proportionally scaled gold 'N' in the center.
 */
@Composable
fun XTokenLogo(
    size: Dp = 150.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = this.size.minDimension
            val cx = center.x
            val cy = center.y
            val w = s * 0.135f  // half-width of each arm
            val shoulder = s * 0.28f
            val tip = s * 0.39f

            val tokenPath = Path().apply {
                moveTo(cx - w, cy - w)
                // Top arm
                lineTo(cx - w, cy - shoulder)
                lineTo(cx, cy - tip)
                lineTo(cx + w, cy - shoulder)
                lineTo(cx + w, cy - w)
                // Right arm
                lineTo(cx + shoulder, cy - w)
                lineTo(cx + tip, cy)
                lineTo(cx + shoulder, cy + w)
                lineTo(cx + w, cy + w)
                // Bottom arm
                lineTo(cx + w, cy + shoulder)
                lineTo(cx, cy + tip)
                lineTo(cx - w, cy + shoulder)
                lineTo(cx - w, cy + w)
                // Left arm
                lineTo(cx - shoulder, cy + w)
                lineTo(cx - tip, cy)
                lineTo(cx - shoulder, cy - w)
                close()
            }

            rotate(degrees = 45f, pivot = center) {
                drawPath(
                    path = tokenPath,
                    color = TokenDarkTeal
                )
            }
        }

        Text(
            text = "N",
            color = GoldPrimary,
            fontSize = (size.value * 0.25f).sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold
        )
    }
}
