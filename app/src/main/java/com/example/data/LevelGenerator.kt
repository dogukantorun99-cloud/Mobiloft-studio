package com.example.data

import kotlin.math.sin

data class LevelConfig(
    val level: Int,
    val speed: Double,
    val spawnRate: Double, // Spawn interval in seconds
    val obstacles: List<String>,
    val powerups: List<String>,
    val difficultyScore: Double
) {
    fun toJsonString(): String {
        val obsString = obstacles.joinToString(", ") { "\"$it\"" }
        val pwString = powerups.joinToString(", ") { "\"$it\"" }
        return """{
  "level": $level,
  "speed": ${String.format("%.2f", speed)},
  "spawn_rate": ${String.format("%.2f", spawnRate)},
  "obstacles": [$obsString],
  "powerups": [$pwString],
  "difficulty_score": ${String.format("%.2f", difficultyScore)}
}"""
    }
}

object LevelGenerator {
    fun generate(level: Int, adaptiveMultiplier: Double, consecutiveFails: Int): LevelConfig {
        // Base difficulty rises lineary with level
        val baseDifficulty = level * 0.8
        
        // Wavy difficulty spike & valleys: sin wave overlay
        val wave = sin(level.toDouble() * 1.5) * 1.6
        
        // Final combined difficulty score, modified by adaptive AI multiplier
        val calculatedDifficulty = (baseDifficulty + wave).coerceAtLeast(1.0)
        val finalDifficultyScore = calculatedDifficulty * adaptiveMultiplier
        
        // Map difficulty score to speed (obstacles falling speed)
        val speed = (1.0 + finalDifficultyScore * 0.18).coerceIn(1.0, 3.8)
        
        // Map difficulty score to spawn interval in seconds (lower interval = higher density)
        // If consecutive fails are high, we slow down spawn rates to give player breathing room
        val failRelief = consecutiveFails * 0.15
        val spawnRate = (1.8 - finalDifficultyScore * 0.12 + failRelief).coerceIn(0.5, 2.5)
        
        // Determine available obstacles based on difficulty
        val availableObstacles = mutableListOf("Meteor")
        if (finalDifficultyScore >= 3.0) {
            availableObstacles.add("Satellite")
        }
        if (finalDifficultyScore >= 5.0) {
            availableObstacles.add("LaserWall")
        }
        if (finalDifficultyScore >= 7.0) {
            availableObstacles.add("CosmicMine")
        }
        
        // Determine powerups
        // If player is struggling (high fails) or difficulty is very high, spawn more defensive powerups
        val availablePowerups = mutableListOf("Coin")
        if (consecutiveFails > 0 || finalDifficultyScore > 4.0) {
            availablePowerups.add("Shield")
        }
        if (finalDifficultyScore > 2.0) {
            availablePowerups.add("Magnet")
        }
        if (finalDifficultyScore > 5.0 || consecutiveFails > 1) {
            availablePowerups.add("TimeWarp") // Slow down time
        }
        
        return LevelConfig(
            level = level,
            speed = speed,
            spawnRate = spawnRate,
            obstacles = availableObstacles,
            powerups = availablePowerups,
            difficultyScore = finalDifficultyScore
        )
    }
}
