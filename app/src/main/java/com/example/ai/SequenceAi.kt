package com.example.ai

import com.example.engine.BoardLayout
import com.example.engine.SequenceGameEngine
import com.example.model.AiDifficulty
import com.example.model.Card
import com.example.model.GameState
import com.example.model.GridPos
import com.example.model.Team
import kotlin.random.Random

sealed interface AiDecision {
    data class Play(val cardId: Int, val target: GridPos) : AiDecision
    data class ExchangeDead(val cardId: Int) : AiDecision
    data object NoMove : AiDecision
}

object SequenceAi {

    fun chooseMove(state: GameState, random: Random = Random.Default): AiDecision {
        val player = state.currentPlayer
        val team = player.team
        val opponent = team.opponent()
        val difficulty = state.config.aiDifficulty

        // Dead card exchange check (prefer exchanging non-Jack dead cards first if we have room)
        if (!state.exchangedDeadCardThisTurn) {
            val deadNonJack = player.hand.firstOrNull {
                !it.isJack && SequenceGameEngine.isDeadCard(state, it)
            }
            if (deadNonJack != null) {
                return AiDecision.ExchangeDead(deadNonJack.id)
            }
        }

        val candidates = mutableListOf<Pair<AiDecision.Play, Double>>()

        for (card in player.hand) {
            val targets = SequenceGameEngine.validTargetsForCard(state, card)
            for (target in targets) {
                val score = scoreMove(state, card, target, team, opponent, difficulty)
                candidates.add(AiDecision.Play(card.id, target) to score)
            }
        }

        if (candidates.isEmpty()) {
            val deadJack = player.hand.firstOrNull {
                !state.exchangedDeadCardThisTurn && SequenceGameEngine.isDeadCard(state, it)
            }
            return if (deadJack != null) AiDecision.ExchangeDead(deadJack.id) else AiDecision.NoMove
        }

        val sorted = candidates.sortedByDescending { it.second }
        return when (difficulty) {
            AiDifficulty.CASUAL -> {
                // Casual picks from top 5 moves, occasionally plays less optimally
                val pool = sorted.take(5.coerceAtMost(sorted.size))
                if (sorted.first().second >= 5000.0) {
                    sorted.first().first
                } else {
                    pool[random.nextInt(pool.size)].first
                }
            }
            AiDifficulty.SHARP -> {
                // Sharp always wins/blocks critical threats, small variety among near-ties
                val bestScore = sorted.first().second
                val nearBest = sorted.filter { it.second >= bestScore - 8.0 }
                nearBest[random.nextInt(nearBest.size)].first
            }
            AiDifficulty.MASTER -> {
                // Master strictly picks highest tactical evaluation
                sorted.first().first
            }
        }
    }

    private fun scoreMove(
        state: GameState,
        card: Card,
        target: GridPos,
        team: Team,
        opponent: Team,
        difficulty: AiDifficulty,
    ): Double {
        val board = state.board
        val existingTeamSeqs = state.sequences.filter { it.team == team }
        val existingOppSeqs = state.sequences.filter { it.team == opponent }
        val lockedCells = state.lockedCells

        if (card.isWildRemove) {
            // Evaluate how threatening the opponent's chip is at target
            val threatBefore = evaluateCellPotential(board, target, opponent, existingOppSeqs)
            val maxLineCount = maxContiguousForCell(board, target, opponent, lockedCells)
            val oppCanWinOnLine = maxLineCount >= 4
            var score = when {
                oppCanWinOnLine -> 4500.0 + threatBefore * 2.0
                maxLineCount == 3 -> 900.0 + threatBefore * 1.5
                else -> 60.0 + threatBefore
            }
            // Don't waste a 1-eyed Jack lightly on isolated chips
            if (maxLineCount <= 1 && difficulty != AiDifficulty.CASUAL) {
                score -= 220.0
            }
            // Slight bonus for breaking lines closer to center/corners
            score += centralityBonus(target) * 0.5
            return score
        }

        // Simulate placement
        val simulatedBoard = board.mapIndexed { r, row ->
            if (r != target.row) row
            else row.mapIndexed { c, cell -> if (c == target.col) team else cell }
        }

        val newSeqs = SequenceGameEngine.detectNewSequences(simulatedBoard, team, state.sequences)
        val totalSeqsAfter = state.sequencesFor(team) + newSeqs.size
        var score = 0.0

        if (totalSeqsAfter >= state.config.sequencesToWin) {
            // Instant victory! Always highest priority
            return 10000.0 + (if (card.isWildPlace) -5.0 else 0.0)
        }
        if (newSeqs.isNotEmpty()) {
            // Completes 1st sequence of a 2-sequence game
            score += 3500.0 * newSeqs.size
        }

        // Check offensive line strength
        val teamPotential = evaluateCellPotential(simulatedBoard, target, team, existingTeamSeqs)
        score += teamPotential * 1.4

        // Check defensive blocking value (would opponent benefit hugely from this cell?)
        val simulatedOppBoard = board.mapIndexed { r, row ->
            if (r != target.row) row
            else row.mapIndexed { c, cell -> if (c == target.col) opponent else cell }
        }
        val oppNewSeqs = SequenceGameEngine.detectNewSequences(simulatedOppBoard, opponent, state.sequences)
        if (oppNewSeqs.isNotEmpty()) {
            score += if (difficulty == AiDifficulty.MASTER) 2600.0 else 1900.0
        } else {
            val oppPotential = evaluateCellPotential(board, target, opponent, existingOppSeqs)
            score += oppPotential * (if (difficulty == AiDifficulty.MASTER) 0.95 else 0.65)
        }

        // Conserve 2-eyed Jacks for high-impact plays (winning, completing sequence, blocking threat)
        if (card.isWildPlace && newSeqs.isEmpty() && oppNewSeqs.isEmpty()) {
            score -= if (difficulty == AiDifficulty.MASTER) 140.0 else 95.0
        }

        // Prefer center & cells adjacent to wild corners
        score += centralityBonus(target)
        if (isAdjacentToCorner(target)) score += 18.0

        return score
    }

