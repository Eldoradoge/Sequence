package com.example.model

enum class Suit(val symbol: String, val isRed: Boolean, val displayName: String) {
    SPADES("♠", false, "Spades"),
    HEARTS("♥", true, "Hearts"),
    DIAMONDS("♦", true, "Diamonds"),
    CLUBS("♣", false, "Clubs"),
}

enum class Rank(val label: String, val shortLabel: String) {
    TWO("2", "2"),
    THREE("3", "3"),
    FOUR("4", "4"),
    FIVE("5", "5"),
    SIX("6", "6"),
    SEVEN("7", "7"),
    EIGHT("8", "8"),
    NINE("9", "9"),
    TEN("10", "10"),
    JACK("J", "J"),
    QUEEN("Q", "Q"),
    KING("K", "K"),
    ACE("A", "A"),
}

enum class JackType {
    NONE,
    ONE_EYED, // J♠, J♥ -> Remove opponent chip not in a locked sequence
    TWO_EYED, // J♣, J♦ -> Wild place chip on any open non-corner space
}

data class Card(
    val id: Int,
    val suit: Suit,
    val rank: Rank,
) {
    val key: String get() = "${rank.label}${suit.symbol}"

    val jackType: JackType
        get() = if (rank != Rank.JACK) {
            JackType.NONE
        } else {
            when (suit) {
                Suit.SPADES, Suit.HEARTS -> JackType.ONE_EYED
                Suit.CLUBS, Suit.DIAMONDS -> JackType.TWO_EYED
            }
        }

    val isWildPlace: Boolean get() = jackType == JackType.TWO_EYED
    val isWildRemove: Boolean get() = jackType == JackType.ONE_EYED
    val isJack: Boolean get() = rank == Rank.JACK
}

data class BoardCard(
    val suit: Suit,
    val rank: Rank,
) {
    val key: String get() = "${rank.label}${suit.symbol}"
    fun matches(card: Card): Boolean = card.suit == suit && card.rank == rank
}

data class GridPos(val row: Int, val col: Int)
