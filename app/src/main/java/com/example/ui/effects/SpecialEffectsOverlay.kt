package com.example.ui.effects

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GridPos
import com.example.model.SpecialEffectEvent
import com.example.model.SpecialEffectType
import com.example.model.Team
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonMain
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SapphireGlow
import com.example.ui.theme.SapphireMain
import com.example.ui.theme.StrikeAmber
import com.example.ui.theme.StrikeFlame
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WildCyan
import com.example.ui.theme.WildEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val spinSpeed: Float,
    val gravity: Float,
    val kind: Int, // 0=circle, 1=diamond/shard, 2=ribbon, 3=star
    val delay: Float,
)

/**
 * Renders high-impact eye-candy overlays directly over the 10x10 board:
 * - Two-Eyed Jack Wild Surge (cyan/gold shockwave, rotating sunbeams, glittering diamond burst)
 * - One-Eyed Jack Shatter (crimson/amber diagonal slash, ceramic shard explosion, recoil flash)
 * - Royal Sequence Beam (sweeping gold ribbon connecting all 5 chips + golden confetti fountain)
 */
@Composable
fun BoardEffectsOverlay(
    effect: SpecialEffectEvent?,
    modifier: Modifier = Modifier,
) {
    if (effect == null) return

    val progress = remember(effect.id) { Animatable(0f) }

    val durationMs = remember(effect.id) {
        when (effect.type) {
            SpecialEffectType.NORMAL_PLACE -> 420
            SpecialEffectType.DEAD_CARD_SWAP -> 450
            SpecialEffectType.WILD_TWO_EYED_JACK -> 1500
            SpecialEffectType.ONE_EYED_JACK_REMOVE -> 1450
            SpecialEffectType.SEQUENCE_FORMED -> 2300
            SpecialEffectType.GAME_WON -> 2600
        }
    }

    val particles = remember(effect.id) {
        val rng = Random(effect.id)
        val count = when (effect.type) {
            SpecialEffectType.NORMAL_PLACE -> 10
            SpecialEffectType.WILD_TWO_EYED_JACK -> 60
            SpecialEffectType.ONE_EYED_JACK_REMOVE -> 48
            SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> 105
            SpecialEffectType.DEAD_CARD_SWAP -> 0
        }
        val palette = when (effect.type) {
            SpecialEffectType.WILD_TWO_EYED_JACK -> listOf(WildCyan, WildEmerald, GoldBright, AntiqueGold, Color.White)
            SpecialEffectType.ONE_EYED_JACK_REMOVE -> {
                val victimColor = if (effect.team == Team.SAPPHIRE) CrimsonMain else SapphireMain
                val victimGlow = if (effect.team == Team.SAPPHIRE) CrimsonGlow else SapphireGlow
                listOf(StrikeFlame, StrikeAmber, victimColor, victimGlow, GoldBright)
            }
            SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> {
                val teamGlow = if (effect.team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow
                listOf(GoldBright, AntiqueGold, Color.White, teamGlow, WildCyan)
            }
            else -> listOf(if (effect.team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow, GoldBright)
        }
        List(count) { idx ->
            val kind = when (effect.type) {
                SpecialEffectType.ONE_EYED_JACK_REMOVE -> if (idx % 3 == 0) 0 else 1
                SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> idx % 4
                SpecialEffectType.WILD_TWO_EYED_JACK -> if (idx % 2 == 0) 3 else 1
                else -> 0
            }
            Particle(
                angle = (rng.nextFloat() * 2f * PI.toFloat()),
                speed = when (effect.type) {
                    SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> 0.25f + rng.nextFloat() * 0.95f
                    SpecialEffectType.ONE_EYED_JACK_REMOVE -> 0.30f + rng.nextFloat() * 0.85f
                    SpecialEffectType.WILD_TWO_EYED_JACK -> 0.22f + rng.nextFloat() * 0.78f
                    else -> 0.08f + rng.nextFloat() * 0.16f
                },
                size = when (effect.type) {
                    SpecialEffectType.NORMAL_PLACE -> 2.5f + rng.nextFloat() * 3.5f
                    else -> 5f + rng.nextFloat() * 10f
                },
                color = palette[idx % palette.size],
                spinSpeed = (rng.nextFloat() - 0.5f) * 900f,
                gravity = when (effect.type) {
                    SpecialEffectType.ONE_EYED_JACK_REMOVE -> 0.85f
                    SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> 0.55f
                    else -> 0.18f
                },
                kind = kind,
                delay = if (effect.type == SpecialEffectType.SEQUENCE_FORMED || effect.type == SpecialEffectType.GAME_WON) {
                    rng.nextFloat() * 0.28f
                } else 0f,
            )
        }
    }

    LaunchedEffect(effect.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing),
        )
    }

    val p = progress.value
    if (p >= 0.999f) return

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / 10f
            val cellH = size.height / 10f
            val origin = effect.targetPos?.let {
                Offset((it.col + 0.5f) * cellW, (it.row + 0.5f) * cellH)
            } ?: Offset(size.width / 2f, size.height / 2f)

            val maxDim = size.maxDimension

            when (effect.type) {
                SpecialEffectType.NORMAL_PLACE -> {
                    drawNormalRipple(origin, maxDim, p, effect.team)
                    drawParticles(origin, particles, p, maxDim)
                }

                SpecialEffectType.WILD_TWO_EYED_JACK -> {
                    drawWildJackSurge(origin, maxDim, p)
                    drawParticles(origin, particles, p, maxDim)
                }

                SpecialEffectType.ONE_EYED_JACK_REMOVE -> {
                    drawOneEyedJackShatter(origin, maxDim, p)
                    drawParticles(origin, particles, p, maxDim)
                }

                SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> {
                    drawSequenceCelebration(
                        sequenceCells = effect.sequenceLines.flatMap { it.cells },
                        lines = effect.sequenceLines.map { it.cells },
                        cellW = cellW,
                        cellH = cellH,
                        maxDim = maxDim,
                        p = p,
                    )
                    val fountainOrigin = Offset(size.width / 2f, size.height * 0.42f)
                    drawParticles(fountainOrigin, particles, p, maxDim * 1.15f)
                }

                SpecialEffectType.DEAD_CARD_SWAP -> Unit
            }
        }

        // Dramatic Crest Banner for Major Events
        val bannerInfo = when (effect.type) {
            SpecialEffectType.WILD_TWO_EYED_JACK -> Triple(
                stringResource(R.string.banner_wild_jack),
                "Two-Eyed Wild Surge",
                WildCyan,
            )
            SpecialEffectType.ONE_EYED_JACK_REMOVE -> Triple(
                stringResource(R.string.banner_one_eyed_jack),
                "Enemy Chip Shattered!",
                StrikeFlame,
            )
            SpecialEffectType.SEQUENCE_FORMED -> Triple(
                stringResource(R.string.banner_sequence),
                "${effect.team.displayName} Locks 5-in-a-Row!",
                AntiqueGold,
            )
            else -> null
        }

        if (bannerInfo != null) {
            val (title, subtitle, accent) = bannerInfo
            val enter = FastOutSlowInEasing.transform((p / 0.18f).coerceIn(0f, 1f))
            val exit = (1f - ((p - 0.72f) / 0.28f).coerceIn(0f, 1f))
            val alpha = (enter * exit).coerceIn(0f, 1f)
            val scale = when {
                p < 0.14f -> 0.55f + 0.58f * FastOutSlowInEasing.transform(p / 0.14f)
                p < 0.24f -> 1.13f - 0.13f * FastOutSlowInEasing.transform((p - 0.14f) / 0.10f)
                else -> 1f + (p - 0.24f) * 0.04f
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        translationY = (1f - enter) * -28f - (1f - exit) * 20f
                    },
                color = WalnutDark.copy(alpha = 0.94f),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 18.dp,
                border = androidx.compose.foundation.BorderStroke(2.5.dp, accent),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = accent,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = GoldBright,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Sustained golden/team fireworks overlay for the Victory screen.
 */
@Composable
fun VictoryFireworksOverlay(
    winner: Team,
    modifier: Modifier = Modifier,
) {
    val loopProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            loopProgress.snapTo(0f)
            loopProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2800, easing = LinearEasing),
            )
        }
    }

    val p = loopProgress.value
    val teamColor = if (winner == Team.SAPPHIRE) SapphireMain else CrimsonMain
    val teamGlow = if (winner == Team.SAPPHIRE) SapphireGlow else CrimsonGlow

    val bursts = remember(winner) {
        listOf(
            Triple(0.22f, 0.22f, 0.0f),
            Triple(0.78f, 0.18f, 0.28f),
            Triple(0.50f, 0.14f, 0.52f),
            Triple(0.30f, 0.42f, 0.72f),
            Triple(0.75f, 0.40f, 0.84f),
        )
    }

    val sparkSets = remember(winner) {
        val colors = listOf(GoldBright, AntiqueGold, teamColor, teamGlow, Color.White, WildCyan)
        bursts.mapIndexed { bIdx, _ ->
            val rng = Random(1000 + bIdx * 37)
            List(28) { i ->
                Particle(
                    angle = (i / 28f) * 2f * PI.toFloat() + rng.nextFloat() * 0.18f,
                    speed = 0.16f + rng.nextFloat() * 0.24f,
                    size = 4f + rng.nextFloat() * 6f,
                    color = colors[(bIdx + i) % colors.size],
                    spinSpeed = 240f,
                    gravity = 0.35f,
                    kind = if (i % 3 == 0) 3 else 0,
                    delay = 0f,
                )
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val maxDim = size.maxDimension
        bursts.forEachIndexed { idx, (fx, fy, offset) ->
            val localP = ((p - offset + 1f) % 1f)
            if (localP < 0.65f) {
                val norm = (localP / 0.65f).coerceIn(0f, 1f)
                val center = Offset(size.width * fx, size.height * fy)
                // Expanding halo
                drawCircle(
                    color = GoldBright.copy(alpha = (1f - norm) * 0.35f),
                    radius = norm * maxDim * 0.16f,
                    center = center,
                    style = Stroke(width = (1f - norm) * 5f),
                )
                drawParticles(center, sparkSets[idx], norm, maxDim * 0.72f)
            }
        }
    }
}

private fun DrawScope.drawNormalRipple(
    origin: Offset,
    maxDim: Float,
    p: Float,
    team: Team,
) {
    val color = if (team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow
    val eased = FastOutSlowInEasing.transform(p)
    drawCircle(
        color = color.copy(alpha = (1f - eased) * 0.72f),
        radius = eased * maxDim * 0.14f,
        center = origin,
        style = Stroke(width = (1f - eased) * 7f),
    )
}

private fun DrawScope.drawWildJackSurge(
    origin: Offset,
    maxDim: Float,
    p: Float,
) {
    val flashAlpha = ((1f - p * 3.8f)).coerceIn(0f, 1f)
    if (flashAlpha > 0f) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(WildCyan.copy(alpha = flashAlpha * 0.55f), Color.Transparent),
                center = origin,
                radius = maxDim * 0.78f,
            ),
        )
    }

    // Rotating sunbeams
    val rayAlpha = ((1f - p) * 0.62f).coerceIn(0f, 1f)
    val rayLen = maxDim * (0.14f + FastOutSlowInEasing.transform(p) * 0.42f)
    rotate(degrees = p * 95f, pivot = origin) {
        for (i in 0 until 12) {
            val angle = (i * 30f) * PI.toFloat() / 180f
            val end = Offset(
                origin.x + cos(angle) * rayLen,
                origin.y + sin(angle) * rayLen,
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        (if (i % 2 == 0) WildCyan else GoldBright).copy(alpha = rayAlpha),
                        Color.Transparent,
                    ),
                    start = origin,
                    end = end,
                ),
                start = origin,
                end = end,
                strokeWidth = if (i % 2 == 0) 9f else 5f,
                cap = StrokeCap.Round,
            )
        }
    }

    // Triple shockwave rings
    for (ring in 0 until 3) {
        val rp = ((p - ring * 0.08f) / 0.72f).coerceIn(0f, 1f)
        if (rp > 0f && rp < 1f) {
            val eased = FastOutSlowInEasing.transform(rp)
            val col = when (ring) {
                0 -> GoldBright
                1 -> WildCyan
                else -> WildEmerald
            }
            drawCircle(
                color = col.copy(alpha = (1f - eased) * 0.85f),
                radius = eased * maxDim * (0.28f + ring * 0.14f),
                center = origin,
                style = Stroke(width = (1f - eased) * (10f - ring * 2f)),
            )
        }
    }
}

