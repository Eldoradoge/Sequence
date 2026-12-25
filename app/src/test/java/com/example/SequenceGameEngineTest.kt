package com.example

import com.example.ai.AiDecision
import com.example.ai.SequenceAi
import com.example.engine.BoardLayout
import com.example.engine.SequenceGameEngine
import com.example.model.AiDifficulty
import com.example.model.Card
import com.example.model.GameConfig
import com.example.model.GameMode
import com.example.model.GridPos
import com.example.model.Rank
import com.example.model.SpecialEffectType
import com.example.model.Suit
import com.example.model.Team
import com.example.model.TeamSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SequenceGameEngineTest {

    @Test
    fun boardLayout_hasFourCornersAndEveryNonJackCardExactlyTwice() {
        assertEquals(4, BoardLayout.corners.size)
        var nonCornerCount = 0
        val counts = mutableMapOf<String, Int>()
        for (r in 0 until BoardLayout.SIZE) {
            for (c in 0 until BoardLayout.SIZE) {
                val cell = BoardLayout.cardAt(r, c)
                if (BoardLayout.isCorner(r, c)) {
                    assertNull("Corner ($r,$c) must be FREE", cell)
                } else {
                    assertNotNull("Non-corner ($r,$c) must have card", cell)
                    nonCornerCount++
                    counts[cell!!.key] = (counts[cell.key] ?: 0) + 1
                }
            }
        }
        assertEquals(96, nonCornerCount)
        assertEquals(48, counts.size)
        for ((key, count) in counts) {
            assertEquals("Card $key should appear exactly twice", 2, count)
        }
    }

    @Test
    fun doubleDeck_has104CardsWithFourOneEyedAndFourTwoEyedJacks() {
        val deck = SequenceGameEngine.createDoubleDeck(Random(123))
        assertEquals(104, deck.size)
        assertEquals(4, deck.count { it.isWildPlace })
        assertEquals(4, deck.count { it.isWildRemove })
    }

    @Test
    fun handSizes_matchOfficialRulesForAllTeamSizes() {
        val expected = mapOf(
            TeamSize.ONE_VS_ONE to 7,
            TeamSize.TWO_VS_TWO to 6,
            TeamSize.THREE_VS_THREE to 5,
            TeamSize.FOUR_VS_FOUR to 4,
        )
        for ((teamSize, handSize) in expected) {
            val state = SequenceGameEngine.newGame(
                GameConfig(mode = GameMode.TEAM_PVP, teamSize = teamSize),
                Random(7),
            )
            assertEquals(teamSize.playersPerTeam * 2, state.players.size)
            state.players.forEach { p ->
                assertEquals("Hand size for $teamSize", handSize, p.hand.size)
            }
        }
    }

    @Test
    fun sequenceDetection_supportsCornerWildAndOneSequenceWin() {
        val base = SequenceGameEngine.newGame(
            GameConfig(mode = GameMode.VS_COMPUTER, sequencesToWin = 1),
            Random(1),
        )
        // Row 0: (0,0) FREE, (0,1)=2S, (0,2)=3S, (0,3)=4S, (0,4)=5S
        val board = base.board.map { it.toMutableList() }
        board[0][1] = Team.SAPPHIRE
        board[0][2] = Team.SAPPHIRE
        board[0][3] = Team.SAPPHIRE
        val winningCard = Card(999, Suit.SPADES, Rank.FIVE)
        val updatedPlayers = base.players.toMutableList()
        updatedPlayers[0] = updatedPlayers[0].copy(hand = listOf(winningCard))

        val preWin = base.copy(
            board = board.map { it.toList() },
            players = updatedPlayers,
            currentPlayerIndex = 0,
        )
        val result = SequenceGameEngine.playCard(preWin, winningCard.id, GridPos(0, 4))
        assertNotNull(result)
        assertEquals(Team.SAPPHIRE, result!!.state.winner)
        assertEquals(SpecialEffectType.GAME_WON, result.effect?.type)
        assertEquals(1, result.state.sequencesFor(Team.SAPPHIRE))
    }

    @Test
    fun sequenceDetection_requiresAtMostOneSharedChipForSecondSequence() {
        val board = List(10) { MutableList<Team?>(10) { null } }
        // 6 consecutive chips in row 2 from col 1..6: only 1 valid sequence, NOT 2 overlapping
        for (c in 1..6) {
            board[2][c] = Team.SAPPHIRE
        }
        val firstPass = SequenceGameEngine.detectNewSequences(
            board.map { it.toList() },
            Team.SAPPHIRE,
            emptyList(),
        )
        assertEquals(1, firstPass.size)

        // Now add a perpendicular vertical line crossing at (2,3) -> shares exactly 1 cell
        for (r in 3..6) {
            board[r][3] = Team.SAPPHIRE
        }
        val secondPass = SequenceGameEngine.detectNewSequences(
            board.map { it.toList() },
            Team.SAPPHIRE,
            firstPass,
        )
        assertEquals(1, secondPass.size)
    }

    @Test
    fun oneEyedJack_cannotRemoveLockedSequenceChip_andRemovesUnlockedChip() {
        val base = SequenceGameEngine.newGame(
            GameConfig(mode = GameMode.VS_COMPUTER, sequencesToWin = 2),
            Random(2),
        )
        val board = base.board.map { it.toMutableList() }
        val lockedPos = GridPos(2, 2)
        val openEnemyPos = GridPos(5, 5)
        board[lockedPos.row][lockedPos.col] = Team.CRIMSON
        board[openEnemyPos.row][openEnemyPos.col] = Team.CRIMSON

        val oneEyedJack = Card(777, Suit.SPADES, Rank.JACK)
        val players = base.players.toMutableList()
        players[0] = players[0].copy(hand = listOf(oneEyedJack))

        val state = base.copy(
            board = board.map { it.toList() },
            players = players,
            lockedCells = setOf(lockedPos),
            currentPlayerIndex = 0,
        )
        val targets = SequenceGameEngine.validTargetsForCard(state, oneEyedJack)
        assertFalse(lockedPos in targets)
        assertTrue(openEnemyPos in targets)

        val result = SequenceGameEngine.playCard(state, oneEyedJack.id, openEnemyPos)
        assertNotNull(result)
        assertNull(result!!.state.board[openEnemyPos.row][openEnemyPos.col])
        assertEquals(SpecialEffectType.ONE_EYED_JACK_REMOVE, result.effect?.type)
    }

    @Test
    fun twoEyedJack_placesOnAnyOpenNonCornerAndTriggersWildEffect() {
        val base = SequenceGameEngine.newGame(
            GameConfig(mode = GameMode.VS_COMPUTER, sequencesToWin = 2),
            Random(3),
        )
        val twoEyedJack = Card(888, Suit.CLUBS, Rank.JACK)
        val players = base.players.toMutableList()
        players[0] = players[0].copy(hand = listOf(twoEyedJack))

        val state = base.copy(players = players, currentPlayerIndex = 0)
        val targets = SequenceGameEngine.validTargetsForCard(state, twoEyedJack)
        assertEquals(96, targets.size)
        assertFalse(GridPos(0, 0) in targets)

        val result = SequenceGameEngine.playCard(state, twoEyedJack.id, GridPos(4, 4))
        assertNotNull(result)
        assertEquals(Team.SAPPHIRE, result!!.state.board[4][4])
        assertEquals(SpecialEffectType.WILD_TWO_EYED_JACK, result.effect?.type)
    }

    @Test
    fun deadCard_detectedAndExchanged() {
        val base = SequenceGameEngine.newGame(
            GameConfig(mode = GameMode.VS_COMPUTER, sequencesToWin = 2),
            Random(4),
        )
        val board = base.board.map { it.toMutableList() }
        // Occupy both 2S positions: (0,1) and (8,6)
        board[0][1] = Team.SAPPHIRE
        board[8][6] = Team.CRIMSON
        val deadCard = Card(555, Suit.SPADES, Rank.TWO)
        val players = base.players.toMutableList()
        players[0] = players[0].copy(hand = listOf(deadCard))

        val state = base.copy(board = board.map { it.toList() }, players = players, currentPlayerIndex = 0)
        assertTrue(SequenceGameEngine.isDeadCard(state, deadCard))
        assertTrue(SequenceGameEngine.canExchangeCard(state, deadCard))

        val swapped = SequenceGameEngine.exchangeDeadCard(state, deadCard.id, random = Random(9))
        assertNotNull(swapped)
        assertTrue(swapped!!.state.exchangedDeadCardThisTurn)
        assertEquals(1, swapped.state.players[0].hand.size)
    }

    @Test
    fun ai_alwaysTakesImmediateWinningMove() {
        val base = SequenceGameEngine.newGame(
            GameConfig(mode = GameMode.VS_COMPUTER, sequencesToWin = 1, aiDifficulty = AiDifficulty.MASTER),
            Random(11),
        )
        val board = base.board.map { it.toMutableList() }
        // CPU is Crimson; give it 3 chips near top-right corner (0,9) FREE -> (0,8)=9S, (0,7)=8S, (0,6)=7S
        board[0][8] = Team.CRIMSON
        board[0][7] = Team.CRIMSON
        board[0][6] = Team.CRIMSON
        val winCard = Card(601, Suit.SPADES, Rank.SIX) // (0,5) completes 5-in-a-row with corner
        val dummyCard = Card(602, Suit.DIAMONDS, Rank.TWO)
        val players = base.players.toMutableList()
        players[1] = players[1].copy(hand = listOf(dummyCard, winCard))

        val state = base.copy(
            board = board.map { it.toList() },
            players = players,
            currentPlayerIndex = 1,
        )
        val decision = SequenceAi.chooseMove(state, Random(1))
        assertTrue("AI must choose Play", decision is AiDecision.Play)
        val play = decision as AiDecision.Play
        assertEquals(winCard.id, play.cardId)
        assertEquals(GridPos(0, 5), play.target)
    }
}
