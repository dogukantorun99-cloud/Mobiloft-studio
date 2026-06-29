package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val currentLevel: Int = 1,
    val highScore: Int = 0,
    val coins: Int = 100, // Starts with some free coins for a welcoming feel
    val totalWins: Int = 0,
    val totalFails: Int = 0,
    val consecutiveWins: Int = 0,
    val consecutiveFails: Int = 0,
    val adaptiveDifficultyMultiplier: Double = 1.0,
    val purchasedNoAds: Boolean = false,
    val purchasedVip: Boolean = false,
    val purchasedDoubleBoost: Boolean = false,
    val selectedSkin: String = "Default",
    val unlockedSkins: String = "Default",
    val loginDays: Int = 1,
    val gamesPlayed: Int = 0,
    val lastLoginTime: Long = System.currentTimeMillis()
)
