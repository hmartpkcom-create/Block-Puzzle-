package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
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
fun StatsLeaderboardScreen(
    initialTab: Int,
    uiState: MainUiState,
    adManager: AdManager,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val scoreDateFormatter = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("stats_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            Text(
                text = if (selectedTab == 0) strings.leaderboard else strings.statistics,
                style = MaterialTheme.typography.headlineMedium,
                color = theme.textPrimary
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = theme.surfaceCard,
            contentColor = theme.accentPrimary,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.leaderboard) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.statistics) }
            )
        }

        Spacer(Modifier.height(12.dp))

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.topScores.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(20.dp), color = theme.surfaceCard, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(44.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No Completed Runs Yet", style = MaterialTheme.typography.titleLarge, color = theme.textPrimary)
                                Text(
                                    "Finish a game to record your personal top scores here!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = theme.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(uiState.topScores, key = { _, item -> item.id }) { index, item ->
                        val rankColor = when (index) {
                            0 -> GoldCoin
                            1 -> Color(0xFFE2E8F0)
                            2 -> Color(0xFFFB923C)
                            else -> theme.textSecondary
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = theme.surfaceCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (index < 3) 1.dp else 0.dp,
                                    color = if (index < 3) rankColor.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(rankColor.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = rankColor,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.score} pts", style = MaterialTheme.typography.titleLarge, color = theme.textPrimary)
                                    Text(
                                        text = "${item.linesCleared} lines • ${item.maxCombo}x combo • ${scoreDateFormatter.format(Date(item.timestamp))}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = theme.textSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(theme.surfaceElevated)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (item.mode == "DAILY_CHALLENGE") "DAILY" else "CLASSIC",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.accentPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        } else {
            val p = uiState.prefs
            val avgScore = if (uiState.recentGames.isNotEmpty()) {
                uiState.recentGames.sumOf { it.score } / uiState.recentGames.size
            } else 0

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Best Score", "${p.bestScore}", GoldCoin, Modifier.weight(1f))
                        StatTile("Average Score", "$avgScore", theme.accentPrimary, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Games Played", "${p.totalGamesPlayed}", theme.accentSecondary, Modifier.weight(1f))
                        StatTile("Lines Cleared", "${p.totalLinesCleared}", EmeraldSuccess, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Highest Combo", "${p.highestCombo}x", GoldCoin, Modifier.weight(1f))
                        StatTile("Blocks Placed", "${p.totalBlocksPlaced}", theme.accentPrimary, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Daily Streak", "${p.dailyChallengeStreak} Days", EmeraldSuccess, Modifier.weight(1f))
                        StatTile("Themes Owned", "${p.unlockedThemeKeys.size} / 6", theme.accentSecondary, Modifier.weight(1f))
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }

        AdBannerContainer(adManager = adManager)
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val theme = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = theme.surfaceCard,
        modifier = modifier.border(1.dp, theme.boardFrame.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = theme.textSecondary)
        }
    }
}
