package com.qesduka0.panmec.presentation.game.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.SurfaceAlt
import com.qesduka0.panmec.core.ui.HudFrame
import com.qesduka0.panmec.core.ui.StationArt
import com.qesduka0.panmec.domain.model.PANEL_SOCKETS
import com.qesduka0.panmec.domain.model.RelayRules

@Composable
fun PreviewStrip(
    caption: String,
    nextLabels: List<Int>,
    changed: Set<Int>,
    reduceGlow: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "preview")
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse),
        label = "previewPulse"
    )
    val pulseValue = if (reduceGlow) 0.7f else pulse

    HudFrame(
        modifier = modifier,
        accent = AccentCyan.copy(alpha = 0.3f),
        bracket = AccentCyan,
        container = SurfaceAlt.copy(alpha = 0.4f),
        corner = 12.dp,
        borderWidth = 1.dp,
        bracketArm = 10.dp,
        bracketAlpha = 0.5f,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                letterSpacing = 3.sp,
                color = AccentCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            for (panel in 0 until 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (index in 0 until PANEL_SOCKETS) {
                        val cell = RelayRules.cellOf(panel, index)
                        val code = nextLabels.getOrElse(cell) { 0 }
                        val tint = StationArt.tint(code)
                        val alpha = if (changed.contains(cell)) pulseValue else 0.4f
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(tint.copy(alpha = 0.12f))
                                .border(
                                    BorderStroke(1.dp, tint.copy(alpha = alpha)),
                                    RoundedCornerShape(6.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(StationArt.sprite(code)),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(tint),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                if (panel == 0) Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