private fun DrawScope.drawOneEyedJackShatter(
    origin: Offset,
    maxDim: Float,
    p: Float,
) {
    // Brief fiery screen impact flash
    val flash = ((1f - p * 4.5f)).coerceIn(0f, 1f)
    if (flash > 0f) {
        drawRect(color = StrikeFlame.copy(alpha = flash * 0.34f))
    }

    // Diagonal lightning slash beam sweeping across target chip
    val slashProgress = (p / 0.32f).coerceIn(0f, 1f)
    val slashFade = (1f - ((p - 0.15f) / 0.35f).coerceIn(0f, 1f))
    if (slashFade > 0f) {
        val halfSpan = maxDim * 0.38f * FastOutSlowInEasing.transform(slashProgress)
        val start = Offset(origin.x - halfSpan, origin.y + halfSpan * 0.65f)
        val end = Offset(origin.x + halfSpan, origin.y - halfSpan * 0.65f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, StrikeFlame, Color.White, StrikeAmber, Color.Transparent),
                start = start,
                end = end,
            ),
            start = start,
            end = end,
            strokeWidth = 20f * slashFade,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White.copy(alpha = slashFade),
            start = start,
            end = end,
            strokeWidth = 6f * slashFade,
            cap = StrokeCap.Round,
        )
    }

    // Counter X-slash
    val xFade = (1f - ((p - 0.22f) / 0.32f).coerceIn(0f, 1f))
    if (p > 0.08f && xFade > 0f) {
        val hs = maxDim * 0.22f
        val s2 = Offset(origin.x - hs, origin.y - hs * 0.65f)
        val e2 = Offset(origin.x + hs, origin.y + hs * 0.65f)
        drawLine(
            color = StrikeAmber.copy(alpha = xFade * 0.9f),
            start = s2,
            end = e2,
            strokeWidth = 10f * xFade,
            cap = StrokeCap.Round,
        )
    }

    // Explosive double shockwave
    for (ring in 0 until 2) {
        val rp = ((p - ring * 0.07f) / 0.65f).coerceIn(0f, 1f)
        if (rp > 0f && rp < 1f) {
            val e = FastOutSlowInEasing.transform(rp)
            drawCircle(
                color = (if (ring == 0) StrikeFlame else StrikeAmber).copy(alpha = (1f - e) * 0.9f),
                radius = e * maxDim * (0.24f + ring * 0.16f),
                center = origin,
                style = Stroke(width = (1f - e) * 12f),
            )
        }
    }
}

