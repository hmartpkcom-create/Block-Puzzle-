package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BlockColorPalette
import com.example.domain.model.BlockPiece
import com.example.domain.model.GameThemeSpec
import com.example.ui.theme.LocalGameTheme
import com.example.ui.viewmodel.ClearedCellEffect
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawBeveledBlock(
    topLeft: Offset,
    cellSize: Float,
    palette: BlockColorPalette,
    alpha: Float = 1f,
    highlightGlow: Boolean = false
) {
    val gap = cellSize * 0.06f
    val x = topLeft.x + gap
    val y = topLeft.y + gap
    val s = (cellSize - gap * 2f).coerceAtLeast(2f)
    val radius = s * 0.22f
    val bevel = (s * 0.14f).coerceAtLeast(1.5f)

    // Outer glow when part of a clearing line
    if (highlightGlow) {
        drawRoundRect(
            color = palette.glow.copy(alpha = 0.55f * alpha),
            topLeft = Offset(x - 2f, y - 2f),
            size = Size(s + 4f, s + 4f),
            cornerRadius = CornerRadius(radius + 2f, radius + 2f)
        )
    }

    // Core block gradient
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                palette.light.copy(alpha = alpha),
                palette.core.copy(alpha = alpha),
                palette.shadow.copy(alpha = alpha)
            ),
            start = Offset(x, y),
            end = Offset(x + s, y + s)
        ),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = CornerRadius(radius, radius)
    )

    // Top-left bevel highlight
    val topBevel = Path().apply {
        moveTo(x + radius, y)
        lineTo(x + s - radius, y)
        lineTo(x + s - bevel - radius * 0.4f, y + bevel)
        lineTo(x + bevel + radius * 0.4f, y + bevel)
        lineTo(x + bevel, y + s - bevel - radius * 0.4f)
        lineTo(x, y + s - radius)
        lineTo(x, y + radius)
        close()
    }
    drawPath(
        path = topBevel,
        color = Color.White.copy(alpha = 0.30f * alpha)
    )

    // Inner glossy face
    drawRoundRect(
        color = palette.core.copy(alpha = 0.72f * alpha),
        topLeft = Offset(x + bevel, y + bevel),
        size = Size((s - bevel * 2f).coerceAtLeast(1f), (s - bevel * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(radius * 0.65f, radius * 0.65f)
    )

    // Specular corner shine dot
    drawCircle(
        color = Color.White.copy(alpha = 0.45f * alpha),
        radius = (s * 0.08f).coerceAtLeast(1.5f),
        center = Offset(x + bevel * 1.4f, y + bevel * 1.4f)
    )

    // Crisp dark outline
    drawRoundRect(
        color = palette.shadow.copy(alpha = 0.65f * alpha),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = 1.2f)
    )
}

@Composable
fun BlockPieceView(
    piece: BlockPiece,
    cellSize: Dp,
    theme: GameThemeSpec = LocalGameTheme.current,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    val palette = theme.blockPalettes[piece.colorIndex % theme.blockPalettes.size]
    val widthDp = cellSize * piece.shape.cols
    val heightDp = cellSize * piece.shape.rows

    Canvas(modifier = modifier.size(width = widthDp, height = heightDp)) {
        val pxCell = size.width / piece.shape.cols
        for (cell in piece.shape.cells) {
            drawBeveledBlock(
                topLeft = Offset(cell.col * pxCell, cell.row * pxCell),
                cellSize = pxCell,
                palette = palette,
                alpha = alpha
            )
        }
    }
}

@Composable
fun ParticleBurstOverlay(
    effects: List<ClearedCellEffect>,
    boardSizePx: Float,
    theme: GameThemeSpec = LocalGameTheme.current,
    modifier: Modifier = Modifier
) {
    if (effects.isEmpty() || boardSizePx <= 0f) return

    val progress = remember(effects.firstOrNull()?.id) { Animatable(0f) }
    LaunchedEffect(effects.firstOrNull()?.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
        )
    }

    val t = progress.value
    val cellPx = boardSizePx / 8f

    Canvas(modifier = modifier) {
        val alpha = (1f - t).coerceIn(0f, 1f)
        for (effect in effects) {
            val palette = theme.blockPalettes[effect.colorIndex % theme.blockPalettes.size]
            val cx = (effect.point.col + 0.5f) * cellPx
            val cy = (effect.point.row + 0.5f) * cellPx

            // Expanding flash square
            val flashSize = cellPx * (1f - t * 0.4f)
            drawRoundRect(
                color = palette.light.copy(alpha = alpha * 0.65f),
                topLeft = Offset(cx - flashSize / 2f, cy - flashSize / 2f),
                size = Size(flashSize, flashSize),
                cornerRadius = CornerRadius(cellPx * 0.2f, cellPx * 0.2f)
            )

            // 4 radiating geometric shards per cleared cell
            for (k in 0 until 4) {
                val angle = (k * 90f + 45f) * (Math.PI / 180.0)
                val dist = t * cellPx * 0.95f
                val px = cx + (cos(angle) * dist).toFloat()
                val py = cy + (sin(angle) * dist).toFloat()
                val shardR = (cellPx * 0.14f) * (1f - t * 0.7f)
                drawCircle(
                    color = if (k % 2 == 0) palette.glow.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                    radius = shardR.coerceAtLeast(1f),
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
fun BlockPuzzleLogo(
    modifier: Modifier = Modifier,
    theme: GameThemeSpec = LocalGameTheme.current
) {
    val palettes = theme.blockPalettes
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Miniature 2x2 geometric emblem
        Canvas(modifier = Modifier.size(44.dp)) {
            val half = size.width / 2f
            drawBeveledBlock(Offset(0f, 0f), half, palettes[0 % palettes.size])
            drawBeveledBlock(Offset(half, 0f), half, palettes[1 % palettes.size])
            drawBeveledBlock(Offset(0f, half), half, palettes[2 % palettes.size])
            drawBeveledBlock(Offset(half, half), half, palettes[3 % palettes.size])
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "BLOCK PUZZLE",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                color = theme.textPrimary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(theme.accentPrimary, theme.accentSecondary)
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "PRO EDITION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    ),
                    color = theme.bgTop
                )
            }
        }
    }
}
