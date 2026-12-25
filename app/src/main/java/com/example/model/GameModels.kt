package com.example.model

enum class GameMode {
    VS_COMPUTER,
    TEAM_PVP,
}

enum class TeamSize(val playersPerTeam: Int, val label: String, val handSize: Int) {
    ONE_VS_ONE(1, "1v1", 7),
    TWO_VS_TWO(2, "2v2", 6),
    THREE_VS_THREE(3, "3v3", 5),
    FOUR_VS_FOUR(4, "4v4", 4),
}

enum class AiDifficulty(val label: String) {
    CASUAL("Casual"),
    SHARP("Sharp"),
    MASTER("Master"),
}

enum class Team(val displayName: String) {
    SAPPHIRE("Sapphire"),
    CRIMSON("Crimson");

    fun opponent(): Team = if (this == SAPPHIRE) CRIMSON else SAPPHIRE
}

data class Player(
    val id: Int,
    val name: String,
    val team: Team,
    val seatNumber: Int,
    val isComputer: Boolean,
    val hand: List<Card>,
)

data class SequenceLine(
    val team: Team,
    val cells: List<GridPos>,
    val direction: LineDirection,
)

enum class LineDirection {
    HORIZONTAL,
    VERTICAL,
    DIAG_DOWN_RIGHT,
    DIAG_UP_RIGHT,
}

data class GameConfig(
    val mode: GameMode = GameMode.VS_COMPUTER,
    val teamSize: TeamSize = TeamSize.ONE_VS_ONE,
    val sequencesToWin: Int = 2,
    val aiDifficulty: AiDifficulty = AiDifficulty.SHARP,
    val humanTeam: Team = Team.SAPPHIRE,
    val passScreenPrivacy: Boolean = true,
) {
    val effectiveTeamSize: TeamSize
        get() = if (mode == GameMode.VS_COMPUTER) TeamSize.ONE_VS_ONE else teamSize
}

enum class SpecialEffectType {
    NORMAL_PLACE,
    WILD_TWO_EYED_JACK,
    ONE_EYED_JACK_REMOVE,
    SEQUENCE_FORMED,
    GAME_WON,
    DEAD_CARD_SWAP,
}

data class SpecialEffectEvent(
    val id: Long,
    val type: SpecialEffectType,
    val team: Team,
    val targetPos: GridPos? = null,
    val sequenceLines: List<SequenceLine> = emptyList(),
    val isVictory: Boolean = false,
)

data class LastMove(
    val playerName: String,
    val team: Team,
    val card: Card,
    val targetPos: GridPos?,
    val wasRemoval: Boolean,
    val wasDeadExchange: Boolean,
)

data class MatchStats(
    val totalMoves: Int = 0,
    val wildJacksUsed: Int = 0,
    val chipsRemoved: Int = 0,
    val sapphireSequences: Int = 0,
    val crimsonSequences: Int = 0,
)

data class GameState(
    val config: GameConfig,
    val board: List<List<Team?>>,
    val players: List<Player>,
    val currentPlayerIndex: Int,
    val drawPile: List<Card>,
    val discardPile: List<Card>,
    val sequences: List<SequenceLine> = emptyList(),
    val lockedCells: Set<GridPos> = emptySet(),
    val selectedCardId: Int? = null,
    val exchangedDeadCardThisTurn: Boolean = false,
    val awaitingPassConfirm: Boolean = false,
    val isAiThinking: Boolean = false,
    val winner: Team? = null,
    val isDraw: Boolean = false,
    val lastMove: LastMove? = null,
    val stats: MatchStats = MatchStats(),
    val activeEffect: SpecialEffectEvent? = null,
) {
    val currentPlayer: Player get() = players[currentPlayerIndex]
    val selectedCard: Card? get() = currentPlayer.hand.firstOrNull { it.id == selectedCardId }

    fun sequencesFor(team: Team): Int = sequences.count { it.team == team }
    val isGameOver: Boolean get() = winner != null || isDraw
}
