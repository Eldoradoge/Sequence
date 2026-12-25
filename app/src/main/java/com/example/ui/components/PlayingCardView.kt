package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Card
import com.example.model.JackType
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCrimson
import com.example.ui.theme.IvoryCard
import com.example.ui.theme.IvoryCardShade
import com.example.ui.theme.StrikeAmber
import com.example.ui.theme.StrikeFlame
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WildCyan
import com.example.ui.theme.WildEmerald

@Composable
fun PlayingCardView(
    card: Card,
    isSelected: Boolean,
    isDead: Boolean,
    enabled: Boolean,
    isBeingDragged: Boolean = false,
    onClick: () -> Unit,
    onCardCenterChanged: (Offset) -> Unit = {},
    onDragStart: (Offset) -> Unit = {},
    onDragBy: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onDragCancel: () -> Unit = {},
    cardWidth: Dp = 62.dp,
    cardHeight: Dp = 90.dp,
    modifier: Modifier = Modifier,
) {
    val lift by animateDpAsState(
        targetValue = if (isSelected && !isBeingDragged) (-10).dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.7f),
        label = "card_lift",
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected && !isBeingDragged) 1.07f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.72f),
        label = "card_scale",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected && card.isWildPlace -> WildCyan
            isSelected && card.isWildRemove -> StrikeFlame
            isSelected -> AntiqueGold
            card.isWildPlace && !isDead -> WildCyan.copy(alpha = 0.85f)
            card.isWildRemove && !isDead -> StrikeFlame.copy(alpha = 0.85f)
            isDead -> InkCrimson.copy(alpha = 0.55f)
            else -> AntiqueGold.copy(alpha = 0.45f)
        },
        label = "card_border",
    )

    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragBy by rememberUpdatedState(onDragBy)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    var cardTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }

    val inkColor = if (card.suit.isRed) InkCrimson else InkBlack
    val cardDescription = buildString {
        append("${card.rank.label} of ${card.suit.displayName}")
        when (card.jackType) {
            JackType.TWO_EYED -> append(", two-eyed wild jack, drag onto any open space")
            JackType.ONE_EYED -> append(", one-eyed jack, drag onto enemy chip to remove")
            JackType.NONE -> append(", drag onto matching board space")
        }
        if (isDead) append(", dead card, exchange available")
        if (isSelected) append(", selected")
    }

    val bgBrush = when {
        card.isWildPlace -> Brush.verticalGradient(listOf(Color(0xFFEFFFFF), Color(0xFFD6F7FA)))
        card.isWildRemove -> Brush.verticalGradient(listOf(Color(0xFFFFF2F4), Color(0xFFFFDCE2)))
        isDead -> Brush.verticalGradient(listOf(IvoryCardShade.copy(alpha = 0.78f), Color(0xFFCFC7B8)))
        else -> Brush.verticalGradient(listOf(IvoryCard, IvoryCardShade))
    }

    Surface(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                cardTopLeftInRoot = pos
                onCardCenterChanged(
                    Offset(
                        x = pos.x + coords.size.width / 2f,
                        y = pos.y + coords.size.height / 2f,
                    ),
                )
            }
            .offset(y = lift)
            .scale(scale)
            .width(cardWidth.coerceAtLeast(48.dp))
            .height(cardHeight.coerceAtLeast(72.dp))
            .semantics { contentDescription = cardDescription }
            .testTag("hand_card_${card.id}")
            .alpha(
                when {
                    isBeingDragged -> 0.18f
                    enabled -> 1f
                    else -> 0.72f
                },
            )
            .clip(RoundedCornerShape(10.dp))
            .pointerInput(card.id, enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        currentOnDragStart(cardTopLeftInRoot + localOffset)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        currentOnDragBy(dragAmount)
                    },
                    onDragEnd = {
                        currentOnDragEnd()
                    },
                    onDragCancel = {
                        currentOnDragCancel()
                    },
                )
            }
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        shadowElevation = if (isBeingDragged) 0.dp else if (isSelected) 12.dp else 4.dp,
        border = BorderStroke(if (isSelected) 2.5.dp else 1.4.dp, borderColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .padding(horizontal = 5.dp, vertical = 4.dp),
        ) {
            // Top-left rank & suit
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = card.rank.label,
                    color = inkColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 14.sp,
                )
                Text(
                    text = card.suit.symbol,
                    color = inkColor,
                    fontSize = 12.sp,
                    lineHeight = 12.sp,
                )
            }

            // Center emblem
            when (card.jackType) {
                JackType.TWO_EYED -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = Color(0xFF00838F),
                                modifier = Modifier.size(14.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = Color(0xFF00838F),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF006978))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "WILD",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp,
                            )
                        }
                    }
                }

                JackType.ONE_EYED -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RemoveRedEye,
                            contentDescription = null,
                            tint = StrikeFlame,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(StrikeFlame)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = if (isDead) "SWAP" else "CUT −",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.3.sp,
                            )
                        }
                    }
                }

                JackType.NONE -> {
                    Text(
                        text = card.suit.symbol,
                        color = inkColor.copy(alpha = if (isDead) 0.45f else 0.92f),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 4.dp),
                    )
                }
            }

            // Bottom-right inverted corner mark
            Text(
                text = card.rank.label,
                color = inkColor.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomEnd),
            )

            // Dead card diagonal badge
            if (isDead && !card.isWildRemove) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 1.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(WalnutDark.copy(alpha = 0.88f))
                        .padding(vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "DEAD",
                        color = StrikeAmber,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                    )
                }
            }

            // Tiny corner glow dot for wild cards
            if (card.isWildPlace) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF00ACC1),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp),
                )
            } else if (card.isWildRemove && !isDead) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(StrikeFlame),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(9.dp),
                    )
                }
            } else if (isDead) {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = null,
                    tint = InkCrimson.copy(alpha = 0.75f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp),
                )
            }

            // Gold selection corner sheen
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, GoldBright.copy(alpha = 0.6f), RoundedCornerShape(9.dp)),
                )
            }
        }
    }
}
