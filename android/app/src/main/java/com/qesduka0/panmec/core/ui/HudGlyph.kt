package com.qesduka0.panmec.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class GlyphKind {
    PLAY,
    ARROW,
    HEX
}

@Composable
fun HudGlyph(
    kind: GlyphKind,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val width = this.size.width
        val height = this.size.height
        val stroke = 2f * density
        when (kind) {
            GlyphKind.PLAY -> {
                val path = Path().apply {
                    moveTo(width * 0.28f, height * 0.18f)
                    lineTo(width * 0.82f, height * 0.5f)
                    lineTo(width * 0.28f, height * 0.82f)
                    close()
                }
                drawPath(path = path, color = color)
            }

            GlyphKind.ARROW -> {
                drawLine(
                    color = color,
                    start = Offset(width * 0.18f, height * 0.5f),
                    end = Offset(width * 0.76f, height * 0.5f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(width * 0.56f, height * 0.28f),
                    end = Offset(width * 0.80f, height * 0.5f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(width * 0.56f, height * 0.72f),
                    end = Offset(width * 0.80f, height * 0.5f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            GlyphKind.HEX -> {
                val path = Path()
                val radius = width * 0.42f
                for (corner in 0 until 6) {
                    val angle = Math.toRadians((60.0 * corner) - 30.0)
                    val x = width / 2f + radius * kotlin.math.cos(angle).toFloat()
                    val y = height / 2f + radius * kotlin.math.sin(angle).toFloat()
                    if (corner == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = color,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                )
            }
        }
    }
}
