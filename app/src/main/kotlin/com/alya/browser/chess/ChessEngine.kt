package com.alya.browser.chess

const val WHITE = 1
const val BLACK = -1

object PieceType {
    const val PAWN = 1
    const val KNIGHT = 2
    const val BISHOP = 3
    const val ROOK = 4
    const val QUEEN = 5
    const val KING = 6
}

const val CASTLE_WHITE_KING = 1
const val CASTLE_WHITE_QUEEN = 2
const val CASTLE_BLACK_KING = 4
const val CASTLE_BLACK_QUEEN = 8
const val CASTLE_ALL = 15

fun pieceColor(piece: Int): Int = when {
    piece > 0 -> WHITE
    piece < 0 -> BLACK
    else -> 0
}

fun pieceType(piece: Int): Int = if (piece < 0) -piece else piece

fun squareOf(file: Int, rank: Int): Int = rank * 8 + file

fun fileOf(square: Int): Int = square and 7

fun rankOf(square: Int): Int = square ushr 3

fun squareName(square: Int): String {
    val file = 'a' + fileOf(square)
    val rank = '1' + rankOf(square)
    return "$file$rank"
}

fun parseSquare(name: String): Int {
    require(name.length >= 2) { "Invalid square: $name" }
    val file = name[0] - 'a'
    val rank = name[1] - '1'
    require(file in 0..7 && rank in 0..7) { "Invalid square: $name" }
    return squareOf(file, rank)
}

fun promotionLetter(type: Int): String = when (type) {
    PieceType.QUEEN -> "Q"
    PieceType.ROOK -> "R"
    PieceType.BISHOP -> "B"
    PieceType.KNIGHT -> "N"
    else -> ""
}

class ChessPosition(
    val board: IntArray,
    val whiteToMove: Boolean = true,
    val castling: Int = CASTLE_ALL,
    val enPassant: Int = -1,
    val halfmoveClock: Int = 0,
    val fullmoveNumber: Int = 1,
) {
    fun copy(): ChessPosition = ChessPosition(
        board = board.copyOf(),
        whiteToMove = whiteToMove,
        castling = castling,
        enPassant = enPassant,
        halfmoveClock = halfmoveClock,
        fullmoveNumber = fullmoveNumber,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ChessPosition) return false
        return whiteToMove == other.whiteToMove &&
            castling == other.castling &&
            enPassant == other.enPassant &&
            halfmoveClock == other.halfmoveClock &&
            fullmoveNumber == other.fullmoveNumber &&
            board.contentEquals(other.board)
    }

    override fun hashCode(): Int {
        var result = board.contentHashCode()
        result = 31 * result + whiteToMove.hashCode()
        result = 31 * result + castling
        result = 31 * result + enPassant
        result = 31 * result + halfmoveClock
        result = 31 * result + fullmoveNumber
        return result
    }

    companion object {
        fun initial(): ChessPosition {
            val board = IntArray(64)
            val backRank = intArrayOf(
                PieceType.ROOK,
                PieceType.KNIGHT,
                PieceType.BISHOP,
                PieceType.QUEEN,
                PieceType.KING,
                PieceType.BISHOP,
                PieceType.KNIGHT,
                PieceType.ROOK,
            )
            for (file in 0..7) {
                board[squareOf(file, 0)] = WHITE * backRank[file]
                board[squareOf(file, 1)] = WHITE * PieceType.PAWN
                board[squareOf(file, 6)] = BLACK * PieceType.PAWN
                board[squareOf(file, 7)] = BLACK * backRank[file]
            }
            return ChessPosition(board = board)
        }

        fun fromFen(fen: String): ChessPosition {
            val parts = fen.trim().split(Regex("\\s+"))
            require(parts.isNotEmpty()) { "Empty FEN" }
            val board = IntArray(64)
            val rows = parts[0].split('/')
            require(rows.size == 8) { "Invalid FEN board" }
            for (row in 0..7) {
                var file = 0
                for (ch in rows[row]) {
                    when {
                        ch.isDigit() -> file += ch.digitToInt()
                        else -> {
                            require(file in 0..7) { "Invalid FEN row" }
                            val type = when (ch.lowercaseChar()) {
                                'p' -> PieceType.PAWN
                                'n' -> PieceType.KNIGHT
                                'b' -> PieceType.BISHOP
                                'r' -> PieceType.ROOK
                                'q' -> PieceType.QUEEN
                                'k' -> PieceType.KING
                                else -> error("Invalid FEN piece: $ch")
                            }
                            val color = if (ch.isUpperCase()) WHITE else BLACK
                            board[squareOf(file, 7 - row)] = color * type
                            file++
                        }
                    }
                }
                require(file == 8) { "Invalid FEN row width" }
            }
            var castling = 0
            if (parts.size > 2 && parts[2] != "-") {
                for (ch in parts[2]) {
                    when (ch) {
                        'K' -> castling = castling or CASTLE_WHITE_KING
                        'Q' -> castling = castling or CASTLE_WHITE_QUEEN
                        'k' -> castling = castling or CASTLE_BLACK_KING
                        'q' -> castling = castling or CASTLE_BLACK_QUEEN
                    }
                }
            }
            val enPassant = if (parts.size > 3 && parts[3] != "-") parseSquare(parts[3]) else -1
            val halfmove = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val fullmove = parts.getOrNull(5)?.toIntOrNull() ?: 1
            return ChessPosition(
                board = board,
                whiteToMove = parts.getOrNull(1)?.lowercase() != "b",
                castling = castling,
                enPassant = enPassant,
                halfmoveClock = halfmove,
                fullmoveNumber = fullmove,
            )
        }
    }
}

