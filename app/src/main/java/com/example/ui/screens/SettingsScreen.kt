package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.localization.AppLanguages
import com.example.localization.LocalAppStrings
import com.example.ui.components.AdBannerContainer
import com.example.ui.components.LegalDocumentDialog
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.MainUiState

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    adManager: AdManager,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVibration: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onPrivacyOptions: (Activity?) -> Unit,
    onResetData: () -> Unit
) {
    BackHandler(onBack = onBack)
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current
    val activity = LocalContext.current as? Activity

    var showLangMenu by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            Text(
                text = strings.settings,
                style = MaterialTheme.typography.headlineMedium,
                color = theme.textPrimary
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SettingsToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = strings.sound,
                    checked = uiState.prefs.soundEnabled,
                    onToggle = onToggleSound,
                    testTag = "settings_sound_switch"
                )
            }
            item {
                SettingsToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    title = strings.music,
                    checked = uiState.prefs.musicEnabled,
                    onToggle = onToggleMusic,
                    testTag = "settings_music_switch"
                )
            }
            item {
                SettingsToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = strings.vibration,
                    checked = uiState.prefs.vibrationEnabled,
                    onToggle = onToggleVibration,
                    testTag = "settings_vibration_switch"
                )
            }

            // Language Selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = theme.surfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showLangMenu = true }
                        .testTag("settings_language_row")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = theme.accentPrimary)
                        Spacer(Modifier.width(12.dp))
                        Text(strings.language, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary, modifier = Modifier.weight(1f))
                        Text(strings.languageName, style = MaterialTheme.typography.bodyMedium, color = theme.accentPrimary)

                        DropdownMenu(expanded = showLangMenu, onDismissRequest = { showLangMenu = false }) {
                            AppLanguages.supported.forEach { (code, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        showLangMenu = false
                                        onSelectLanguage(code)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.isPrivacyOptionsRequired) {
                item {
                    SettingsActionRow(
                        icon = Icons.Rounded.Security,
                        title = strings.privacyOptions,
                        subtitle = "Manage ad consent preferences (Google UMP)",
                        onClick = { onPrivacyOptions(activity) }
                    )
                }
            }

            item {
                SettingsActionRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = strings.privacyPolicy,
                    subtitle = "Data safety & advertising disclosures",
                    onClick = { showPrivacyDialog = true },
                    testTag = "settings_privacy_row"
                )
            }

            item {
                SettingsActionRow(
                    icon = Icons.Rounded.Description,
                    title = strings.termsAndConditions,
                    subtitle = "In-game coins & fair play terms",
                    onClick = { showTermsDialog = true },
                    testTag = "settings_terms_row"
                )
            }

            item {
                SettingsActionRow(
                    icon = Icons.Rounded.Info,
                    title = strings.aboutApp,
                    subtitle = "Version 1.0 • Offline & Ad-Supported",
                    onClick = { showAboutDialog = true },
                    testTag = "settings_about_row"
                )
            }

            item {
                SettingsActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    title = strings.resetGameData,
                    subtitle = "Clear local scores, coins, and unlocked themes",
                    isDestructive = true,
                    onClick = { showResetConfirm = true },
                    testTag = "settings_reset_row"
                )
            }

            item { Spacer(Modifier.height(12.dp)) }
        }

        AdBannerContainer(adManager = adManager)
    }

    if (showPrivacyDialog) {
        LegalDocumentDialog(
            title = strings.privacyPolicy,
            content = """
                Block Puzzle Pro Privacy Policy
                
                1. Local Data Storage: All gameplay progress, scores, unlocked themes, daily challenges, and in-game coin balances are stored locally on your device using Android DataStore and Room. No account or registration is required.
                
                2. Offline Gameplay: Core puzzle gameplay works completely offline without an account or login.
                
                3. Advertising (Google AdMob): When connected to the internet, this app displays Banner, Interstitial, and optional Rewarded Video advertisements via the Google Mobile Ads SDK. Google may collect device identifiers and diagnostic data in accordance with Google's Privacy Policy and your consent choices managed via Google UMP.
                
                4. Contact & Support: For privacy inquiries or player support, contact us at hmartpk.com@gmail.com.
            """.trimIndent(),
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showTermsDialog) {
        LegalDocumentDialog(
            title = strings.termsAndConditions,
            content = """
                Block Puzzle Pro Terms & Conditions
                
                1. Virtual In-Game Coins: Coins earned in Block Puzzle Pro are virtual game items used exclusively to unlock visual themes and in-game features. Coins have no real-world monetary value and cannot be exchanged, withdrawn, or redeemed for cash.
                
                2. Optional Rewarded Ads: Watching rewarded video advertisements is completely optional. Rewards are granted only upon verified completion callbacks from the advertising SDK.
                
                3. Fair Play: This app is provided "as is" for entertainment purposes.
            """.trimIndent(),
            onDismiss = { showTermsDialog = false }
        )
    }

    if (showAboutDialog) {
        LegalDocumentDialog(
            title = strings.aboutApp,
            content = """
                Block Puzzle Pro v1.0
                
                • 8x8 Tactical Block Puzzle Engine
                • Daily Seeded Challenges & Streaks
                • 6 Original Visual Themes
                • 100% Offline Gameplay Support
                • Google Mobile Ads & UMP Consent Ready
                • Support: hmartpk.com@gmail.com
            """.trimIndent(),
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(strings.resetGameData) },
            text = { Text("This will permanently erase your local best scores, coin balance, daily streaks, and unlocked themes. Continue?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetData()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = CoralDanger)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    val theme = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = theme.surfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = theme.accentPrimary)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    testTag: String = ""
) {
    val theme = LocalGameTheme.current
    val tint = if (isDestructive) CoralDanger else theme.accentPrimary
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = theme.surfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isDestructive) CoralDanger else theme.textPrimary
                )
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = theme.textSecondary)
            }
        }
    }
}
