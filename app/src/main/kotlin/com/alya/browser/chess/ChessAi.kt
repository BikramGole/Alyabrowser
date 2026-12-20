package com.alya.browser.chess

import kotlin.random.Random

enum class ChessDifficulty(
    val label: String,
    val blurb: String,
    internal val maxDepth: Int,
    internal val timeBudgetMs: Long,
    internal val noise: Float,
    internal val randomMoveChance: Float,
) {
    EASY(
        label = "Easy",
        blurb = "Beginner-friendly with simple moves and the odd slip.",
        maxDepth = 1,
        timeBudgetMs = 200,
        noise = 90f,
        randomMoveChance = 0.28f,
    ),
    MEDIUM(
        label = "Medium",
        blurb = "Looks a couple of moves ahead and takes free material.",
        maxDepth = 2,
        timeBudgetMs = 450,
        noise = 25f,
        randomMoveChance = 0f,
    ),
    HARD(
        label = "Hard",
        blurb = "Searches deeper tactics and punishes loose pieces.",
        maxDepth = 3,
        timeBudgetMs = 850,
        noise = 0f,
        randomMoveChance = 0f,
    ),
    EXPERT(
        label = "Expert",
        blurb = "Deeper search with stronger positional evaluation.",
        maxDepth = 4,
        timeBudgetMs = 1500,
        noise = 0f,
        randomMoveChance = 0f,
    ),
}

object ChessAi {
    private const val INF = 1_000_000
    private const val MATE = 100_000
    private const val MAX_Q_PLY = 3

    private val PIECE_VALUES = intArrayOf(
        0,
        100,
        320,
        330,
        500,
        900,
        20_000,
    )

