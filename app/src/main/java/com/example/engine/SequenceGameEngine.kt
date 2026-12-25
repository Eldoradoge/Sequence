package com.example.engine

import com.example.model.Card
import com.example.model.GameConfig
import com.example.model.GameMode
import com.example.model.GameState
import com.example.model.GridPos
import com.example.model.LastMove
import com.example.model.LineDirection
import com.example.model.MatchStats
import com.example.model.Player
import com.example.model.Rank
import com.example.model.SequenceLine
import com.example.model.SpecialEffectEvent
import com.example.model.SpecialEffectType
import com.example.model.Suit
import com.example.model.Team
import kotlin.random.Random

data class MoveResult(
    val state: GameState,
    val effect: SpecialEffectEvent?,
    val newSequences: List<SequenceLine>,
)

object SequenceGameEngine {

    const val SEQUENCE_LENGTH = 5

    private val directions = listOf(
        Triple(0, 1, LineDirection.HORIZONTAL),
        Triple(1, 0, LineDirection.VERTICAL),
        Triple(1, 1, LineDirection.DIAG_DOWN_RIGHT),
        Triple(-1, 1, LineDirection.DIAG_UP_RIGHT),
    )

    fun createDoubleDeck(random: Random = Random.Default): List<Card> {
        val cards = mutableListOf<Card>()
        var id = 1
        repeat(2) {
            for (suit in Suit.entries) {
                for (rank in Rank.entries) {
                    cards.add(Card(id = id++, suit = suit, rank = rank))
                }
            }
        }
        return cards.shuffled(random)
    }

    fun newGame(config: GameConfig, random: Random = Random.Default): GameState {
        val deck = createDoubleDeck(random).toMutableList()
        val teamSize = config.effectiveTeamSize
        val handSize = teamSize.handSize
        val players = mutableListOf<Player>()

        if (config.mode == GameMode.VS_COMPUTER) {
            val humanTeam = config.humanTeam
            val cpuTeam = humanTeam.opponent()
            val humanHand = deal(deck, handSize)
            val cpuHand = deal(deck, handSize)
            players.add(
                Player(
                    id = 0,
                    name = "You",
                    team = humanTeam,
                    seatNumber = 1,
                    isComputer = false,
                    hand = humanHand,
                ),
            )
            players.add(
                Player(
                    id = 1,
                    name = "Computer",
                    team = cpuTeam,
                    seatNumber = 1,
                    isComputer = true,
                    hand = cpuHand,
                ),
            )
        } else {
            val perTeam = teamSize.playersPerTeam
            var playerId = 0
            for (seat in 1..perTeam) {
                val sapName = if (perTeam == 1) "Sapphire" else "Sapphire P$seat"
                players.add(
                    Player(
                        id = playerId++,
                        name = sapName,
                        team = Team.SAPPHIRE,
                        seatNumber = seat,
                        isComputer = false,
                        hand = deal(deck, handSize),
                    ),
                )
                val crimName = if (perTeam == 1) "Crimson" else "Crimson P$seat"
                players.add(
                    Player(
                        id = playerId++,
                        name = crimName,
                        team = Team.CRIMSON,
                        seatNumber = seat,
                        isComputer = false,
                        hand = deal(deck, handSize),
                    ),
                )
            }
        }

        val emptyBoard = List(BoardLayout.SIZE) { List<Team?>(BoardLayout.SIZE) { null } }
        return GameState(
            config = config,
            board = emptyBoard,
            players = players,
            currentPlayerIndex = 0,
            drawPile = deck,
            discardPile = emptyList(),
            awaitingPassConfirm = config.mode == GameMode.TEAM_PVP && config.passScreenPrivacy,
        )
    }

    private fun deal(deck: MutableList<Card>, count: Int): List<Card> {
        val result = mutableListOf<Card>()
        repeat(count) {
            if (deck.isNotEmpty()) {
                result.add(deck.removeAt(0))
            }
        }
        return result
    }

    fun validTargetsForCard(state: GameState, card: Card): Set<GridPos> {
        val team = state.currentPlayer.team
        return when {
            card.isWildPlace -> {
                buildSet {
                    for (r in 0 until BoardLayout.SIZE) {
                        for (c in 0 until BoardLayout.SIZE) {
                            if (!BoardLayout.isCorner(r, c) && state.board[r][c] == null) {
                                add(GridPos(r, c))
                            }
                        }
                    }
                }
            }
            card.isWildRemove -> {
                buildSet {
                    val opp = team.opponent()
                    for (r in 0 until BoardLayout.SIZE) {
                        for (c in 0 until BoardLayout.SIZE) {
                            val pos = GridPos(r, c)
                            if (state.board[r][c] == opp && pos !in state.lockedCells) {
                                add(pos)
                            }
                        }
                    }
                }
            }
            else -> {
                BoardLayout.cardPositions[card.key]
                    .orEmpty()
                    .filter { pos -> state.board[pos.row][pos.col] == null }
                    .toSet()
            }
        }
    }