data class ChessMove(
    val from: Int,
    val to: Int,
    val promotion: Int = 0,
    val isEnPassant: Boolean = false,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
) {
    val isCastle: Boolean get() = isCastleKingSide || isCastleQueenSide
}

enum class GameStatus {
    ONGOING,
    CHECKMATE,
    STALEMATE,
    DRAW_FIFTY,
    DRAW_REPETITION,
    DRAW_INSUFFICIENT,
    RESIGNED,
    DRAW_AGREED,
}

data class MoveRecord(
    val move: ChessMove,
    val san: String,
    val capturedPiece: Int,
    val positionBefore: ChessPosition,
    val statusBefore: GameStatus,
    val winnerBefore: Int,
    val repetitionBefore: List<String>,
)

data class ChessGame(
    val position: ChessPosition = ChessPosition.initial(),
    val history: List<MoveRecord> = emptyList(),
    val status: GameStatus = GameStatus.ONGOING,
    val winner: Int = 0,
    val repetitionKeys: List<String> = listOf(ChessRules.positionIdentity(position)),
) {
    val isOver: Boolean get() = status != GameStatus.ONGOING
    val sideToMove: Int get() = if (position.whiteToMove) WHITE else BLACK
    val playerColor: Int get() = if (position.whiteToMove) WHITE else BLACK

    fun isInCheck(): Boolean = ChessRules.isInCheck(position, position.whiteToMove)

    fun legalMoves(): List<ChessMove> =
        if (isOver) emptyList() else ChessRules.legalMoves(position)

    fun makeMove(move: ChessMove): ChessGame? {
        if (isOver) return null
        val legalMove = legalMoves().firstOrNull { it == move } ?: return null
        val nextPosition = ChessRules.applyMove(position, legalMove)
        val nextLegal = ChessRules.legalMoves(nextPosition)
        val nextInCheck = ChessRules.isInCheck(nextPosition, nextPosition.whiteToMove)
        val nextKeys = repetitionKeys + ChessRules.positionIdentity(nextPosition)
        var nextStatus = GameStatus.ONGOING
        var nextWinner = 0
        when {
            nextLegal.isEmpty() -> {
                if (nextInCheck) {
                    nextStatus = GameStatus.CHECKMATE
                    nextWinner = if (nextPosition.whiteToMove) BLACK else WHITE
                } else {
                    nextStatus = GameStatus.STALEMATE
                }
            }
            nextPosition.halfmoveClock >= 100 -> nextStatus = GameStatus.DRAW_FIFTY
            ChessRules.insufficientMaterial(nextPosition) -> {
                nextStatus = GameStatus.DRAW_INSUFFICIENT
            }
            nextKeys.count { it == nextKeys.last() } >= 3 -> {
                nextStatus = GameStatus.DRAW_REPETITION
            }
        }
        val san = ChessNotation.toSan(
            position = position,
            move = legalMove,
            isCheck = nextInCheck && nextStatus != GameStatus.CHECKMATE,
            isCheckmate = nextStatus == GameStatus.CHECKMATE,
        )
        val capturedPiece = when {
            legalMove.isEnPassant -> -pieceColor(position.board[legalMove.from]) * PieceType.PAWN
            else -> position.board[legalMove.to]
        }
        val record = MoveRecord(
            move = legalMove,
            san = san,
            capturedPiece = capturedPiece,
            positionBefore = position,
            statusBefore = status,
            winnerBefore = winner,
            repetitionBefore = repetitionKeys,
        )
        return ChessGame(
            position = nextPosition,
            history = history + record,
            status = nextStatus,
            winner = nextWinner,
            repetitionKeys = nextKeys,
        )
    }

    fun undoLastMove(): ChessGame? {
        val record = history.lastOrNull() ?: return null
        return ChessGame(
            position = record.positionBefore,
            history = history.dropLast(1),
            status = record.statusBefore,
            winner = record.winnerBefore,
            repetitionKeys = record.repetitionBefore,
        )
    }

    fun resign(color: Int): ChessGame {
        if (isOver) return this
        return copy(status = GameStatus.RESIGNED, winner = -color)
    }

    fun agreeDraw(): ChessGame {
        if (isOver) return this
        return copy(status = GameStatus.DRAW_AGREED, winner = 0)
    }
}

