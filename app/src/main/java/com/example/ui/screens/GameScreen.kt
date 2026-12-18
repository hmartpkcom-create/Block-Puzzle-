package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.domain.engine.GameEngine
import com.example.domain.model.BlockPiece
import com.example.domain.model.GameMode
import com.example.domain.model.GridPoint
import com.example.domain.model.PlacementPreview
import com.example.localization.LocalAppStrings
import com.example.ui.components.BlockPieceView
import com.example.ui.components.DailyVictoryDialog
import com.example.ui.components.ExtraLifeOfferDialog
import com.example.ui.components.GameOverSummaryDialog
import com.example.ui.components.ParticleBurstOverlay
import com.example.ui.components.PauseGameDialog
import com.example.ui.components.drawBeveledBlock
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel
import kotlin.math.roundToInt

private data class ActiveDragState(
    val trayIndex: Int,
    val piece: BlockPiece,
    val fingerRootPosition: Offset,
    val preview: PlacementPreview?
)

@Composable
fun GameScreen(
    uiState: GameUiState,
    viewModel: GameViewModel,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    adReady: Boolean,
    adManager: AdManager,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onExitToHome: () -> Unit
) {
    val theme = LocalGameTheme.current
    val strings = LocalAppStrings.current
    val activity = LocalContext.current as? Activity
    val density = LocalDensity.current

    BackHandler {
        if (!uiState.isGameOver && !uiState.isPaused) {
            viewModel.setPaused(true)
        } else if (uiState.isPaused) {
            viewModel.setPaused(false)
        } else {
            onExitToHome()
        }
    }

    val animatedScore by animateIntAsState(targetValue = uiState.score, label = "score_anim")

    var boardRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var boardSizePx by remember { mutableStateOf(0f) }
    val slotCenters = remember { mutableMapOf<Int, Offset>() }
    var activeDrag by remember { mutableStateOf<ActiveDragState?>(null) }

    androidx.compose.runtime.LaunchedEffect(
        uiState.isPaused,
        uiState.isGameOver,
        uiState.showDailyVictoryDialog,
        uiState.showExtraLifeOffer
    ) {
        if (uiState.isPaused || uiState.isGameOver || uiState.showDailyVictoryDialog || uiState.showExtraLifeOffer) {
            activeDrag = null
        }
    }

    val cellSizePx = if (boardSizePx > 0f) boardSizePx / GameEngine.BOARD_SIZE else 0f
    val liftAboveFingerPx = with(density) { 86.dp.toPx() }

    fun updateDragPosition(trayIndex: Int, piece: BlockPiece, fingerRootPos: Offset) {
        val liftedCenter = Offset(fingerRootPos.x, fingerRootPos.y - liftAboveFingerPx)
        val preview = if (cellSizePx > 0f) {
            val pieceWidthPx = piece.shape.cols * cellSizePx
            val pieceHeightPx = piece.shape.rows * cellSizePx
            val pieceTopLeftX = liftedCenter.x - pieceWidthPx / 2f
            val pieceTopLeftY = liftedCenter.y - pieceHeightPx / 2f

            val relCol = ((pieceTopLeftX - boardRootTopLeft.x) / cellSizePx).roundToInt()
            val relRow = ((pieceTopLeftY - boardRootTopLeft.y) / cellSizePx).roundToInt()

            if (relRow in -2..(GameEngine.BOARD_SIZE + 1) && relCol in -2..(GameEngine.BOARD_SIZE + 1)) {
                viewModel.computePlacementPreview(piece, relRow, relCol)
            } else null
        } else null

        activeDrag = ActiveDragState(
            trayIndex = trayIndex,
            piece = piece,
            fingerRootPosition = fingerRootPos,
            preview = preview
        )
    }

    // Root container tracks floating dragged block across entire screen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.setPaused(true) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(theme.surfaceCard)
                        .testTag("game_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = strings.pause,
                        tint = theme.textPrimary
                    )
                }

                // Best Score Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceCard)
                        .border(1.dp, theme.boardFrame, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = strings.best,
                        tint = GoldCoin,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${uiState.bestScore}",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.textPrimary
                    )
                }

                // Coins Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceCard)
                        .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = strings.coins,
                        tint = GoldCoin,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${uiState.coins}",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.textPrimary
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Daily Goal Progress Strip (if Daily Challenge mode)
            if (uiState.mode == GameMode.DAILY_CHALLENGE && uiState.dailySpec != null) {
                val spec = uiState.dailySpec
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = theme.surfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "DAILY: ${spec.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldCoin
                            )
                            Text(
                                text = "${uiState.dailyGoalProgress.coerceAtMost(spec.targetValue)} / ${spec.targetValue}",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textPrimary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (uiState.dailyGoalProgress.toFloat() / spec.targetValue).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = GoldCoin,
                            trackColor = theme.boardBackground
                        )
                    }
                }
            }

            // Score + Combo Display
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$animatedScore",
                    style = MaterialTheme.typography.displayLarge,
                    color = theme.textPrimary,
                    modifier = Modifier.testTag("game_score_text")
                )
                if (uiState.comboCount >= 2) {
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(theme.accentSecondary.copy(alpha = 0.22f))
                            .border(1.dp, theme.accentSecondary, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${strings.combo} x${uiState.comboCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = theme.accentSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Interactive 8x8 Board
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val maxBoardDp = minOf(maxWidth, maxHeight, 380.dp)
                val preview = activeDrag?.preview
                val draggedPiece = activeDrag?.piece

                Box(
                    modifier = Modifier
                        .size(maxBoardDp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(theme.boardFrame)
                        .padding(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(theme.boardBackground)
                            .onGloballyPositioned { coords ->
                                boardRootTopLeft = coords.positionInRoot()
                                boardSizePx = coords.size.width.toFloat()
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cSize = size.width / GameEngine.BOARD_SIZE
                            val gap = cSize * 0.06f

                            // 1. Draw empty grid cells
                            for (r in 0 until GameEngine.BOARD_SIZE) {
                                for (c in 0 until GameEngine.BOARD_SIZE) {
                                    val x = c * cSize + gap
                                    val y = r * cSize + gap
                                    val s = cSize - gap * 2f
                                    drawRoundRect(
                                        color = theme.emptyCell,
                                        topLeft = Offset(x, y),
                                        size = Size(s, s),
                                        cornerRadius = CornerRadius(s * 0.2f, s * 0.2f)
                                    )
                                    drawRoundRect(
                                        color = theme.emptyCellBorder.copy(alpha = 0.45f),
                                        topLeft = Offset(x, y),
                                        size = Size(s, s),
                                        cornerRadius = CornerRadius(s * 0.2f, s * 0.2f),
                                        style = Stroke(width = 1f)
                                    )
                                }
                            }

                            // 2. Draw occupied board blocks (highlight if part of impending line clear!)
                            for (r in 0 until GameEngine.BOARD_SIZE) {
                                for (c in 0 until GameEngine.BOARD_SIZE) {
                                    val cell = uiState.board[GameEngine.index(r, c)]
                                    if (cell.occupied) {
                                        val willClear = preview?.isValid == true &&
                                            (r in preview.willClearRows || c in preview.willClearCols)
                                        val palette = if (willClear && draggedPiece != null) {
                                            theme.blockPalettes[draggedPiece.colorIndex % theme.blockPalettes.size]
                                        } else {
                                            theme.blockPalettes[cell.colorIndex % theme.blockPalettes.size]
                                        }
                                        drawBeveledBlock(
                                            topLeft = Offset(c * cSize, r * cSize),
                                            cellSize = cSize,
                                            palette = palette,
                                            highlightGlow = willClear
                                        )
                                    }
                                }
                            }

                            // 3. Draw placement preview cells
                            if (preview != null && draggedPiece != null) {
                                val dragPalette = theme.blockPalettes[draggedPiece.colorIndex % theme.blockPalettes.size]
                                for (pt in preview.previewCells) {
                                    if (preview.isValid) {
                                        drawBeveledBlock(
                                            topLeft = Offset(pt.col * cSize, pt.row * cSize),
                                            cellSize = cSize,
                                            palette = dragPalette,
                                            alpha = 0.48f,
                                            highlightGlow = pt.row in preview.willClearRows || pt.col in preview.willClearCols
                                        )
                                    } else {
                                        val x = pt.col * cSize + gap
                                        val y = pt.row * cSize + gap
                                        val s = cSize - gap * 2f
                                        drawRoundRect(
                                            color = CoralDanger.copy(alpha = 0.35f),
                                            topLeft = Offset(x, y),
                                            size = Size(s, s),
                                            cornerRadius = CornerRadius(s * 0.2f, s * 0.2f)
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Particle bursts on line clears
                        ParticleBurstOverlay(
                            effects = uiState.clearedEffects,
                            boardSizePx = boardSizePx,
                            theme = theme,
                            modifier = Modifier.fillMaxSize()
                        )

                        // 5. Floating Combo Callout
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.comboCallout != null,
                            enter = scaleIn(spring()) + fadeIn(),
                            exit = scaleOut() + fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = theme.surfaceCard.copy(alpha = 0.94f),
                                modifier = Modifier.border(2.dp, GoldCoin, RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = uiState.comboCallout ?: "",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GoldCoin,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3 Draggable Pieces Tray
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = theme.surfaceCard.copy(alpha = 0.85f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .border(1.dp, theme.boardFrame.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (slotIndex in 0 until 3) {
                        val piece = uiState.tray.getOrNull(slotIndex)
                        val isCurrentlyDragging = activeDrag?.trayIndex == slotIndex

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(104.dp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    slotCenters[slotIndex] = Offset(
                                        pos.x + coords.size.width / 2f,
                                        pos.y + coords.size.height / 2f
                                    )
                                }
                                .then(
                                    if (piece != null && !uiState.isPaused && !uiState.isGameOver) {
                                        Modifier.pointerInput(piece.instanceId) {
                                            var currentFinger = Offset.Zero
                                            detectDragGestures(
                                                onDragStart = { localOffset ->
                                                    val slotOrigin = slotCenters[slotIndex]?.let {
                                                        Offset(
                                                            it.x - size.width / 2f,
                                                            it.y - size.height / 2f
                                                        )
                                                    } ?: Offset.Zero
                                                    currentFinger = slotOrigin + localOffset
                                                    updateDragPosition(slotIndex, piece, currentFinger)
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    currentFinger += dragAmount
                                                    updateDragPosition(slotIndex, piece, currentFinger)
                                                },
                                                onDragEnd = {
                                                    val dropPreview = activeDrag?.preview
                                                    if (dropPreview != null && dropPreview.isValid) {
                                                        viewModel.placePiece(
                                                            trayIndex = slotIndex,
                                                            anchorRow = dropPreview.anchorRow,
                                                            anchorCol = dropPreview.anchorCol
                                                        )
                                                    }
                                                    activeDrag = null
                                                },
                                                onDragCancel = {
                                                    activeDrag = null
                                                }
                                            )
                                        }
                                    } else Modifier
                                )
                                .testTag("tray_slot_$slotIndex"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != null && !isCurrentlyDragging) {
                                val maxDim = maxOf(piece.shape.rows, piece.shape.cols)
                                val previewCellDp = when {
                                    maxDim >= 5 -> 16.dp
                                    maxDim == 4 -> 19.dp
                                    else -> 22.dp
                                }
                                val canFit = GameEngine.canShapeFitAnywhere(uiState.board, piece.shape)
                                BlockPieceView(
                                    piece = piece,
                                    cellSize = previewCellDp,
                                    theme = theme,
                                    alpha = if (canFit) 1f else 0.45f
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Functional Gameplay Controls: Undo, Shuffle (Ad), Restart
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.performFreeOrAdUndo(activity) },
                    enabled = uiState.canUndo && !uiState.isGameOver,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("game_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = strings.undo, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (uiState.freeUndoRemaining > 0) "${strings.undo} (1)" else "${strings.undo} (Ad)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = { viewModel.shuffleTrayWithAd(activity) },
                    enabled = !uiState.isGameOver,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.surfaceElevated,
                        contentColor = theme.accentPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("game_shuffle_button")
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = strings.shuffle, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("${strings.shuffle} (Ad)", style = MaterialTheme.typography.labelLarge)
                }

                IconButton(
                    onClick = { viewModel.restartGame() },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.surfaceCard)
                        .border(1.dp, theme.boardFrame, RoundedCornerShape(14.dp))
                        .testTag("game_restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.restart,
                        tint = theme.textPrimary
                    )
                }
            }
        }

        // Floating dragged piece rendered at full board cell size above user's finger
        val drag = activeDrag
        if (drag != null && cellSizePx > 0f) {
            val cellDp = with(density) { cellSizePx.toDp() }
            val pieceW = cellSizePx * drag.piece.shape.cols
            val pieceH = cellSizePx * drag.piece.shape.rows
            val offsetX = (drag.fingerRootPosition.x - pieceW / 2f).roundToInt()
            val offsetY = (drag.fingerRootPosition.y - liftAboveFingerPx - pieceH / 2f).roundToInt()

            Box(
                modifier = Modifier.offset { IntOffset(offsetX, offsetY) }
            ) {
                BlockPieceView(
                    piece = drag.piece,
                    cellSize = cellDp,
                    theme = theme,
                    alpha = 0.94f
                )
            }
        }
    }

    // Dialogs
    if (uiState.isPaused) {
        PauseGameDialog(
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled,
            onToggleSound = onToggleSound,
            onToggleMusic = onToggleMusic,
            onResume = { viewModel.setPaused(false) },
            onRestart = { viewModel.restartGame() },
            onGoHome = onExitToHome
        )
    }

    if (uiState.showDailyVictoryDialog && uiState.dailySpec != null) {
        DailyVictoryDialog(
            challengeTitle = uiState.dailySpec.title,
            rewardCoins = uiState.dailySpec.rewardCoins,
            doubleClaimed = uiState.dailyVictoryDoubleClaimed,
            onWatchAdToDouble = { viewModel.watchAdToDoubleDailyCoins(activity) },
            onClose = { viewModel.dismissDailyVictoryDialog() }
        )
    }

    if (uiState.showExtraLifeOffer) {
        ExtraLifeOfferDialog(
            score = uiState.score,
            adReady = adReady,
            onWatchAdToContinue = { viewModel.watchAdForExtraLife(activity) },
            onDecline = { viewModel.declineExtraLifeAndFinish(activity) }
        )
    } else if (uiState.isGameOver) {
        GameOverSummaryDialog(
            score = uiState.score,
            bestScore = uiState.bestScore,
            linesCleared = uiState.linesClearedInRun,
            maxCombo = uiState.maxComboInRun,
            isNewBest = uiState.isNewBestScore,
            adManager = adManager,
            onPlayAgain = { viewModel.restartGame() },
            onGoHome = onExitToHome
        )
    }
}
