package com.example.ui.game

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LevelConfig
import com.example.data.LevelGenerator
import com.example.data.database.AppDatabase
import com.example.data.database.UserStats
import com.example.data.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class GameUIState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isLevelCompleted: Boolean = false,
    val playerX: Float = 0.5f,
    val playerRadius: Float = 0.05f,
    val score: Int = 0,
    val coinsEarned: Int = 0,
    val levelProgress: Float = 0.0f, // 0.0 to 1.0 (Survive to win)
    val obstacles: List<Obstacle> = emptyList(),
    val powerups: List<Powerup> = emptyList(),
    val stars: List<Star> = emptyList(),
    val particles: List<Particle> = emptyList(),
    
    // Active powerups & durations (ticks or seconds remaining)
    val shieldActive: Boolean = false,
    val magnetActive: Boolean = false,
    val timeWarpActive: Boolean = false,
    
    // Chaos Event States
    val activeChaosEvent: ChaosEvent? = null,
    val chaosWarningActive: Boolean = false,
    val chaosWarningTime: Int = 0, // Tick countdown for warning
    val chaosEventTimeLeft: Int = 0, // Ticks left for event
    
    // Dynamic Offers & Popups
    val activePromoOffer: String? = null, // "REVIVE", "BOOSTER", "NO_ADS", "VIP"
    val promoOfferTimer: Int = 10, // seconds countdown for offer
    val adBannerVisible: Boolean = true // Mock Ad banner if user hasn't purchased "No Ads"
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = GameRepository(database.userStatsDao(), database.purchaseRecordDao())

    // Expose DB User stats reactively
    val userStats: StateFlow<UserStats?> = repository.userStatsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Expose Purchase Records
    val purchases = repository.allPurchasesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _gameState = MutableStateFlow(GameUIState())
    val gameState: StateFlow<GameUIState> = _gameState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var offerCountdownJob: Job? = null
    private var levelConfig: LevelConfig = LevelConfig(1, 1.2, 1.5, listOf("Meteor"), listOf("Coin"), 1.0)
    
    private var lastSpawnTime = 0L
    private var nextObstacleId = 0L
    private var nextPowerupId = 0L

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            // Configure initial stars
            val initialStars = List(40) {
                Star(
                    x = Random.nextFloat(),
                    y = Random.nextFloat(),
                    size = Random.nextFloat() * 4f + 1f,
                    speed = Random.nextFloat() * 0.01f + 0.002f,
                    alpha = Random.nextFloat() * 0.5f + 0.5f
                )
            }
            _gameState.update { it.copy(stars = initialStars) }
            
            // Adjust ad visibility based on purchased status
            userStats.collect { stats ->
                if (stats != null) {
                    _gameState.update { it.copy(adBannerVisible = !stats.purchasedNoAds && !stats.purchasedVip) }
                }
            }
        }
    }

    // Load level settings & start game
    fun startGame() {
        val stats = userStats.value ?: return
        val currentLevel = stats.currentLevel
        val multiplier = stats.adaptiveDifficultyMultiplier
        val fails = stats.consecutiveFails

        // Generate procedural level
        levelConfig = LevelGenerator.generate(currentLevel, multiplier, fails)

        // Reset state for new game
        _gameState.update {
            it.copy(
                isRunning = true,
                isPaused = false,
                isGameOver = false,
                isLevelCompleted = false,
                score = 0,
                coinsEarned = 0,
                levelProgress = 0.0f,
                obstacles = emptyList(),
                powerups = emptyList(),
                particles = emptyList(),
                shieldActive = false,
                magnetActive = false,
                timeWarpActive = false,
                activeChaosEvent = null,
                chaosWarningActive = false,
                activePromoOffer = null
            )
        }

        lastSpawnTime = System.currentTimeMillis()
        startGameLoop()
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                if (_gameState.value.isRunning && !_gameState.value.isPaused) {
                    tickGame()
                }
                delay(16) // ~60 FPS
            }
        }
    }

    private fun tickGame() {
        val currentState = _gameState.value
        val now = System.currentTimeMillis()

        // 1. Progress level
        val timeStep = 0.001f // survived progression speed
        val nextProgress = (currentState.levelProgress + timeStep).coerceAtMost(1.0f)

        if (nextProgress >= 1.0f) {
            completeLevel()
            return
        }

        // 2. Check for mid-level Chaos Event Triggers (e.g., at 35% and 70% progress)
        var triggerChaosWarning = currentState.chaosWarningActive
        var warningTicks = currentState.chaosWarningTime
        var activeEvent = currentState.activeChaosEvent
        var eventTicks = currentState.chaosEventTimeLeft

        if (activeEvent == null && !triggerChaosWarning) {
            // 12% chance to trigger chaos warning at specific progress milestones
            val progressPercent = (nextProgress * 100).toInt()
            if ((progressPercent == 30 || progressPercent == 65) && Random.nextFloat() < 0.15f) {
                triggerChaosWarning = true
                warningTicks = 120 // ~2 seconds of flashing warning (120 ticks * 16ms)
            }
        }

        if (triggerChaosWarning) {
            warningTicks--
            if (warningTicks <= 0) {
                triggerChaosWarning = false
                // Activate a random Chaos Event
                val eventType = ChaosEvent.values().random()
                activeEvent = eventType
                eventTicks = 450 // lasts ~7 seconds (450 * 16ms)
                // Spawn warning particles
                spawnExplosion(currentState.playerX, 0.85f, activeEvent.color, 25)
            }
        }

        if (activeEvent != null) {
            eventTicks--
            if (eventTicks <= 0) {
                activeEvent = null
            }
        }

        // Apply Time Warp or Hyper Speed multiplier
        var speedMod = levelConfig.speed.toFloat()
        if (activeEvent == ChaosEvent.HYPER_SPEED) {
            speedMod *= 2.0f
        } else if (currentState.timeWarpActive) {
            speedMod *= 0.5f // slow motion
        }

        // 3. Move background stars
        val updatedStars = currentState.stars.map { star ->
            val nextY = star.y + star.speed * (speedMod * 0.4f)
            star.copy(y = if (nextY > 1.0f) 0.0f else nextY, x = star.x)
        }

        // 4. Spawn obstacles and powerups
        val currentObstacles = currentState.obstacles.toMutableList()
        val currentPowerups = currentState.powerups.toMutableList()

        val actualSpawnRate = if (currentState.timeWarpActive) levelConfig.spawnRate * 2.0 else levelConfig.spawnRate
        if (now - lastSpawnTime > (actualSpawnRate * 1000)) {
            lastSpawnTime = now
            
            // Generate obstacle
            val obstacleType = levelConfig.obstacles.random()
            val size = when (obstacleType) {
                "LaserWall" -> 0.16f
                "Satellite" -> 0.08f
                "CosmicMine" -> 0.06f
                else -> 0.05f
            }
            
            // Random X position
            val obsX = if (obstacleType == "LaserWall") {
                // Laser walls block a whole half of the screen
                if (Random.nextBoolean()) 0.25f else 0.75f
            } else {
                Random.nextFloat().coerceIn(0.05f, 0.95f)
            }

            currentObstacles.add(
                Obstacle(
                    id = nextObstacleId++,
                    type = obstacleType,
                    x = obsX,
                    y = -0.1f,
                    radius = size,
                    speedMultiplier = Random.nextFloat() * 0.3f + 0.85f,
                    rotationSpeed = Random.nextFloat() * 4f - 2f
                )
            )

            // Dynamic Obstacle Wall chaos event: Spawn 3 meteors in a row with a single small gap
            if (activeEvent == ChaosEvent.OBSTACLE_WALL && Random.nextFloat() < 0.4f) {
                val gapIndex = Random.nextInt(3) // 0, 1, or 2
                for (i in 0..2) {
                    if (i != gapIndex) {
                        currentObstacles.add(
                            Obstacle(
                                id = nextObstacleId++,
                                type = "Meteor",
                                x = 0.18f + i * 0.32f,
                                y = -0.15f,
                                radius = 0.06f,
                                speedMultiplier = 1.0f
                            )
                        )
                    }
                }
            }

            // Spawn power-up (less common than obstacles)
            if (Random.nextFloat() < 0.35f) {
                val pType = levelConfig.powerups.random()
                currentPowerups.add(
                    Powerup(
                        id = nextPowerupId++,
                        type = pType,
                        x = Random.nextFloat().coerceIn(0.05f, 0.95f),
                        y = -0.1f,
                        radius = 0.04f
                    )
                )
            }
        }

        // 5. Move obstacles & rotation
        val scoreIncrement = if (activeEvent == ChaosEvent.HYPER_SPEED) 2 else 1
        var newScore = currentState.score
        
        val filteredObstacles = currentObstacles.mapNotNull { obs ->
            val fallSpeed = 0.008f * obs.speedMultiplier * speedMod
            val nextY = obs.y + fallSpeed
            if (nextY > 1.1f) {
                newScore += scoreIncrement // Score when avoiding obstacle
                null // Off-screen, remove
            } else {
                obs.copy(y = nextY, rotation = (obs.rotation + obs.rotationSpeed) % 360)
            }
        }

        // 6. Move powerups & magnet effect
        val filteredPowerups = currentPowerups.mapNotNull { pw ->
            val nextY = pw.y + 0.006f * speedMod
            
            if (nextY > 1.1f) {
                null // Off-screen, remove
            } else {
                // Apply Magnet effect if active
                if (currentState.magnetActive && pw.y > 0.3f) {
                    val dx = currentState.playerX - pw.x
                    val dy = 0.85f - pw.y
                    val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                    if (dist < 0.35f) {
                        val pullForce = 0.025f
                        val newX = pw.x + (dx / dist) * pullForce
                        val newY = pw.y + (dy / dist) * pullForce
                        pw.copy(x = newX, y = newY)
                    } else {
                        pw.copy(y = nextY)
                    }
                } else {
                    pw.copy(y = nextY)
                }
            }
        }

        // 7. Tick existing Particles
        val updatedParticles = currentState.particles.mapNotNull { p ->
            val nextLife = p.life - 1
            if (nextLife <= 0) {
                null
            } else {
                p.copy(
                    x = p.x + p.vx,
                    y = p.y + p.vy,
                    life = nextLife,
                    alpha = nextLife.toFloat() / p.maxLife.toFloat()
                )
            }
        }.toMutableList()

        // 8. Player Collision Detection
        val playerX = currentState.playerX
        val playerY = 0.85f
        val playerRadius = currentState.playerRadius

        var shieldActive = currentState.shieldActive
        var magnetActive = currentState.magnetActive
        var timeWarpActive = currentState.timeWarpActive
        var coinsEarned = currentState.coinsEarned
        var gameOverTriggered = false

        // Check power-up collections
        val remainingPowerups = filteredPowerups.filter { pw ->
            val dx = playerX - pw.x
            val dy = playerY - pw.y
            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
            val isCollided = distance < (playerRadius + pw.radius)

            if (isCollided) {
                // Spawn collection sparks
                val sparkColor = when (pw.type) {
                    "Coin" -> Color(0xFFFFD60A)
                    "Shield" -> Color(0xFF00C7BE)
                    "Magnet" -> Color(0xFF34C759)
                    "TimeWarp" -> Color(0xFFAF52DE)
                    else -> Color.White
                }
                spawnExplosion(pw.x, pw.y, sparkColor, 12, updatedParticles)

                when (pw.type) {
                    "Coin" -> {
                        // Double reward if permanent VIP boost or active multiplier
                        val coinBonus = if (userStats.value?.purchasedVip == true) 2 else 1
                        coinsEarned += coinBonus
                    }
                    "Shield" -> {
                        shieldActive = true
                    }
                    "Magnet" -> {
                        magnetActive = true
                        viewModelScope.launch {
                            delay(6000) // Magnet lasts 6 seconds
                            _gameState.update { it.copy(magnetActive = false) }
                        }
                    }
                    "TimeWarp" -> {
                        timeWarpActive = true
                        viewModelScope.launch {
                            delay(5000) // Time warp slows for 5 seconds
                            _gameState.update { it.copy(timeWarpActive = false) }
                        }
                    }
                }
                false // Collected, remove from list
            } else {
                true // Retain
            }
        }

        // Check obstacle collisions
        val finalObstacles = filteredObstacles.filter { obs ->
            val dx = playerX - obs.x
            val dy = playerY - obs.y
            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
            val isCollided = distance < (playerRadius + obs.radius)

            if (isCollided) {
                if (shieldActive) {
                    shieldActive = false
                    // Explode obstacle and break shield beautifully
                    spawnExplosion(obs.x, obs.y, Color(0xFF00C7BE), 20, updatedParticles)
                    spawnExplosion(obs.x, obs.y, Color.Red, 15, updatedParticles)
                    false // Destroy obstacle
                } else {
                    // Explode player!
                    spawnExplosion(playerX, playerY, Color.Red, 40, updatedParticles)
                    gameOverTriggered = true
                    false
                }
            } else {
                true
            }
        }

        if (gameOverTriggered) {
            handleGameOver()
            return
        }

        // 9. Commit State Updates
        _gameState.update {
            it.copy(
                levelProgress = nextProgress,
                stars = updatedStars,
                obstacles = finalObstacles,
                powerups = remainingPowerups,
                particles = updatedParticles,
                score = newScore,
                coinsEarned = coinsEarned,
                shieldActive = shieldActive,
                magnetActive = magnetActive,
                timeWarpActive = timeWarpActive,
                activeChaosEvent = activeEvent,
                chaosWarningActive = triggerChaosWarning,
                chaosWarningTime = warningTicks,
                chaosEventTimeLeft = eventTicks
            )
        }
    }

    private fun spawnExplosion(x: Float, y: Float, color: Color, count: Int, customList: MutableList<Particle>? = null) {
        val list = customList ?: _gameState.value.particles.toMutableList()
        repeat(count) {
            val angle = Random.nextFloat() * 2 * kotlin.math.PI
            val speed = Random.nextFloat() * 0.015f + 0.005f
            val vx = (kotlin.math.cos(angle) * speed).toFloat()
            val vy = (kotlin.math.sin(angle) * speed).toFloat()
            val life = Random.nextInt(20, 45)
            list.add(
                Particle(
                    x = x,
                    y = y,
                    vx = vx,
                    vy = vy,
                    color = color,
                    size = Random.nextFloat() * 6f + 2f,
                    alpha = 1.0f,
                    life = life,
                    maxLife = life
                )
            )
        }
        if (customList == null) {
            _gameState.update { it.copy(particles = list) }
        }
    }

    // Dynamic drag controls
    fun movePlayer(deltaX: Float) {
        if (!_gameState.value.isRunning || _gameState.value.isPaused || _gameState.value.isGameOver || _gameState.value.isLevelCompleted) return
        
        var movement = deltaX
        
        // Reverse controls if chaos event is active!
        if (_gameState.value.activeChaosEvent == ChaosEvent.INVERTED_CONTROLS) {
            movement = -movement
        }

        _gameState.update {
            val newX = (it.playerX + movement).coerceIn(0.08f, 0.92f)
            it.copy(playerX = newX)
        }
    }

    fun pauseGame() {
        _gameState.update { it.copy(isPaused = true) }
    }

    fun resumeGame() {
        _gameState.update { it.copy(isPaused = false) }
    }

    private fun completeLevel() {
        gameLoopJob?.cancel()
        val currentState = _gameState.value
        val stats = userStats.value ?: return

        viewModelScope.launch {
            // Apply double scores or boosts if VIP/Booster is active
            val xpMultiplier = if (stats.purchasedVip) 2 else if (stats.purchasedDoubleBoost) 2 else 1
            val finalCoins = currentState.coinsEarned
            val scoreBonus = currentState.score * xpMultiplier

            // Save stats and adaptive AI recalculation inside repository
            repository.recordLevelSuccess(stats.currentLevel, scoreBonus, finalCoins)

            _gameState.update {
                it.copy(
                    isRunning = false,
                    isLevelCompleted = true
                )
            }

            // High Score dynamic offer trigger!
            // If they scored a new high score, trigger Booster promotion popup!
            if (scoreBonus > stats.highScore && stats.highScore > 0) {
                triggerPromoOffer("BOOSTER")
            }
        }
    }

    private fun handleGameOver() {
        gameLoopJob?.cancel()
        _gameState.update {
            it.copy(
                isRunning = false,
                isGameOver = true
            )
        }

        viewModelScope.launch {
            repository.recordLevelFailure()
            
            // Death Revive Dynamic Offer trigger:
            // Prompt user with a Revive Popup. After 3 deaths, this is guaranteed! Or on every death, offer a revive for Coins/IAP
            val stats = repository.getUserStats()
            if (stats != null && stats.totalFails % 3 == 0) {
                triggerPromoOffer("REVIVE")
            }
        }
    }

    // Simulated Revive flow
    fun revivePlayerWithCoins() {
        val stats = userStats.value ?: return
        if (stats.coins >= 50) {
            viewModelScope.launch {
                repository.addCoins(-50)
                // Spawn revive ring particles
                val revivedStars = _gameState.value.stars
                _gameState.update {
                    it.copy(
                        isGameOver = false,
                        isRunning = true,
                        playerX = 0.5f,
                        obstacles = emptyList(),
                        powerups = emptyList(),
                        shieldActive = true, // Spawn with brief shield protection!
                        activePromoOffer = null
                    )
                }
                startGameLoop()
            }
        }
    }

    fun revivePlayerWithIAP() {
        viewModelScope.launch {
            repository.purchaseIAP("Revive Pack", "$0.99", 200) { current ->
                current.copy(consecutiveFails = 0)
            }
            _gameState.update {
                it.copy(
                    isGameOver = false,
                    isRunning = true,
                    playerX = 0.5f,
                    obstacles = emptyList(),
                    powerups = emptyList(),
                    shieldActive = true,
                    activePromoOffer = null
                )
            }
            startGameLoop()
        }
    }

    // Dynamic offer popup triggers
    fun triggerPromoOffer(offerName: String) {
        _gameState.update {
            it.copy(
                activePromoOffer = offerName,
                promoOfferTimer = 12
            )
        }
        
        offerCountdownJob?.cancel()
        offerCountdownJob = viewModelScope.launch {
            while (_gameState.value.activePromoOffer != null) {
                delay(1000)
                _gameState.update {
                    val nextTimer = it.promoOfferTimer - 1
                    if (nextTimer <= 0) {
                        it.copy(activePromoOffer = null)
                    } else {
                        it.copy(promoOfferTimer = nextTimer)
                    }
                }
            }
        }
    }

    fun dismissPromoOffer() {
        _gameState.update { it.copy(activePromoOffer = null) }
        offerCountdownJob?.cancel()
    }

    // Simulated IAP Purchases with corresponding coin allocation & permanent upgrades
    fun purchaseStarterOffer() {
        viewModelScope.launch {
            repository.purchaseIAP("Starter Offer", "$1.49", 500) { current ->
                val list = current.unlockedSkins.split(",").toMutableSet()
                list.add("Cosmic Glow")
                current.copy(
                    unlockedSkins = list.joinToString(","),
                    selectedSkin = "Cosmic Glow"
                )
            }
            dismissPromoOffer()
        }
    }

    fun purchaseNoAdsPack() {
        viewModelScope.launch {
            repository.purchaseIAP("No Ads Premium", "$3.49", 1000) { current ->
                current.copy(purchasedNoAds = true)
            }
            dismissPromoOffer()
        }
    }

    fun purchaseValueBundle() {
        viewModelScope.launch {
            repository.purchaseIAP("Value Bundle", "$5.99", 2500) { current ->
                val list = current.unlockedSkins.split(",").toMutableSet()
                list.add("Chrono Gold")
                current.copy(
                    unlockedSkins = list.joinToString(","),
                    selectedSkin = "Chrono Gold"
                )
            }
            dismissPromoOffer()
        }
    }

    fun purchaseBoosterPack() {
        viewModelScope.launch {
            repository.purchaseIAP("Booster Pack", "$7.99", 3500) { current ->
                current.copy(purchasedDoubleBoost = true)
            }
            dismissPromoOffer()
        }
    }

    fun purchaseVIPPack() {
        viewModelScope.launch {
            repository.purchaseIAP("VIP Elite Pack", "$19.99", 8000) { current ->
                val list = current.unlockedSkins.split(",").toMutableSet()
                list.addAll(listOf("Chrono Gold", "Cosmic Glow", "VIP Quantum"))
                current.copy(
                    purchasedVip = true,
                    unlockedSkins = list.joinToString(","),
                    selectedSkin = "VIP Quantum"
                )
            }
            dismissPromoOffer()
        }
    }

    fun buySkin(skinName: String, price: Int) {
        viewModelScope.launch {
            repository.buySkin(skinName, price)
        }
    }

    fun selectSkin(skinName: String) {
        viewModelScope.launch {
            repository.selectSkin(skinName)
        }
    }

    fun simulateLoginDay() {
        viewModelScope.launch {
            repository.incrementLoginDays()
            val stats = repository.getUserStats()
            if (stats != null) {
                // Trigger Day 3 offer
                if (stats.loginDays == 3) {
                    triggerPromoOffer("NO_ADS")
                }
                // Trigger Day 7 offer
                if (stats.loginDays == 7) {
                    triggerPromoOffer("VIP")
                }
            }
        }
    }

    // Expose generated JSON for inspector panel
    fun getLevelConfigJson(): String {
        return levelConfig.toJsonString()
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        offerCountdownJob?.cancel()
    }
}