private fun DrawScope.drawSequenceCelebration(
    sequenceCells: List<GridPos>,
    lines: List<List<GridPos>>,
    cellW: Float,
    cellH: Float,
    maxDim: Float,
    p: Float,
) {
    // Golden celebratory wash
    val washAlpha = (sin(p * PI.toFloat()).coerceAtLeast(0f)) * 0.26f
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(GoldBright.copy(alpha = washAlpha), Color.Transparent),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = maxDim * 0.68f,
        ),
    )

    // Sweeping gold laser beam connecting all 5 sequence chips
    val beamProgress = (p / 0.35f).coerceIn(0f, 1f)
    val beamFade = (1f - ((p - 0.65f) / 0.35f).coerceIn(0f, 1f))
    for (line in lines) {
        if (line.size < 2) continue
        val start = Offset((line.first().col + 0.5f) * cellW, (line.first().row + 0.5f) * cellH)
        val fullEnd = Offset((line.last().col + 0.5f) * cellW, (line.last().row + 0.5f) * cellH)
        val curEnd = Offset(
            start.x + (fullEnd.x - start.x) * FastOutSlowInEasing.transform(beamProgress),
            start.y + (fullEnd.y - start.y) * FastOutSlowInEasing.transform(beamProgress),
        )
        drawLine(
            color = AntiqueGold.copy(alpha = 0.72f * beamFade),
            start = start,
            end = curEnd,
            strokeWidth = cellW * 0.62f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = GoldBright.copy(alpha = 0.95f * beamFade),
            start = start,
            end = curEnd,
            strokeWidth = cellW * 0.26f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White.copy(alpha = beamFade),
            start = start,
            end = curEnd,
            strokeWidth = cellW * 0.10f,
            cap = StrokeCap.Round,
        )
    }

    // Staggered starburst pulses on each cell in the sequence
    sequenceCells.forEachIndexed { idx, pos ->
        val startT = (idx * 0.055f).coerceAtMost(0.35f)
        val cp = ((p - startT) / 0.45f).coerceIn(0f, 1f)
        if (cp > 0f && cp < 1f) {
            val center = Offset((pos.col + 0.5f) * cellW, (pos.row + 0.5f) * cellH)
            drawCircle(
                color = GoldBright.copy(alpha = (1f - cp) * 0.9f),
                radius = cellW * (0.4f + cp * 1.1f),
                center = center,
                style = Stroke(width = (1f - cp) * 8f),
            )
            drawFourPointStar(
                center = center,
                outerRadius = cellW * (0.55f + cp * 0.45f),
                color = Color.White.copy(alpha = (1f - cp) * 0.9f),
            )
        }
    }
}

