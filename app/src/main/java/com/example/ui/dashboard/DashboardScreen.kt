package com.example.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.UserStats
import com.example.data.database.PurchaseRecord
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    userStats: UserStats,
    purchaseHistory: List<PurchaseRecord>,
    levelConfigJson: String,
    onStartGame: () -> Unit,
    onSimulateDay: () -> Unit,
    onNavigateToStore: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // App Title Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(NeonPurple, NeonPink)))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "NEORUNNER AI",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Procedural Endless Adaptive Runner",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = NeonCyan
                    )
                }
            }
        }

        // Stats Quick Grid
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PILOT BIOMETRICS",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatItem(label = "CURRENT LEVEL", value = "${userStats.currentLevel}", modifier = Modifier.weight(1f))
                        StatItem(label = "HIGH SCORE", value = "${userStats.highScore}", modifier = Modifier.weight(1f))
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatItem(label = "COIN BALANCE", value = "🪙 ${userStats.coins}", valueColor = NeonGold, modifier = Modifier.weight(1f))
                        StatItem(label = "SIMULATED DAYS", value = "${userStats.loginDays} Days", modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Adaptive AI Balance Engine Analysis Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🧠 AI ADAPTIVE DESK",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("ACTIVE", color = NeonGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val totalGames = userStats.totalWins + userStats.totalFails
                    val winRatePercent = if (totalGames > 0) {
                        (userStats.totalWins.toDouble() / totalGames.toDouble() * 100).toInt()
                    } else 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Calculated Win Rate", color = Color.Gray, fontSize = 11.sp)
                            Text("$winRatePercent%", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Target: 70-80%", color = NeonGreen, fontSize = 9.sp)
                        }
                        
                        Column(horizontalAlignment = Alignment.End) {
                            Text("AI Speed Multiplier", color = Color.Gray, fontSize = 11.sp)
                            Text("${String.format("%.2f", userStats.adaptiveDifficultyMultiplier)}x", color = NeonPink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (winRatePercent > 80) "Aggressive scaling" else if (winRatePercent < 70) "Slowing/Recovery active" else "Nominal state",
                                color = Color.Gray,
                                fontSize = 9.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Streak tracking
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Consecutive Successes: ${userStats.consecutiveWins}",
                            color = if (userStats.consecutiveWins > 0) NeonGreen else Color.LightGray,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "Consecutive Fails: ${userStats.consecutiveFails}",
                            color = if (userStats.consecutiveFails > 0) WarningRed else Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // JSON Config Panel representing procedural parameters
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF07050A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = "JSON", tint = NeonCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PROCEDURAL LEVEL CONFIG (JSON)", color = Color.LightGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = levelConfigJson,
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Action Buttons: Launch Game & Simulate Login Day
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStartGame,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("launch_game_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("LAUNCH SURVIVAL SECTOR", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSimulateDay,
                        border = BorderStroke(1.dp, NeonPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("simulate_day_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = NeonPurple)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SIMULATE 1 DAY", color = NeonPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onNavigateToStore,
                        border = BorderStroke(1.dp, NeonPink),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dashboard_store_button")
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = NeonPink)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("HYPERSTORE", color = NeonPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Simulation transaction logs title
        if (purchaseHistory.isNotEmpty()) {
            item {
                Text(
                    text = "TRANSACTION REGISTRY (SQLITE)",
                    color = NeonCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(purchaseHistory.take(4)) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkCard)
                        .border(1.dp, Color.DarkGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(item.packageName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Status: ${item.status}", color = NeonGreen, fontSize = 9.sp)
                    }
                    Text(item.price, color = NeonGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, valueColor: Color = Color.White, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = valueColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
