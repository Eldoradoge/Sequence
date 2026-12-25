package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiDecision
import com.example.ai.SequenceAi
import com.example.audio.SoundEffectsManager
import com.example.engine.SequenceGameEngine
import com.example.model.AiDifficulty
import com.example.model.GameConfig
import com.example.model.GameMode
import com.example.model.GameState
import com.example.model.GridPos
import com.example.model.SpecialEffectType
import com.example.model.Team
import com.example.model.TeamSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    LOBBY,
    GAME,
}

data class GameUiState(
    val screen: AppScreen = AppScreen.LOBBY,
    val config: GameConfig = GameConfig(),
    val game: GameState? = null,
    val isMuted: Boolean = false,
    val showRulesSheet: Boolean = false,
    val isBoardZoomed: Boolean = false,
    val shakeCounter: Int = 0,
    val shakeIntensity: Float = 0f,
    val showRestartDialog: Boolean = false,
    val showExitDialog: Boolean = false,
    val showVictoryModal: Boolean = false,
    val hapticPulseId: Long = 0L,
    val lastHapticHeavy: Boolean = false,
)

class GameViewModel : ViewModel() {
    private val soundManager = SoundEffectsManager()
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null
    private var effectClearJob: Job? = null
    private var victoryDelayJob: Job? = null

    fun setMode(mode: GameMode) {
        _uiState.update { it.copy(config = it.config.copy(mode = mode)) }
    }

    fun setTeamSize(teamSize: TeamSize) {
        _uiState.update { it.copy(config = it.config.copy(teamSize = teamSize)) }
    }

    fun setSequencesToWin(count: Int) {
        val clamped = if (count <= 1) 1 else 2
        _uiState.update { it.copy(config = it.config.copy(sequencesToWin = clamped)) }
    }

    fun setAiDifficulty(difficulty: AiDifficulty) {
        _uiState.update { it.copy(config = it.config.copy(aiDifficulty = difficulty)) }
    }

    fun setHumanTeam(team: Team) {
        _uiState.update { it.copy(config = it.config.copy(humanTeam = team)) }
    }

    fun setPassScreenPrivacy(enabled: Boolean) {
        _uiState.update { it.copy(config = it.config.copy(passScreenPrivacy = enabled)) }
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        soundManager.isMuted = newMuted
        _uiState.update { it.copy(isMuted = newMuted) }
    }

    fun setShowRulesSheet(show: Boolean) {
        _uiState.update { it.copy(showRulesSheet = show) }
    }

    fun toggleBoardZoom() {
        _uiState.update { it.copy(isBoardZoomed = !it.isBoardZoomed) }
    }

    fun setShowRestartDialog(show: Boolean) {
        _uiState.update { it.copy(showRestartDialog = show) }
    }

    fun setShowExitDialog(show: Boolean) {
        _uiState.update { it.copy(showExitDialog = show) }
    }

    fun startGame() {
        cancelJobs()
        val config = _uiState.value.config
        val initialGame = SequenceGameEngine.newGame(config)
        soundManager.playDeadSwap()
        _uiState.update {
            it.copy(
                screen = AppScreen.GAME,
                game = initialGame,
                showRestartDialog = false,
                showExitDialog = false,
                showVictoryModal = false,
                isBoardZoomed = false,
            )
        }
        maybeTriggerAiTurn()
    }

    fun returnToLobby() {
        cancelJobs()
        _uiState.update {
            it.copy(
                screen = AppScreen.LOBBY,
                game = null,
                showRestartDialog = false,
                showExitDialog = false,
                showVictoryModal = false,
                isBoardZoomed = false,
            )
        }
    }

    fun confirmPassReady() {
        _uiState.update { ui ->
            val game = ui.game ?: return@update ui
            ui.copy(game = game.copy(awaitingPassConfirm = false))
        }
        soundManager.playCardSelect()
    }

    fun selectCard(cardId: Int) {
        val game = _uiState.value.game ?: return
        if (game.isGameOver || game.awaitingPassConfirm || game.currentPlayer.isComputer || game.isAiThinking) {
            return
        }
        soundManager.playCardSelect()
        _uiState.update { ui ->
            val g = ui.game ?: return@update ui
            val nextSelected = if (g.selectedCardId == cardId) null else cardId
            ui.copy(game = g.copy(selectedCardId = nextSelected))
        }
    }

    fun clearSelection() {
        _uiState.update { ui ->
            val g = ui.game ?: return@update ui
            ui.copy(game = g.copy(selectedCardId = null))
        }
    }

    fun exchangeSelectedDeadCard() {
        val game = _uiState.value.game ?: return
        val cardId = game.selectedCardId ?: return
        if (game.awaitingPassConfirm || game.currentPlayer.isComputer || game.isAiThinking) return
        val result = SequenceGameEngine.exchangeDeadCard(game, cardId) ?: return
        soundManager.playDeadSwap()
        _uiState.update { it.copy(game = result.state) }
        scheduleEffectClear(result.effect?.id, 550L)
    }