object ChessRules {
    private val KNIGHT_OFFSETS = arrayOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1,
    )
    private val KING_OFFSETS = arrayOf(
        -1 to -1, -1 to 0, -1 to 1, 0 to -1,
        0 to 1, 1 to -1, 1 to 0, 1 to 1,
    )
    private val ROOK_DIRECTIONS = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val BISHOP_DIRECTIONS = arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)

    fun legalMoves(position: ChessPosition): List<ChessMove> {
        val pseudo = pseudoMoves(position)
        val legal = ArrayList<ChessMove>(pseudo.size)
        val moverIsWhite = position.whiteToMove
        for (move in pseudo) {
            val next = applyMove(position, move)
            if (!isInCheck(next, moverIsWhite)) {
                legal.add(move)
            }
        }
        return legal
    }

    fun pseudoMoves(position: ChessPosition): List<ChessMove> {
        val moves = ArrayList<ChessMove>(48)
        val board = position.board
        val side = if (position.whiteToMove) WHITE else BLACK
        for (square in 0..63) {
            val piece = board[square]
            if (piece == 0 || pieceColor(piece) != side) continue
            when (pieceType(piece)) {
                PieceType.PAWN -> addPawnMoves(position, square, side, moves)
                PieceType.KNIGHT -> addStepMoves(position, square, side, KNIGHT_OFFSETS, moves)
                PieceType.BISHOP -> addSlidingMoves(position, square, side, BISHOP_DIRECTIONS, moves)
                PieceType.ROOK -> addSlidingMoves(position, square, side, ROOK_DIRECTIONS, moves)
                PieceType.QUEEN -> {
                    addSlidingMoves(position, square, side, BISHOP_DIRECTIONS, moves)
                    addSlidingMoves(position, square, side, ROOK_DIRECTIONS, moves)
                }
                PieceType.KING -> {
                    addStepMoves(position, square, side, KING_OFFSETS, moves)
                    addCastleMoves(position, square, side, moves)
                }
            }
        }
        return moves
    }

    private fun addPawnMoves(
        position: ChessPosition,
        from: Int,
        side: Int,
        moves: MutableList<ChessMove>,
    ) {
        val board = position.board
        val file = fileOf(from)
        val rank = rankOf(from)
        val direction = if (side == WHITE) 1 else -1
        val startRank = if (side == WHITE) 1 else 6
        val promotionRank = if (side == WHITE) 7 else 0
        val oneRank = rank + direction
        if (oneRank in 0..7) {
            val one = squareOf(file, oneRank)
            if (board[one] == 0) {
                addPawnAdvance(from, one, oneRank == promotionRank, moves)
                if (rank == startRank) {
                    val twoRank = rank + direction * 2
                    if (twoRank in 0..7) {
                        val two = squareOf(file, twoRank)
                        if (board[two] == 0) {
                            moves.add(ChessMove(from = from, to = two))
                        }
                    }
                }
            }
            for (df in intArrayOf(-1, 1)) {
                val captureFile = file + df
                if (captureFile !in 0..7) continue
                val to = squareOf(captureFile, oneRank)
                val target = board[to]
                if (target != 0 && pieceColor(target) != side) {
                    addPawnAdvance(from, to, oneRank == promotionRank, moves)
                } else if (target == 0 && to == position.enPassant) {
                    moves.add(ChessMove(from = from, to = to, isEnPassant = true))
                }
            }
        }
    }

    private fun addPawnAdvance(
        from: Int,
        to: Int,
        promotion: Boolean,
        moves: MutableList<ChessMove>,
    ) {
        if (!promotion) {
            moves.add(ChessMove(from = from, to = to))
        } else {
            for (type in intArrayOf(
                PieceType.QUEEN,
                PieceType.ROOK,
                PieceType.BISHOP,
                PieceType.KNIGHT,
            )) {
                moves.add(ChessMove(from = from, to = to, promotion = type))
            }
        }
    }

    private fun addStepMoves(
        position: ChessPosition,
        from: Int,
        side: Int,
        offsets: Array<Pair<Int, Int>>,
        moves: MutableList<ChessMove>,
    ) {
        val file = fileOf(from)
        val rank = rankOf(from)
        val board = position.board
        for ((dr, df) in offsets) {
            val nr = rank + dr
            val nf = file + df
            if (nr !in 0..7 || nf !in 0..7) continue
            val to = squareOf(nf, nr)
            val target = board[to]
            if (target == 0 || pieceColor(target) != side) {
                moves.add(ChessMove(from = from, to = to))
            }
        }
    }

    private fun addSlidingMoves(
        position: ChessPosition,
        from: Int,
        side: Int,
        directions: Array<Pair<Int, Int>>,
        moves: MutableList<ChessMove>,
    ) {
        val board = position.board
        val startFile = fileOf(from)
        val startRank = rankOf(from)
        for ((dr, df) in directions) {
            var file = startFile + df
            var rank = startRank + dr
            while (file in 0..7 && rank in 0..7) {
                val to = squareOf(file, rank)
                val target = board[to]
                if (target == 0) {
                    moves.add(ChessMove(from = from, to = to))
                } else {
                    if (pieceColor(target) != side) {
                        moves.add(ChessMove(from = from, to = to))
                    }
                    break
                }
                file += df
                rank += dr
            }
        }
    }

    private fun addCastleMoves(
        position: ChessPosition,
        from: Int,
        side: Int,
        moves: MutableList<ChessMove>,
    ) {
        val board = position.board
        if (side == WHITE) {
            if (from != squareOf(4, 0)) return
            if (position.castling and CASTLE_WHITE_KING != 0 &&
                board[5] == 0 && board[6] == 0 &&
                board[7] == WHITE * PieceType.ROOK &&
                !isSquareAttacked(position, 4, false) &&
                !isSquareAttacked(position, 5, false) &&
                !isSquareAttacked(position, 6, false)
            ) {
                moves.add(
                    ChessMove(
                        from = 4,
                        to = 6,
                        isCastleKingSide = true,
                    ),
                )
            }
            if (position.castling and CASTLE_WHITE_QUEEN != 0 &&
                board[1] == 0 && board[2] == 0 && board[3] == 0 &&
                board[0] == WHITE * PieceType.ROOK &&
                !isSquareAttacked(position, 4, false) &&
                !isSquareAttacked(position, 3, false) &&
                !isSquareAttacked(position, 2, false)
            ) {
                moves.add(
                    ChessMove(
                        from = 4,
                        to = 2,
                        isCastleQueenSide = true,
                    ),
                )
            }
        } else {
            if (from != squareOf(4, 7)) return
            if (position.castling and CASTLE_BLACK_KING != 0 &&
                board[61] == 0 && board[62] == 0 &&
                board[63] == BLACK * PieceType.ROOK &&
                !isSquareAttacked(position, 60, true) &&
                !isSquareAttacked(position, 61, true) &&
                !isSquareAttacked(position, 62, true)
            ) {
                moves.add(
                    ChessMove(
                        from = 60,
                        to = 62,
                        isCastleKingSide = true,
                    ),
                )
            }
            if (position.castling and CASTLE_BLACK_QUEEN != 0 &&
                board[57] == 0 && board[58] == 0 && board[59] == 0 &&
                board[56] == BLACK * PieceType.ROOK &&
                !isSquareAttacked(position, 60, true) &&
                !isSquareAttacked(position, 59, true) &&
                !isSquareAttacked(position, 58, true)
            ) {
                moves.add(
                    ChessMove(
                        from = 60,
                        to = 58,
                        isCastleQueenSide = true,
                    ),
                )
            }
        }
    }

    fun applyMove(position: ChessPosition, move: ChessMove): ChessPosition {
        val board = position.board.copyOf()
        val piece = board[move.from]
        val side = pieceColor(piece)
        val type = pieceType(piece)
        val isCapture = board[move.to] != 0 || move.isEnPassant
        board[move.from] = 0
        if (move.isEnPassant) {
            val capturedSquare = move.to - 8 * side
            if (capturedSquare in 0..63) {
                board[capturedSquare] = 0
            }
        } else if (move.isCastleKingSide) {
            if (side == WHITE) {
                board[5] = board[7]
                board[7] = 0
            } else {
                board[61] = board[63]
                board[63] = 0
            }
        } else if (move.isCastleQueenSide) {
            if (side == WHITE) {
                board[3] = board[0]
                board[0] = 0
            } else {
                board[59] = board[56]
                board[56] = 0
            }
        }
        board[move.to] = if (move.promotion != 0) side * move.promotion else piece

        var castling = position.castling
        if (type == PieceType.KING) {
            castling = castling and if (side == WHITE) {
                (CASTLE_WHITE_KING or CASTLE_WHITE_QUEEN).inv()
            } else {
                (CASTLE_BLACK_KING or CASTLE_BLACK_QUEEN).inv()
            }
        }
        if (move.from == 0 || move.to == 0) {
            castling = castling and CASTLE_WHITE_QUEEN.inv()
        }
        if (move.from == 7 || move.to == 7) {
            castling = castling and CASTLE_WHITE_KING.inv()
        }
        if (move.from == 56 || move.to == 56) {
            castling = castling and CASTLE_BLACK_QUEEN.inv()
        }
        if (move.from == 63 || move.to == 63) {
            castling = castling and CASTLE_BLACK_KING.inv()
        }

        val enPassant = if (type == PieceType.PAWN && kotlin.math.abs(move.to - move.from) == 16) {
            (move.from + move.to) / 2
        } else {
            -1
        }
        val halfmove = if (type == PieceType.PAWN || isCapture) 0 else position.halfmoveClock + 1
        val fullmove = position.fullmoveNumber + if (!position.whiteToMove) 1 else 0
        return ChessPosition(
            board = board,
            whiteToMove = !position.whiteToMove,
            castling = castling,
            enPassant = enPassant,
            halfmoveClock = halfmove,
            fullmoveNumber = fullmove,
        )
    }

    fun isInCheck(position: ChessPosition, whiteKing: Boolean): Boolean {
        val king = findKing(position, whiteKing)
        if (king < 0) return false
        return isSquareAttacked(position, king, byWhite = !whiteKing)
    }

    fun findKing(position: ChessPosition, whiteKing: Boolean): Int {
        val target = (if (whiteKing) WHITE else BLACK) * PieceType.KING
        for (square in 0..63) {
            if (position.board[square] == target) return square
        }
        return -1
    }

    fun isSquareAttacked(position: ChessPosition, square: Int, byWhite: Boolean): Boolean {
        val board = position.board
        val side = if (byWhite) WHITE else BLACK
        val file = fileOf(square)
        val rank = rankOf(square)

        val pawnRank = if (byWhite) rank - 1 else rank + 1
        if (pawnRank in 0..7) {
            if (file > 0 && board[squareOf(file - 1, pawnRank)] == side * PieceType.PAWN) {
                return true
            }
            if (file < 7 && board[squareOf(file + 1, pawnRank)] == side * PieceType.PAWN) {
                return true
            }
        }

        for ((dr, df) in KNIGHT_OFFSETS) {
            val nr = rank + dr
            val nf = file + df
            if (nr in 0..7 && nf in 0..7 &&
                board[squareOf(nf, nr)] == side * PieceType.KNIGHT
            ) {
                return true
            }
        }

        for ((dr, df) in KING_OFFSETS) {
            val nr = rank + dr
            val nf = file + df
            if (nr in 0..7 && nf in 0..7 &&
                board[squareOf(nf, nr)] == side * PieceType.KING
            ) {
                return true
            }
        }

        for ((dr, df) in ROOK_DIRECTIONS) {
            var nr = rank + dr
            var nf = file + df
            while (nr in 0..7 && nf in 0..7) {
                val piece = board[squareOf(nf, nr)]
                if (piece != 0) {
                    if (pieceColor(piece) == side) {
                        val type = pieceType(piece)
                        if (type == PieceType.ROOK || type == PieceType.QUEEN) return true
                    }
                    break
                }
                nr += dr
                nf += df
            }
        }

        for ((dr, df) in BISHOP_DIRECTIONS) {
            var nr = rank + dr
            var nf = file + df
            while (nr in 0..7 && nf in 0..7) {
                val piece = board[squareOf(nf, nr)]
                if (piece != 0) {
                    if (pieceColor(piece) == side) {
                        val type = pieceType(piece)
                        if (type == PieceType.BISHOP || type == PieceType.QUEEN) return true
                    }
                    break
                }
                nr += dr
                nf += df
            }
        }
        return false
    }

    fun insufficientMaterial(position: ChessPosition): Boolean {
        var minorCount = 0
        var knightCount = 0
        val bishopParities = ArrayList<Int>()
        for (square in 0..63) {
            val piece = position.board[square]
            if (piece == 0) continue
            when (pieceType(piece)) {
                PieceType.KING -> Unit
                PieceType.PAWN, PieceType.ROOK, PieceType.QUEEN -> return false
                PieceType.KNIGHT -> {
                    minorCount++
                    knightCount++
                }
                PieceType.BISHOP -> {
                    minorCount++
                    bishopParities.add((fileOf(square) + rankOf(square)) and 1)
                }
            }
        }
        if (minorCount <= 1) return true
        if (knightCount == 0 && bishopParities.isNotEmpty()) {
            return bishopParities.distinct().size == 1
        }
        return false
    }

    fun positionIdentity(position: ChessPosition): String {
        val builder = StringBuilder(160)
        for (square in 0..63) {
            builder.append(position.board[square]).append(',')
        }
        builder.append('|')
            .append(if (position.whiteToMove) 'w' else 'b')
            .append('|')
            .append(position.castling)
            .append('|')
            .append(position.enPassant)
        return builder.toString()
    }
}

