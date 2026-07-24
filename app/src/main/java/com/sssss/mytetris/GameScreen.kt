package com.sssss.mytetris

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val gameState by viewModel.gameState.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity
    val adManager = remember { AdManager(context) }

    LaunchedEffect(Unit) {
        viewModel.onLevelUpCallback = {
            activity?.let {
                adManager.showInterstitial(it) {
                    // Ad closed, resume if necessary
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Score: ${gameState.score}", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text("Lvl: ${gameState.level}", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text("Tokens: ${gameState.powerUpTokens}", color = Color.Yellow, style = MaterialTheme.typography.titleMedium)
        }

        if (gameState.isGameOver) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("GAME OVER", color = Color.Red, style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.startGame() }) {
                        Text("Restart")
                    }
                }
            }
        } else if (gameState.currentPiece == null) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Button(onClick = { viewModel.startGame() }) {
                    Text("Start Game")
                }
            }
        } else {
            // Game Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(0.5f)
                    .background(Color(0xFF1E1E1E))
                    .padding(2.dp)
            ) {
                val grid = viewModel.engine.getRenderGrid()
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellWidth = size.width / GameConstants.COLS
                    val cellHeight = size.height / GameConstants.ROWS

                    // Draw grid lines
                    for (i in 0..GameConstants.COLS) {
                        drawLine(Color.DarkGray, Offset(i * cellWidth, 0f), Offset(i * cellWidth, size.height), strokeWidth = 0.5f)
                    }
                    for (i in 0..GameConstants.ROWS) {
                        drawLine(Color.DarkGray, Offset(0f, i * cellHeight), Offset(size.width, i * cellHeight), strokeWidth = 0.5f)
                    }

                    // Draw Blocks
                    for (r in 0 until GameConstants.ROWS) {
                        for (c in 0 until GameConstants.COLS) {
                            val colorCode = grid[r][c]
                            if (colorCode != 0) {
                                val color = getColorForCode(colorCode)
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(c * cellWidth, r * cellHeight),
                                    size = Size(cellWidth, cellHeight),
                                    cornerRadius = CornerRadius(1f, 1f)
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.3f),
                                    topLeft = Offset((c * cellWidth) + 0.5f, (r * cellHeight) + 0.5f),
                                    size = Size(cellWidth - 1f, cellHeight - 1f),
                                    style = Stroke(width = 0.5f),
                                    cornerRadius = CornerRadius(1f, 1f)
                                )
                            }
                        }
                    }
                }
            }

            // Controls & Power Ups
            Column(modifier = Modifier.padding(8.dp)) {
                // Power Ups
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = { viewModel.useClearBottomRow() }, enabled = gameState.powerUpTokens > 0) {
                        Text("Clear Row")
                    }
                    Button(onClick = { viewModel.useTimeFreeze() }, enabled = gameState.powerUpTokens > 0) {
                        Text("Freeze")
                    }
                    Button(onClick = { viewModel.useShapeShifter() }, enabled = gameState.powerUpTokens > 0) {
                        Text("Shift")
                    }
                    Button(onClick = {
                        activity?.let {
                            adManager.showRewardedAd(it) {
                                viewModel.rewardUser()
                            }
                        }
                    }) {
                        Text("+ Token (Ad)")
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                // Movement
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = { viewModel.moveLeft() }) { Text("←") }
                    Button(onClick = { viewModel.rotate() }) { Text("↻") }
                    Button(onClick = { viewModel.hardDrop() }) { Text("⇓") }
                    Button(onClick = { viewModel.moveRight() }) { Text("→") }
                }
            }
        }

        // Banner Ad Container
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                AdView(ctx).apply {
                    setAdSize(AdSize.BANNER)
                    // Test Banner Ad ID
                    adUnitId = "ca-app-pub-3940256099942544/6300978111"
                    loadAd(AdRequest.Builder().build())
                }
            }
        )
    }
}

fun getColorForCode(code: Int): Color {
    return when (code) {
        1 -> Color(0xFF00FFFF) // I - Cyan
        2 -> Color(0xFF0000FF) // J - Blue
        3 -> Color(0xFFFFA500) // L - Orange
        4 -> Color(0xFFFFFF00) // O - Yellow
        5 -> Color(0xFF00FF00) // S - Green
        6 -> Color(0xFF800080) // T - Purple
        7 -> Color(0xFFFF0000) // Z - Red
        else -> Color.Transparent
    }
}