    private val PAWN_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5, 5, 10, 25, 25, 10, 5, 5,
        0, 0, 0, 20, 20, 0, 0, 0,
        5, -5, -10, 0, 0, -10, -5, 5,
        5, 10, 10, -20, -20, 10, 10, 5,
        0, 0, 0, 0, 0, 0, 0, 0,
    )

    private val KNIGHT_PST = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -30, 0, 10, 15, 15, 10, 0, -30,
        -30, 5, 15, 20, 20, 15, 5, -30,
        -30, 0, 15, 20, 20, 15, 0, -30,
        -30, 5, 10, 15, 15, 10, 5, -30,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50,
    )

    private val BISHOP_PST = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 5, 10, 10, 5, 0, -10,
        -10, 5, 5, 10, 10, 5, 5, -10,
        -10, 0, 10, 10, 10, 10, 0, -10,
        -10, 10, 10, 10, 10, 10, 10, -10,
        -10, 5, 0, 0, 0, 0, 5, -10,
        -20, -10, -10, -10, -10, -10, -10, -20,
    )

    private val ROOK_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        5, 10, 10, 10, 10, 10, 10, 5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        0, 0, 0, 5, 5, 0, 0, 0,
    )

    private val QUEEN_PST = intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 5, 5, 5, 5, 0, -10,
        -5, 0, 5, 5, 5, 5, 0, -5,
        0, 0, 5, 5, 5, 5, 0, -5,
        -10, 5, 5, 5, 5, 5, 0, -10,
        -10, 0, 5, 0, 0, 0, 0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20,
    )

    private val KING_PST = intArrayOf(
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        20, 20, 0, 0, 0, 0, 20, 20,
        20, 30, 10, 0, 0, 10, 30, 20,
    )

    fun chooseMove(
        position: ChessPosition,
        difficulty: ChessDifficulty,
        random: Random = Random.Default,
        isCancelled: () -> Boolean = { false },
    ): ChessMove {
        val legal = ChessRules.legalMoves(position)
        require(legal.isNotEmpty()) { "No legal moves available" }

        if (difficulty == ChessDifficulty.EASY &&
            random.nextFloat() < difficulty.randomMoveChance
        ) {
            return legal[random.nextInt(legal.size)]
        }

        val deadlineNanos = System.nanoTime() + difficulty.timeBudgetMs * 1_000_000L
        val context = SearchContext(deadlineNanos, isCancelled)
        val noise = difficulty.noise
        var bestOverall = legal.first()
        var bestScoreOverall = -INF
        var completedDepth = 0

        for (depth in 1..difficulty.maxDepth) {
            context.aborted = false
            val ordered = orderMoves(position, legal)
            var localBest = bestOverall
            var localBestScore = -INF
            var alpha = -INF
            var abortedAtRoot = false

            for (move in ordered) {
                if (isCancelled() || System.nanoTime() >= deadlineNanos) {
                    abortedAtRoot = true
                    break
                }
                val next = ChessRules.applyMove(position, move)
                var score = -negamax(next, depth - 1, -INF, -alpha, 1, context)
                if (context.aborted) {
                    abortedAtRoot = true
                    break
                }
                if (noise > 0f) {
                    score += ((random.nextFloat() * 2f - 1f) * noise).toInt()
                }
                if (score > localBestScore) {
                    localBestScore = score
                    localBest = move
                }
                if (score > alpha) alpha = score
            }

            if (abortedAtRoot) {
                if (completedDepth == 0) return localBest
                break
            }
            bestOverall = localBest
            bestScoreOverall = localBestScore
            completedDepth = depth
            if (bestScoreOverall >= MATE - 1000) break
            if (System.nanoTime() >= deadlineNanos) break
        }
        return bestOverall
    }

    fun evaluate(position: ChessPosition): Int {
        var score = 0
        var whiteBishops = 0
        var blackBishops = 0
        for (square in 0..63) {
            val piece = position.board[square]
            if (piece == 0) continue
            val white = piece > 0
            val type = pieceType(piece)
            if (type == PieceType.BISHOP) {
                if (white) whiteBishops++ else blackBishops++
            }
            val value = PIECE_VALUES[type]
            val pst = pstFor(type)
            val row = if (white) 7 - rankOf(square) else rankOf(square)
            val index = row * 8 + fileOf(square)
            val squareScore = value + pst[index]
            score += if (white) squareScore else -squareScore
        }
        if (whiteBishops >= 2) score += 30
        if (blackBishops >= 2) score -= 30
        return score
    }

    private fun pstFor(type: Int): IntArray = when (type) {
        PieceType.PAWN -> PAWN_PST
        PieceType.KNIGHT -> KNIGHT_PST
        PieceType.BISHOP -> BISHOP_PST
        PieceType.ROOK -> ROOK_PST
        PieceType.QUEEN -> QUEEN_PST
        else -> KING_PST
    }

    private class SearchContext(
        val deadlineNanos: Long,
        val isCancelled: () -> Boolean,
    ) {
        var nodes: Int = 0
        var aborted: Boolean = false

        fun tick(): Boolean {
            if (aborted) return true
            nodes++
            if ((nodes and 127) == 0 || isCancelled()) {
                if (isCancelled() || System.nanoTime() >= deadlineNanos) {
                    aborted = true
                }
            }
            return aborted
        }
    }

    private fun negamax(
        position: ChessPosition,
        depth: Int,
        alpha: Int,
        beta: Int,
        ply: Int,
        context: SearchContext,
    ): Int {
        if (context.tick()) return 0
        if (position.halfmoveClock >= 100) return 0
        val moves = ChessRules.legalMoves(position)
        if (moves.isEmpty()) {
            return if (ChessRules.isInCheck(position, position.whiteToMove)) {
                -(MATE - ply)
            } else {
                0
            }
        }
        if (depth <= 0) {
            return quiesce(position, alpha, beta, ply, context)
        }
        val ordered = orderMoves(position, moves)
        var best = -INF
        var currentAlpha = alpha
        for (move in ordered) {
            val next = ChessRules.applyMove(position, move)
            val score = -negamax(next, depth - 1, -beta, -currentAlpha, ply + 1, context)
            if (context.aborted) return 0
            if (score > best) best = score
            if (best > currentAlpha) currentAlpha = best
            if (currentAlpha >= beta) break
        }
        return best
    }

    private fun quiesce(
        position: ChessPosition,
        alpha: Int,
        beta: Int,
        ply: Int,
        context: SearchContext,
    ): Int {
        if (context.tick()) return 0
        if (position.halfmoveClock >= 100) return 0
        val inCheck = ChessRules.isInCheck(position, position.whiteToMove)
        val moves = ChessRules.legalMoves(position)
        if (moves.isEmpty()) {
            return if (inCheck) -(MATE - ply) else 0
        }
        val sign = if (position.whiteToMove) 1 else -1
        if (!inCheck) {
            val standPat = sign * evaluate(position)
            if (standPat >= beta) return standPat
            var best = standPat
            var currentAlpha = maxOf(alpha, standPat)
            if (ply >= MAX_Q_PLY) return best
            val tactical = moves.filter { move ->
                move.promotion != 0 || move.isEnPassant || position.board[move.to] != 0
            }
            if (tactical.isEmpty()) return best
            val ordered = orderMoves(position, tactical)
            for (move in ordered) {
                val next = ChessRules.applyMove(position, move)
                val score = -quiesce(next, -beta, -currentAlpha, ply + 1, context)
                if (context.aborted) return 0
                if (score > best) best = score
                if (best > currentAlpha) currentAlpha = best
                if (currentAlpha >= beta) break
            }
            return best
        }
        if (ply >= MAX_Q_PLY) return sign * evaluate(position)
        var best = -INF
        var currentAlpha = alpha
        val ordered = orderMoves(position, moves)
        for (move in ordered) {
            val next = ChessRules.applyMove(position, move)
            val score = -quiesce(next, -beta, -currentAlpha, ply + 1, context)
            if (context.aborted) return 0
            if (score > best) best = score
            if (best > currentAlpha) currentAlpha = best
            if (currentAlpha >= beta) break
        }
        return best
    }

    private fun orderMoves(position: ChessPosition, moves: List<ChessMove>): List<ChessMove> =
        moves.sortedByDescending { moveScore(position, it) }

    private fun moveScore(position: ChessPosition, move: ChessMove): Int {
        var score = 0
        val capturedType = when {
            move.isEnPassant -> PieceType.PAWN
            else -> pieceType(position.board[move.to])
        }
        if (capturedType != 0) {
            val attackerType = pieceType(position.board[move.from])
            score += 1000 + PIECE_VALUES[capturedType] * 10 - PIECE_VALUES[attackerType] / 10
        }
        if (move.promotion != 0) {
            score += 900 + PIECE_VALUES[move.promotion]
        }
        if (move.isCastle) score += 60
        return score
    }
}
