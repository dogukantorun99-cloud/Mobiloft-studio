package com.example.ui.store

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.UserStats
import com.example.ui.theme.*

@Composable
fun StoreScreen(
    userStats: UserStats,
    onBuySkin: (String, Int) -> Unit,
    onSelectSkin: (String) -> Unit,
    onBuyStarter: () -> Unit,
    onBuyNoAds: () -> Unit,
    onBuyValueBundle: () -> Unit,
    onBuyBooster: () -> Unit,
    onBuyVIP: () -> Unit,
    onClose: () -> Unit
) {
    val unlockedSet = remember(userStats.unlockedSkins) {
        userStats.unlockedSkins.split(",").toSet()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Shop Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "HYPERSTORE",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "Aggressive simulated freemium offerings",
                        fontSize = 11.sp,
                        color = NeonCyan
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkCard)
                        .border(1.dp, NeonGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "🪙 ${userStats.coins}",
                        color = NeonGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Three Tier comparative sales psychology layout
        item {
            Text(
                text = "FEATURED PILOT BUNDLES",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 650.dp
                
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Starter Pack
                        Box(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                            PricingTierCard(
                                title = "Starter Pack",
                                price = "$1.49",
                                coins = "🪙 500 Coins Included",
                                perks = listOf(
                                    "Unlock \"Cosmic Glow\" Skin",
                                    "+500 Game Coins instantly",
                                    "Instant Level Up Boost"
                                ),
                                badgeText = "STARTER DEAL",
                                badgeColor = NeonGreen,
                                isHighlighted = false,
                                purchased = unlockedSet.contains("Cosmic Glow"),
                                onBuyClick = onBuyStarter,
                                testTag = "buy_starter_store_button"
                            )
                        }

                        // Value Bundle - Highlighted / Prominent
                        Box(modifier = Modifier.weight(1.1f)) {
                            PricingTierCard(
                                title = "Value Bundle",
                                price = "$5.99",
                                coins = "🪙 2,500 Coins Included",
                                perks = listOf(
                                    "Unlock \"Chrono Gold\" Skin",
                                    "+2,500 Game Coins",
                                    "Permanent 1.5x XP Boost"
                                ),
                                badgeText = "MOST POPULAR 🔥",
                                badgeColor = NeonPink,
                                isHighlighted = true,
                                purchased = unlockedSet.contains("Chrono Gold"),
                                onBuyClick = onBuyValueBundle,
                                testTag = "buy_value_bundle_card"
                            )
                        }

                        // VIP Pack
                        Box(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                            PricingTierCard(
                                title = "VIP Pack",
                                price = "$19.99",
                                coins = "🪙 8,000 Coins Included",
                                perks = listOf(
                                    "Unlock ALL Current Skins",
                                    "+8,000 Game Coins",
                                    "Permanent 2x Coin Boost",
                                    "Ad-Free Gameplay"
                                ),
                                badgeText = "PREMIUM CHOICE",
                                badgeColor = NeonPurple,
                                isHighlighted = false,
                                purchased = userStats.purchasedVip,
                                onBuyClick = onBuyVIP,
                                testTag = "buy_vip_card"
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Starter Pack
                        PricingTierCard(
                            title = "Starter Pack",
                            price = "$1.49",
                            coins = "🪙 500 Coins Included",
                            perks = listOf(
                                "Unlock \"Cosmic Glow\" Skin",
                                "+500 Game Coins instantly",
                                "Instant Level Up Boost"
                            ),
                            badgeText = "STARTER DEAL",
                            badgeColor = NeonGreen,
                            isHighlighted = false,
                            purchased = unlockedSet.contains("Cosmic Glow"),
                            onBuyClick = onBuyStarter,
                            testTag = "buy_starter_store_button"
                        )

                        // Value Bundle - Highlighted
                        PricingTierCard(
                            title = "Value Bundle",
                            price = "$5.99",
                            coins = "🪙 2,500 Coins Included",
                            perks = listOf(
                                "Unlock \"Chrono Gold\" Skin",
                                "+2,500 Game Coins",
                                "Permanent 1.5x XP Boost"
                            ),
                            badgeText = "MOST POPULAR 🔥",
                            badgeColor = NeonPink,
                            isHighlighted = true,
                            purchased = unlockedSet.contains("Chrono Gold"),
                            onBuyClick = onBuyValueBundle,
                            testTag = "buy_value_bundle_card"
                        )

                        // VIP Pack
                        PricingTierCard(
                            title = "VIP Pack",
                            price = "$19.99",
                            coins = "🪙 8,000 Coins Included",
                            perks = listOf(
                                "Unlock ALL Current Skins",
                                "+8,000 Game Coins",
                                "Permanent 2x Coin Boost",
                                "Ad-Free Gameplay"
                            ),
                            badgeText = "PREMIUM CHOICE",
                            badgeColor = NeonPurple,
                            isHighlighted = false,
                            purchased = userStats.purchasedVip,
                            onBuyClick = onBuyVIP,
                            testTag = "buy_vip_card"
                        )
                    }
                }
            }
        }

        // Secondary Upgrades section for independent items
        item {
            Text(
                text = "INDIVIDUAL UPGRADES",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Standalone No Ads Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("NO ADS PACK", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$3.49", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Removes all ads\n+1,000 Coins", color = Color.LightGray, fontSize = 10.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onBuyNoAds,
                            enabled = !userStats.purchasedNoAds,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                disabledContainerColor = Color.DarkGray
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp).fillMaxWidth().testTag("buy_no_ads_card")
                        ) {
                            Text(
                                text = if (userStats.purchasedNoAds) "ACTIVE" else "BUY",
                                color = if (userStats.purchasedNoAds) Color.LightGray else Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Standalone Score Booster Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, NeonGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("SCORE BOOSTER", color = NeonGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$7.99", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("2x Multiplier\n+3,500 Coins", color = Color.LightGray, fontSize = 10.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onBuyBooster,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGold),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp).fillMaxWidth().testTag("buy_booster_store_button")
                        ) {
                            Text("BUY", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Coin Cosmetics Skin Shop (Earn coins inside game and unlock ships)
        item {
            Text(
                text = "COSMETIC HANGAR (UNLOCK VIA GAMEPLAY COINS)",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Skin 1: Cosmic Glow (Cost: 200 coins)
        item {
            SkinRow(
                skinName = "Cosmic Glow",
                cost = 200,
                desc = "Fires a glowing pink ship model with a beautiful energy halo",
                unlocked = unlockedSet.contains("Cosmic Glow"),
                selected = userStats.selectedSkin == "Cosmic Glow",
                userCoins = userStats.coins,
                onBuySkin = { onBuySkin("Cosmic Glow", 200) },
                onSelectSkin = { onSelectSkin("Cosmic Glow") },
                testTag = "cosmic_glow_skin_item"
            )
        }

        // Skin 2: Chrono Gold (Cost: 600 coins)
        item {
            SkinRow(
                skinName = "Chrono Gold",
                cost = 600,
                desc = "Futuristic double-wing fighter finished in high-gloss pure gold plating",
                unlocked = unlockedSet.contains("Chrono Gold"),
                selected = userStats.selectedSkin == "Chrono Gold",
                userCoins = userStats.coins,
                onBuySkin = { onBuySkin("Chrono Gold", 600) },
                onSelectSkin = { onSelectSkin("Chrono Gold") },
                testTag = "chrono_gold_skin_item"
            )
        }

        // Skin 3: VIP Quantum (Cost: 1500 coins)
        item {
            SkinRow(
                skinName = "VIP Quantum",
                cost = 1500,
                desc = "The apex design. A levitating crystalline diamond pulsing magenta codes",
                unlocked = unlockedSet.contains("VIP Quantum"),
                selected = userStats.selectedSkin == "VIP Quantum",
                userCoins = userStats.coins,
                onBuySkin = { onBuySkin("VIP Quantum", 1500) },
                onSelectSkin = { onSelectSkin("VIP Quantum") },
                testTag = "vip_quantum_skin_item"
            )
        }

        // Return button
        item {
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("store_back_button")
            ) {
                Text("RETURN TO DOCK", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PricingTierCard(
    title: String,
    price: String,
    coins: String,
    perks: List<String>,
    badgeText: String?,
    badgeColor: Color,
    isHighlighted: Boolean = false,
    purchased: Boolean = false,
    onBuyClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .border(
                width = if (isHighlighted) 2.dp else 1.dp,
                brush = if (isHighlighted) {
                    Brush.linearGradient(listOf(NeonPink, NeonPurple, NeonCyan))
                } else {
                    Brush.linearGradient(listOf(Color.DarkGray, Color.DarkGray))
                },
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColor.copy(alpha = 0.2f))
                            .border(1.dp, badgeColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(coins, color = NeonGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                perks.forEach { perk ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (isHighlighted) NeonPink else NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = perk,
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = price,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                
                Button(
                    onClick = onBuyClick,
                    enabled = !purchased,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isHighlighted) NeonPink else NeonCyan,
                        disabledContainerColor = Color.DarkGray
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag(testTag)
                ) {
                    if (purchased) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ACTIVE", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = if (isHighlighted) "CLAIM VALUE" else "CLAIM NOW",
                            color = if (isHighlighted) Color.White else Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SkinRow(
    skinName: String,
    cost: Int,
    desc: String,
    unlocked: Boolean,
    selected: Boolean,
    userCoins: Int,
    onBuySkin: () -> Unit,
    onSelectSkin: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(
                1.dp,
                if (selected) NeonCyan else Color.DarkGray.copy(alpha = 0.5f),
                RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(skinName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(desc, color = Color.LightGray, fontSize = 10.sp, lineHeight = 14.sp)
        }

        if (unlocked) {
            Button(
                onClick = onSelectSkin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selected) NeonCyan else Color.DarkGray
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(34.dp).testTag("${testTag}_select")
            ) {
                Text(
                    text = if (selected) "SELECTED" else "EQUIP",
                    color = if (selected) Color.Black else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Button(
                onClick = onBuySkin,
                enabled = userCoins >= cost,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGold,
                    disabledContainerColor = Color.DarkGray
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(34.dp).testTag("${testTag}_buy")
            ) {
                Text(
                    text = "🪙 $cost",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
