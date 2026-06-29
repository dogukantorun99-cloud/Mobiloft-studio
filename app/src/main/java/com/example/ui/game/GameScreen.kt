package com.example.ui.game

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun GameScreen(
    gameState: GameUIState,
    selectedSkin: String,
    viewModel: GameViewModel,
    onQuit: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "flicker")
    val warningAlpha by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "warningAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // 1. Interactive Game Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_canvas")
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        // Move player based on drag delta relative to width
                        viewModel.movePlayer(dragAmount.x / size.width)
                    }
                }
        ) {
            val width = size.width
            val height = size.height

            // A. Draw Stars Background
            gameState.stars.forEach { star ->
                drawCircle(
                    color = Color.White,
                    radius = star.size,
                    center = Offset(star.x * width, star.y * height),
                    alpha = star.alpha
                )
            }

            // B. Draw Time Warp subtle overlay if active
            if (gameState.timeWarpActive) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, NeonPurple.copy(alpha = 0.25f)),
                        center = Offset(width / 2, height / 2)
                    ),
                    size = size
                )
            }

            // C. Draw Powerups
            gameState.powerups.forEach { pw ->
                val px = pw.x * width
                val py = pw.y * height
                val radius = pw.radius * width
                
                when (pw.type) {
                    "Coin" -> {
                        drawCircle(
                            color = NeonGold,
                            radius = radius,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = radius * 0.5f,
                            center = Offset(px, py),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    "Shield" -> {
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.3f),
                            radius = radius,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = NeonCyan,
                            radius = radius,
                            center = Offset(px, py),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    "Magnet" -> {
                        // Draw red horseshoe shape
                        drawCircle(
                            color = Color.Red,
                            radius = radius,
                            center = Offset(px, py),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = radius * 0.5f,
                            center = Offset(px, py)
                        )
                    }
                    "TimeWarp" -> {
                        drawCircle(
                            color = NeonPurple,
                            radius = radius,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = NeonCyan,
                            radius = radius * 0.7f,
                            center = Offset(px, py),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }

            // D. Draw Obstacles
            gameState.obstacles.forEach { obs ->
                val ox = obs.x * width
                val oy = obs.y * height
                val radius = obs.radius * width

                rotate(degrees = obs.rotation, pivot = Offset(ox, oy)) {
                    when (obs.type) {
                        "LaserWall" -> {
                            // Draws a wide warning red glowing beam half the screen wide
                            drawRect(
                                color = WarningRed.copy(alpha = 0.4f),
                                topLeft = Offset(ox - radius * 2, oy - 10.dp.toPx()),
                                size = Size(radius * 4, 20.dp.toPx())
                            )
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(ox - radius * 2, oy - 2.dp.toPx()),
                                size = Size(radius * 4, 4.dp.toPx())
                            )
                        }
                        "Satellite" -> {
                            // Draw central pod
                            drawRect(
                                color = Color.LightGray,
                                topLeft = Offset(ox - radius * 0.5f, oy - radius * 0.5f),
                                size = Size(radius, radius)
                            )
                            // Draw side solar panels
                            drawRect(
                                color = NeonCyan,
                                topLeft = Offset(ox - radius * 1.3f, oy - radius * 0.2f),
                                size = Size(radius * 0.7f, radius * 0.4f)
                            )
                            drawRect(
                                color = NeonCyan,
                                topLeft = Offset(ox + radius * 0.6f, oy - radius * 0.2f),
                                size = Size(radius * 0.7f, radius * 0.4f)
                            )
                        }
                        "CosmicMine" -> {
                            drawCircle(
                                color = NeonPink,
                                radius = radius,
                                center = Offset(ox, oy)
                            )
                            // Draw spiky lines
                            for (i in 0..7) {
                                val angle = i * PI / 4
                                val endX = ox + cos(angle).toFloat() * radius * 1.4f
                                val endY = oy + sin(angle).toFloat() * radius * 1.4f
                                drawLine(
                                    color = WarningRed,
                                    start = Offset(ox, oy),
                                    end = Offset(endX, endY),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                        else -> { // Default Meteor
                            // Draw rock structure with irregular lines
                            drawCircle(
                                color = Color(0xFF5A4E46),
                                radius = radius,
                                center = Offset(ox, oy)
                            )
                            drawCircle(
                                color = Color(0xFF38312C),
                                radius = radius * 0.7f,
                                center = Offset(ox, oy)
                            )
                        }
                    }
                }
            }

            // E. Draw Player based on chosen skin
            val px = gameState.playerX * width
            val py = 0.85f * height
            val pRadius = gameState.playerRadius * width

            when (selectedSkin) {
                "Cosmic Glow" -> {
                    // Renders beautiful gradient halo ship
                    drawCircle(
                        color = NeonPink.copy(alpha = 0.4f),
                        radius = pRadius * 1.5f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = NeonPurple,
                        radius = pRadius,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = NeonCyan,
                        radius = pRadius * 0.4f,
                        center = Offset(px, py)
                    )
                }
                "Chrono Gold" -> {
                    val path = Path().apply {
                        moveTo(px, py - pRadius)
                        lineTo(px - pRadius * 1.1f, py + pRadius)
                        lineTo(px, py + pRadius * 0.5f)
                        lineTo(px + pRadius * 1.1f, py + pRadius)
                        close()
                    }
                    drawPath(path = path, color = NeonGold)
                    drawCircle(
                        color = Color.White,
                        radius = pRadius * 0.3f,
                        center = Offset(px, py + pRadius * 0.1f)
                    )
                }
                "VIP Quantum" -> {
                    val path = Path().apply {
                        moveTo(px, py - pRadius * 1.3f)
                        lineTo(px - pRadius, py)
                        lineTo(px, py + pRadius * 1.3f)
                        lineTo(px + pRadius, py)
                        close()
                    }
                    drawPath(path = path, color = NeonPurple)
                    drawCircle(
                        color = NeonCyan,
                        radius = pRadius * 0.5f,
                        center = Offset(px, py),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                else -> { // Default Cyan Starfighter
                    val path = Path().apply {
                        moveTo(px, py - pRadius)
                        lineTo(px - pRadius, py + pRadius)
                        lineTo(px, py + pRadius * 0.4f)
                        lineTo(px + pRadius, py + pRadius)
                        close()
                    }
                    drawPath(path = path, color = NeonCyan)
                }
            }

            // F. Draw Active Shield Halo
            if (gameState.shieldActive) {
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.3f),
                    radius = pRadius * 1.4f,
                    center = Offset(px, py)
                )
                drawCircle(
                    color = NeonCyan,
                    radius = pRadius * 1.4f,
                    center = Offset(px, py),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // G. Draw Magnet range indicators
            if (gameState.magnetActive) {
                drawCircle(
                    color = NeonGreen.copy(alpha = 0.15f),
                    radius = pRadius * 4f,
                    center = Offset(px, py),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // H. Draw Particles explosion sparks
            gameState.particles.forEach { p ->
                drawCircle(
                    color = p.color,
                    radius = p.size,
                    center = Offset(p.x * width, p.y * height),
                    alpha = p.alpha
                )
            }
        }

        // 2. HUD Dashboard Overlay (Top status bars)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 45.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.pauseGame() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "Pause", tint = NeonCyan)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "SCORE: ${gameState.score}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "🪙 ${gameState.coinsEarned}",
                        color = NeonGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Level Survive Progress Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "SECTOR PROGRESS",
                    color = NeonCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 8.dp)
                )
                LinearProgressIndicator(
                    progress = { gameState.levelProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = NeonCyan,
                    trackColor = Color.DarkGray
                )
            }
        }

        // 3. Chaos Event Warning overlay (Flickering banner)
        if (gameState.chaosWarningActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .background(WarningRed.copy(alpha = warningAlpha))
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "⚠️ WARNING: SPACE CHAOS DETECTED!",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Anomalies forming in local space-time continuum",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 4. Active Chaos Event State Panel
        if (gameState.activeChaosEvent != null) {
            val event = gameState.activeChaosEvent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 115.dp, start = 20.dp, end = 20.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(event.color.copy(alpha = 0.2f))
                    .border(1.dp, event.color, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "CHAOS ACTIVE: ${event.label}",
                        color = event.color,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = event.description,
                        color = Color.White,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 5. Game Over Screen Overlay
        if (gameState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "SYSTEM OFF-LINE",
                        color = WarningRed,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your spaceship crashed into cosmic space debris.",
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "SURVIVED DEPTH: ${gameState.score}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "COINS SALVAGED: 🪙 ${gameState.coinsEarned}",
                        color = NeonGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Button(
                        onClick = { viewModel.startGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("restart_button")
                    ) {
                        Text("DEAL AGAIN (RESTART)", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onQuit,
                        border = BorderStroke(1.dp, Color.LightGray),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quit_button")
                    ) {
                        Text("RETURN TO DOCK", color = Color.LightGray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 6. Level Completed Screen Overlay
        if (gameState.isLevelCompleted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "SECTOR SECURED",
                        color = NeonGreen,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You successfully navigated through the wavy chaos spike!",
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "FINAL SCORE: ${gameState.score}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "COINS EARNED: 🪙 ${gameState.coinsEarned}",
                        color = NeonGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Button(
                        onClick = { viewModel.startGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("next_sector_button")
                    ) {
                        Text("ENTER NEXT SURVIVAL SECTOR", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onQuit,
                        border = BorderStroke(1.dp, Color.LightGray),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("level_success_quit_button")
                    ) {
                        Text("RETURN TO DOCK", color = Color.LightGray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 7. Pause Screen Overlay
        if (gameState.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "SYSTEM PAUSED",
                        color = NeonCyan,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.resumeGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("resume_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RESUME SECTOR RUN", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onQuit,
                        border = BorderStroke(1.dp, WarningRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pause_quit_button")
                    ) {
                        Text("ABANDON RUN (QUIT)", color = WarningRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
