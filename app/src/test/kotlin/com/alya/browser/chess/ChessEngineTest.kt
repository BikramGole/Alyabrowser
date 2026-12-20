package com.alya.browser.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {
    private fun move(
        game: ChessGame,
        from: String,
        to: String,
        promotion: Int = 0,
    ): ChessGame {
        val move = game.legalMoves().firstOrNull {
            it.from == parseSquare(from) && it.to == parseSquare(to) &&
                (promotion == 0 || it.promotion == promotion)
        }
        assertNotNull("Expected legal move $from$to", move)
        val next = game.makeMove(move!!)
        assertNotNull("Move $from$to should apply", next)
        return next!!
    }

    @Test
    fun initialPositionHasTwentyLegalMoves() {
        val game = ChessGame()
        assertEquals(20, game.legalMoves().size)
        assertFalse(game.isInCheck())
        assertEquals(GameStatus.ONGOING, game.status)
    }

    @Test
    fun castlingMovesKingAndRook() {
        val position = ChessPosition.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val kingSide = ChessRules.legalMoves(position).firstOrNull {
            it.from == parseSquare("e1") && it.to == parseSquare("g1")
        }
        val queenSide = ChessRules.legalMoves(position).firstOrNull {
            it.from == parseSquare("e1") && it.to == parseSquare("c1")
        }
        assertNotNull(kingSide)
        assertNotNull(queenSide)
        val after = ChessRules.applyMove(position, kingSide!!)
        assertEquals(WHITE * PieceType.KING, after.board[parseSquare("g1")])
        assertEquals(WHITE * PieceType.ROOK, after.board[parseSquare("f1")])
        assertEquals(0, after.board[parseSquare("h1")])
        assertEquals(0, after.board[parseSquare("e1")])
        assertEquals(0, after.castling and CASTLE_WHITE_KING)
        assertEquals(0, after.castling and CASTLE_WHITE_QUEEN)
        val queenSideAfter = ChessRules.applyMove(position, queenSide!!)
        assertEquals(WHITE * PieceType.KING, queenSideAfter.board[parseSquare("c1")])
        assertEquals(WHITE * PieceType.ROOK, queenSideAfter.board[parseSquare("d1")])
    }

    @Test
    fun cannotCastleThroughCheck() {
        val position = ChessPosition.fromFen("r3k2r/8/8/8/8/8/5r2/R3K2R w KQkq - 0 1")
        val moves = ChessRules.legalMoves(position)
        assertFalse(moves.any { it.from == parseSquare("e1") && it.to == parseSquare("g1") })
        assertTrue(moves.any { it.from == parseSquare("e1") && it.to == parseSquare("c1") })
    }

    @Test
    fun enPassantCapturesPassedPawn() {
        val game = ChessGame(ChessPosition.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1"))
        val ep = game.legalMoves().firstOrNull {
            it.from == parseSquare("e5") && it.to == parseSquare("d6")
        }
        assertNotNull(ep)
        assertTrue(ep!!.isEnPassant)
        val next = game.makeMove(ep)!!
        assertEquals(WHITE * PieceType.PAWN, next.position.board[parseSquare("d6")])
        assertEquals(0, next.position.board[parseSquare("d5")])
        assertEquals(0, next.position.board[parseSquare("e5")])
        assertEquals(BLACK * PieceType.PAWN, next.history.last().capturedPiece)
        assertEquals("exd6", next.history.last().san)
    }

    @Test
    fun capturesOpponentPieceAndRecordsIt() {
        val game = ChessGame(ChessPosition.fromFen("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1"))
        val capture = game.legalMoves().firstOrNull {
            it.from == parseSquare("e4") && it.to == parseSquare("d5")
        }
        assertNotNull(capture)
        val next = game.makeMove(capture!!)!!
        assertEquals(WHITE * PieceType.PAWN, next.position.board[parseSquare("d5")])
        assertEquals(0, next.position.board[parseSquare("e4")])
        assertEquals(BLACK * PieceType.PAWN, next.history.last().capturedPiece)
        assertEquals("exd5", next.history.last().san)
    }

    @Test
    fun promotesPawnWithChosenPiece() {
        val game = ChessGame(ChessPosition.fromFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1"))
        val promotions = game.legalMoves().filter {
            it.from == parseSquare("a7") && it.to == parseSquare("a8")
        }
        assertEquals(4, promotions.size)
        val next = move(game, "a7", "a8", PieceType.QUEEN)
        assertEquals(WHITE * PieceType.QUEEN, next.position.board[parseSquare("a8")])
        assertEquals("a8=Q+", next.history.last().san)
        assertTrue(next.isInCheck())
    }

    @Test
    fun foolsMateIsDetectedAndNotated() {
        var game = ChessGame()
        game = move(game, "f2", "f3")
        game = move(game, "e7", "e5")
        game = move(game, "g2", "g4")
        val mate = game.legalMoves().first { it.from == parseSquare("d8") && it.to == parseSquare("h4") }
        game = game.makeMove(mate)!!
        assertEquals(GameStatus.CHECKMATE, game.status)
        assertEquals(BLACK, game.winner)
        assertEquals("Qh4#", game.history.last().san)
    }

    @Test
    fun stalemateIsDetected() {
        val game = ChessGame(ChessPosition.fromFen("7k/5Q2/6K1/8/8/8/8/8 w - - 0 1"))
        val next = move(game, "g6", "f6")
        assertEquals(GameStatus.STALEMATE, next.status)
        assertEquals(0, next.winner)
        assertEquals(0, next.legalMoves().size)
    }

    @Test
    fun rejectsIllegalMoves() {
        val game = ChessGame()
        val illegal = ChessMove(parseSquare("e2"), parseSquare("e5"))
        assertNull(game.makeMove(illegal))
        val notPlayersPiece = ChessMove(parseSquare("e7"), parseSquare("e5"))
        assertNull(game.makeMove(notPlayersPiece))
    }

    @Test
    fun sanDisambiguatesPieces() {
        val game = ChessGame(ChessPosition.fromFen("4k3/8/8/8/8/2N1N3/8/4K3 w - - 0 1"))
        val move = game.legalMoves().first {
            it.from == parseSquare("c3") && it.to == parseSquare("d5")
        }
        val next = game.makeMove(move)!!
        assertEquals("Ncd5", next.history.last().san)
    }

    @Test
    fun undoRestoresPositionAndStatus() {
        var game = ChessGame()
        val initial = game.position
        game = move(game, "e2", "e4")
        game = move(game, "e7", "e5")
        game = game.undoLastMove()!!
        assertEquals(1, game.history.size)
        assertFalse(game.position.whiteToMove)
        assertEquals("e4", game.history.last().san)
        game = game.undoLastMove()!!
        assertEquals(initial, game.position)
        assertTrue(game.history.isEmpty())
        assertNull(game.undoLastMove())
    }

    @Test
    fun threefoldRepetitionIsADraw() {
        var game = ChessGame()
        repeat(2) {
            game = move(game, "g1", "f3")
            game = move(game, "g8", "f6")
            game = move(game, "f3", "g1")
            game = move(game, "f6", "g8")
        }
        assertEquals(GameStatus.DRAW_REPETITION, game.status)
    }

    @Test
    fun insufficientMaterialIsADraw() {
        val game = ChessGame(ChessPosition.fromFen("4k3/8/8/8/8/8/8/4KB2 w - - 0 1"))
        val next = move(game, "f1", "g2")
        assertEquals(GameStatus.DRAW_INSUFFICIENT, next.status)
    }

    @Test
    fun fiftyMoveRuleIsADraw() {
        val game = ChessGame(ChessPosition.fromFen("4k3/8/8/8/8/8/8/4K3 w - - 99 1"))
        val next = move(game, "e1", "d1")
        assertEquals(GameStatus.DRAW_FIFTY, next.status)
    }

    @Test
    fun resignationAndDrawOfferEndTheGame() {
        val resigned = ChessGame().resign(WHITE)
        assertEquals(GameStatus.RESIGNED, resigned.status)
        assertEquals(BLACK, resigned.winner)
        val drawn = ChessGame().agreeDraw()
        assertEquals(GameStatus.DRAW_AGREED, drawn.status)
        assertEquals(0, drawn.winner)
    }
}
