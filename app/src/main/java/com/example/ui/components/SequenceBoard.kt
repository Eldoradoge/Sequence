package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.BoardLayout
import com.example.model.GameState
import com.example.model.GridPos
import com.example.model.JackType
import com.example.model.SequenceLine
import com.example.model.Team
import com.example.ui.effects.BoardEffectsOverlay
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonMain
import com.example.ui.theme.FeltBase
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCrimson
import com.example.ui.theme.IvoryCard
import com.example.ui.theme.IvoryCardShade
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireGlow
import com.example.ui.theme.SapphireMain
import com.example.ui.theme.StrikeFlame
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutMid
import com.example.ui.theme.WildCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SequenceBoardContainer(
    game: GameState,
    validTargets: Set<GridPos>,
    shakeCounter: Int,
    shakeIntensity: Float,
    isZoomed: Boolean,
    hoveredCell: GridPos? = null,
    isHoverValid: Boolean = false,
    onGridBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Board impact shake on Jack / Sequence effects
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeCounter) {
        if (shakeCounter > 0 && shakeIntensity > 0f) {
            shakeOffset.snapTo(shakeIntensity)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.28f, stiffness = 750f),
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "target_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val selectedJackType = game.selectedCard?.jackType ?: JackType.NONE

    val boardContent: @Composable (Modifier) -> Unit = { boardModifier ->
        Box(
            modifier = boardModifier
                .graphicsLayer {
                    val s = shakeOffset.value
                    translationX = sin(s * 2.1f) * s
                    translationY = cos(s * 2.7f) * s * 0.55f
                }
                .shadow(18.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(WalnutMid, WalnutDark, WalnutMid),
                    ),
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(AntiqueGold, GoldDeep, GoldBright, GoldDeep)),
                    shape = RoundedCornerShape(14.dp),
                )
                .padding(5.dp),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(9.dp))
                    .background(FeltBase)
                    .onGloballyPositioned { coords ->
                        val topLeft = coords.positionInRoot()
                        onGridBoundsChanged(
                            Rect(
                                left = topLeft.x,
                                top = topLeft.y,
                                right = topLeft.x + coords.size.width,
                                bottom = topLeft.y + coords.size.height,
                            ),
                        )
                    },
            ) {
                val cellSize = maxWidth / BoardLayout.SIZE
                val rankFontSize = (cellSize.value * 0.33f).coerceIn(8.5f, 16f).sp
                val suitFontSize = (cellSize.value * 0.36f).coerceIn(9.5f, 18f).sp

                // 10x10 Grid
                Column(modifier = Modifier.fillMaxSize()) {
                    for (row in 0 until BoardLayout.SIZE) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            for (col in 0 until BoardLayout.SIZE) {
                                val pos = GridPos(row, col)
                                val boardCard = BoardLayout.cardAt(row, col)
                                val chipOwner = game.board[row][col]
                                val isCorner = BoardLayout.isCorner(row, col)
                                val isTarget = pos in validTargets
                                val isLocked = pos in game.lockedCells
                                val isLastMove = game.lastMove?.targetPos == pos
                                val isHovered = hoveredCell == pos

                                BoardCellView(
                                    pos = pos,
                                    isCorner = isCorner,
                                    rankLabel = boardCard?.rank?.label,
                                    suitSymbol = boardCard?.suit?.symbol,
                                    isRedSuit = boardCard?.suit?.isRed == true,
                                    chipOwner = chipOwner,
                                    isTarget = isTarget,
                                    isHovered = isHovered,
                                    isHoverValid = isHovered && isHoverValid,
                                    selectedJackType = selectedJackType,
                                    isLocked = isLocked,
                                    isLastMove = isLastMove,
                                    pulse = pulse,
                                    rankFontSize = rankFontSize,
                                    suitFontSize = suitFontSize,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(1.dp),
                                )
                            }
                        }
                    }
                }

                // Persistent translucent golden lines connecting completed sequences
                if (game.sequences.isNotEmpty()) {
                    SequenceLinesLayer(
                        sequences = game.sequences,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Big eye-candy particle & slash & shockwave effects overlay!
                BoardEffectsOverlay(
                    effect = game.activeEffect,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    if (isZoomed) {
        val hScroll = rememberScrollState()
        val vScroll = rememberScrollState()
        Box(
            modifier = modifier
                .horizontalScroll(hScroll)
                .verticalScroll(vScroll),
            contentAlignment = Alignment.Center,
        ) {
            boardContent(
                Modifier
                    .size(540.dp)
                    .padding(4.dp),
            )
        }
    } else {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center,
        ) {
            boardContent(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            )
        }
    }
}

@Composable
private fun BoardCellView(
    pos: GridPos,
    isCorner: Boolean,
    rankLabel: String?,
    suitSymbol: String?,
    isRedSuit: Boolean,
    chipOwner: Team?,
    isTarget: Boolean,
    isHovered: Boolean,
    isHoverValid: Boolean,
    selectedJackType: JackType,
    isLocked: Boolean,
    isLastMove: Boolean,
    pulse: Float,
    rankFontSize: androidx.compose.ui.unit.TextUnit,
    suitFontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
) {
    val highlightColor = when {
        isHovered && !isHoverValid -> StrikeFlame
        isHoverValid && selectedJackType == JackType.TWO_EYED -> WildCyan
        isHoverValid && selectedJackType == JackType.ONE_EYED -> StrikeFlame
        isHoverValid -> GoldBright
        !isTarget -> Color.Transparent
        selectedJackType == JackType.TWO_EYED -> WildCyan
        selectedJackType == JackType.ONE_EYED -> StrikeFlame
        else -> GoldBright
    }

    val cellBg = when {
        isCorner -> Brush.linearGradient(listOf(AntiqueGold, GoldDeep, WalnutMid))
        isHovered && !isHoverValid -> Brush.verticalGradient(
            listOf(Color(0xFFFFD8DE), Color(0xFFFFBDC7)),
        )
        isHoverValid && selectedJackType == JackType.TWO_EYED -> Brush.verticalGradient(
            listOf(Color(0xFFA8F6FF), Color(0xFF7BEBFF)),
        )
        isHoverValid && selectedJackType == JackType.NONE -> Brush.verticalGradient(
            listOf(Color(0xFFFFF3B0), Color(0xFFFFDC66)),
        )
        isTarget && selectedJackType == JackType.TWO_EYED -> Brush.verticalGradient(
            listOf(Color(0xFFD5FAFF), Color(0xFFB3F0FA)),
        )
        isTarget && selectedJackType == JackType.NONE -> Brush.verticalGradient(
            listOf(Color(0xFFFFF8D9), Color(0xFFFFEBA0)),
        )
        else -> Brush.verticalGradient(listOf(IvoryCard, IvoryCardShade))
    }

    val desc = when {
        isCorner -> "Corner wild free space"
        chipOwner != null -> "${rankLabel.orEmpty()}${suitSymbol.orEmpty()} occupied by ${chipOwner.displayName}" +
            (if (isLocked) " locked in sequence" else "") +
            (if (isTarget) ", drop one-eyed jack here to remove" else "")
        else -> "${rankLabel.orEmpty()}${suitSymbol.orEmpty()} empty" +
            (if (isTarget) ", drop card here to place chip" else "")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(cellBg)
            .semantics { contentDescription = desc }
            .testTag("cell_${pos.row}_${pos.col}"),
        contentAlignment = Alignment.Center,
    ) {
        if (isCorner) {
            CornerFreeCrest(modifier = Modifier.fillMaxSize())
        } else {
            val ink = if (isRedSuit) InkCrimson else InkBlack
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = rankLabel.orEmpty(),
                    color = if (chipOwner != null) ink.copy(alpha = 0.35f) else ink,
                    fontSize = rankFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = rankFontSize,
                )
                Text(
                    text = suitSymbol.orEmpty(),
                    color = if (chipOwner != null) ink.copy(alpha = 0.32f) else ink,
                    fontSize = suitFontSize,
                    fontWeight = FontWeight.Bold,
                    lineHeight = suitFontSize,
                )
            }
        }

        // Animated Chip placement
        if (chipOwner != null) {
            PokerChipOverlay(
                team = chipOwner,
                isLocked = isLocked,
                isRemovableTarget = isTarget && selectedJackType == JackType.ONE_EYED,
                pulse = pulse,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp),
            )
        }

        // Pulsing Target Highlight Ring (plus bold magnetic drop lock ring!)
        if (isTarget || isHovered) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = when {
                    isHovered -> 4.0f * density
                    selectedJackType == JackType.TWO_EYED -> 2.2f * density
                    else -> 3.2f * density
                }
                val alpha = when {
                    isHovered -> 1.0f
                    selectedJackType == JackType.TWO_EYED -> 0.35f + pulse * 0.48f
                    else -> 0.55f + pulse * 0.45f
                }
                drawRoundRect(
                    color = highlightColor.copy(alpha = alpha),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * density),
                    style = Stroke(width = stroke),
                )
                if ((selectedJackType == JackType.ONE_EYED && isTarget) || isHoverValid) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * if (isHoverValid) 0.45f else 0.42f
                    drawCircle(
                        color = highlightColor.copy(alpha = if (isHoverValid) 0.95f else 0.5f + pulse * 0.5f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = (if (isHoverValid) 2.6f else 2f) * density),
                    )
                }
            }
        }

        // Last Move indicator brackets
        if (isLastMove && !isTarget) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val len = size.minDimension * 0.28f
                val w = 2.1f * density
                val col = GoldBright
                // Top-left
                drawLine(col, Offset(0f, w / 2), Offset(len, w / 2), w)
                drawLine(col, Offset(w / 2, 0f), Offset(w / 2, len), w)
                // Top-right
                drawLine(col, Offset(size.width, w / 2), Offset(size.width - len, w / 2), w)
                drawLine(col, Offset(size.width - w / 2, 0f), Offset(size.width - w / 2, len), w)
                // Bottom-left
                drawLine(col, Offset(0f, size.height - w / 2), Offset(len, size.height - w / 2), w)
                drawLine(col, Offset(w / 2, size.height), Offset(w / 2, size.height - len), w)
                // Bottom-right
                drawLine(col, Offset(size.width, size.height - w / 2), Offset(size.width - len, size.height - w / 2), w)
                drawLine(col, Offset(size.width - w / 2, size.height), Offset(size.width - w / 2, size.height - len), w)
            }
        }
    }
}

