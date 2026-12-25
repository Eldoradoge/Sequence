package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Card
import com.example.model.JackType
import com.example.model.Team
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonMain
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCrimson
import com.example.ui.theme.IvoryCard
import com.example.ui.theme.IvoryCardShade
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireGlow
import com.example.ui.theme.SapphireMain
import com.example.ui.theme.StrikeAmber
import com.example.ui.theme.StrikeFlame
import com.example.ui.theme.WildCyan
import com.example.ui.theme.WildEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Floating dragged piece rendered in the root screen overlay.
 * Smoothly morphs from the playing card (morph = 0f) into a gleaming 3D poker chip
 * (or fiery target-breaker crest for One-Eyed Jacks) as the player drags onto the board!
 */
@Composable
fun DraggedCardToChipOverlay(
    card: Card,
    team: Team,
    positionInRoot: Offset,
    morphProgress: Float,
    isOverBoard: Boolean,
    isValidHover: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val clampedMorph = morphProgress.coerceIn(0f, 1f)
    val cardAlpha = (1f - (clampedMorph * 1.35f)).coerceIn(0f, 1f)
    val chipAlpha = ((clampedMorph - 0.15f) / 0.65f).coerceIn(0f, 1f)

    val boxSizeDp = 96.dp
    val halfBoxPx = with(density) { (boxSizeDp / 2).toPx() }

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    x = (positionInRoot.x - halfBoxPx).roundToInt(),
                    y = (positionInRoot.y - halfBoxPx).roundToInt(),
                )
            }
            .size(boxSizeDp),
        contentAlignment = Alignment.Center,
    ) {
        // Playing Card Layer (shrinks & spins gently as it transforms into the chip)
        if (cardAlpha > 0.01f) {
            val cardScale = 1.12f - clampedMorph * 0.55f
            val cardBorder = when {
                card.isWildPlace -> WildCyan
                card.isWildRemove -> StrikeFlame
                else -> AntiqueGold
            }
            val ink = if (card.suit.isRed) InkCrimson else InkBlack
            val bg = when {
                card.isWildPlace -> Brush.verticalGradient(listOf(Color(0xFFEFFFFF), Color(0xFFD6F7FA)))
                card.isWildRemove -> Brush.verticalGradient(listOf(Color(0xFFFFF2F4), Color(0xFFFFDCE2)))
                else -> Brush.verticalGradient(listOf(IvoryCard, IvoryCardShade))
            }

            Surface(
                modifier = Modifier
                    .size(width = 60.dp, height = 86.dp)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        rotationY = clampedMorph * 72f
                        cameraDistance = 12f * density.density
                        alpha = cardAlpha
                    },
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 16.dp,
                color = Color.Transparent,
                border = BorderStroke(2.5.dp, cardBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bg)
                        .padding(5.dp),
                ) {
                    Column(modifier = Modifier.align(Alignment.TopStart)) {
                        Text(
                            text = card.rank.label,
                            color = ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 15.sp,
                        )
                        Text(
                            text = card.suit.symbol,
                            color = ink,
                            fontSize = 13.sp,
                            lineHeight = 13.sp,
                        )
                    }
                    when (card.jackType) {
                        JackType.TWO_EYED -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Icon(Icons.Rounded.Visibility, null, tint = Color(0xFF00838F), modifier = Modifier.size(14.dp))
                                    Icon(Icons.Rounded.Visibility, null, tint = Color(0xFF00838F), modifier = Modifier.size(14.dp))
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("WILD", color = Color(0xFF006978), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        JackType.ONE_EYED -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Rounded.RemoveRedEye, null, tint = StrikeFlame, modifier = Modifier.size(20.dp))
                                Text("CUT", color = StrikeFlame, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        JackType.NONE -> {
                            Text(
                                text = card.suit.symbol,
                                color = ink,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                    }
                }
            }
        }

        // Morphed Chip Layer (expands with gleaming aura as card turns into chip!)
        if (chipAlpha > 0.01f) {
            val chipScale = (0.45f + clampedMorph * 0.65f) * if (isValidHover) 1.15f else 1f
            val glowAuraColor = when {
                isOverBoard && !isValidHover -> StrikeFlame.copy(alpha = 0.55f)
                isValidHover && card.isWildPlace -> WildCyan
                isValidHover && card.isWildRemove -> StrikeFlame
                isValidHover -> GoldBright
                card.isWildPlace -> WildCyan.copy(alpha = 0.55f)
                card.isWildRemove -> StrikeFlame.copy(alpha = 0.55f)
                else -> (if (team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow).copy(alpha = 0.4f)
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = chipScale
                        scaleY = chipScale
                        alpha = chipAlpha
                    },
                contentAlignment = Alignment.Center,
            ) {
                // Soft outer halo indicating valid / invalid drop zone
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowAuraColor.copy(alpha = 0.72f), Color.Transparent),
                            center = center,
                            radius = size.minDimension * 0.5f,
                        ),
                        radius = size.minDimension * 0.5f,
                    )
                }

                if (card.isWildRemove) {
                    // One-Eyed Jack morphed into fiery Chip-Breaker crosshair disc!
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(12.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(StrikeAmber, StrikeFlame, Color(0xFF7D0A22))),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isOverBoard && !isValidHover) Icons.Rounded.Block else Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                } else {
                    // Standard Chip or Two-Eyed Wild Jack Chip!
                    val core = if (team == Team.SAPPHIRE) SapphireDeep else CrimsonDeep
                    val rim = if (team == Team.SAPPHIRE) SapphireMain else CrimsonMain
                    val glow = if (team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow

                    Canvas(
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(14.dp, CircleShape),
                    ) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.47f

                        // Outer Wild Cyan/Gold ring for 2-Eyed Jack
                        if (card.isWildPlace) {
                            drawCircle(
                                brush = Brush.sweepGradient(listOf(WildCyan, GoldBright, WildEmerald, WildCyan)),
                                radius = r * 1.07f,
                                center = c,
                                style = Stroke(width = r * 0.16f),
                            )
                        }

                        // Beveled ceramic chip body
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glow, rim, core),
                                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                                radius = r * 1.45f,
                            ),
                            radius = r,
                            center = c,
                        )

                        // 6 Classic poker chip rim stripes
                        for (i in 0 until 6) {
                            val a = (i * 60.0) * PI / 180.0
                            val nx = c.x + (cos(a) * r * 0.85f).toFloat()
                            val ny = c.y + (sin(a) * r * 0.85f).toFloat()
                            drawCircle(
                                color = if (card.isWildPlace) GoldBright else Color.White.copy(alpha = 0.88f),
                                radius = r * 0.13f,
                                center = Offset(nx, ny),
                            )
                        }

                        // Inner recessed ring
                        drawCircle(color = core, radius = r * 0.67f, center = c)
                        drawCircle(
                            color = if (isValidHover) GoldBright else glow.copy(alpha = 0.9f),
                            radius = r * 0.65f,
                            center = c,
                            style = Stroke(width = r * 0.10f),
                        )

                        // Team color-blind friendly emblem
                        if (team == Team.SAPPHIRE) {
                            val d = r * 0.36f
                            val path = Path().apply {
                                moveTo(c.x, c.y - d)
                                lineTo(c.x + d * 0.82f, c.y)
                                lineTo(c.x, c.y + d)
                                lineTo(c.x - d * 0.82f, c.y)
                                close()
                            }
                            drawPath(path, color = Color.White.copy(alpha = 0.95f))
                        } else {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.95f),
                                radius = r * 0.28f,
                                center = c,
                                style = Stroke(width = r * 0.14f),
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.95f),
                                radius = r * 0.11f,
                                center = c,
                            )
                        }
                    }

                    // Sparkle badge for 2-Eyed Jack Wild chip
                    if (card.isWildPlace && (!isOverBoard || isValidHover)) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(18.dp),
                        )
                    }

                    // Crisp "cannot drop here" badge when hovering invalid board space
                    if (isOverBoard && !isValidHover) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(StrikeFlame.copy(alpha = 0.92f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Invalid space",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
