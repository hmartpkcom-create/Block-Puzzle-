package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.domain.model.AchievementDef
import com.example.domain.model.DailyMission
import com.example.localization.LocalAppStrings
import com.example.ui.components.AdBannerContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.MainUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RewardsScreen(
    uiState: MainUiState,
    adManager: AdManager,
    onBack: () -> Unit,
    onClaimDailyLogin: () -> Unit,
    onWatchAdForBonusCoins: (Activity?) -> Unit,
    onClaimMission: (DailyMission) -> Unit,
    onClaimAchievement: (AchievementDef) -> Unit
) {
    BackHandler(onBack = onBack)
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current
    val activity = LocalContext.current as? Activity
    val dailyLoginRewards = listOf(25, 35, 50, 75, 100, 125, 200)
    val rewardDateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("rewards_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            Text(
                text = strings.rewards,
                style = MaterialTheme.typography.headlineMedium,
                color = theme.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Surface(shape = RoundedCornerShape(50), color = theme.surfaceCard) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${uiState.prefs.coins}", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // In-game Coin Disclaimer
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = theme.surfaceCard.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.inGameCoinsDisclaimer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Daily Login 7-Day Bonus
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = theme.surfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = GoldCoin)
                            Spacer(Modifier.width(8.dp))
                            Text("Daily Login Bonus", style = MaterialTheme.typography.titleLarge, color = theme.textPrimary)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            dailyLoginRewards.forEachIndexed { idx, reward ->
                                val dayNum = idx + 1
                                val completed = dayNum <= uiState.prefs.dailyLoginStreak
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (completed) EmeraldSuccess.copy(alpha = 0.22f) else theme.surfaceElevated)
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("D$dayNum", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                                    Text(
                                        text = "+$reward",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (completed) EmeraldSuccess else GoldCoin,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onClaimDailyLogin,
                            enabled = uiState.canClaimDailyLogin,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSuccess,
                                contentColor = theme.bgTop
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("claim_daily_login_button")
                        ) {
                            Text(if (uiState.canClaimDailyLogin) "Claim Daily Login Coins" else "Claimed Today")
                        }
                    }
                }
            }

            // Optional Rewarded Ad Bonus
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = theme.surfaceCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Extra Bonus Coins", style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                            Text("Watch an optional short video for +50 coins", style = MaterialTheme.typography.bodyMedium, color = theme.textSecondary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onWatchAdForBonusCoins(activity) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = theme.bgTop),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("watch_ad_bonus_coins_button")
                        ) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("+50")
                        }
                    }
                }
            }

            // Daily Missions
            item {
                Text("Daily Missions", style = MaterialTheme.typography.titleLarge, color = theme.textPrimary)
            }
            items(uiState.missions, key = { it.id }) { mission ->
                ProgressRewardRow(
                    title = mission.title,
                    description = mission.description,
                    current = mission.current,
                    target = mission.target,
                    rewardCoins = mission.rewardCoins,
                    claimed = mission.claimed,
                    onClaim = { onClaimMission(mission) }
                )
            }

            // Achievements
            item {
                Text("Achievements", style = MaterialTheme.typography.titleLarge, color = theme.textPrimary)
            }
            items(uiState.achievements, key = { it.id }) { ach ->
                ProgressRewardRow(
                    title = ach.title,
                    description = ach.description,
                    current = ach.current,
                    target = ach.target,
                    rewardCoins = ach.rewardCoins,
                    claimed = ach.claimed,
                    onClaim = { onClaimAchievement(ach) }
                )
            }

            // Reward History
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reward History", style = MaterialTheme.typography.titleLarge, color = theme.textPrimary)
                }
            }
            if (uiState.rewardHistory.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = theme.surfaceCard, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Play games, clear lines, or claim daily bonuses to see your coin history.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.rewardHistory, key = { it.id }) { entry ->
                    Surface(shape = RoundedCornerShape(14.dp), color = theme.surfaceCard, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                                Text(rewardDateFormatter.format(Date(entry.timestamp)), style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                            }
                            if (entry.amount > 0) {
                                Text("+${entry.amount} Coins", style = MaterialTheme.typography.titleMedium, color = GoldCoin)
                            } else {
                                Text("Unlocked", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }

        AdBannerContainer(adManager = adManager)
    }
}

@Composable
private fun ProgressRewardRow(
    title: String,
    description: String,
    current: Int,
    target: Int,
    rewardCoins: Int,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val theme = LocalGameTheme.current
    val ready = !claimed && current >= target

    Surface(shape = RoundedCornerShape(18.dp), color = theme.surfaceCard, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = theme.textSecondary)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (current.toFloat() / target).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (claimed || ready) EmeraldSuccess else theme.accentPrimary,
                    trackColor = theme.boardBackground
                )
                Spacer(Modifier.height(2.dp))
                Text("$current / $target", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = onClaim,
                enabled = ready,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (ready) EmeraldSuccess else theme.surfaceElevated,
                    contentColor = if (ready) theme.bgTop else theme.textSecondary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                if (claimed) {
                    Icon(Icons.Rounded.Check, contentDescription = "Claimed", modifier = Modifier.size(18.dp))
                } else {
                    Text("+$rewardCoins")
                }
            }
        }
    }
}
