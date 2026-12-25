package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.example.model.Card
import com.example.ui.components.DraggedCardToChipOverlay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.engine.SequenceGameEngine
import com.example.model.GameState
import com.example.model.GridPos
import com.example.model.JackType
import com.example.model.Team
import com.example.ui.GameUiState
import com.example.ui.components.PlayingCardView
import com.example.ui.components.SequenceBoardContainer
import com.example.ui.effects.VictoryFireworksOverlay
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonMain
import com.example.ui.theme.FeltBase
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltElevated
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireGlow
import com.example.ui.theme.SapphireMain
import com.example.ui.theme.StrikeAmber
import com.example.ui.theme.StrikeFlame
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WildCyan

@Composable
fun GameScreen(
    uiState: GameUiState,
    onSelectCard: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onExchangeDeadCard: () -> Unit,
    onCellTapped: (GridPos) -> Unit,
    onConfirmPassReady: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleZoom: () -> Unit,
    onOpenRules: () -> Unit,
    onRequestRestart: () -> Unit,
    onConfirmRestart: () -> Unit,
    onDismissRestart: () -> Unit,
    onRequestExit: () -> Unit,
    onConfirmExit: () -> Unit,
    onDismissExit: () -> Unit,
    onPlayAgain: () -> Unit,
    onReturnToLobby: () -> Unit,
) {
    val game = uiState.game ?: return
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val feltPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_felt_background) else null
    val touchLiftPx = with(density) { 46.dp.toPx() }

    // Drag-and-drop card-to-chip state in root coordinates
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    var boardGridRect by remember { mutableStateOf<Rect?>(null) }
    val cardCenters = remember { mutableStateMapOf<Int, Offset>() }

    var activeDragCard by remember { mutableStateOf<Card?>(null) }
    var dragFingerRoot by remember { mutableStateOf(Offset.Zero) }
    var isSnappingBack by remember { mutableStateOf(false) }
    val snapBackOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var lastValidHoverCell by remember { mutableStateOf<GridPos?>(null) }

    // Reset active drag cleanly whenever turn/player/phase changes
    LaunchedEffect(game.currentPlayerIndex, game.awaitingPassConfirm, game.isGameOver) {
        activeDragCard = null
        isSnappingBack = false
        lastValidHoverCell = null
    }

    BackHandler {
        if (uiState.showVictoryModal) {
            onReturnToLobby()
        } else {
            onRequestExit()
        }
    }

    LaunchedEffect(uiState.hapticPulseId) {
        if (uiState.hapticPulseId != 0L) {
            haptic.performHapticFeedback(
                if (uiState.lastHapticHeavy) HapticFeedbackType.LongPress
                else HapticFeedbackType.TextHandleMove,
            )
        }
    }

    val effectiveCardForTargets = activeDragCard ?: game.selectedCard
    val validTargets = remember(
        game.board,
        game.lockedCells,
        effectiveCardForTargets?.id,
        game.currentPlayerIndex,
        game.awaitingPassConfirm,
    ) {
        val card = effectiveCardForTargets
        if (card == null || game.awaitingPassConfirm || game.currentPlayer.isComputer || game.isGameOver) {
            emptySet()
        } else {
            SequenceGameEngine.validTargetsForCard(game, card)
        }
    }

    // Current floating piece center in root coordinates
    val floatingCenterRoot = if (isSnappingBack) {
        snapBackOffset.value
    } else {
        Offset(dragFingerRoot.x, dragFingerRoot.y - touchLiftPx)
    }

    // Hit-test floating piece against the 10x10 inner board grid
    val hoveredCell: GridPos? = if (activeDragCard != null && !isSnappingBack && boardGridRect != null) {
        val rect = boardGridRect!!
        if (rect.width > 0f && rect.height > 0f &&
            floatingCenterRoot.x >= rect.left && floatingCenterRoot.x <= rect.right &&
            floatingCenterRoot.y >= rect.top && floatingCenterRoot.y <= rect.bottom
        ) {
            val col = (((floatingCenterRoot.x - rect.left) / rect.width) * 10f).toInt().coerceIn(0, 9)
            val row = (((floatingCenterRoot.y - rect.top) / rect.height) * 10f).toInt().coerceIn(0, 9)
            GridPos(row, col)
        } else {
            null
        }
    } else {
        null
    }

    val isOverBoard = hoveredCell != null
    val isHoverValid = hoveredCell != null && hoveredCell in validTargets

    // Tactile tick when magnetizing onto a new valid matching space!
    LaunchedEffect(hoveredCell, isHoverValid) {
        if (isHoverValid && hoveredCell != null && hoveredCell != lastValidHoverCell) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            lastValidHoverCell = hoveredCell
        } else if (!isHoverValid) {
            lastValidHoverCell = null
        }
    }

    // Morph card into chip as it leaves hand and glides toward/over the board
    val rawMorphTarget = when {
        activeDragCard == null || isSnappingBack -> 0f
        isOverBoard -> 1f
        else -> {
            val card = activeDragCard!!
            val origin = cardCenters[card.id] ?: dragFingerRoot
            val rect = boardGridRect
            if (rect != null) {
                val distFromOrigin = (floatingCenterRoot - origin).getDistance()
                val threshold = with(density) { 110.dp.toPx() }
                (distFromOrigin / threshold).coerceIn(0f, 0.92f)
            } else {
                0f
            }
        }
    }
    val morphProgress by animateFloatAsState(
        targetValue = rawMorphTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
        label = "card_to_chip_morph",
    )

    // Magnetic snap visual position when hovering directly over a valid matching cell
    val displayedOverlayRoot = if (!isSnappingBack && isHoverValid && hoveredCell != null && boardGridRect != null) {
        val rect = boardGridRect!!
        val cellCenter = Offset(
            x = rect.left + (hoveredCell.col + 0.5f) * (rect.width / 10f),
            y = rect.top + (hoveredCell.row + 0.5f) * (rect.height / 10f),
        )
        Offset(
            x = floatingCenterRoot.x * 0.25f + cellCenter.x * 0.75f,
            y = floatingCenterRoot.y * 0.25f + cellCenter.y * 0.75f,
        )
    } else {
        floatingCenterRoot
    }

    val onStartCardDrag: (Card, Offset) -> Unit = { card, startPos ->
        if (!isSnappingBack && !game.isGameOver && !game.awaitingPassConfirm && !game.currentPlayer.isComputer) {
            activeDragCard = card
            dragFingerRoot = startPos
            if (game.selectedCardId != card.id) {
                onSelectCard(card.id)
            }
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val onCardDragMove: (Offset) -> Unit = { delta ->
        if (activeDragCard != null && !isSnappingBack) {
            dragFingerRoot += delta
        }
    }

    val finishCardDrag: (Boolean) -> Unit = { canceled ->
        val card = activeDragCard
        if (card != null && !isSnappingBack) {
            val dropTarget = if (!canceled && isHoverValid) hoveredCell else null
            if (dropTarget != null) {
                // Valid drop onto corresponding board card! Play move immediately!
                activeDragCard = null
                lastValidHoverCell = null
                onCellTapped(dropTarget)
            } else {
                // Invalid drop or released outside board -> snap smoothly back to hand!
                if (!canceled && isOverBoard) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                val startSnap = displayedOverlayRoot
                val home = cardCenters[card.id] ?: startSnap
                isSnappingBack = true
                scope.launch {
                    snapBackOffset.snapTo(startSnap)
                    snapBackOffset.animateTo(
                        targetValue = home,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.78f),
                    )
                    activeDragCard = null
                    isSnappingBack = false
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FeltDeep)
            .onGloballyPositioned { coords ->
                rootOffset = coords.positionInRoot()
            },
    ) {
        AsyncImage(
            model = R.drawable.img_felt_background,
            contentDescription = stringResource(R.string.cd_felt_background),
            placeholder = feltPreview,
            error = feltPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isExpanded = maxWidth >= 720.dp

            if (isExpanded) {
                // Canonical Tablet / Foldable Side-by-Side Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SequenceBoardContainer(
                            game = game,
                            validTargets = validTargets,
                            shakeCounter = uiState.shakeCounter,
                            shakeIntensity = uiState.shakeIntensity,
                            isZoomed = uiState.isBoardZoomed,
                            hoveredCell = hoveredCell,
                            isHoverValid = isHoverValid,
                            onGridBoundsChanged = { boardGridRect = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.8f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        GameTopHud(
                            game = game,
                            isMuted = uiState.isMuted,
                            isZoomed = uiState.isBoardZoomed,
                            onToggleMute = onToggleMute,
                            onToggleZoom = onToggleZoom,
                            onOpenRules = onOpenRules,
                            onRestart = onRequestRestart,
                            onExit = onRequestExit,
                        )
                        LastMoveStrip(game = game)
                        PlayerConsolePanel(
                            game = game,
                            activeDragCardId = activeDragCard?.id,
                            isExpandedLayout = true,
                            onSelectCard = onSelectCard,
                            onClearSelection = onClearSelection,
                            onExchangeDeadCard = onExchangeDeadCard,
                            onCardCenterChanged = { id, pos -> cardCenters[id] = pos },
                            onCardDragStart = onStartCardDrag,
                            onCardDragBy = onCardDragMove,
                            onCardDragEnd = { finishCardDrag(false) },
                            onCardDragCancel = { finishCardDrag(true) },
                        )
                    }
                }
            } else {
                // Phone Vertical Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GameTopHud(
                        game = game,
                        isMuted = uiState.isMuted,
                        isZoomed = uiState.isBoardZoomed,
                        onToggleMute = onToggleMute,
                        onToggleZoom = onToggleZoom,
                        onOpenRules = onOpenRules,
                        onRestart = onRequestRestart,
                        onExit = onRequestExit,
                    )

                    LastMoveStrip(game = game)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        SequenceBoardContainer(
                            game = game,
                            validTargets = validTargets,
                            shakeCounter = uiState.shakeCounter,
                            shakeIntensity = uiState.shakeIntensity,
                            isZoomed = uiState.isBoardZoomed,
                            hoveredCell = hoveredCell,
                            isHoverValid = isHoverValid,
                            onGridBoundsChanged = { boardGridRect = it },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    PlayerConsolePanel(
                        game = game,
                        activeDragCardId = activeDragCard?.id,
                        isExpandedLayout = false,
                        onSelectCard = onSelectCard,
                        onClearSelection = onClearSelection,
                        onExchangeDeadCard = onExchangeDeadCard,
                        onCardCenterChanged = { id, pos -> cardCenters[id] = pos },
                        onCardDragStart = onStartCardDrag,
                        onCardDragBy = onCardDragMove,
                        onCardDragEnd = { finishCardDrag(false) },
                        onCardDragCancel = { finishCardDrag(true) },
                    )
                }
            }
        }

        // Floating dragged card that morphs into the glowing 3D chip!
        activeDragCard?.let { dragged ->
            DraggedCardToChipOverlay(
                card = dragged,
                team = game.currentPlayer.team,
                positionInRoot = displayedOverlayRoot - rootOffset,
                morphProgress = morphProgress,
                isOverBoard = isOverBoard,
                isValidHover = isHoverValid,
            )
        }

        // Pass-and-Play Privacy Curtain Overlay
        AnimatedVisibility(
            visible = game.awaitingPassConfirm && !game.isGameOver,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            PassScreenOverlay(
                game = game,
                onReady = onConfirmPassReady,
            )
        }

        // Victory Fireworks + Celebration Modal
        AnimatedVisibility(
            visible = uiState.showVictoryModal && game.isGameOver,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
            exit = fadeOut(),
        ) {
            VictoryOverlay(
                game = game,
                onPlayAgain = onPlayAgain,
                onReturnToLobby = onReturnToLobby,
            )
        }
    }

    if (uiState.showRestartDialog) {
        AlertDialog(
            onDismissRequest = onDismissRestart,
            containerColor = FeltBase,
            titleContentColor = GoldBright,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.restart_dialog_title)) },
            text = { Text(stringResource(R.string.restart_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = onConfirmRestart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = WalnutDark,
                    ),
                    modifier = Modifier.testTag("confirm_restart_button"),
                ) {
                    Text(stringResource(R.string.confirm_restart))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestart) {
                    Text(stringResource(R.string.keep_playing), color = TextPrimary)
                }
            },
        )
    }

    if (uiState.showExitDialog) {
        AlertDialog(
            onDismissRequest = onDismissExit,
            containerColor = FeltBase,
            titleContentColor = GoldBright,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.exit_dialog_title)) },
            text = { Text(stringResource(R.string.exit_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = onConfirmExit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StrikeFlame,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("confirm_exit_button"),
                ) {
                    Text(stringResource(R.string.confirm_leave))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissExit) {
                    Text(stringResource(R.string.keep_playing), color = TextPrimary)
                }
            },
        )
    }
}