    private fun evaluateCellPotential(
        board: List<List<Team?>>,
        cell: GridPos,
        team: Team,
        existingSeqs: List<com.example.model.SequenceLine>,
    ): Double {
        var total = 0.0
        val opponent = team.opponent()
        for ((dr, dc, _) in SequenceGameEngine.allDirections()) {
            // Inspect every 5-cell window passing through `cell`
            for (offset in -4..0) {
                val startR = cell.row + dr * offset
                val startC = cell.col + dc * offset
                val endR = startR + dr * 4
                val endC = startC + dc * 4
                if (startR !in 0 until BoardLayout.SIZE || startC !in 0 until BoardLayout.SIZE) continue
                if (endR !in 0 until BoardLayout.SIZE || endC !in 0 until BoardLayout.SIZE) continue

                var teamCount = 0
                var blocked = false
                var sharedWithExisting = 0

                val windowCells = (0 until 5).map { i -> GridPos(startR + dr * i, startC + dc * i) }
                for (p in windowCells) {
                    if (BoardLayout.isCorner(p)) {
                        teamCount++
                    } else if (board[p.row][p.col] == team) {
                        teamCount++
                    } else if (board[p.row][p.col] == opponent) {
                        blocked = true
                        break
                    }
                }
                if (blocked) continue

                val windowNonCorner = windowCells.filterNot(BoardLayout::isCorner).toSet()
                val violatesShare = existingSeqs.any { seq ->
                    val seqSet = seq.cells.filterNot(BoardLayout::isCorner).toSet()
                    val shared = windowNonCorner.intersect(seqSet).size
                    if (shared > sharedWithExisting) sharedWithExisting = shared
                    shared > 1
                }
                if (violatesShare) continue

                total += when (teamCount) {
                    5 -> 1200.0
                    4 -> 320.0
                    3 -> 78.0
                    2 -> 20.0
                    1 -> 4.0
                    else -> 0.5
                }
            }
        }
        return total
    }

    private fun maxContiguousForCell(
        board: List<List<Team?>>,
        cell: GridPos,
        team: Team,
        lockedCells: Set<GridPos>,
    ): Int {
        var best = 1
        for ((dr, dc, _) in SequenceGameEngine.allDirections()) {
            var count = 1
            // Positive direction
            for (step in 1..4) {
                val r = cell.row + dr * step
                val c = cell.col + dc * step
                if (r !in 0 until BoardLayout.SIZE || c !in 0 until BoardLayout.SIZE) break
                val p = GridPos(r, c)
                if (p in lockedCells && board[r][c] == team) break
                if (BoardLayout.isCorner(p) || board[r][c] == team) count++ else break
            }
            // Negative direction
            for (step in 1..4) {
                val r = cell.row - dr * step
                val c = cell.col - dc * step
                if (r !in 0 until BoardLayout.SIZE || c !in 0 until BoardLayout.SIZE) break
                val p = GridPos(r, c)
                if (p in lockedCells && board[r][c] == team) break
                if (BoardLayout.isCorner(p) || board[r][c] == team) count++ else break
            }
            if (count > best) best = count
        }
        return best
    }

    private fun centralityBonus(pos: GridPos): Double {
        val dr = kotlin.math.abs(pos.row - 4.5)
        val dc = kotlin.math.abs(pos.col - 4.5)
        return (9.0 - (dr + dc)).coerceAtLeast(0.0) * 1.8
    }

    private fun isAdjacentToCorner(pos: GridPos): Boolean {
        return BoardLayout.corners.any { c ->
            kotlin.math.abs(c.row - pos.row) <= 1 && kotlin.math.abs(c.col - pos.col) <= 1 && c != pos
        }
    }
}
