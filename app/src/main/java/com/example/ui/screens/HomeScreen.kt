package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdManager
import com.example.localization.LocalAppStrings
import com.example.ui.components.AdBannerContainer
import com.example.ui.components.BlockPuzzleLogo
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.MainUiState

@Composable
fun HomeScreen(
    uiState: MainUiState,
    adManager: AdManager,
    onPlayNewClassic: () -> Unit,
    onResumeClassic: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit
) {
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current
    val prefs = uiState.prefs

    val pulseTransition = rememberInfiniteTransition(label = "play_pulse")
    val playScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "play_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Coins + Quick Sound/Music toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = theme.surfaceCard,
                    modifier = Modifier
                        .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .clickable { onOpenRewards() }
                        .testTag("home_coins_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = strings.coins,
                            tint = GoldCoin,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${prefs.coins}",
                            style = MaterialTheme.typography.titleMedium,
                            color = theme.textPrimary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(theme.surfaceCard.copy(alpha = 0.8f))
                            .testTag("home_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (prefs.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = strings.sound,
                            tint = if (prefs.soundEnabled) theme.accentPrimary else theme.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(theme.surfaceCard.copy(alpha = 0.8f))
                            .testTag("home_music_toggle")
                    ) {
                        Icon(
                            imageVector = if (prefs.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = strings.music,
                            tint = if (prefs.musicEnabled) theme.accentSecondary else theme.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(theme.surfaceCard.copy(alpha = 0.8f))
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settings,
                            tint = theme.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Original Logo
            BlockPuzzleLogo(theme = theme)

            Spacer(Modifier.height(20.dp))

            // Stats Overview Row (Best Score, Games, Lines)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeStatCard(
                    label = strings.bestScore,
                    value = "${prefs.bestScore}",
                    accent = GoldCoin,
                    modifier = Modifier.weight(1f)
                )
                HomeStatCard(
                    label = strings.gamesPlayed,
                    value = "${prefs.totalGamesPlayed}",
                    accent = theme.accentPrimary,
                    modifier = Modifier.weight(1f)
                )
                HomeStatCard(
                    label = strings.linesCleared,
                    value = "${prefs.totalLinesCleared}",
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Primary PLAY Action
            if (uiState.hasSavedClassicGame) {
                Button(
                    onClick = onResumeClassic,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.bgTop
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .scale(playScale)
                        .shadow(10.dp, RoundedCornerShape(20.dp))
                        .testTag("home_resume_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.resumeGame,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onPlayNewClassic,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("home_play_button")
                ) {
                    Text("NEW CLASSIC GAME", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onPlayNewClassic,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.bgTop
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .scale(playScale)
                        .shadow(12.dp, RoundedCornerShape(20.dp))
                        .testTag("home_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.play,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Daily Challenge Featured Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = theme.surfaceCard,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        Brush.horizontalGradient(listOf(GoldCoin.copy(alpha = 0.6f), theme.accentSecondary.copy(alpha = 0.6f))),
                        RoundedCornerShape(22.dp)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenDailyChallenge() }
                    .testTag("home_daily_challenge_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_daily_trophy_1797525179194),
                        contentDescription = strings.dailyChallenge,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = strings.dailyChallenge,
                                style = MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary
                            )
                            if (uiState.todayProgress?.completed == true) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(EmeraldSuccess.copy(alpha = 0.22f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "DONE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess
                                    )
                                }
                            }
                        }
                        Text(
                            text = uiState.todaySpec?.description ?: "Play today's puzzle",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Streak: ${prefs.dailyChallengeStreak}d • +${uiState.todaySpec?.rewardCoins ?: 100} Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldCoin
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Secondary Navigation Grid (Leaderboard, Statistics, Rewards, Themes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeNavTile(
                    title = strings.leaderboard,
                    subtitle = "Top Runs",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = GoldCoin,
                    onClick = onOpenLeaderboard,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_leaderboard_button")
                )
                HomeNavTile(
                    title = strings.statistics,
                    subtitle = "Lifetime",
                    icon = Icons.Rounded.BarChart,
                    accent = theme.accentPrimary,
                    onClick = onOpenStats,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_stats_button")
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeNavTile(
                    title = strings.rewards,
                    subtitle = if (uiState.canClaimDailyLogin) "Bonus Ready!" else "Missions",
                    icon = Icons.Rounded.CardGiftcard,
                    accent = if (uiState.canClaimDailyLogin) EmeraldSuccess else theme.accentSecondary,
                    badgeDot = uiState.canClaimDailyLogin,
                    onClick = onOpenRewards,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_rewards_button")
                )
                HomeNavTile(
                    title = strings.themes,
                    subtitle = uiState.activeTheme.id.displayName,
                    icon = Icons.Rounded.Palette,
                    accent = theme.accentSecondary,
                    onClick = onOpenThemes,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_themes_button")
                )
            }

            Spacer(Modifier.height(12.dp))
        }

        // Dedicated Adaptive Banner Container at bottom of Home screen
        AdBannerContainer(adManager = adManager)
    }
}

@Composable
private fun HomeStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val theme = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = theme.surfaceCard,
        modifier = modifier.border(1.dp, theme.boardFrame.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badgeDot: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = theme.surfaceCard,
        modifier = modifier
            .border(1.dp, theme.boardFrame.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (badgeDot) {
                        Spacer(Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
