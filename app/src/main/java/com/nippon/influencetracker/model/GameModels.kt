package com.nippon.influencetracker.model

import androidx.compose.ui.graphics.Color
import com.nippon.influencetracker.ui.theme.OverseasTeal
import com.nippon.influencetracker.ui.theme.PlayerGreen
import com.nippon.influencetracker.ui.theme.PlayerOrange
import com.nippon.influencetracker.ui.theme.PlayerPink
import com.nippon.influencetracker.ui.theme.PlayerPurple

enum class PlayerColor(
    val id: String,
    val label: String,
    val color: Color,
    val contentColor: Color
) {
    PURPLE("PURPLE", "Purple", PlayerPurple, Color.White),
    GREEN("GREEN", "Green", PlayerGreen, Color.White),
    ORANGE("ORANGE", "Orange", PlayerOrange, Color.White),
    PINK("PINK", "Pink", PlayerPink, Color.White);

    companion object {
        fun fromId(id: String): PlayerColor? = entries.find { it.id == id }
    }
}

data class FactionInfo(
    val id: String,
    val label: String,
    val color: Color,
    val contentColor: Color,
    val isOverseas: Boolean
) {
    companion object {
        const val OVERSEAS_ID = "OVERSEAS"

        val OVERSEAS = FactionInfo(
            id = OVERSEAS_ID,
            label = "Overseas",
            color = OverseasTeal,
            contentColor = Color.White,
            isOverseas = true
        )

        fun fromId(id: String): FactionInfo? {
            if (id == OVERSEAS_ID) return OVERSEAS
            return PlayerColor.fromId(id)?.let {
                FactionInfo(
                    id = it.id,
                    label = it.label,
                    color = it.color,
                    contentColor = it.contentColor,
                    isOverseas = false
                )
            }
        }
    }
}

data class RegionState(
    val regionIndex: Int,
    val scores: Map<String, Int> = emptyMap(),
    val order: List<String> = emptyList(),
    val lastModifiedMs: Long = 0L
)

data class GameState(
    val hasActiveGame: Boolean = false,
    val selectedColors: List<PlayerColor> = emptyList(),
    val regions: List<RegionState> = emptyList()
)

enum class AppScreen {
    SPLASH,
    TITLE,
    SETUP,
    TRACKER
}
