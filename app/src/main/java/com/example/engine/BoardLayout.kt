package com.example.engine

import com.example.model.BoardCard
import com.example.model.GridPos
import com.example.model.Rank
import com.example.model.Suit

/**
 * Official 10x10 Sequence board spiral layout.
 * The 4 corners are FREE (wild for every team).
 * Every non-Jack card appears exactly twice (48 x 2 = 96 cells).
 */
object BoardLayout {
    const val SIZE = 10

    private fun parseCell(code: String): BoardCard? {
        if (code == "FREE") return null
        val suitChar = code.last()
        val rankStr = code.dropLast(1)
        val suit = when (suitChar) {
            'S' -> Suit.SPADES
            'H' -> Suit.HEARTS
            'D' -> Suit.DIAMONDS
            'C' -> Suit.CLUBS
            else -> error("Unknown suit: $suitChar")
        }
        val rank = when (rankStr) {
            "2" -> Rank.TWO
            "3" -> Rank.THREE
            "4" -> Rank.FOUR
            "5" -> Rank.FIVE
            "6" -> Rank.SIX
            "7" -> Rank.SEVEN
            "8" -> Rank.EIGHT
            "9" -> Rank.NINE
            "10" -> Rank.TEN
            "Q" -> Rank.QUEEN
            "K" -> Rank.KING
            "A" -> Rank.ACE
            else -> error("Unknown rank: $rankStr")
        }
        return BoardCard(suit, rank)
    }

    private val rawRows: List<List<String>> = listOf(
        listOf("FREE", "2S", "3S", "4S", "5S", "6S", "7S", "8S", "9S", "FREE"),
        listOf("6C", "5C", "4C", "3C", "2C", "AH", "KH", "QH", "10H", "10S"),
        listOf("7C", "AS", "2D", "3D", "4D", "5D", "6D", "7D", "9H", "QS"),
        listOf("8C", "KS", "6C", "5C", "4C", "3C", "2C", "8D", "8H", "KS"),
        listOf("9C", "QS", "7C", "6H", "5H", "4H", "AH", "9D", "7H", "AS"),
        listOf("10C", "10S", "8C", "7H", "2H", "3H", "KH", "10D", "6H", "2D"),
        listOf("QC", "9S", "9C", "8H", "9H", "10H", "QH", "QD", "5H", "3D"),
        listOf("KC", "8S", "10C", "QC", "KC", "AC", "AD", "KD", "4H", "4D"),
        listOf("AC", "7S", "6S", "5S", "4S", "3S", "2S", "2H", "3H", "5D"),
        listOf("FREE", "AD", "KD", "QD", "10D", "9D", "8D", "7D", "6D", "FREE"),
    )

    val grid: List<List<BoardCard?>> = rawRows.map { row -> row.map(::parseCell) }

    val corners: Set<GridPos> = setOf(
        GridPos(0, 0),
        GridPos(0, 9),
        GridPos(9, 0),
        GridPos(9, 9),
    )

    val cardPositions: Map<String, List<GridPos>> = buildMap {
        val mutable = mutableMapOf<String, MutableList<GridPos>>()
        for (r in 0 until SIZE) {
            for (c in 0 until SIZE) {
                val cell = grid[r][c] ?: continue
                mutable.getOrPut(cell.key) { mutableListOf() }.add(GridPos(r, c))
            }
        }
        mutable.forEach { (k, v) -> put(k, v.toList()) }
    }

    fun isCorner(pos: GridPos): Boolean = pos in corners
    fun isCorner(row: Int, col: Int): Boolean = (row == 0 || row == 9) && (col == 0 || col == 9)

    fun cardAt(row: Int, col: Int): BoardCard? = grid[row][col]
}