@Composable
private fun GameTopHud(
    game: GameState,
    isMuted: Boolean,
    isZoomed: Boolean,
    onToggleMute: () -> Unit,
    onToggleZoom: () -> Unit,
    onOpenRules: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Toolbar Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("game_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_menu),
                    tint = GoldBright,
                )
            }

            // Deck counter badge
            Surface(
                color = WalnutDark.copy(alpha = 0.78f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.38f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = AntiqueGold,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "${stringResource(R.string.deck_label)} ${game.drawPile.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright,
                    )
                    Text(
                        text = "• Goal ${game.config.sequencesToWin}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleZoom,
                    modifier = Modifier.testTag("game_zoom_button"),
                ) {
                    Icon(
                        imageVector = if (isZoomed) Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn,
                        contentDescription = stringResource(R.string.cd_zoom_in),
                        tint = if (isZoomed) WildCyan else TextPrimary,
                    )
                }
                IconButton(
                    onClick = onOpenRules,
                    modifier = Modifier.testTag("game_rules_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = stringResource(R.string.cd_rules),
                        tint = TextPrimary,
                    )
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("game_mute_button"),
                ) {
                    Icon(
                        imageVector = if (isMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = if (isMuted) {
                            stringResource(R.string.cd_sound_off)
                        } else {
                            stringResource(R.string.cd_sound_on)
                        },
                        tint = if (isMuted) TextSecondary else GoldBright,
                    )
                }
                IconButton(
                    onClick = onRestart,
                    modifier = Modifier.testTag("game_restart_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_restart),
                        tint = TextPrimary,
                    )
                }
            }
        }

        // Scoreboard Row (Sapphire vs Crimson)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TeamScorePill(
                team = Team.SAPPHIRE,
                score = game.sequencesFor(Team.SAPPHIRE),
                goal = game.config.sequencesToWin,
                isActive = game.currentPlayer.team == Team.SAPPHIRE && !game.isGameOver,
                modifier = Modifier.weight(1f),
            )
            TeamScorePill(
                team = Team.CRIMSON,
                score = game.sequencesFor(Team.CRIMSON),
                goal = game.config.sequencesToWin,
                isActive = game.currentPlayer.team == Team.CRIMSON && !game.isGameOver,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TeamScorePill(
    team: Team,
    score: Int,
    goal: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val main = if (team == Team.SAPPHIRE) SapphireMain else CrimsonMain
    val deep = if (team == Team.SAPPHIRE) SapphireDeep else CrimsonDeep
    val glow = if (team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) main.copy(alpha = 0.25f) else WalnutDark.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) glow else Color.White.copy(alpha = 0.14f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(glow, main, deep))),
                )
                Text(
                    text = team.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isActive) Color.White else TextSecondary,
                    maxLines = 1,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(goal) { idx ->
                    val earned = idx < score
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (earned) AntiqueGold else Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (earned) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = WalnutDark,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LastMoveStrip(game: GameState) {
    val last = game.lastMove ?: return
    val teamGlow = if (last.team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow
    val actionText = when {
        last.wasDeadExchange -> "exchanged dead ${last.card.key}"
        last.wasRemoval -> "used ${last.card.key} to REMOVE chip!"
        last.card.isWildPlace -> "used WILD ${last.card.key}!"
        else -> "played ${last.card.key}"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WalnutDark.copy(alpha = 0.58f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, teamGlow.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Last: ",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
            Text(
                text = "${last.playerName} $actionText",
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    last.wasRemoval -> StrikeFlame
                    last.card.isWildPlace -> WildCyan
                    else -> teamGlow
                },
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerConsolePanel(
    game: GameState,
    activeDragCardId: Int?,
    isExpandedLayout: Boolean,
    onSelectCard: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onExchangeDeadCard: () -> Unit,
    onCardCenterChanged: (Int, Offset) -> Unit,
    onCardDragStart: (Card, Offset) -> Unit,
    onCardDragBy: (Offset) -> Unit,
    onCardDragEnd: () -> Unit,
    onCardDragCancel: () -> Unit,
) {
    val player = game.currentPlayer
    val selectedCard = game.selectedCard
    val isDeadSelected = selectedCard != null && SequenceGameEngine.isDeadCard(game, selectedCard)
    val canExchangeSelected = selectedCard != null && SequenceGameEngine.canExchangeCard(game, selectedCard)
    val teamMain = if (player.team == Team.SAPPHIRE) SapphireMain else CrimsonMain
    val teamGlow = if (player.team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow

    val statusText = when {
        game.isGameOver -> if (game.winner != null) "${game.winner.displayName} Wins!" else "Stalemate Draw"
        game.isAiThinking || player.isComputer -> "${player.name} • ${stringResource(R.string.ai_thinking)}"
        selectedCard == null -> stringResource(R.string.select_card_prompt)
        selectedCard.isWildPlace -> stringResource(R.string.wild_jack_prompt)
        selectedCard.isWildRemove && isDeadSelected -> stringResource(R.string.no_targets_prompt)
        selectedCard.isWildRemove -> stringResource(R.string.remove_jack_prompt)
        isDeadSelected -> stringResource(R.string.dead_card_prompt)
        else -> stringResource(R.string.place_chip_prompt)
    }

    val statusAccent = when {
        selectedCard?.isWildPlace == true -> WildCyan
        selectedCard?.isWildRemove == true -> StrikeFlame
        isDeadSelected -> StrikeAmber
        else -> GoldBright
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 14.dp, bottomEnd = 14.dp),
        color = FeltBase.copy(alpha = 0.94f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.3.dp, teamGlow.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Turn Owner & Status Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(teamMain),
                    )
                    Column {
                        Text(
                            text = "${player.name}'s Turn",
                            style = MaterialTheme.typography.titleSmall,
                            color = teamGlow,
                            maxLines = 1,
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusAccent,
                            maxLines = 2,
                        )
                    }
                }

                if (game.isAiThinking) {
                    CircularProgressIndicator(
                        color = AntiqueGold,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Contextual Action Chips (Exchange Dead Card / Cancel)
            if (selectedCard != null && !player.isComputer && !game.awaitingPassConfirm && activeDragCardId == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (canExchangeSelected) {
                        Button(
                            onClick = onExchangeDeadCard,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StrikeAmber,
                                contentColor = WalnutDark,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("exchange_dead_card_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.exchange_dead_card),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onClearSelection,
                        border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("cancel_selection_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.cancel_selection),
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            // Cards in Hand (Show face-down back cards when AI is moving)
            if (player.isComputer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(player.hand.size) {
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .width(34.dp)
                                .height(50.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = WalnutDark,
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AntiqueGold.copy(alpha = 0.65f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            } else if (isExpandedLayout) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    player.hand.forEach { card ->
                        PlayingCardView(
                            card = card,
                            isSelected = game.selectedCardId == card.id,
                            isDead = SequenceGameEngine.isDeadCard(game, card),
                            enabled = !game.isGameOver && !game.awaitingPassConfirm,
                            isBeingDragged = activeDragCardId == card.id,
                            onClick = { onSelectCard(card.id) },
                            onCardCenterChanged = { pos -> onCardCenterChanged(card.id, pos) },
                            onDragStart = { start -> onCardDragStart(card, start) },
                            onDragBy = onCardDragBy,
                            onDragEnd = onCardDragEnd,
                            onDragCancel = onCardDragCancel,
                            cardWidth = 64.dp,
                            cardHeight = 92.dp,
                        )
                    }
                }
            } else {
                // Conflict-free fitted card hand (all cards visible at once, zero horizontal scroll fighting drag!)
                val hand = player.hand
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .padding(top = 12.dp, bottom = 2.dp),
                ) {
                    val count = hand.size.coerceAtLeast(1)
                    val cardW = when {
                        count <= 4 -> 66.dp
                        count == 5 -> 60.dp
                        count == 6 -> 54.dp
                        else -> 50.dp
                    }
                    val cardH = when {
                        count <= 4 -> 92.dp
                        count == 5 -> 88.dp
                        else -> 82.dp
                    }
                    val totalAvailable = maxWidth
                    val step = if (count <= 1) 0.dp else {
                        ((totalAvailable - cardW) / (count - 1)).coerceAtMost(cardW + 6.dp)
                    }
                    val rowWidth = cardW + step * (count - 1)
                    val startOffset = ((totalAvailable - rowWidth) / 2f).coerceAtLeast(0.dp)

                    hand.forEachIndexed { idx, card ->
                        PlayingCardView(
                            card = card,
                            isSelected = game.selectedCardId == card.id,
                            isDead = SequenceGameEngine.isDeadCard(game, card),
                            enabled = !game.isGameOver && !game.awaitingPassConfirm,
                            isBeingDragged = activeDragCardId == card.id,
                            onClick = { onSelectCard(card.id) },
                            onCardCenterChanged = { pos -> onCardCenterChanged(card.id, pos) },
                            onDragStart = { start -> onCardDragStart(card, start) },
                            onDragBy = onCardDragBy,
                            onDragEnd = onCardDragEnd,
                            onDragCancel = onCardDragCancel,
                            cardWidth = cardW,
                            cardHeight = cardH,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = startOffset + step * idx),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassScreenOverlay(
    game: GameState,
    onReady: () -> Unit,
) {
    val player = game.currentPlayer
    val main = if (player.team == Team.SAPPHIRE) SapphireMain else CrimsonMain
    val deep = if (player.team == Team.SAPPHIRE) SapphireDeep else CrimsonDeep
    val glow = if (player.team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FeltDeep.copy(alpha = 0.96f))
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = FeltBase,
            border = BorderStroke(2.dp, glow),
            shadowElevation = 20.dp,
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(glow, main, deep))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }

                Text(
                    text = stringResource(R.string.pass_device_to).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    letterSpacing = 1.4.sp,
                )
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.displayMedium,
                    color = glow,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Team ${player.team.displayName} • ${player.hand.size} Cards",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                )

                Button(
                    onClick = onReady,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = WalnutDark,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("pass_ready_button"),
                ) {
                    Text(
                        text = stringResource(R.string.show_my_hand),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun VictoryOverlay(
    game: GameState,
    onPlayAgain: () -> Unit,
    onReturnToLobby: () -> Unit,
) {
    val winner = game.winner
    val accent = when (winner) {
        Team.SAPPHIRE -> SapphireGlow
        Team.CRIMSON -> CrimsonGlow
        null -> AntiqueGold
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FeltDeep.copy(alpha = 0.84f)),
        contentAlignment = Alignment.Center,
    ) {
        if (winner != null) {
            VictoryFireworksOverlay(winner = winner)
        }

        Surface(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = FeltBase.copy(alpha = 0.96f),
            border = BorderStroke(2.5.dp, AntiqueGold),
            shadowElevation = 24.dp,
        ) {
            Column(
                modifier = Modifier.padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(GoldBright, AntiqueGold, WalnutDark)),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = WalnutDark,
                        modifier = Modifier.size(44.dp),
                    )
                }

                Text(
                    text = if (winner != null) {
                        "${winner.displayName} ${stringResource(R.string.victory_title)}"
                    } else {
                        stringResource(R.string.draw_title)
                    },
                    style = MaterialTheme.typography.displayMedium.copy(color = accent),
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "${game.sequencesFor(Team.SAPPHIRE)} – ${game.sequencesFor(Team.CRIMSON)} Sequences",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldBright,
                )

                // Match stats grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatBox(
                        label = stringResource(R.string.stats_moves),
                        value = game.stats.totalMoves.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    StatBox(
                        label = stringResource(R.string.stats_wilds),
                        value = game.stats.wildJacksUsed.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    StatBox(
                        label = stringResource(R.string.stats_removed),
                        value = game.stats.chipsRemoved.toString(),
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = WalnutDark,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("victory_play_again_button"),
                ) {
                    Icon(imageVector = Icons.Rounded.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.play_again),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }

                OutlinedButton(
                    onClick = onReturnToLobby,
                    border = BorderStroke(1.2.dp, AntiqueGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("victory_lobby_button"),
                ) {
                    Text(
                        text = stringResource(R.string.back_to_lobby),
                        color = GoldBright,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = FeltElevated.copy(alpha = 0.72f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = GoldBright,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
            )
        }
    }
}
