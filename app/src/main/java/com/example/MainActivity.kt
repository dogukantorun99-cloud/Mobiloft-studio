package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DynamicPromoOfferDialog
import com.example.ui.components.MockAdBanner
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.game.GameScreen
import com.example.ui.game.GameViewModel
import com.example.ui.store.StoreScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: GameViewModel = viewModel()
        
        val gameState by viewModel.gameState.collectAsStateWithLifecycle()
        val userStats by viewModel.userStats.collectAsStateWithLifecycle()
        val purchaseHistory by viewModel.purchases.collectAsStateWithLifecycle()
        
        var currentTab by remember { mutableStateOf("DASHBOARD") }

        // If game is active, display the Fullscreen game overlay!
        if (gameState.isRunning || gameState.isGameOver || gameState.isLevelCompleted) {
          GameScreen(
            gameState = gameState,
            selectedSkin = userStats?.selectedSkin ?: "Default",
            viewModel = viewModel,
            onQuit = {
              currentTab = "DASHBOARD"
              viewModel.dismissPromoOffer()
              // Ensure we stop game tickers
              viewModel.pauseGame()
            }
          )
        } else {
          // Dashboard / Store Navigation Mode
          Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
              NavigationBar(
                modifier = Modifier.testTag("bottom_nav_bar")
              ) {
                NavigationBarItem(
                  selected = currentTab == "DASHBOARD",
                  onClick = { currentTab = "DASHBOARD" },
                  icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                  label = { Text("Hangar") },
                  modifier = Modifier.testTag("nav_hangar")
                )
                NavigationBarItem(
                  selected = currentTab == "STORE",
                  onClick = { currentTab = "STORE" },
                  icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Store") },
                  label = { Text("Store") },
                  modifier = Modifier.testTag("nav_store")
                )
              }
            }
          ) { innerPadding ->
            val contentModifier = Modifier.padding(innerPadding)
            
            // Render specific views inside navigation
            if (currentTab == "DASHBOARD") {
              if (userStats != null) {
                DashboardScreen(
                  userStats = userStats!!,
                  purchaseHistory = purchaseHistory,
                  levelConfigJson = viewModel.getLevelConfigJson(),
                  onStartGame = {
                    viewModel.startGame()
                  },
                  onSimulateDay = {
                    viewModel.simulateLoginDay()
                  },
                  onNavigateToStore = {
                    currentTab = "STORE"
                  }
                )
              } else {
                Box(
                  modifier = Modifier.fillMaxSize(),
                  contentAlignment = Alignment.Center
                ) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
              }
            } else if (currentTab == "STORE") {
              if (userStats != null) {
                StoreScreen(
                  userStats = userStats!!,
                  onBuySkin = { name, cost -> viewModel.buySkin(name, cost) },
                  onSelectSkin = { name -> viewModel.selectSkin(name) },
                  onBuyStarter = { viewModel.purchaseStarterOffer() },
                  onBuyNoAds = { viewModel.purchaseNoAdsPack() },
                  onBuyValueBundle = { viewModel.purchaseValueBundle() },
                  onBuyBooster = { viewModel.purchaseBoosterPack() },
                  onBuyVIP = { viewModel.purchaseVIPPack() },
                  onClose = { currentTab = "DASHBOARD" }
                )
              } else {
                Box(
                  modifier = Modifier.fillMaxSize(),
                  contentAlignment = Alignment.Center
                ) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
              }
            }
          }
        }

        // Global Dynamic Promo Offers Popup Trigger
        if (gameState.activePromoOffer != null) {
          DynamicPromoOfferDialog(
            offerType = gameState.activePromoOffer!!,
            timerSeconds = gameState.promoOfferTimer,
            onDismiss = { viewModel.dismissPromoOffer() },
            onPurchaseStarter = { viewModel.purchaseStarterOffer() },
            onPurchaseNoAds = { viewModel.purchaseNoAdsPack() },
            onPurchaseBooster = { viewModel.purchaseBoosterPack() },
            onPurchaseVip = { viewModel.purchaseVIPPack() },
            onReviveCoins = { viewModel.revivePlayerWithCoins() },
            onReviveIAP = { viewModel.revivePlayerWithIAP() }
          )
        }
      }
    }
  }
}