private fun DrawScope.drawParticles(
    origin: Offset,
    particles: List<Particle>,
    rawProgress: Float,
    maxDim: Float,
) {
    for (pt in particles) {
        val localP = ((rawProgress - pt.delay) / (1f - pt.delay)).coerceIn(0f, 1f)
        if (localP <= 0f || localP >= 1f) continue

        val dist = maxDim * pt.speed * FastOutSlowInEasing.transform(localP)
        val x = origin.x + cos(pt.angle) * dist
        val y = origin.y + sin(pt.angle) * dist + localP * localP * maxDim * pt.gravity * 0.35f
        val alpha = (1f - localP * localP).coerceIn(0f, 1f)
        val color = pt.color.copy(alpha = alpha)
        val center = Offset(x, y)

        when (pt.kind) {
            0 -> drawCircle(color = color, radius = pt.size * (1f - localP * 0.3f), center = center)
            1 -> rotate(degrees = localP * pt.spinSpeed, pivot = center) {
                val path = Path().apply {
                    moveTo(center.x, center.y - pt.size * 1.2f)
                    lineTo(center.x + pt.size * 0.7f, center.y)
                    lineTo(center.x, center.y + pt.size * 1.2f)
                    lineTo(center.x - pt.size * 0.7f, center.y)
                    close()
                }
                drawPath(path, color = color)
            }
            2 -> rotate(degrees = localP * pt.spinSpeed, pivot = center) {
                drawRect(
                    color = color,
                    topLeft = Offset(center.x - pt.size * 1.1f, center.y - pt.size * 0.38f),
                    size = Size(pt.size * 2.2f, pt.size * 0.76f),
                )
            }
            3 -> rotate(degrees = localP * pt.spinSpeed * 0.5f, pivot = center) {
                drawFourPointStar(center, pt.size * 1.4f, color)
            }
        }
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    color: Color,
) {
    val inner = outerRadius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + outerRadius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + outerRadius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - outerRadius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color = color)
}
