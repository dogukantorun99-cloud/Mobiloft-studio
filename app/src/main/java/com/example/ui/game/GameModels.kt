package com.example.ui.game

import androidx.compose.ui.graphics.Color

enum class ChaosEvent(val label: String, val description: String, val color: Color) {
    INVERTED_CONTROLS("REVERSED GRAVITY", "Left is right, right is left! Steer carefully!", Color(0xFFFF3B30)),
    HYPER_SPEED("HYPER SPEED", "2x falling speed! But double score gains!", Color(0xFFFFD60A)),
    OBSTACLE_WALL("OBSTACLE WALL", "A tight wave of debris is passing!", Color(0xFFAF52DE))
}

data class Obstacle(
    val id: Long,
    val type: String, // "Meteor", "Satellite", "LaserWall", "CosmicMine"
    val x: Float,
    val y: Float,
    val radius: Float,
    val speedMultiplier: Float,
    val rotation: Float = 0f,
    val rotationSpeed: Float = 0f
)

data class Powerup(
    val id: Long,
    val type: String, // "Coin", "Shield", "Magnet", "TimeWarp"
    val x: Float,
    val y: Float,
    val radius: Float,
    val pulseScale: Float = 1f
)

data class Star(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val alpha: Float = 0.8f
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val alpha: Float,
    val life: Int,
    val maxLife: Int
)
