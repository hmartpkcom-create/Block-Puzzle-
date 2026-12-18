package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.domain.model.GameThemeId
import com.example.domain.model.GameThemes
import com.example.localization.LocalAppStrings
import com.example.ui.components.AdBannerContainer
import com.example.ui.components.drawBeveledBlock
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.MainUiState

@Composable
fun ThemesScreen(
    uiState: MainUiState,
    adManager: AdManager,
    onBack: () -> Unit,
    onSelectOrBuyTheme: (GameThemeId) -> Unit,
    onUnlockThemeWithAd: (Activity?, GameThemeId) -> Unit
) {
    BackHandler(onBack = onBack)
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current
    val activity = LocalContext.current as? Activity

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("themes_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = theme.textPrimary)
            }
            Text(
                text = strings.themes,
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
            items(GameThemes.all, key = { it.id.storageKey }) { spec ->
                val isUnlocked = spec.id.storageKey in uiState.prefs.unlockedThemeKeys
                val isSelected = spec.id.storageKey == uiState.prefs.selectedThemeKey

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = theme.surfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) theme.accentPrimary else theme.boardFrame,
                            shape = RoundedCornerShape(22.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mini live board preview
                        Canvas(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom)))
                                .padding(6.dp)
                        ) {
                            val cell = size.width / 3f
                            drawRoundRect(
                                color = spec.boardBackground,
                                cornerRadius = CornerRadius(12f, 12f),
                                size = Size(size.width, size.height)
                            )
                            val coords = listOf(0 to 0, 0 to 1, 1 to 1, 2 to 1, 2 to 2)
                            coords.forEachIndexed { idx, (r, c) ->
                                drawBeveledBlock(
                                    topLeft = Offset(c * cell, r * cell),
                                    cellSize = cell,
                                    palette = spec.blockPalettes[idx % spec.blockPalettes.size]
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = spec.id.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = theme.textPrimary
                                )
                                if (isSelected) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Active",
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    isSelected -> "Currently Active"
                                    isUnlocked -> "Unlocked"
                                    else -> "Unlock for ${spec.id.unlockCost} Coins or 1 Ad"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary
                            )

                            Spacer(Modifier.height(10.dp))

                            if (isUnlocked) {
                                Button(
                                    onClick = { onSelectOrBuyTheme(spec.id) },
                                    enabled = !isSelected,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = theme.accentPrimary,
                                        contentColor = theme.bgTop
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(if (isSelected) "Applied" else "Apply Theme")
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onSelectOrBuyTheme(spec.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GoldCoin,
                                            contentColor = theme.bgTop
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("${spec.id.unlockCost} Coins")
                                    }
                                    OutlinedButton(
                                        onClick = { onUnlockThemeWithAd(activity, spec.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Ad")
                                    }
                                }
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
