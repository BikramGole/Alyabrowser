package com.alya.browser.chess

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessAiTest {
    private val nonRandom = object : Random() {
        override fun nextBits(bitCount: Int): Int = when (bitCount) {
            32 -> Int.MAX_VALUE
            0 -> 0
            else -> (1 shl bitCount) - 1
        }
    }

    private fun isLegal(position: ChessPosition, move: ChessMove): Boolean =
        ChessRules.legalMoves(position).contains(move)

    @Test
    fun everyDifficultyReturnsALegalMove() {
        val position = ChessPosition.initial()
        for (difficulty in ChessDifficulty.entries) {
            val move = ChessAi.chooseMove(
                position = position,
                difficulty = difficulty,
                random = Random(7),
                isCancelled = { false },
            )
            assertTrue("$difficulty produced illegal move $move", isLegal(position, move))
        }
    }

    @Test
    fun everyDifficultyFindsMateInOne() {
        val position = ChessPosition.fromFen("6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1")
        val expected = ChessMove(parseSquare("a1"), parseSquare("a8"))
        for (difficulty in ChessDifficulty.entries) {
            val move = ChessAi.chooseMove(
                position = position,
                difficulty = difficulty,
                random = nonRandom,
                isCancelled = { false },
            )
            assertEquals("$difficulty should find Ra8#", expected, move)
        }
    }

    @Test
    fun mediumAndAboveCaptureFreeQueen() {
        val position = ChessPosition.fromFen("4k3/8/8/8/4q3/8/4R3/4K3 w - - 0 1")
        val expected = ChessMove(parseSquare("e2"), parseSquare("e4"))
        for (difficulty in listOf(
            ChessDifficulty.MEDIUM,
            ChessDifficulty.HARD,
            ChessDifficulty.EXPERT,
        )) {
            val move = ChessAi.chooseMove(
                position = position,
                difficulty = difficulty,
                random = random(),
                isCancelled = { false },
            )
            assertEquals("$difficulty should capture the queen", expected, move)
        }
    }

    @Test
    fun cancelledSearchStillReturnsLegalMove() {
        val position = ChessPosition.initial()
        val move = ChessAi.chooseMove(
            position = position,
            difficulty = ChessDifficulty.EXPERT,
            random = Random(3),
            isCancelled = { true },
        )
        assertTrue(isLegal(position, move))
    }

    @Test
    fun evaluationFavoursExtraMaterial() {
        val equal = ChessPosition.initial()
        val upQueen = ChessPosition.fromFen("4k3/8/8/8/8/8/8/Q3K3 w - - 0 1")
        val downRook = ChessPosition.fromFen("4k3/8/8/8/8/8/4r3/4K3 w - - 0 1")
        assertEquals(0, ChessAi.evaluate(equal))
        assertTrue(ChessAi.evaluate(upQueen) > 700)
        assertTrue(ChessAi.evaluate(downRook) < -300)
    }

    private fun random(): Random = Random(11)
}
