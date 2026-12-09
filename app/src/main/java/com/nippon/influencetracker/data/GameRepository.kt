package com.nippon.influencetracker.data

import android.content.Context
import com.nippon.influencetracker.model.GameState
import com.nippon.influencetracker.model.PlayerColor
import com.nippon.influencetracker.model.RegionState
import org.json.JSONArray
import org.json.JSONObject

class GameRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveGameState(state: GameState) {
        val root = JSONObject().apply {
            put("hasActiveGame", state.hasActiveGame)
            put("selectedColors", JSONArray().apply {
                state.selectedColors.forEach { put(it.id) }
            })
            put("regions", JSONArray().apply {
                state.regions.forEach { region ->
                    put(JSONObject().apply {
                        put("regionIndex", region.regionIndex)
                        put("scores", JSONObject().apply {
                            region.scores.forEach { (k, v) -> put(k, v) }
                        })
                        put("order", JSONArray().apply {
                            region.order.forEach { put(it) }
                        })
                    })
                }
            })
        }
        prefs.edit().putString(KEY_GAME_STATE, root.toString()).apply()
    }

    fun loadGameState(): GameState {
        val raw = prefs.getString(KEY_GAME_STATE, null) ?: return GameState()
        return try {
            val root = JSONObject(raw)
            val hasActiveGame = root.optBoolean("hasActiveGame", false)

            val colorsArray = root.optJSONArray("selectedColors")
            val selectedColors = mutableListOf<PlayerColor>()
            if (colorsArray != null) {
                for (i in 0 until colorsArray.length()) {
                    PlayerColor.fromId(colorsArray.optString(i))?.let {
                        if (it !in selectedColors) selectedColors.add(it)
                    }
                }
            }

            val regionsArray = root.optJSONArray("regions")
            val regions = mutableListOf<RegionState>()
            if (regionsArray != null) {
                for (i in 0 until regionsArray.length()) {
                    val rObj = regionsArray.optJSONObject(i) ?: continue
                    val idx = rObj.optInt("regionIndex", i)
                    val scoresObj = rObj.optJSONObject("scores")
                    val scores = mutableMapOf<String, Int>()
                    if (scoresObj != null) {
                        val keys = scoresObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            scores[k] = scoresObj.optInt(k, 0).coerceAtLeast(0)
                        }
                    }
                    val orderArray = rObj.optJSONArray("order")
                    val order = mutableListOf<String>()
                    if (orderArray != null) {
                        for (j in 0 until orderArray.length()) {
                            order.add(orderArray.optString(j))
                        }
                    }
                    regions.add(RegionState(regionIndex = idx, scores = scores, order = order))
                }
            }

            GameState(
                hasActiveGame = hasActiveGame && regions.size == 4 && selectedColors.isNotEmpty(),
                selectedColors = selectedColors,
                regions = regions
            )
        } catch (_: Exception) {
            GameState()
        }
    }

    companion object {
        private const val PREFS_NAME = "nippon_influence_tracker_prefs"
        private const val KEY_GAME_STATE = "game_state_json"
    }
}
