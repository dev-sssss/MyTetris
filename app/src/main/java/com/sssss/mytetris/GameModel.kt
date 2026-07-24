package com.sssss.mytetris

data class GameState(
    val grid: List<List<Int>> = List(GameConstants.ROWS) { List(GameConstants.COLS) { 0 } },
    val currentPiece: Tetromino? = null,
    val currentPosition: Pair<Int, Int> = Pair(GameConstants.SPAWN_ROW, GameConstants.SPAWN_COL), // row, col
    val score: Int = 0,
    val level: Int = 1,
    val linesCleared: Int = 0,
    val isGameOver: Boolean = false,
    val powerUpTokens: Int = 0,
    val timeFreezeActive: Boolean = false,
)