@Composable
private fun CornerFreeCrest(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val rOuter = size.minDimension * 0.36f
        val rInner = size.minDimension * 0.16f

        drawCircle(
            color = WalnutDark.copy(alpha = 0.82f),
            radius = size.minDimension * 0.43f,
            center = c,
        )
        drawCircle(
            color = GoldBright,
            radius = size.minDimension * 0.41f,
            center = c,
            style = Stroke(width = size.minDimension * 0.06f),
        )
        val starPath = Path().apply {
            for (i in 0 until 8) {
                val radius = if (i % 2 == 0) rOuter else rInner
                val angle = (i * 45.0 - 90.0) * PI / 180.0
                val x = c.x + (cos(angle) * radius).toFloat()
                val y = c.y + (sin(angle) * radius).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(starPath, color = GoldBright)
    }
}

@Composable
private fun PokerChipOverlay(
    team: Team,
    isLocked: Boolean,
    isRemovableTarget: Boolean,
    pulse: Float,
    modifier: Modifier = Modifier,
) {
    val dropScale = remember(team) { Animatable(1.38f) }
    LaunchedEffect(team) {
        dropScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow),
        )
    }

    val coreColor = if (team == Team.SAPPHIRE) SapphireDeep else CrimsonDeep
    val rimColor = if (team == Team.SAPPHIRE) SapphireMain else CrimsonMain
    val glowColor = if (team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow

    Canvas(
        modifier = modifier.graphicsLayer {
            val s = dropScale.value * (if (isRemovableTarget) (0.94f + pulse * 0.09f) else 1f)
            scaleX = s
            scaleY = s
        },
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.46f

        // Ground shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.46f),
            radius = r,
            center = Offset(c.x, c.y + size.minDimension * 0.07f),
        )

        // Locked sequence gold aura ring
        if (isLocked) {
            drawCircle(
                color = AntiqueGold,
                radius = r * 1.08f,
                center = c,
            )
        }

        // Outer beveled ceramic rim
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor, rimColor, coreColor),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.45f,
            ),
            radius = r,
            center = c,
        )

        // Classic 6 poker chip notches around rim
        for (i in 0 until 6) {
            val a = (i * 60.0) * PI / 180.0
            val nx = c.x + (cos(a) * r * 0.86f).toFloat()
            val ny = c.y + (sin(a) * r * 0.86f).toFloat()
            drawCircle(
                color = if (isLocked) GoldBright else Color.White.copy(alpha = 0.82f),
                radius = r * 0.13f,
                center = Offset(nx, ny),
            )
        }

        // Inner recessed face
        drawCircle(
            color = coreColor,
            radius = r * 0.68f,
            center = c,
        )
        drawCircle(
            color = if (isLocked) GoldBright else glowColor.copy(alpha = 0.85f),
            radius = r * 0.66f,
            center = c,
            style = Stroke(width = (r * 0.10f).coerceAtLeast(1.2f)),
        )

        // Color-blind friendly inner emblem: Diamond (Sapphire) vs Crown/Circle Star (Crimson)
        if (team == Team.SAPPHIRE) {
            val d = r * 0.36f
            val path = Path().apply {
                moveTo(c.x, c.y - d)
                lineTo(c.x + d * 0.82f, c.y)
                lineTo(c.x, c.y + d)
                lineTo(c.x - d * 0.82f, c.y)
                close()
            }
            drawPath(path, color = if (isLocked) GoldBright else Color.White.copy(alpha = 0.92f))
        } else {
            // Bold inner ring + center dot for Crimson
            drawCircle(
                color = if (isLocked) GoldBright else Color.White.copy(alpha = 0.92f),
                radius = r * 0.28f,
                center = c,
                style = Stroke(width = (r * 0.14f).coerceAtLeast(1.2f)),
            )
            drawCircle(
                color = if (isLocked) GoldBright else Color.White.copy(alpha = 0.92f),
                radius = r * 0.11f,
                center = c,
            )
        }
    }
}

@Composable
private fun SequenceLinesLayer(
    sequences: List<SequenceLine>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cellW = size.width / BoardLayout.SIZE
        val cellH = size.height / BoardLayout.SIZE

        for (seq in sequences) {
            if (seq.cells.size < 2) continue
            val start = Offset((seq.cells.first().col + 0.5f) * cellW, (seq.cells.first().row + 0.5f) * cellH)
            val end = Offset((seq.cells.last().col + 0.5f) * cellW, (seq.cells.last().row + 0.5f) * cellH)
            drawSequenceBeam(start, end, cellW)
        }
    }
}

private fun DrawScope.drawSequenceBeam(
    start: Offset,
    end: Offset,
    cellW: Float,
) {
    drawLine(
        color = AntiqueGold.copy(alpha = 0.42f),
        start = start,
        end = end,
        strokeWidth = cellW * 0.34f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = GoldBright.copy(alpha = 0.72f),
        start = start,
        end = end,
        strokeWidth = cellW * 0.11f,
        cap = StrokeCap.Round,
    )
}