object ChessNotation {
    fun toSan(
        position: ChessPosition,
        move: ChessMove,
        isCheck: Boolean,
        isCheckmate: Boolean,
    ): String {
        val suffix = when {
            isCheckmate -> "#"
            isCheck -> "+"
            else -> ""
        }
        if (move.isCastleKingSide) return "O-O$suffix"
        if (move.isCastleQueenSide) return "O-O-O$suffix"

        val piece = position.board[move.from]
        val type = pieceType(piece)
        val isCapture = position.board[move.to] != 0 || move.isEnPassant
        val builder = StringBuilder()
        if (type == PieceType.PAWN) {
            if (isCapture) {
                builder.append('a' + fileOf(move.from)).append('x')
            }
            builder.append(squareName(move.to))
            if (move.promotion != 0) {
                builder.append('=').append(promotionLetter(move.promotion))
            }
        } else {
            builder.append(pieceLetter(type))
            val alternatives = ChessRules.legalMoves(position).filter {
                it.from != move.from &&
                    it.to == move.to &&
                    pieceType(position.board[it.from]) == type &&
                    pieceColor(position.board[it.from]) == pieceColor(piece)
            }
            if (alternatives.isNotEmpty()) {
                val sameFile = alternatives.any { fileOf(it.from) == fileOf(move.from) }
                val sameRank = alternatives.any { rankOf(it.from) == rankOf(move.from) }
                when {
                    !sameFile -> builder.append('a' + fileOf(move.from))
                    !sameRank -> builder.append('1' + rankOf(move.from))
                    else -> builder.append(squareName(move.from))
                }
            }
            if (isCapture) builder.append('x')
            builder.append(squareName(move.to))
        }
        builder.append(suffix)
        return builder.toString()
    }

    private fun pieceLetter(type: Int): Char = when (type) {
        PieceType.KNIGHT -> 'N'
        PieceType.BISHOP -> 'B'
        PieceType.ROOK -> 'R'
        PieceType.QUEEN -> 'Q'
        PieceType.KING -> 'K'
        else -> ' '
    }
}
