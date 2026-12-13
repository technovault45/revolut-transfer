package com.qesduka0.panmec.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.SurfaceCard

@Composable
fun HudFrame(
    modifier: Modifier = Modifier,
    accent: Color = AccentViolet,
    bracket: Color = AccentCyan,
    container: Color = SurfaceCard.copy(alpha = 0.6f),
    corner: Dp = 16.dp,
    borderWidth: Dp = 1.5.dp,
    bracketArm: Dp = 16.dp,
    bracketAlpha: Float = 0.8f,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(container)
            .border(BorderStroke(borderWidth, accent), RoundedCornerShape(corner))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val arm = bracketArm.toPx()
            val inset = borderWidth.toPx() + 3f
            val stroke = 2f * density
            val tint = bracket.copy(alpha = bracketAlpha)
            val right = size.width - inset
            val bottom = size.height - inset
            val segments = listOf(
                Offset(inset, inset + arm) to Offset(inset, inset),
                Offset(inset, inset) to Offset(inset + arm, inset),
                Offset(right - arm, inset) to Offset(right, inset),
                Offset(right, inset) to Offset(right, inset + arm),
                Offset(inset, bottom - arm) to Offset(inset, bottom),
                Offset(inset, bottom) to Offset(inset + arm, bottom),
                Offset(right - arm, bottom) to Offset(right, bottom),
                Offset(right, bottom) to Offset(right, bottom - arm)
            )
            segments.forEach { segment ->
                drawLine(
                    color = tint,
                    start = segment.first,
                    end = segment.second,
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}
