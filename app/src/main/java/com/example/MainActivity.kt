package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.components.RulesBottomSheet
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.SequenceRoyaleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            SequenceRoyaleTheme {
                val vm: GameViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()

                AnimatedContent(
                    targetState = uiState.screen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "root_screen_transition",
                ) { screen ->
                    when (screen) {
                        AppScreen.LOBBY -> LobbyScreen(
                            config = uiState.config,
                            isMuted = uiState.isMuted,
                            onModeChange = vm::setMode,
                            onTeamSizeChange = vm::setTeamSize,
                            onSequencesToWinChange = vm::setSequencesToWin,
                            onAiDifficultyChange = vm::setAiDifficulty,
                            onHumanTeamChange = vm::setHumanTeam,
                            onPassPrivacyChange = vm::setPassScreenPrivacy,
                            onToggleMute = vm::toggleMute,
                            onOpenRules = { vm.setShowRulesSheet(true) },
                            onDealGame = vm::startGame,
                        )

                        AppScreen.GAME -> GameScreen(
                            uiState = uiState,
                            onSelectCard = vm::selectCard,
                            onClearSelection = vm::clearSelection,
                            onExchangeDeadCard = vm::exchangeSelectedDeadCard,
                            onCellTapped = vm::onBoardCellTapped,
                            onConfirmPassReady = vm::confirmPassReady,
                            onToggleMute = vm::toggleMute,
                            onToggleZoom = vm::toggleBoardZoom,
                            onOpenRules = { vm.setShowRulesSheet(true) },
                            onRequestRestart = { vm.setShowRestartDialog(true) },
                            onConfirmRestart = vm::startGame,
                            onDismissRestart = { vm.setShowRestartDialog(false) },
                            onRequestExit = { vm.setShowExitDialog(true) },
                            onConfirmExit = vm::returnToLobby,
                            onDismissExit = { vm.setShowExitDialog(false) },
                            onPlayAgain = vm::startGame,
                            onReturnToLobby = vm::returnToLobby,
                        )
                    }
                }

                if (uiState.showRulesSheet) {
                    RulesBottomSheet(onDismiss = { vm.setShowRulesSheet(false) })
                }
            }
        }
    }
}