    fun isDeadCard(state: GameState, card: Card): Boolean {
        return validTargetsForCard(state, card).isEmpty()
    }

    fun canExchangeCard(state: GameState, card: Card): Boolean {
        if (state.isGameOver || state.exchangedDeadCardThisTurn) return false
        return isDeadCard(state, card)
    }

    fun exchangeDeadCard(
        state: GameState,
        cardId: Int,
        effectId: Long = System.nanoTime(),
        random: Random = Random.Default,
    ): MoveResult? {
        if (state.isGameOver || state.exchangedDeadCardThisTurn) return null
        val player = state.currentPlayer
        val card = player.hand.firstOrNull { it.id == cardId } ?: return null
        if (!isDeadCard(state, card)) return null

        val (drawn, remainingDraw, remainingDiscard) = drawNextCard(
            drawPile = state.drawPile,
            discardPile = state.discardPile + card,
            random = random,
        )
        val newHand = player.hand.toMutableList().apply {
            val idx = indexOfFirst { it.id == cardId }
            if (idx >= 0) {
                if (drawn != null) set(idx, drawn) else removeAt(idx)
            }
        }
        val newPlayers = state.players.toMutableList().apply {
            set(state.currentPlayerIndex, player.copy(hand = newHand))
        }
        val effect = SpecialEffectEvent(
            id = effectId,
            type = SpecialEffectType.DEAD_CARD_SWAP,
            team = player.team,
        )
        val updated = state.copy(
            players = newPlayers,
            drawPile = remainingDraw,
            discardPile = remainingDiscard,
            selectedCardId = null,
            exchangedDeadCardThisTurn = true,
            lastMove = LastMove(
                playerName = player.name,
                team = player.team,
                card = card,
                targetPos = null,
                wasRemoval = false,
                wasDeadExchange = true,
            ),
            activeEffect = effect,
        )
        return MoveResult(updated, effect, emptyList())
    }

    fun playCard(
        state: GameState,
        cardId: Int,
        target: GridPos,
        effectId: Long = System.nanoTime(),
        random: Random = Random.Default,
    ): MoveResult? {
        if (state.isGameOver) return null
        val player = state.currentPlayer
        val card = player.hand.firstOrNull { it.id == cardId } ?: return null
        val valid = validTargetsForCard(state, card)
        if (target !in valid) return null

        val mutableBoard = state.board.map { it.toMutableList() }
        val wasRemoval = card.isWildRemove
        if (wasRemoval) {
            mutableBoard[target.row][target.col] = null
        } else {
            mutableBoard[target.row][target.col] = player.team
        }
        val newBoard = mutableBoard.map { it.toList() }

        // Draw replacement card
        val (drawn, remainingDraw, remainingDiscard) = drawNextCard(
            drawPile = state.drawPile,
            discardPile = state.discardPile + card,
            random = random,
        )
        val newHand = player.hand.toMutableList().apply {
            val idx = indexOfFirst { it.id == cardId }
            if (idx >= 0) {
                if (drawn != null) set(idx, drawn) else removeAt(idx)
            }
        }
        val newPlayers = state.players.toMutableList().apply {
            set(state.currentPlayerIndex, player.copy(hand = newHand))
        }

        // Check for newly completed sequences (only after placement)
        val existingSequences = state.sequences
        val newSequences = if (!wasRemoval) {
            detectNewSequences(newBoard, player.team, existingSequences)
        } else {
            emptyList()
        }
        val allSequences = existingSequences + newSequences
        val newLockedCells = buildSet {
            addAll(state.lockedCells)
            newSequences.forEach { seq ->
                seq.cells.filterNot(BoardLayout::isCorner).forEach { add(it) }
            }
        }

        val teamSeqCount = allSequences.count { it.team == player.team }
        val won = teamSeqCount >= state.config.sequencesToWin
        val newStats = MatchStats(
            totalMoves = state.stats.totalMoves + 1,
            wildJacksUsed = state.stats.wildJacksUsed + if (card.isWildPlace) 1 else 0,
            chipsRemoved = state.stats.chipsRemoved + if (wasRemoval) 1 else 0,
            sapphireSequences = allSequences.count { it.team == Team.SAPPHIRE },
            crimsonSequences = allSequences.count { it.team == Team.CRIMSON },
        )

        val effect = when {
            won -> SpecialEffectEvent(
                id = effectId,
                type = SpecialEffectType.GAME_WON,
                team = player.team,
                targetPos = target,
                sequenceLines = newSequences,
                isVictory = true,
            )
            newSequences.isNotEmpty() -> SpecialEffectEvent(
                id = effectId,
                type = SpecialEffectType.SEQUENCE_FORMED,
                team = player.team,
                targetPos = target,
                sequenceLines = newSequences,
            )
            wasRemoval -> SpecialEffectEvent(
                id = effectId,
                type = SpecialEffectType.ONE_EYED_JACK_REMOVE,
                team = player.team,
                targetPos = target,
            )
            card.isWildPlace -> SpecialEffectEvent(
                id = effectId,
                type = SpecialEffectType.WILD_TWO_EYED_JACK,
                team = player.team,
                targetPos = target,
            )
            else -> SpecialEffectEvent(
                id = effectId,
                type = SpecialEffectType.NORMAL_PLACE,
                team = player.team,
                targetPos = target,
            )
        }

        val nextPlayerIndex = if (won) {
            state.currentPlayerIndex
        } else {
            (state.currentPlayerIndex + 1) % newPlayers.size
        }

        val intermediate = state.copy(
            board = newBoard,
            players = newPlayers,
            currentPlayerIndex = nextPlayerIndex,
            drawPile = remainingDraw,
            discardPile = remainingDiscard,
            sequences = allSequences,
            lockedCells = newLockedCells,
            selectedCardId = null,
            exchangedDeadCardThisTurn = false,
            winner = if (won) player.team else null,
            lastMove = LastMove(
                playerName = player.name,
                team = player.team,
                card = card,
                targetPos = target,
                wasRemoval = wasRemoval,
                wasDeadExchange = false,
            ),
            stats = newStats,
            activeEffect = effect,
        )

        // Check stalemate draw: no valid moves left anywhere & cannot exchange
        val isDraw = if (!won) isStalemate(intermediate) else false
        val showPassScreen = !won &&
            !isDraw &&
            state.config.mode == GameMode.TEAM_PVP &&
            state.config.passScreenPrivacy

        return MoveResult(
            state = intermediate.copy(
                isDraw = isDraw,
                awaitingPassConfirm = showPassScreen,
            ),
            effect = effect,
            newSequences = newSequences,
        )
    }

