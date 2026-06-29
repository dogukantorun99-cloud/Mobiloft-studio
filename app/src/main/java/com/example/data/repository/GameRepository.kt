package com.example.data.repository

import com.example.data.database.PurchaseRecord
import com.example.data.database.PurchaseRecordDao
import com.example.data.database.UserStats
import com.example.data.database.UserStatsDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class GameRepository(
    private val userStatsDao: UserStatsDao,
    private val purchaseRecordDao: PurchaseRecordDao
) {
    val userStatsFlow: Flow<UserStats?> = userStatsDao.getUserStatsFlow()
    val allPurchasesFlow: Flow<List<PurchaseRecord>> = purchaseRecordDao.getAllPurchases()

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        val existing = userStatsDao.getUserStats()
        if (existing == null) {
            userStatsDao.insertUserStats(UserStats())
        }
    }

    suspend fun getUserStats(): UserStats? = withContext(Dispatchers.IO) {
        userStatsDao.getUserStats()
    }

    suspend fun recordLevelSuccess(levelCompleted: Int, finalScore: Int, coinsEarned: Int) = withContext(Dispatchers.IO) {
        val current = userStatsDao.getUserStats() ?: UserStats()
        val nextLevel = levelCompleted + 1
        val newCoins = current.coins + coinsEarned
        val newWins = current.totalWins + 1
        val newConsecWins = current.consecutiveWins + 1
        
        // Adaptive AI logic
        // Rule: Target 70-80% win rate.
        val totalGames = newWins + current.totalFails
        val winRate = newWins.toDouble() / totalGames.toDouble()
        
        var currentMultiplier = current.adaptiveDifficultyMultiplier
        if (winRate > 0.8 || newConsecWins >= 3) {
            // Player is winning too easily, spike difficulty
            currentMultiplier = (currentMultiplier + 0.15).coerceAtMost(2.5)
        } else if (winRate < 0.7) {
            // Player is struggling, soften difficulty
            currentMultiplier = (currentMultiplier - 0.05).coerceAtLeast(0.5)
        }
        
        val updatedStats = current.copy(
            currentLevel = nextLevel,
            highScore = maxOf(current.highScore, finalScore),
            coins = newCoins,
            totalWins = newWins,
            consecutiveWins = newConsecWins,
            consecutiveFails = 0, // Reset failures on success
            adaptiveDifficultyMultiplier = currentMultiplier,
            gamesPlayed = current.gamesPlayed + 1
        )
        userStatsDao.updateUserStats(updatedStats)
    }

    suspend fun recordLevelFailure() = withContext(Dispatchers.IO) {
        val current = userStatsDao.getUserStats() ?: UserStats()
        val newFails = current.totalFails + 1
        val newConsecFails = current.consecutiveFails + 1
        
        // Soften difficulty upon failure
        val currentMultiplier = (current.adaptiveDifficultyMultiplier - 0.12).coerceAtLeast(0.5)
        
        val updatedStats = current.copy(
            totalFails = newFails,
            consecutiveWins = 0, // Reset wins on fail
            consecutiveFails = newConsecFails,
            adaptiveDifficultyMultiplier = currentMultiplier,
            gamesPlayed = current.gamesPlayed + 1
        )
        userStatsDao.updateUserStats(updatedStats)
    }

    suspend fun purchaseIAP(packageName: String, price: String, coinsReward: Int, perksAction: (UserStats) -> UserStats) = withContext(Dispatchers.IO) {
        val current = userStatsDao.getUserStats() ?: UserStats()
        
        // Add purchase history record
        val record = PurchaseRecord(packageName = packageName, price = price)
        purchaseRecordDao.insertPurchase(record)
        
        // Apply coin rewards & perks
        val withCoins = current.copy(coins = current.coins + coinsReward)
        val finalStats = perksAction(withCoins)
        userStatsDao.updateUserStats(finalStats)
    }

    suspend fun buySkin(skinName: String, cost: Int) = withContext(Dispatchers.IO) {
        val current = userStatsDao.getUserStats() ?: UserStats()
        if (current.coins >= cost) {
            val unlockedList = current.unlockedSkins.split(",").toMutableSet()
            unlockedList.add(skinName)
            val updated = current.copy(
                coins = current.coins - cost,
                unlockedSkins = unlockedList.joinToString(","),
                selectedSkin = skinName
            )
            userStatsDao.updateUserStats(updated)
            true
        } else {
            false
        }
    }

    suspend fun selectSkin(skinName: String) = withContext(Dispatchers.IO) {
        val current = userStatsDao.getUserStats() ?: UserStats()
        val unlockedList = current.unlockedSkins.split(",")
        if (unlockedList.contains(skinName)) {
            val updated = current.copy(selectedSkin = skinName)
            userStatsDao.updateUserStats(updated)
        }
    }

    suspend fun incrementLoginDays() = withContext(Dispatchers.IO) {
        val current = userStatsDao.getUserStats() ?: UserStats()
        val now = System.currentTimeMillis()
        val diff = now - current.lastLoginTime
        // Simulating login increment if last login was over a certain time or just force increment for testing/interactivity
        // Let's allow manual/simulated day increment in the game dashboard so the user can easily test the Day 3 / Day 7 dynamic offers!
        val updated = current.copy(
            loginDays = current.loginDays + 1,
            lastLoginTime = now
        )
        userStatsDao.updateUserStats(updated)
    }

    suspend fun addCoins(amount: Int) = withContext(Dispatchers.IO) {
        val current = userStatsDao.getUserStats() ?: UserStats()
        val updated = current.copy(coins = current.coins + amount)
        userStatsDao.updateUserStats(updated)
    }
}
