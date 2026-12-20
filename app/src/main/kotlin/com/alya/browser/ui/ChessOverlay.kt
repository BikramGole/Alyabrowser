package com.alya.browser.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alya.browser.chess.BLACK
import com.alya.browser.chess.ChessDifficulty
import com.alya.browser.chess.ChessGame
import com.alya.browser.chess.ChessMove
import com.alya.browser.chess.ChessPosition
import com.alya.browser.chess.ChessRules
import com.alya.browser.chess.GameStatus
import com.alya.browser.chess.PieceType
import com.alya.browser.chess.WHITE
import com.alya.browser.chess.fileOf
import com.alya.browser.chess.pieceColor
import com.alya.browser.chess.pieceType
import com.alya.browser.chess.rankOf
import com.alya.browser.chess.squareOf
import com.alya.browser.chess.ChessAi
import com.alya.browser.ui.theme.AlyaAccent
import com.alya.browser.ui.theme.AlyaAccentSoft
import com.alya.browser.ui.theme.AlyaBorder
import com.alya.browser.ui.theme.AlyaDanger
import com.alya.browser.ui.theme.AlyaElevated
import com.alya.browser.ui.theme.AlyaInk
import com.alya.browser.ui.theme.AlyaMuted
import com.alya.browser.ui.theme.AlyaPanel
import com.alya.browser.ui.theme.AlyaSuccess
import com.alya.browser.ui.theme.AlyaTeal
import com.alya.browser.ui.theme.AlyaTextPrime
import com.alya.browser.ui.theme.LocalAlyaPalette
import kotlin.math.abs
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Composable
fun ChessOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(130)),
    ) {
        ChessGameSurface(onDismiss = onDismiss)
    }
}

private fun pieceGlyph(type: Int): String = when (type) {
    PieceType.PAWN -> "\u265F"
    PieceType.KNIGHT -> "\u265E"
    PieceType.BISHOP -> "\u265D"
    PieceType.ROOK -> "\u265C"
    PieceType.QUEEN -> "\u265B"
    PieceType.KING -> "\u265A"
    else -> ""
}

private fun pieceName(type: Int): String = when (type) {
    PieceType.QUEEN -> "Queen"
    PieceType.ROOK -> "Rook"
    PieceType.BISHOP -> "Bishop"
    PieceType.KNIGHT -> "Knight"
    PieceType.PAWN -> "Pawn"
    else -> "King"
}

private fun capturedPieces(game: ChessGame, capturer: Int): List<Int> =
    game.history.mapNotNull { record ->
        val captured = record.capturedPiece
        val moverColor = pieceColor(record.positionBefore.board[record.move.from])
        if (captured != 0 && moverColor == capturer) captured else null
    }.sortedByDescending { abs(it) }

private fun visualCell(square: Int, flipped: Boolean): Pair<Int, Int> {
    val file = fileOf(square)
    val rank = rankOf(square)
    val col = if (flipped) 7 - file else file
    val row = if (flipped) rank else 7 - rank
    return col to row
}

private fun squareAtPoint(point: Offset, width: Float, height: Float, flipped: Boolean): Int {
    if (width <= 0f || height <= 0f) return -1
    val cellWidth = width / 8f
    val cellHeight = height / 8f
    val col = (point.x / cellWidth).toInt()
    val row = (point.y / cellHeight).toInt()
    if (col !in 0..7 || row !in 0..7) return -1
    val file = if (flipped) 7 - col else col
    val rank = if (flipped) row else 7 - row
    return squareOf(file, rank)
}

