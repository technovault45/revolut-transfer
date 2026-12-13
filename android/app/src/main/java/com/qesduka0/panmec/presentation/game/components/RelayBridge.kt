package com.qesduka0.panmec.presentation.game.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.TextMuted
import com.qesduka0.panmec.domain.model.PANEL_SOCKETS

@Composable
fun RelayBridge(
    activeIndex: Int?,
    linkEnabled: Boolean,
    caption: String,
    reduceGlow: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "bridge")
    val travel by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "bridgeTravel"
    )
    val travelValue = if (reduceGlow) 0.5f else travel

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lanes = PANEL_SOCKETS
            val step = size.width / lanes
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f * density, 6f * density), 0f)
            for (lane in 0 until lanes) {
                val x = step * lane + step / 2f
                val active = linkEnabled && activeIndex == lane
                drawLine(
                    color = if (active) AccentCyan else AccentViolet.copy(alpha = 0.35f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 2f * density,
                    cap = StrokeCap.Round,
                    pathEffect = if (active) null else dash
                )
                if (active) {
                    drawCircle(
                        color = AccentCyan,
                        radius = 3f * density,
                        center = Offset(x, size.height * travelValue)
                    )
                }
            }
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            letterSpacing = 2.sp,
            color = TextMuted
        )
    }
}