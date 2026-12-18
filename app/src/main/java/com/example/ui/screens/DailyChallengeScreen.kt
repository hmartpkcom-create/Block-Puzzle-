package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdManager
import com.example.localization.LocalAppStrings
import com.example.ui.components.AdBannerContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.MainUiState

@Composable
fun DailyChallengeScreen(
    uiState: MainUiState,
    adManager: AdManager,
    onBack: () -> Unit,
    onStartDailyPuzzle: () -> Unit,
    onDoubleCoinsWithAd: (Activity?, String) -> Unit
) {
    BackHandler(onBack = onBack)
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current
    val activity = LocalContext.current as? Activity

    val spec = uiState.todaySpec
    val progress = uiState.todayProgress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("daily_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            Text(
                text = strings.dailyChallenge,
                style = MaterialTheme.typography.headlineMedium,
                color = theme.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = theme.surfaceCard
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${uiState.prefs.dailyChallengeStreak}d Streak", style = MaterialTheme.typography.labelLarge, color = GoldCoin)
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
            if (spec != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = theme.surfaceCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, GoldCoin.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_daily_trophy_1797525179194),
                                contentDescription = spec.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = spec.dateKey,
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary
                            )
                            Text(
                                text = spec.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = theme.textPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = spec.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = theme.textSecondary
                            )
                            Spacer(Modifier.height(14.dp))

                            val currentProg = progress?.progressValue ?: 0
                            val target = spec.targetValue
                            LinearProgressIndicator(
                                progress = { (currentProg.toFloat() / target).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (progress?.completed == true) EmeraldSuccess else GoldCoin,
                                trackColor = theme.boardBackground
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Progress: $currentProg / $target",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary
                                )
                                Text(
                                    text = "Reward: +${spec.rewardCoins} Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldCoin
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            if (progress?.completed == true) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(EmeraldSuccess.copy(alpha = 0.18f))
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Today's Challenge Completed!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldSuccess
                                    )
                                }

                                if (!progress.doubleBonusClaimed) {
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = { onDoubleCoinsWithAd(activity, spec.dateKey) },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = theme.bgTop),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("daily_double_coins_button")
                                    ) {
                                        Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Watch Ad to Double Coins (+${spec.rewardCoins})")
                                    }
                                }
                            } else {
                                Button(
                                    onClick = onStartDailyPuzzle,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = theme.accentPrimary,
                                        contentColor = theme.bgTop
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("start_daily_challenge_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "PLAY TODAY'S CHALLENGE",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Recent Daily History",
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.textPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (uiState.recentChallenges.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = theme.surfaceCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Complete daily challenges to build your streak!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.recentChallenges, key = { it.dateKey }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = theme.surfaceCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(item.dateKey, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
                                Text(
                                    "Goal: ${item.progressValue}/${item.targetValue}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = theme.textSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (item.completed) EmeraldSuccess.copy(alpha = 0.2f)
                                        else theme.surfaceElevated
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (item.completed) "Completed" else "In Progress",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.completed) EmeraldSuccess else theme.textSecondary
                                )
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
