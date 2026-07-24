package com.sssss.mytetris

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {
    val engine = TetrisEngine()
    val gameState: StateFlow<GameState> = engine.gameState
    
    private var gameLoopJob: Job? = null
    
    var onLevelUpCallback: (() -> Unit)? = null

    fun startGame() {
        engine.startGame()
        startGameLoop()
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var previousLevel = gameState.value.level
            while (!gameState.value.isGameOver) {
                val currentLevel = gameState.value.level
                if (currentLevel > previousLevel) {
                    onLevelUpCallback?.invoke()
                    previousLevel = currentLevel
                }
                
                engine.tick()
                val baseDelay = kotlin.math.max(100L, 1000L - (currentLevel * 50L))
                val finalDelay = if (gameState.value.timeFreezeActive) baseDelay * 2 else baseDelay
                delay(finalDelay)
            }
        }
    }

    fun moveLeft() = engine.moveLeft()
    fun moveRight() = engine.moveRight()
    fun rotate() = engine.rotate()
    fun hardDrop() = engine.hardDrop()

    // Power Ups
    fun useClearBottomRow() {
        if (engine.useToken()) {
            engine.clearBottomRow()
        }
    }

    fun useTimeFreeze() {
        if (engine.useToken()) {
            viewModelScope.launch {
                engine.setTimeFreeze(active = true)
                delay(15000)
                engine.setTimeFreeze(active = false)
            }
        }
    }

    fun useShapeShifter() {
        if (engine.useToken()) {
            engine.shapeShift()
        }
    }
    
    fun rewardUser() {
        engine.addTokens(1)
    }

    override fun onCleared() {
        gameLoopJob?.cancel()
    }
}
