package com.alya.browser.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

@Composable
fun FramedContent(
    gutter: Dp,
    cornerRadius: Dp,
    frameColor: Color,
    borderColor: Color = Color.Transparent,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(gutter),
        ) {
            content()
            Canvas(
                Modifier
                    .fillMaxSize()
                    .zIndex(1f),
            ) {
                val radius = cornerRadius.toPx().coerceAtLeast(0f)
                if (radius <= 0f) return@Canvas

                val rect = Rect(0f, 0f, size.width, size.height)
                val corners = CornerRadius(radius, radius)
                val mask = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(rect)
                    addRoundRect(RoundRect(rect = rect, cornerRadius = corners))
                }
                drawPath(mask, frameColor)

                if (borderColor.alpha > 0f) {
                    drawRoundRect(
                        color = borderColor,
                        cornerRadius = corners,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }
        }
    }
}
