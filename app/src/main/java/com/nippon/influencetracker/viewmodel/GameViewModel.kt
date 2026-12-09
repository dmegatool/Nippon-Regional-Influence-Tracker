package com.nippon.influencetracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nippon.influencetracker.data.GameRepository
import com.nippon.influencetracker.model.AppScreen
import com.nippon.influencetracker.model.FactionInfo
import com.nippon.influencetracker.model.GameState
import com.nippon.influencetracker.model.PlayerColor
import com.nippon.influencetracker.model.RegionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)

    private val _gameState = MutableStateFlow(repository.loadGameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    fun onSplashFinished() {
        _currentScreen.value = AppScreen.TITLE
    }

    fun onStartClicked() {
        if (_gameState.value.hasActiveGame) {
            _currentScreen.value = AppScreen.TRACKER
        } else {
            _gameState.update { current ->
                val reset = current.copy(selectedColors = emptyList())
                repository.saveGameState(reset)
                reset
            }
            _currentScreen.value = AppScreen.SETUP
        }
    }

    fun onContinueClicked() {
        if (_gameState.value.hasActiveGame) {
            _currentScreen.value = AppScreen.TRACKER
        }
    }

    fun onStartNewGameConfirmed() {
        _gameState.update { current ->
            val updated = current.copy(
                hasActiveGame = false,
                selectedColors = emptyList(),
                regions = emptyList()
            )
            repository.saveGameState(updated)
            updated
        }
        _currentScreen.value = AppScreen.SETUP
    }

    fun onBackToTitle() {
        _currentScreen.value = AppScreen.TITLE
    }

    fun togglePlayerColor(color: PlayerColor) {
        _gameState.update { current ->
            val mutable = current.selectedColors.toMutableList()
            if (color in mutable) {
                mutable.remove(color)
            } else {
                mutable.add(color)
            }
            val updated = current.copy(selectedColors = mutable)
            repository.saveGameState(updated)
            updated
        }
    }

    fun startTrackingGame() {
        _gameState.update { current ->
            if (current.selectedColors.isEmpty()) return@update current
            val entityIds = current.selectedColors.map { it.id } + FactionInfo.OVERSEAS_ID
            val initialScores = entityIds.associateWith { id ->
                if (id == FactionInfo.OVERSEAS_ID) 12 else 0
            }
            val sortedOrder = entityIds.sortedByDescending { initialScores[it] ?: 0 }
            val regions = (0 until 4).map { index ->
                RegionState(
                    regionIndex = index,
                    scores = initialScores,
                    order = sortedOrder,
                    lastModifiedMs = 0L
                )
            }
            val updated = current.copy(
                hasActiveGame = true,
                regions = regions
            )
            repository.saveGameState(updated)
            updated
        }
        if (_gameState.value.selectedColors.isNotEmpty()) {
            _currentScreen.value = AppScreen.TRACKER
        }
    }

    fun adjustInfluence(regionIndex: Int, entityId: String, delta: Int) {
        _gameState.update { current ->
            val regions = current.regions.toMutableList()
            if (regionIndex !in regions.indices) return@update current
            val region = regions[regionIndex]
            val currentScore = region.scores[entityId] ?: 0
            val newScore = (currentScore + delta).coerceAtLeast(0)
            if (newScore == currentScore && delta < 0) {
                return@update current
            }
            val updatedScores = region.scores.toMutableMap().apply {
                put(entityId, newScore)
            }
            regions[regionIndex] = region.copy(
                scores = updatedScores,
                lastModifiedMs = System.currentTimeMillis()
            )
            val updated = current.copy(regions = regions)
            repository.saveGameState(updated)
            updated
        }
    }

    fun sortRegionDescending(regionIndex: Int) {
        _gameState.update { current ->
            val regions = current.regions.toMutableList()
            if (regionIndex !in regions.indices) return@update current
            val region = regions[regionIndex]
            val sortedOrder = region.order.sortedByDescending { id ->
                region.scores[id] ?: 0
            }
            regions[regionIndex] = region.copy(
                order = sortedOrder,
                lastModifiedMs = 0L
            )
            val updated = current.copy(regions = regions)
            repository.saveGameState(updated)
            updated
        }
    }
}