    /**
     * Finds new 5-in-a-row sequences for [team].
     * Per official Sequence rules, a second sequence may share AT MOST 1 chip
     * with any previously completed sequence by the same team (corners are free).
     */
    fun detectNewSequences(
        board: List<List<Team?>>,
        team: Team,
        existingSequences: List<SequenceLine>,
    ): List<SequenceLine> {
        val teamExisting = existingSequences.filter { it.team == team }.toMutableList()
        val found = mutableListOf<SequenceLine>()

        for (r in 0 until BoardLayout.SIZE) {
            for (c in 0 until BoardLayout.SIZE) {
                for ((dr, dc, dir) in directions) {
                    val endR = r + dr * (SEQUENCE_LENGTH - 1)
                    val endC = c + dc * (SEQUENCE_LENGTH - 1)
                    if (endR !in 0 until BoardLayout.SIZE || endC !in 0 until BoardLayout.SIZE) continue

                    val cells = (0 until SEQUENCE_LENGTH).map { i -> GridPos(r + dr * i, c + dc * i) }
                    val allBelong = cells.all { pos ->
                        BoardLayout.isCorner(pos) || board[pos.row][pos.col] == team
                    }
                    if (!allBelong) continue

                    val nonCornerCells = cells.filterNot(BoardLayout::isCorner).toSet()
                    val compatible = teamExisting.all { existing ->
                        val existingNonCorner = existing.cells.filterNot(BoardLayout::isCorner).toSet()
                        nonCornerCells.intersect(existingNonCorner).size <= 1
                    }
                    if (compatible) {
                        val line = SequenceLine(team = team, cells = cells, direction = dir)
                        found.add(line)
                        teamExisting.add(line)
                    }
                }
            }
        }
        return found
    }

    fun boardCellMatchesTeam(board: List<List<Team?>>, row: Int, col: Int, team: Team): Boolean {
        return BoardLayout.isCorner(row, col) || board[row][col] == team
    }

    private fun drawNextCard(
        drawPile: List<Card>,
        discardPile: List<Card>,
        random: Random,
    ): Triple<Card?, List<Card>, List<Card>> {
        var draw = drawPile
        var discard = discardPile
        if (draw.isEmpty() && discard.isNotEmpty()) {
            draw = discard.shuffled(random)
            discard = emptyList()
        }
        return if (draw.isNotEmpty()) {
            Triple(draw.first(), draw.drop(1), discard)
        } else {
            Triple(null, emptyList(), discard)
        }
    }

    private fun isStalemate(state: GameState): Boolean {
        return state.players.all { p ->
            p.hand.all { card ->
                val targets = validTargetsForCard(state.copy(currentPlayerIndex = state.players.indexOf(p)), card)
                targets.isEmpty()
            }
        } && state.drawPile.isEmpty() && state.discardPile.isEmpty()
    }

    fun hasAnyPlayableMove(state: GameState): Boolean {
        return state.currentPlayer.hand.any { validTargetsForCard(state, it).isNotEmpty() }
    }

    fun shouldPassTurnIfEmpty(state: GameState): GameState {
        if (state.isGameOver) return state
        if (state.currentPlayer.hand.isNotEmpty()) return state
        val next = (state.currentPlayerIndex + 1) % state.players.size
        return state.copy(currentPlayerIndex = next)
    }

    fun allDirections(): List<Triple<Int, Int, LineDirection>> = directions
}
