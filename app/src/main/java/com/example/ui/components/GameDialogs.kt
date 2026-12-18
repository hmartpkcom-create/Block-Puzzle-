package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ads.AdManager
import com.example.localization.LocalAppStrings
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme

@Composable
fun PauseGameDialog(
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onGoHome: () -> Unit
) {
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current

    Dialog(onDismissRequest = onResume) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = theme.surfaceCard,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, theme.boardFrame, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.paused,
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = strings.sound,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (soundEnabled) "SFX On" else "SFX Off")
                    }
                    OutlinedButton(
                        onClick = onToggleMusic,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (musicEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = strings.music,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (musicEnabled) "BGM On" else "BGM Off")
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.bgTop
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("resume_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.resume, style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onRestart,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("restart_game_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.restart)
                }

                TextButton(
                    onClick = onGoHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_home_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.home, color = theme.textSecondary)
                }
            }
        }
    }
}

@Composable
fun ExtraLifeOfferDialog(
    score: Int,
    adReady: Boolean,
    onWatchAdToContinue: () -> Unit,
    onDecline: () -> Unit
) {
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = theme.surfaceCard,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, theme.accentSecondary.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CoralDanger.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = CoralDanger,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.outOfMoves,
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Score: $score — Clear the center 4x4 grid and keep your streak alive!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onWatchAdToContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSuccess,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("watch_ad_continue_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (adReady) strings.watchAdToContinue else "${strings.watchAdToContinue} (Loading)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(Modifier.height(10.dp))

                TextButton(
                    onClick = onDecline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("decline_extra_life_button")
                ) {
                    Text(strings.noThanks, color = theme.textSecondary)
                }
            }
        }
    }
}

@Composable
fun GameOverSummaryDialog(
    score: Int,
    bestScore: Int,
    linesCleared: Int,
    maxCombo: Int,
    isNewBest: Boolean,
    adManager: AdManager,
    onPlayAgain: () -> Unit,
    onGoHome: () -> Unit
) {
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = theme.surfaceCard,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, theme.boardFrame, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isNewBest) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GoldCoin.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = GoldCoin,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "NEW BEST SCORE!",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldCoin,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Text(
                    text = strings.gameOver,
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary
                )
                Spacer(Modifier.height(10.dp))

                Text(
                    text = "$score",
                    style = MaterialTheme.typography.displayLarge,
                    color = theme.accentPrimary
                )
                Text(
                    text = "${strings.best}: $bestScore",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.surfaceElevated)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$linesCleared", style = MaterialTheme.typography.titleLarge, color = theme.textPrimary)
                        Text(strings.linesCleared, style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${maxCombo}x", style = MaterialTheme.typography.titleLarge, color = GoldCoin)
                        Text("Max Combo", style = MaterialTheme.typography.labelSmall, color = theme.textSecondary)
                    }
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.bgTop
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_again_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.playAgain, style = MaterialTheme.typography.labelLarge)
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onGoHome,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("gameover_home_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.home)
                }

                Spacer(Modifier.height(12.dp))

                // Adaptive Banner permitted on suitable results screens
                AdBannerContainer(
                    adManager = adManager,
                    includeNavBarPadding = false
                )
            }
        }
    }
}

@Composable
fun DailyVictoryDialog(
    challengeTitle: String,
    rewardCoins: Int,
    doubleClaimed: Boolean,
    onWatchAdToDouble: () -> Unit,
    onClose: () -> Unit
) {
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current

    Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = theme.surfaceCard,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, GoldCoin.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(listOf(GoldCoin, theme.accentSecondary))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = theme.bgTop,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Challenge Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "$challengeTitle cleared! You earned +$rewardCoins in-game coins.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))

                if (!doubleClaimed) {
                    Button(
                        onClick = onWatchAdToDouble,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldCoin,
                            contentColor = theme.bgTop
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("double_daily_coins_button")
                    ) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Watch Ad to Double Your Coins", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                }

                TextButton(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(if (doubleClaimed) "Awesome!" else strings.noThanks, color = theme.textSecondary)
                }
            }
        }
    }
}

@Composable
fun LegalDocumentDialog(
    title: String,
    content: String,
    onDismiss: () -> Unit
) {
    val theme = LocalGameTheme.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = theme.surfaceCard,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, theme.boardFrame, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.textPrimary
                )
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}
