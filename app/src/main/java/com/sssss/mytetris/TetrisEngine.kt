package com.sssss.mytetris

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class TetrisEngine {
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var currentRotation = 0

    fun startGame() {
        _gameState.update {
            GameState(
                currentPiece = getRandomPiece(),
                currentPosition = Pair(GameConstants.SPAWN_ROW, GameConstants.SPAWN_COL),
            )
        }
        currentRotation = 0
    }

    fun tick() {
        val state = _gameState.value
        if (state.isGameOver) return

        if (canMove(state.currentPiece, state.currentPosition.first + 1, state.currentPosition.second, currentRotation)) {
            _gameState.update { it.copy(currentPosition = Pair(it.currentPosition.first + 1, it.currentPosition.second)) }
        } else {
            lockPiece()
        }
    }

    fun moveLeft() {
        val state = _gameState.value
        if (state.isGameOver) return
        if (canMove(state.currentPiece, state.currentPosition.first, state.currentPosition.second - 1, currentRotation)) {
            _gameState.update { it.copy(currentPosition = Pair(it.currentPosition.first, it.currentPosition.second - 1)) }
        }
    }

    fun moveRight() {
        val state = _gameState.value
        if (state.isGameOver) return
        if (canMove(state.currentPiece, state.currentPosition.first, state.currentPosition.second + 1, currentRotation)) {
            _gameState.update { it.copy(currentPosition = Pair(it.currentPosition.first, it.currentPosition.second + 1)) }
        }
    }

    fun rotate() {
        val state = _gameState.value
        if ((state.isGameOver) || (state.currentPiece == null)) return
        val nextRotation = (currentRotation + 1) % state.currentPiece.shapes.size
        if (canMove(state.currentPiece, state.currentPosition.first, state.currentPosition.second, nextRotation)) {
            currentRotation = nextRotation
            _gameState.update { it.copy(currentPosition = it.currentPosition.copy()) } 
        }
    }

    fun hardDrop() {
        val state = _gameState.value
        if (state.isGameOver) return
        var dropDistance = 0
        while (canMove(state.currentPiece, state.currentPosition.first + dropDistance + 1, state.currentPosition.second, currentRotation)) {
            dropDistance++
        }
        _gameState.update { it.copy(currentPosition = Pair(it.currentPosition.first + dropDistance, it.currentPosition.second)) }
        lockPiece()
    }

    private fun lockPiece() {
        val state = _gameState.value
        val piece = state.currentPiece ?: return
        val shape = piece.shapes[currentRotation]
        val newGrid = state.grid.map { it.toMutableList() }.toMutableList()
        val (row, col) = state.currentPosition

        for (r in shape.indices) {
            for (c in shape[r].indices) {
                if (shape[r][c] != 0) {
                    if (row + r < 0) {
                        _gameState.update { it.copy(isGameOver = true) }
                        return
                    }
                    newGrid[row + r][col + c] = piece.colorCode
                }
            }
        }

        var linesCleared = 0
        val finalGrid = mutableListOf<List<Int>>()
        for (r in newGrid.indices) {
            if (newGrid[r].all { it != 0 }) {
                linesCleared++
            } else {
                finalGrid.add(newGrid[r])
            }
        }
        
        while (finalGrid.size < GameConstants.ROWS) {
            finalGrid.add(0, List(GameConstants.COLS) { 0 })
        }

        val newLinesTotal = state.linesCleared + linesCleared
        val newLevel = (newLinesTotal / 10) + 1

        currentRotation = 0
        _gameState.update {
            it.copy(
                grid = finalGrid,
                currentPiece = getRandomPiece(),
                currentPosition = Pair(GameConstants.SPAWN_ROW, GameConstants.SPAWN_COL),
                score = it.score + (linesCleared * 100 * it.level),
                linesCleared = newLinesTotal,
                level = newLevel
            )
        }
        
        // Check game over on spawn
        if (!canMove(_gameState.value.currentPiece, _gameState.value.currentPosition.first, _gameState.value.currentPosition.second, currentRotation)) {
            _gameState.update { it.copy(isGameOver = true) }
        }
    }

    private fun canMove(piece: Tetromino?, targetRow: Int, targetCol: Int, rotation: Int): Boolean {
        if (piece == null) return false
        val shape = piece.shapes[rotation]
        val state = _gameState.value

        for (r in shape.indices) {
            for (c in shape[r].indices) {
                if (shape[r][c] != 0) {
                    val newRow = targetRow + r
                    val newCol = targetCol + c
                    if (newCol !in 0 until GameConstants.COLS || newRow >= GameConstants.ROWS) return false
                    if (newRow >= 0 && state.grid[newRow][newCol] != 0) return false
                }
            }
        }
        return true
    }

    private fun getRandomPiece(): Tetromino {
        return Tetromino.entries[Random.nextInt(Tetromino.entries.size)]
    }

    // Power Ups
    fun clearBottomRow() {
        val state = _gameState.value
        val newGrid = state.grid.toMutableList()
        newGrid.removeAt(GameConstants.ROWS - 1)
        newGrid.add(0, List(GameConstants.COLS) { 0 })
        _gameState.update { it.copy(grid = newGrid) }
    }

    fun shapeShift() {
        currentRotation = 0
        _gameState.update { 
            it.copy(currentPiece = if (Random.nextBoolean()) Tetromino.I else Tetromino.O) 
        }
    }
    
    fun setTimeFreeze(active: Boolean) {
        _gameState.update { it.copy(timeFreezeActive = active) }
    }
    
    fun addTokens(count: Int) {
        _gameState.update { it.copy(powerUpTokens = it.powerUpTokens + count) }
    }
    
    fun useToken(): Boolean {
        if (_gameState.value.powerUpTokens > 0) {
            _gameState.update { it.copy(powerUpTokens = it.powerUpTokens - 1) }
            return true
        }
        return false
    }
    
    fun getRenderGrid(): List<List<Int>> {
        val state = _gameState.value
        val renderGrid = state.grid.map { it.toMutableList() }.toMutableList()
        val piece = state.currentPiece
        if (piece != null) {
            val shape = piece.shapes[currentRotation]
            val (row, col) = state.currentPosition
            for (r in shape.indices) {
                for (c in shape[r].indices) {
                    if (shape[r][c] != 0) {
                        if (row + r in 0 until GameConstants.ROWS && col + c in 0 until GameConstants.COLS) {
                            renderGrid[row + r][col + c] = piece.colorCode
                        }
                    }
                }
            }
        }
        return renderGrid
    }
}