    fun onBoardCellTapped(pos: GridPos) {
        val game = _uiState.value.game ?: return
        if (game.isGameOver || game.awaitingPassConfirm || game.currentPlayer.isComputer || game.isAiThinking) {
            return
        }
        val selectedCardId = game.selectedCardId ?: return
        val result = SequenceGameEngine.playCard(game, selectedCardId, pos) ?: return
        applyMoveResult(result)
    }

    private fun applyMoveResult(result: com.example.engine.MoveResult) {
        val effect = result.effect
        val shakeIntensity = when (effect?.type) {
            SpecialEffectType.ONE_EYED_JACK_REMOVE -> 14f
            SpecialEffectType.WILD_TWO_EYED_JACK -> 8f
            SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> 11f
            else -> 0f
        }
        val heavyHaptic = effect?.type in setOf(
            SpecialEffectType.ONE_EYED_JACK_REMOVE,
            SpecialEffectType.WILD_TWO_EYED_JACK,
            SpecialEffectType.SEQUENCE_FORMED,
            SpecialEffectType.GAME_WON,
        )

        when (effect?.type) {
            SpecialEffectType.NORMAL_PLACE -> soundManager.playChipPlace()
            SpecialEffectType.WILD_TWO_EYED_JACK -> soundManager.playWildTwoEyedJack()
            SpecialEffectType.ONE_EYED_JACK_REMOVE -> soundManager.playOneEyedJackRemove()
            SpecialEffectType.SEQUENCE_FORMED -> soundManager.playSequenceFormed()
            SpecialEffectType.GAME_WON -> soundManager.playVictory()
            SpecialEffectType.DEAD_CARD_SWAP -> soundManager.playDeadSwap()
            null -> Unit
        }

        _uiState.update { ui ->
            ui.copy(
                game = result.state.copy(isAiThinking = false),
                shakeCounter = if (shakeIntensity > 0f) ui.shakeCounter + 1 else ui.shakeCounter,
                shakeIntensity = shakeIntensity,
                hapticPulseId = System.nanoTime(),
                lastHapticHeavy = heavyHaptic,
            )
        }

        val effectDuration = when (effect?.type) {
            SpecialEffectType.SEQUENCE_FORMED, SpecialEffectType.GAME_WON -> 2400L
            SpecialEffectType.WILD_TWO_EYED_JACK -> 1550L
            SpecialEffectType.ONE_EYED_JACK_REMOVE -> 1500L
            SpecialEffectType.NORMAL_PLACE -> 450L
            else -> 400L
        }
        scheduleEffectClear(effect?.id, effectDuration)

        if (result.state.isGameOver) {
            victoryDelayJob?.cancel()
            victoryDelayJob = viewModelScope.launch {
                delay(if (result.state.winner != null) 1450L else 300L)
                _uiState.update { it.copy(showVictoryModal = true) }
            }
        } else {
            val postMoveDelay = when (effect?.type) {
                SpecialEffectType.SEQUENCE_FORMED -> 1900L
                SpecialEffectType.WILD_TWO_EYED_JACK -> 1200L
                SpecialEffectType.ONE_EYED_JACK_REMOVE -> 1150L
                else -> 650L
            }
            maybeTriggerAiTurn(extraDelayMs = postMoveDelay)
        }
    }

    private fun maybeTriggerAiTurn(extraDelayMs: Long = 550L) {
        val current = _uiState.value.game ?: return
        if (current.isGameOver || !current.currentPlayer.isComputer) return

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { ui ->
                val g = ui.game ?: return@update ui
                ui.copy(game = g.copy(isAiThinking = true))
            }
            delay(extraDelayMs)

            var safety = 0
            while (safety++ < 3) {
                val stateNow = _uiState.value.game ?: return@launch
                if (stateNow.isGameOver || !stateNow.currentPlayer.isComputer) return@launch

                when (val decision = SequenceAi.chooseMove(stateNow)) {
                    is AiDecision.ExchangeDead -> {
                        val swapRes = SequenceGameEngine.exchangeDeadCard(stateNow, decision.cardId)
                            ?: return@launch
                        soundManager.playDeadSwap()
                        _uiState.update { it.copy(game = swapRes.state.copy(isAiThinking = true)) }
                        delay(520L)
                    }
                    is AiDecision.Play -> {
                        val moveRes = SequenceGameEngine.playCard(
                            stateNow,
                            decision.cardId,
                            decision.target,
                        ) ?: return@launch
                        applyMoveResult(moveRes)
                        return@launch
                    }
                    AiDecision.NoMove -> {
                        val skipped = SequenceGameEngine.shouldPassTurnIfEmpty(stateNow)
                        _uiState.update {
                            it.copy(game = skipped.copy(isAiThinking = false))
                        }
                        return@launch
                    }
                }
            }
        }
    }

    private fun scheduleEffectClear(effectId: Long?, delayMs: Long) {
        if (effectId == null) return
        effectClearJob?.cancel()
        effectClearJob = viewModelScope.launch {
            delay(delayMs)
            _uiState.update { ui ->
                val g = ui.game ?: return@update ui
                if (g.activeEffect?.id == effectId) {
                    ui.copy(game = g.copy(activeEffect = null))
                } else {
                    ui
                }
            }
        }
    }

    private fun cancelJobs() {
        aiJob?.cancel()
        effectClearJob?.cancel()
        victoryDelayJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelJobs()
    }
}
