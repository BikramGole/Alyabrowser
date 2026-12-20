package com.alya.browser.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.toPath
import com.alya.browser.chess.PieceType
import com.alya.browser.chess.pieceType
import kotlin.math.min

private enum class PiecePathStyle { BODY, DETAIL, EYE }

private data class PiecePath(
    val path: Path,
    val style: PiecePathStyle,
)

private data class PieceArt(
    val paths: List<PiecePath>,
)

private val basePath = "M22 47h20l3 6H19zM17 53h30v5H17z"

private fun body(data: String) = data to PiecePathStyle.BODY
private fun detail(data: String) = data to PiecePathStyle.DETAIL
private fun eye(data: String) = data to PiecePathStyle.EYE

private fun artFor(type: Int): PieceArt {
    val specs: List<Pair<String, PiecePathStyle>> = when (type) {
        PieceType.PAWN -> listOf(
            body("M25 14a7 7 0 1 0 14 0a7 7 0 1 0-14 0Z"),
            body("M25 23c-1 7-5 10-6 17h26c-1-7-5-10-6-17a12 12 0 0 1-14 0Z"),
            body(basePath),
        )
        PieceType.ROOK -> listOf(
            body("M18 11h8v9h12v-9h8v15H18z"),
            body("M23 26h18l-2 22H25z"),
            body(basePath),
        )
        PieceType.KNIGHT -> listOf(
            body("M20 49V37c0-8 5-15 14-21l8 4 7 10-8 5-3 14z"),
            body("m34 22 8 2 5 6-8 2"),
            eye("M35.5 28a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0-3 0Z"),
            body(basePath),
        )
        PieceType.BISHOP -> listOf(
            body("M32 9c-8 7-12 14-9 20 2 4 4 6 3 10h12c-1-4 1-6 3-10 3-6-1-13-9-20Z"),
            detail("m28 20 8 9"),
            body(basePath),
        )
        PieceType.QUEEN -> listOf(
            body("M15.5 17a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0Z"),
            body("M28.5 11a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0Z"),
            body("M41.5 17a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0Z"),
            body("M19 21l5 7-2 16h20l-2-16 5-7-9 5-4-10-4 10z"),
            body(basePath),
        )
        PieceType.KING -> listOf(
            body("M29 8h6v8h8v6h-8v6h-6v-6h-8v-6h8z"),
            body("M25 29h14c-1 5 1 7 4 11l-2 7H23l-2-7c3-4 5-6 4-11Z"),
            body(basePath),
        )
        else -> emptyList()
    }
    return PieceArt(
        specs.map { (data, style) ->
            PiecePath(
                path = PathParser().parsePathString(data).toNodes().toPath(),
                style = style,
            )
        },
    )
}

private val pieceArts: Map<Int, PieceArt> by lazy {
    listOf(
        PieceType.PAWN,
        PieceType.KNIGHT,
        PieceType.BISHOP,
        PieceType.ROOK,
        PieceType.QUEEN,
        PieceType.KING,
    ).associateWith(::artFor)
}

@Composable
internal fun ChessPieceIcon(
    piece: Int,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
) {
    val type = pieceType(piece)
    if (type == 0) return
    val art = pieceArts[type] ?: return
    val isWhite = piece > 0
    val fill = if (isWhite) Color(0xFFFFFDF5) else Color(0xFF201B28)
    val outline = if (isWhite) Color(0xFF27232D) else Color(0xFFF4E5C6)
    Canvas(modifier = modifier) {
        val side = min(size.width, size.height)
        if (side <= 0f) return@Canvas
        val scale = side / 64f
        val dx = (size.width - side) / 2f
        val dy = (size.height - side) / 2f
        withTransform({
            translate(dx, dy)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            for (item in art.paths) {
                if (item.style != PiecePathStyle.BODY) continue
                drawPath(
                    path = item.path,
                    color = Color.Black.copy(alpha = 0.24f * alpha),
                    style = Fill,
                )
            }
        }
        withTransform({
            translate(dx, dy)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            for (item in art.paths) {
                when (item.style) {
                    PiecePathStyle.BODY -> {
                        drawPath(
                            path = item.path,
                            color = fill.copy(alpha = alpha),
                            style = Fill,
                        )
                        drawPath(
                            path = item.path,
                            color = outline.copy(alpha = alpha),
                            style = Stroke(
                                width = 2.2f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                    PiecePathStyle.DETAIL -> {
                        drawPath(
                            path = item.path,
                            color = outline.copy(alpha = alpha),
                            style = Stroke(
                                width = 2.5f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                    PiecePathStyle.EYE -> {
                        drawPath(
                            path = item.path,
                            color = outline.copy(alpha = alpha),
                            style = Fill,
                        )
                    }
                }
            }
        }
    }
}
