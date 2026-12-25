package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
    val feltPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_felt_background) else null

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

    val validTargets = remember(game.board, game.lockedCells, game.selectedCardId, game.currentPlayerIndex, game.awaitingPassConfirm) {
        val card = game.selectedCard
        if (card == null || game.awaitingPassConfirm || game.currentPlayer.isComputer || game.isGameOver) {
            emptySet()
        } else {
            SequenceGameEngine.validTargetsForCard(game, card)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FeltDeep),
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
                            onCellTap = onCellTapped,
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
                            validTargets = validTargets,
                            isExpandedLayout = true,
                            onSelectCard = onSelectCard,
                            onClearSelection = onClearSelection,
                            onExchangeDeadCard = onExchangeDeadCard,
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
                            onCellTap = onCellTapped,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    PlayerConsolePanel(
                        game = game,
                        validTargets = validTargets,
                        isExpandedLayout = false,
                        onSelectCard = onSelectCard,
                        onClearSelection = onClearSelection,
                        onExchangeDeadCard = onExchangeDeadCard,
                    )
                }
            }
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
    validTargets: Set<GridPos>,
    isExpandedLayout: Boolean,
    onSelectCard: (Int) -> Unit,
    onClearSelection: () -> Unit,
    onExchangeDeadCard: () -> Unit,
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
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Turn Owner & Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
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
            if (selectedCard != null && !player.isComputer && !game.awaitingPassConfirm) {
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
                    repeat(player.hand.size) { idx ->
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
                            onClick = { onSelectCard(card.id) },
                            cardWidth = 64.dp,
                            cardHeight = 92.dp,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 12.dp, bottom = 4.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    player.hand.forEach { card ->
                        PlayingCardView(
                            card = card,
                            isSelected = game.selectedCardId == card.id,
                            isDead = SequenceGameEngine.isDeadCard(game, card),
                            enabled = !game.isGameOver && !game.awaitingPassConfirm,
                            onClick = { onSelectCard(card.id) },
                            cardWidth = if (player.hand.size <= 5) 66.dp else 56.dp,
                            cardHeight = if (player.hand.size <= 5) 94.dp else 84.dp,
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