@Composable
private fun ChessGameSurface(onDismiss: () -> Unit) {
    val palette = LocalAlyaPalette.current
    var started by remember { mutableStateOf(false) }
    var difficulty by rememberSaveable { mutableStateOf(ChessDifficulty.MEDIUM) }
    var playerColor by rememberSaveable { mutableStateOf(WHITE) }
    var flipped by rememberSaveable { mutableStateOf(false) }
    var game by remember { mutableStateOf(ChessGame()) }
    var selectedSquare by remember { mutableStateOf<Int?>(null) }
    var pendingPromotion by remember { mutableStateOf<List<ChessMove>?>(null) }
    var draggingFrom by remember { mutableStateOf<Int?>(null) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }
    var thinking by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var showResignConfirm by remember { mutableStateOf(false) }
    var animatingMove by remember { mutableStateOf<ChessMove?>(null) }
    var previousHistorySize by remember { mutableIntStateOf(0) }
    val animationProgress = remember { Animatable(1f) }

    val legalMoves = remember(game) { game.legalMoves() }
    val selectedTargets = remember(legalMoves, selectedSquare, game.position) {
        val from = selectedSquare
        if (from == null) {
            emptyMap()
        } else {
            legalMoves.filter { it.from == from }.associate { move ->
                move.to to (game.position.board[move.to] != 0 || move.isEnPassant)
            }
        }
    }

    fun applyMoveInternal(move: ChessMove) {
        val next = game.makeMove(move) ?: return
        game = next
        selectedSquare = null
        pendingPromotion = null
        draggingFrom = null
        dragPosition = null
        notice = null
    }

    fun tryMoves(candidates: List<ChessMove>) {
        if (candidates.isEmpty()) return
        val promotionMoves = candidates.filter { it.promotion != 0 }
        if (promotionMoves.isNotEmpty()) {
            pendingPromotion = promotionMoves
            return
        }
        applyMoveInternal(candidates.first())
    }

    fun startNewGame(color: Int, level: ChessDifficulty) {
        playerColor = color
        difficulty = level
        flipped = color == BLACK
        game = ChessGame()
        selectedSquare = null
        pendingPromotion = null
        draggingFrom = null
        dragPosition = null
        thinking = false
        notice = null
        showResignConfirm = false
        animatingMove = null
        previousHistorySize = 0
        started = true
    }

    fun canUndo(): Boolean {
        if (!started) return false
        if (game.status == GameStatus.RESIGNED || game.status == GameStatus.DRAW_AGREED) {
            return false
        }
        return game.history.any { record ->
            pieceColor(record.positionBefore.board[record.move.from]) == playerColor
        }
    }

    fun undoMove() {
        if (!started || pendingPromotion != null) return
        if (!canUndo()) return
        var next = game.undoLastMove() ?: return
        while (next.sideToMove != playerColor && next.history.isNotEmpty()) {
            next = next.undoLastMove() ?: break
        }
        game = next
        selectedSquare = null
        pendingPromotion = null
        draggingFrom = null
        dragPosition = null
        notice = null
    }

    fun offerDraw() {
        if (!started || game.isOver || thinking || game.sideToMove != playerColor) return
        val aiColor = -playerColor
        val whiteScore = ChessAi.evaluate(game.position)
        val aiScore = if (aiColor == WHITE) whiteScore else -whiteScore
        val acceptThreshold = when (difficulty) {
            ChessDifficulty.EASY -> 200
            ChessDifficulty.MEDIUM -> 90
            ChessDifficulty.HARD -> 50
            ChessDifficulty.EXPERT -> 25
        }
        if (aiScore <= acceptThreshold) {
            game = game.agreeDraw()
            selectedSquare = null
            pendingPromotion = null
            notice = "Computer accepted the draw."
        } else {
            notice = "Computer declined the draw offer."
        }
    }

    fun handleSquareTap(square: Int) {
        if (square < 0 || !started || game.isOver || thinking) return
        if (game.sideToMove != playerColor) return
        if (pendingPromotion != null) return
        val piece = game.position.board[square]
        val selected = selectedSquare
        if (selected == null) {
            if (pieceColor(piece) == playerColor && legalMoves.any { it.from == square }) {
                selectedSquare = square
            }
            return
        }
        if (square == selected) {
            selectedSquare = null
            return
        }
        val candidates = legalMoves.filter { it.from == selected && it.to == square }
        if (candidates.isNotEmpty()) {
            tryMoves(candidates)
        } else if (pieceColor(piece) == playerColor && legalMoves.any { it.from == square }) {
            selectedSquare = square
        } else {
            selectedSquare = null
        }
    }

    fun handleDragStart(square: Int, point: Offset): Boolean {
        if (square < 0 || !started || game.isOver || thinking) return false
        if (game.sideToMove != playerColor || pendingPromotion != null) return false
        val piece = game.position.board[square]
        if (pieceColor(piece) != playerColor) return false
        if (legalMoves.none { it.from == square }) return false
        selectedSquare = square
        draggingFrom = square
        dragPosition = point
        return true
    }

    fun handleDragMove(point: Offset) {
        if (draggingFrom != null) dragPosition = point
    }

    fun handleDragEnd(square: Int) {
        val source = draggingFrom
        draggingFrom = null
        dragPosition = null
        if (source == null) return
        if (square >= 0 && square != source) {
            val candidates = legalMoves.filter { it.from == source && it.to == square }
            if (candidates.isNotEmpty()) {
                tryMoves(candidates)
            }
        }
    }

    LaunchedEffect(game.history.size) {
        val size = game.history.size
        val grew = size == previousHistorySize + 1
        previousHistorySize = size
        if (grew) {
            animatingMove = game.history.last().move
            animationProgress.snapTo(0f)
            try {
                animationProgress.animateTo(1f, tween(170))
            } finally {
                animatingMove = null
            }
        }
    }

    LaunchedEffect(started, game.position, game.status, playerColor, difficulty) {
        if (!started || game.isOver) {
            thinking = false
            return@LaunchedEffect
        }
        val aiColor = -playerColor
        if (game.sideToMove != aiColor) {
            thinking = false
            return@LaunchedEffect
        }
        thinking = true
        val snapshot = game
        val level = difficulty
        val aiMove = withContext(Dispatchers.Default) {
            val scope = this
            ChessAi.chooseMove(
                position = snapshot.position,
                difficulty = level,
                isCancelled = { !scope.isActive },
            )
        }
        if (game.position == snapshot.position && game.status == snapshot.status) {
            val next = snapshot.makeMove(aiMove)
            if (next != null) {
                game = next
                selectedSquare = null
                pendingPromotion = null
                notice = null
            }
        }
        thinking = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlyaInk)
            .background(
                Brush.verticalGradient(
                    0f to if (palette.isLight) {
                        palette.elevated.copy(alpha = 0.85f)
                    } else {
                        palette.elevated.copy(alpha = 0.55f)
                    },
                    0.45f to AlyaInk,
                    1f to AlyaInk,
                ),
            ),
    ) {
        Column(Modifier.fillMaxSize()) {
            ChessTopBar(
                started = started,
                difficulty = difficulty,
                playerColor = playerColor,
                onDismiss = onDismiss,
            )
            if (!started) {
                ChessSetupContent(
                    selectedDifficulty = difficulty,
                    selectedColor = playerColor,
                    onDifficultyChange = { difficulty = it },
                    onColorChange = { playerColor = it },
                    onStart = { startNewGame(playerColor, difficulty) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    val wide = maxWidth >= 820.dp && maxHeight >= 480.dp
                    val availableWidth = maxWidth
                    val availableHeight = maxHeight
                    val lastMove = game.history.lastOrNull()?.move
                    val inCheck = game.isInCheck() &&
                        (game.status == GameStatus.ONGOING || game.status == GameStatus.CHECKMATE)
                    val checkSquare = if (inCheck) {
                        ChessRules.findKing(game.position, game.position.whiteToMove)
                    } else {
                        -1
                    }
                    val playerInCheck = inCheck && game.position.whiteToMove == (playerColor == WHITE)
                    val aiColor = -playerColor
                    val playerCaptured = capturedPieces(game, playerColor)
                    val aiCaptured = capturedPieces(game, aiColor)
                    val canInteract = !game.isOver && !thinking &&
                        game.sideToMove == playerColor && pendingPromotion == null

                    val statusTitle: String
                    val statusDetail: String
                    val statusColor: Color
                    when {
                        game.isOver -> {
                            when (game.status) {
                                GameStatus.CHECKMATE -> {
                                    if (game.winner == playerColor) {
                                        statusTitle = "Checkmate — you win!"
                                        statusDetail = "Well played. Start a new game or raise the difficulty."
                                        statusColor = AlyaSuccess
                                    } else {
                                        statusTitle = "Checkmate — computer wins"
                                        statusDetail = "Try again or lower the difficulty."
                                        statusColor = AlyaDanger
                                    }
                                }
                                GameStatus.STALEMATE -> {
                                    statusTitle = "Stalemate"
                                    statusDetail = "No legal moves — the game is a draw."
                                    statusColor = AlyaTeal
                                }
                                GameStatus.DRAW_FIFTY -> {
                                    statusTitle = "Draw"
                                    statusDetail = "Fifty-move rule reached."
                                    statusColor = AlyaTeal
                                }
                                GameStatus.DRAW_REPETITION -> {
                                    statusTitle = "Draw"
                                    statusDetail = "Threefold repetition."
                                    statusColor = AlyaTeal
                                }
                                GameStatus.DRAW_INSUFFICIENT -> {
                                    statusTitle = "Draw"
                                    statusDetail = "Insufficient material to checkmate."
                                    statusColor = AlyaTeal
                                }
                                GameStatus.RESIGNED -> {
                                    if (game.winner == playerColor) {
                                        statusTitle = "You win"
                                        statusDetail = "The computer resigned."
                                        statusColor = AlyaSuccess
                                    } else {
                                        statusTitle = "You resigned"
                                        statusDetail = "Computer wins this game."
                                        statusColor = AlyaDanger
                                    }
                                }
                                GameStatus.DRAW_AGREED -> {
                                    statusTitle = "Draw agreed"
                                    statusDetail = "Game drawn by agreement."
                                    statusColor = AlyaTeal
                                }
                                GameStatus.ONGOING -> {
                                    statusTitle = "Game over"
                                    statusDetail = ""
                                    statusColor = AlyaTextPrime
                                }
                            }
                        }
                        game.sideToMove == playerColor -> {
                            statusTitle = if (playerInCheck) "Check — your move" else "Your move"
                            statusDetail = "You are ${if (playerColor == WHITE) "White" else "Black"} · ${difficulty.label}"
                            statusColor = if (playerInCheck) AlyaDanger else AlyaAccent
                        }
                        else -> {
                            statusTitle = when {
                                inCheck -> "Computer is in check"
                                thinking -> "Computer is thinking…"
                                else -> "Computer's turn"
                            }
                            statusDetail = "Computer is ${if (aiColor == WHITE) "White" else "Black"} · ${difficulty.label}"
                            statusColor = AlyaTeal
                        }
                    }

                    if (wide) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                val boardSize = minOf(
                                    maxWidth,
                                    maxHeight - 104.dp,
                                    720.dp,
                                ).coerceAtLeast(240.dp)
                                Column(
                                    modifier = Modifier.widthIn(max = boardSize),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    PlayerStrip(
                                        label = "Computer",
                                        color = aiColor,
                                        captured = aiCaptured,
                                        isActive = game.sideToMove == aiColor && !game.isOver,
                                        thinking = thinking,
                                    )
                                    ChessBoard(
                                        position = game.position,
                                        flipped = flipped,
                                        selectedSquare = selectedSquare,
                                        selectedTargets = selectedTargets,
                                        lastMove = lastMove,
                                        checkSquare = checkSquare,
                                        draggingFrom = draggingFrom,
                                        dragPosition = dragPosition,
                                        animatingMove = animatingMove,
                                        animationProgress = animationProgress.value,
                                        interactive = canInteract,
                                        onSquareTap = ::handleSquareTap,
                                        onDragStart = ::handleDragStart,
                                        onDragMove = ::handleDragMove,
                                        onDragEnd = ::handleDragEnd,
                                        modifier = Modifier.size(boardSize),
                                    )
                                    PlayerStrip(
                                        label = "You",
                                        color = playerColor,
                                        captured = playerCaptured,
                                        isActive = game.sideToMove == playerColor && !game.isOver,
                                        thinking = false,
                                    )
                                }
                            }
                            ChessSidePanel(
                                statusTitle = statusTitle,
                                statusDetail = statusDetail,
                                statusColor = statusColor,
                                notice = notice,
                                thinking = thinking,
                                game = game,
                                canUndo = canUndo(),
                                canOfferDraw = !game.isOver && !thinking &&
                                    game.sideToMove == playerColor && pendingPromotion == null,
                                canResign = !game.isOver,
                                onUndo = ::undoMove,
                                onFlip = { flipped = !flipped },
                                onOfferDraw = ::offerDraw,
                                onResign = { showResignConfirm = true },
                                onRestart = { startNewGame(playerColor, difficulty) },
                                onNewGame = {
                                    started = false
                                    selectedSquare = null
                                    pendingPromotion = null
                                    draggingFrom = null
                                    dragPosition = null
                                    notice = null
                                    thinking = false
                                },
                                modifier = Modifier
                                    .width(330.dp)
                                    .fillMaxHeight(),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val boardSize = minOf(
                                availableWidth - 4.dp,
                                availableHeight * 0.72f,
                                560.dp,
                            ).coerceAtLeast(240.dp)
                            ChessStatusCard(
                                title = statusTitle,
                                detail = statusDetail,
                                color = statusColor,
                                notice = notice,
                                thinking = thinking,
                                modifier = Modifier
                                    .widthIn(max = 620.dp)
                                    .fillMaxWidth(),
                            )
                            Column(
                                modifier = Modifier.width(boardSize),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                PlayerStrip(
                                    label = "Computer",
                                    color = aiColor,
                                    captured = aiCaptured,
                                    isActive = game.sideToMove == aiColor && !game.isOver,
                                    thinking = thinking,
                                )
                                ChessBoard(
                                    position = game.position,
                                    flipped = flipped,
                                    selectedSquare = selectedSquare,
                                    selectedTargets = selectedTargets,
                                    lastMove = lastMove,
                                    checkSquare = checkSquare,
                                    draggingFrom = draggingFrom,
                                    dragPosition = dragPosition,
                                    animatingMove = animatingMove,
                                    animationProgress = animationProgress.value,
                                    interactive = canInteract,
                                    onSquareTap = ::handleSquareTap,
                                    onDragStart = ::handleDragStart,
                                    onDragMove = ::handleDragMove,
                                    onDragEnd = ::handleDragEnd,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                                )
                                PlayerStrip(
                                    label = "You",
                                    color = playerColor,
                                    captured = playerCaptured,
                                    isActive = game.sideToMove == playerColor && !game.isOver,
                                    thinking = false,
                                )
                            }
                            ChessControls(
                                canUndo = canUndo(),
                                canOfferDraw = !game.isOver && !thinking &&
                                    game.sideToMove == playerColor && pendingPromotion == null,
                                canResign = !game.isOver,
                                onUndo = ::undoMove,
                                onFlip = { flipped = !flipped },
                                onOfferDraw = ::offerDraw,
                                onResign = { showResignConfirm = true },
                                onRestart = { startNewGame(playerColor, difficulty) },
                                onNewGame = {
                                    started = false
                                    selectedSquare = null
                                    pendingPromotion = null
                                    draggingFrom = null
                                    dragPosition = null
                                    notice = null
                                    thinking = false
                                },
                                modifier = Modifier
                                    .widthIn(max = 620.dp)
                                    .fillMaxWidth(),
                            )
                            ChessMoveHistory(
                                game = game,
                                modifier = Modifier
                                    .widthIn(max = 620.dp)
                                    .fillMaxWidth()
                                    .height(176.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }

    val promotionChoices = pendingPromotion
    if (promotionChoices != null && promotionChoices.isNotEmpty()) {
        PromotionDialog(
            playerColor = playerColor,
            choices = promotionChoices,
            onSelect = ::applyMoveInternal,
            onDismiss = {
                pendingPromotion = null
                selectedSquare = null
            },
        )
    }

    if (showResignConfirm) {
        ResignDialog(
            onConfirm = {
                game = game.resign(playerColor)
                selectedSquare = null
                pendingPromotion = null
                notice = null
                showResignConfirm = false
            },
            onDismiss = { showResignConfirm = false },
        )
    }
}

@Composable
private fun ChessTopBar(
    started: Boolean,
    difficulty: ChessDifficulty,
    playerColor: Int,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(AlyaAccentSoft, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            PieceGlyph(
                piece = WHITE * PieceType.KNIGHT,
                modifier = Modifier.size(24.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                "Offline Chess",
                color = AlyaTextPrime,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                if (started) {
                    "${difficulty.label} · Playing ${if (playerColor == WHITE) "White" else "Black"}"
                } else {
                    "Built-in engine · Works without a connection"
                },
                color = AlyaMuted,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            onClick = onDismiss,
            color = AlyaElevated,
            shape = CircleShape,
            border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.6f)),
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Close chess",
                    modifier = Modifier.size(18.dp),
                    tint = AlyaTextPrime,
                )
            }
        }
    }
}

@Composable
private fun ChessSetupContent(
    selectedDifficulty: ChessDifficulty,
    selectedColor: Int,
    onDifficultyChange: (ChessDifficulty) -> Unit,
    onColorChange: (Int) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLight = LocalAlyaPalette.current.isLight
    BoxWithConstraints(modifier = modifier) {
        val topSpace = if (maxHeight >= 760.dp) 28.dp else 6.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(topSpace))
            Surface(
                color = AlyaPanel,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.8f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .background(AlyaAccentSoft, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        PieceGlyph(
                            piece = WHITE * PieceType.KNIGHT,
                            modifier = Modifier.size(42.dp),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            "Play offline chess",
                            color = AlyaTextPrime,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            "A complete game of chess against Alya's bundled engine. No API, account, or network needed.",
                            color = AlyaMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionLabel("DIFFICULTY")
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val columns = if (maxWidth >= 500.dp) 2 else 1
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ChessDifficulty.entries.chunked(columns).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        rowItems.forEach { option ->
                                            val selected = option == selectedDifficulty
                                            Surface(
                                                onClick = { onDifficultyChange(option) },
                                                color = if (selected) {
                                                    AlyaAccent.copy(alpha = if (isLight) 0.14f else 0.18f)
                                                } else {
                                                    AlyaElevated.copy(alpha = 0.72f)
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) AlyaAccent else AlyaBorder.copy(alpha = 0.6f),
                                                ),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                    ) {
                                                        Text(
                                                            option.label,
                                                            color = if (selected) AlyaAccent else AlyaTextPrime,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.weight(1f),
                                                        )
                                                        if (selected) {
                                                            Icon(
                                                                Icons.Rounded.Check,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(15.dp),
                                                                tint = AlyaAccent,
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        option.blurb,
                                                        color = AlyaMuted,
                                                        fontSize = 10.5.sp,
                                                        lineHeight = 14.sp,
                                                    )
                                                }
                                            }
                                        }
                                        repeat(columns - rowItems.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionLabel("PLAY AS")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ColorChoiceCard(
                                color = WHITE,
                                title = "White",
                                subtitle = "Move first",
                                selected = selectedColor == WHITE,
                                onClick = { onColorChange(WHITE) },
                                modifier = Modifier.weight(1f),
                            )
                            ColorChoiceCard(
                                color = BLACK,
                                title = "Black",
                                subtitle = "Move second",
                                selected = selectedColor == BLACK,
                                onClick = { onColorChange(BLACK) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Surface(
                        onClick = onStart,
                        color = AlyaAccent,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = AlyaInk,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Start game",
                                color = AlyaInk,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Text(
                        "Castling, en passant, promotion, check, checkmate, stalemate, and draw rules are all enforced.",
                        color = AlyaMuted.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = AlyaMuted,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.4.sp,
        modifier = Modifier.padding(start = 2.dp),
    )
}

@Composable
private fun ColorChoiceCard(
    color: Int,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLight = LocalAlyaPalette.current.isLight
    Surface(
        onClick = onClick,
        color = if (selected) {
            AlyaAccent.copy(alpha = if (isLight) 0.14f else 0.18f)
        } else {
            AlyaElevated.copy(alpha = 0.72f)
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (selected) AlyaAccent else AlyaBorder.copy(alpha = 0.6f),
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PieceGlyph(
                piece = color * PieceType.KING,
                modifier = Modifier.size(30.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = if (selected) AlyaAccent else AlyaTextPrime,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    subtitle,
                    color = AlyaMuted,
                    fontSize = 10.5.sp,
                )
            }
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = AlyaAccent,
                )
            }
        }
    }
}

@Composable
private fun PlayerStrip(
    label: String,
    color: Int,
    captured: List<Int>,
    isActive: Boolean,
    thinking: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAlyaPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .background(
                    color = if (color == WHITE) Color(0xFFF4EFE4) else Color(0xFF23262E),
                    shape = CircleShape,
                ),
        )
        Text(
            label,
            color = if (isActive) AlyaTextPrime else AlyaMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Text(
            if (color == WHITE) "White" else "Black",
            color = AlyaMuted,
            fontSize = 10.sp,
            maxLines = 1,
        )
        if (thinking) {
            CircularProgressIndicator(
                modifier = Modifier.size(11.dp),
                strokeWidth = 1.5.dp,
                color = AlyaAccent,
            )
        }
        Spacer(Modifier.weight(1f))
        if (captured.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                captured.forEach { piece ->
                    PieceGlyph(
                        piece = piece,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        } else if (isActive) {
            Text(
                "to move",
                color = palette.accent.copy(alpha = 0.85f),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun ChessStatusCard(
    title: String,
    detail: String,
    color: Color,
    notice: String?,
    thinking: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = AlyaElevated.copy(alpha = 0.72f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    title,
                    color = color,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (detail.isNotEmpty()) {
                    Text(
                        detail,
                        color = AlyaMuted,
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                    )
                }
                if (notice != null) {
                    Text(
                        notice,
                        color = AlyaAccent,
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                    )
                }
            }
            if (thinking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = AlyaAccent,
                )
            }
        }
    }
}

@Composable
private fun ChessSidePanel(
    statusTitle: String,
    statusDetail: String,
    statusColor: Color,
    notice: String?,
    thinking: Boolean,
    game: ChessGame,
    canUndo: Boolean,
    canOfferDraw: Boolean,
    canResign: Boolean,
    onUndo: () -> Unit,
    onFlip: () -> Unit,
    onOfferDraw: () -> Unit,
    onResign: () -> Unit,
    onRestart: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = AlyaPanel,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.75f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ChessStatusCard(
                title = statusTitle,
                detail = statusDetail,
                color = statusColor,
                notice = notice,
                thinking = thinking,
                modifier = Modifier.fillMaxWidth(),
            )
            ChessMoveHistory(
                game = game,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            ChessControls(
                canUndo = canUndo,
                canOfferDraw = canOfferDraw,
                canResign = canResign,
                onUndo = onUndo,
                onFlip = onFlip,
                onOfferDraw = onOfferDraw,
                onResign = onResign,
                onRestart = onRestart,
                onNewGame = onNewGame,
            )
        }
    }
}

@Composable
private fun ChessMoveHistory(
    game: ChessGame,
    modifier: Modifier = Modifier,
) {
    val rows = remember(game.history) {
        game.history.chunked(2).map { pair ->
            pair[0].san to pair.getOrNull(1)?.san
        }
    }
    val listState = rememberLazyListState()
    LaunchedEffect(rows.size) {
        if (rows.isNotEmpty()) {
            listState.animateScrollToItem(rows.lastIndex)
        }
    }
    Surface(
        color = AlyaElevated.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "MOVE HISTORY",
                    color = AlyaMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${game.history.size} ${if (game.history.size == 1) "move" else "moves"}",
                    color = AlyaMuted.copy(alpha = 0.8f),
                    fontSize = 9.sp,
                )
            }
            Spacer(Modifier.height(4.dp))
            if (rows.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "No moves yet",
                        color = AlyaMuted.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(rows.size) { index ->
                        val (whiteSan, blackSan) = rows[index]
                        val isLatest = index == rows.lastIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "${index + 1}.",
                                color = AlyaMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.width(24.dp),
                            )
                            Text(
                                whiteSan,
                                color = if (isLatest && blackSan == null) AlyaAccent else AlyaTextPrime,
                                fontSize = 11.5.sp,
                                fontWeight = if (isLatest && blackSan == null) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                blackSan.orEmpty(),
                                color = if (isLatest && blackSan != null) AlyaAccent else AlyaTextPrime,
                                fontSize = 11.5.sp,
                                fontWeight = if (isLatest && blackSan != null) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChessControls(
    canUndo: Boolean,
    canOfferDraw: Boolean,
    canResign: Boolean,
    onUndo: () -> Unit,
    onFlip: () -> Unit,
    onOfferDraw: () -> Unit,
    onResign: () -> Unit,
    onRestart: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            ControlButton(
                label = "Undo",
                icon = Icons.AutoMirrored.Rounded.Undo,
                onClick = onUndo,
                enabled = canUndo,
                modifier = Modifier.weight(1f),
            )
            ControlButton(
                label = "Flip board",
                icon = Icons.Rounded.SwapVert,
                onClick = onFlip,
                enabled = true,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            ControlButton(
                label = "Offer draw",
                icon = Icons.Rounded.Handshake,
                onClick = onOfferDraw,
                enabled = canOfferDraw,
                modifier = Modifier.weight(1f),
            )
            ControlButton(
                label = "Resign",
                icon = Icons.Rounded.Flag,
                onClick = onResign,
                enabled = canResign,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            ControlButton(
                label = "Restart",
                icon = Icons.Rounded.Refresh,
                onClick = onRestart,
                enabled = true,
                modifier = Modifier.weight(1f),
            )
            ControlButton(
                label = "New game",
                icon = Icons.Rounded.Add,
                onClick = onNewGame,
                enabled = true,
                accent = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ControlButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val background = when {
        !enabled -> AlyaElevated.copy(alpha = 0.42f)
        accent -> AlyaAccent
        else -> AlyaElevated
    }
    val contentColor = when {
        !enabled -> AlyaMuted.copy(alpha = 0.55f)
        accent -> AlyaInk
        else -> AlyaTextPrime
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = background,
        shape = RoundedCornerShape(11.dp),
        border = if (accent && enabled) null else BorderStroke(
            1.dp,
            AlyaBorder.copy(alpha = if (enabled) 0.65f else 0.3f),
        ),
        modifier = modifier.height(38.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = contentColor,
            )
            Spacer(Modifier.width(5.dp))
            Text(
                label,
                color = contentColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChessBoard(
    position: ChessPosition,
    flipped: Boolean,
    selectedSquare: Int?,
    selectedTargets: Map<Int, Boolean>,
    lastMove: ChessMove?,
    checkSquare: Int,
    draggingFrom: Int?,
    dragPosition: Offset?,
    animatingMove: ChessMove?,
    animationProgress: Float,
    interactive: Boolean,
    onSquareTap: (Int) -> Unit,
    onDragStart: (Int, Offset) -> Boolean,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAlyaPalette.current
    val textMeasurer = rememberTextMeasurer()
    val currentOnTap by rememberUpdatedState(onSquareTap)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    val lightSquare = lerp(
        palette.elevated,
        palette.textPrime,
        if (palette.isLight) 0.06f else 0.22f,
    )
    val darkSquare = if (palette.isLight) {
        lerp(Color(0xFFE1D2BC), palette.accent, 0.34f)
    } else {
        lerp(palette.surface2, palette.accent, 0.28f)
    }
    val whitePieceFill = Color(0xFFFAF6EC)
    val whitePieceStroke = Color(0xFF23262B)
    val blackPieceFill = Color(0xFF20232A)
    val blackPieceStroke = Color(0xFFE8E1D4)

    Canvas(
        modifier = modifier
            .pointerInput(flipped, interactive) {
                if (!interactive) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startSquare = squareAtPoint(down.position, size.width.toFloat(), size.height.toFloat(), flipped)
                    var dragging = false
                    var moved = false
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            val endSquare = squareAtPoint(
                                change.position,
                                size.width.toFloat(),
                                size.height.toFloat(),
                                flipped,
                            )
                            if (dragging) {
                                currentOnDragEnd(endSquare)
                            } else if (!moved) {
                                currentOnTap(startSquare)
                            }
                            break
                        }
                        if (!dragging) {
                            val distance = (change.position - down.position).getDistance()
                            if (distance > viewConfiguration.touchSlop) {
                                moved = true
                                if (currentOnDragStart(startSquare, down.position)) {
                                    dragging = true
                                }
                            }
                        }
                        if (dragging) {
                            currentOnDragMove(change.position)
                            change.consume()
                        }
                    }
                }
            },
    ) {
        val width = size.width
        val height = size.height
        val cell = min(width, height) / 8f
        if (cell <= 0f) return@Canvas

        fun cellTopLeft(col: Int, row: Int): Offset = Offset(col * cell, row * cell)

        fun squareCenter(square: Int): Offset {
            val (col, row) = visualCell(square, flipped)
            return Offset((col + 0.5f) * cell, (row + 0.5f) * cell)
        }

        fun drawGlyph(
            piece: Int,
            center: Offset,
            scale: Float = 1f,
            alpha: Float = 1f,
            shadow: Boolean = false,
        ) {
            val type = pieceType(piece)
            if (type == 0) return
            val fontSizePx = cell * 0.76f * scale
            val layout = textMeasurer.measure(
                text = pieceGlyph(type),
                style = TextStyle(fontSize = fontSizePx.toSp()),
            )
            val topLeft = Offset(
                center.x - layout.size.width / 2f,
                center.y - layout.size.height / 2f,
            )
            if (shadow) {
                drawText(
                    textLayoutResult = layout,
                    color = Color.Black.copy(alpha = 0.35f * alpha),
                    topLeft = Offset(topLeft.x, topLeft.y + cell * 0.03f),
                )
            }
            val isWhite = piece > 0
            val strokeColor = if (isWhite) whitePieceStroke else blackPieceStroke
            val fillColor = if (isWhite) whitePieceFill else blackPieceFill
            drawText(
                textLayoutResult = layout,
                color = strokeColor.copy(
                    alpha = (if (isWhite) 0.86f else 0.5f) * alpha,
                ),
                topLeft = topLeft,
                drawStyle = Stroke(width = cell * 0.022f * scale),
            )
            drawText(
                textLayoutResult = layout,
                color = fillColor.copy(alpha = alpha),
                topLeft = topLeft,
            )
        }

        for (row in 0..7) {
            for (col in 0..7) {
                val file = if (flipped) 7 - col else col
                val rank = if (flipped) row else 7 - row
                val square = squareOf(file, rank)
                val isLight = (file + rank) % 2 == 1
                drawRect(
                    color = if (isLight) lightSquare else darkSquare,
                    topLeft = cellTopLeft(col, row),
                    size = Size(cell, cell),
                )
                if (lastMove != null && (square == lastMove.from || square == lastMove.to)) {
                    drawRect(
                        color = palette.accent.copy(alpha = 0.24f),
                        topLeft = cellTopLeft(col, row),
                        size = Size(cell, cell),
                    )
                }
                if (square == selectedSquare) {
                    drawRect(
                        color = palette.accent.copy(alpha = 0.44f),
                        topLeft = cellTopLeft(col, row),
                        size = Size(cell, cell),
                    )
                }
                if (square == checkSquare) {
                    drawRect(
                        color = palette.danger.copy(alpha = 0.55f),
                        topLeft = cellTopLeft(col, row),
                        size = Size(cell, cell),
                    )
                }
                val targetCapture = selectedTargets[square]
                if (targetCapture != null) {
                    val center = Offset((col + 0.5f) * cell, (row + 0.5f) * cell)
                    if (targetCapture) {
                        drawCircle(
                            color = palette.accent.copy(alpha = 0.86f),
                            radius = cell * 0.42f,
                            center = center,
                            style = Stroke(width = cell * 0.07f),
                        )
                    } else {
                        drawCircle(
                            color = palette.accent.copy(alpha = 0.62f),
                            radius = cell * 0.16f,
                            center = center,
                        )
                    }
                }
                val coordinateColor = if (isLight) {
                    Color(0xFF26292F).copy(alpha = 0.55f)
                } else {
                    Color(0xFFF5F1E8).copy(alpha = 0.62f)
                }
                if (row == 7) {
                    val label = ('a' + file).toString()
                    val layout = textMeasurer.measure(
                        text = label,
                        style = TextStyle(
                            fontSize = (cell * 0.18f).toSp(),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    drawText(
                        textLayoutResult = layout,
                        color = coordinateColor,
                        topLeft = Offset(
                            (col + 1) * cell - layout.size.width - cell * 0.08f,
                            (row + 1) * cell - layout.size.height - cell * 0.04f,
                        ),
                    )
                }
                if (col == 0) {
                    val label = ('1' + rank).toString()
                    val layout = textMeasurer.measure(
                        text = label,
                        style = TextStyle(
                            fontSize = (cell * 0.18f).toSp(),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    drawText(
                        textLayoutResult = layout,
                        color = coordinateColor,
                        topLeft = Offset(
                            col * cell + cell * 0.08f,
                            row * cell + cell * 0.04f,
                        ),
                    )
                }
            }
        }

        val animating = animatingMove
        val progress = animationProgress.coerceIn(0f, 1f)
        val hideDestination = animating != null && progress < 1f

        for (square in 0..63) {
            val piece = position.board[square]
            if (piece == 0) continue
            if (square == draggingFrom) continue
            if (hideDestination && square == animating?.to) continue
            drawGlyph(piece, squareCenter(square))
        }

        if (animating != null && progress < 1f) {
            val movingPiece = position.board[animating.to]
            if (movingPiece != 0) {
                val start = squareCenter(animating.from)
                val end = squareCenter(animating.to)
                val center = Offset(
                    start.x + (end.x - start.x) * progress,
                    start.y + (end.y - start.y) * progress,
                )
                drawGlyph(movingPiece, center, shadow = true)
            }
        }

        val dragSource = draggingFrom
        val dragPoint = dragPosition
        if (dragSource != null && dragPoint != null) {
            val piece = position.board[dragSource]
            if (piece != 0) {
                drawGlyph(
                    piece = piece,
                    center = dragPoint,
                    scale = 1.12f,
                    alpha = 0.96f,
                    shadow = true,
                )
            }
        }
    }
}

@Composable
private fun PieceGlyph(
    piece: Int,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
) {
    val textMeasurer = rememberTextMeasurer()
    val isWhite = piece > 0
    val fill = if (isWhite) Color(0xFFFAF6EC) else Color(0xFF20232A)
    val stroke = if (isWhite) Color(0xFF23262B) else Color(0xFFE8E1D4)
    Canvas(modifier = modifier) {
        val side = min(size.width, size.height)
        if (side <= 0f) return@Canvas
        val layout = textMeasurer.measure(
            text = pieceGlyph(pieceType(piece)),
            style = TextStyle(fontSize = (side * 0.78f).toSp()),
        )
        val topLeft = Offset(
            (size.width - layout.size.width) / 2f,
            (size.height - layout.size.height) / 2f,
        )
        drawText(
            textLayoutResult = layout,
            color = stroke.copy(alpha = (if (isWhite) 0.86f else 0.55f) * alpha),
            topLeft = topLeft,
            drawStyle = Stroke(width = (side * 0.045f).coerceAtLeast(0.8f)),
        )
        drawText(
            textLayoutResult = layout,
            color = fill.copy(alpha = alpha),
            topLeft = topLeft,
        )
    }
}

@Composable
private fun PromotionDialog(
    playerColor: Int,
    choices: List<ChessMove>,
    onSelect: (ChessMove) -> Unit,
    onDismiss: () -> Unit,
) {
    val ordered = choices.sortedBy { move ->
        when (move.promotion) {
            PieceType.QUEEN -> 0
            PieceType.ROOK -> 1
            PieceType.BISHOP -> 2
            else -> 3
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AlyaPanel,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                "Promote pawn",
                color = AlyaTextPrime,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ordered.forEach { move ->
                    Surface(
                        onClick = { onSelect(move) },
                        color = AlyaElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AlyaBorder.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            PieceGlyph(
                                piece = playerColor * move.promotion,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                pieceName(move.promotion),
                                color = AlyaTextPrime,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            Surface(
                onClick = onDismiss,
                color = AlyaElevated,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    "Cancel",
                    color = AlyaTextPrime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        },
    )
}

@Composable
private fun ResignDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AlyaPanel,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                "Resign this game?",
                color = AlyaTextPrime,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Text(
                "The computer will be declared the winner. You can start a new game right away.",
                color = AlyaMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        },
        confirmButton = {
            Surface(
                onClick = onConfirm,
                color = AlyaDanger,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    "Resign",
                    color = Color(0xFF2A0A0A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        },
        dismissButton = {
            Surface(
                onClick = onDismiss,
                color = AlyaElevated,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    "Keep playing",
                    color = AlyaTextPrime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        },
    )
}
