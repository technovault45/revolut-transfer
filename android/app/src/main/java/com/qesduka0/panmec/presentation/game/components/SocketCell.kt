package com.qesduka0.panmec.presentation.game.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.AccentMint
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.SurfaceAlt
import com.qesduka0.panmec.core.ui.StationArt
import com.qesduka0.panmec.domain.model.SocketVisual

@Composable
fun SocketCell(
    visual: SocketVisual,
    labelCode: Int,
    tokenCode: Int?,
    ghostCode: Int?,
    size: Dp,
    description: String,
    stateText: String,
    reduceGlow: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "socket")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "socketPulse"
    )
    val pulseValue = if (reduceGlow) 0.65f else pulse
    val borderColor = when (visual) {
        SocketVisual.SELECTED -> AccentCyan
        SocketVisual.LEGAL_TARGET -> AccentMint.copy(alpha = pulseValue)
        SocketVisual.LOCKED -> AccentMint
        SocketVisual.HOLDING -> AccentViolet
        SocketVisual.STAGED_SOURCE -> AccentViolet.copy(alpha = 0.3f)
        SocketVisual.STAGED_GHOST -> AccentCyan.copy(alpha = 0.6f)
        else -> AccentViolet.copy(alpha = 0.4f)
    }
    val borderWidth = when (visual) {
        SocketVisual.SELECTED -> 2.5.dp
        SocketVisual.LOCKED -> 2.dp
        else -> 1.5.dp
    }
    val fill = when (visual) {
        SocketVisual.LOCKED -> AccentMint.copy(alpha = 0.2f)
        else -> SurfaceAlt.copy(alpha = 0.3f)
    }
    val scale by animateFloatAsState(
        targetValue = if (visual == SocketVisual.SELECTED) 1.06f else 1f,
        animationSpec = tween(180),
        label = "socketScale"
    )
    val tint = StationArt.tint(labelCode)

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(fill)
            .border(BorderStroke(borderWidth, borderColor), RoundedCornerShape(12.dp))
            .clickable(onClick = onTap)
            .semantics {
                contentDescription = description
                stateDescription = stateText
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(StationArt.sprite(labelCode)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier
                .size(size * 0.6f)
                .alpha(0.38f)
        )
        if (tokenCode != null) {
            Box(
                modifier = Modifier
                    .size(size * 0.86f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                StationArt.tint(tokenCode).copy(alpha = 0.55f),
                                Color.Transparent
                            )
                        )
                    )
                    .border(
                        BorderStroke(1.5.dp, StationArt.tint(tokenCode).copy(alpha = 0.9f)),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(StationArt.sprite(tokenCode)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * 0.78f)
                )
            }
        }
        if (ghostCode != null) {
            Image(
                painter = painterResource(StationArt.sprite(ghostCode)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(size * 0.7f)
                    .alpha(0.45f)
            )
        }
        if (visual == SocketVisual.LOCKED) {
            Box(
                modifier = Modifier
                    .size(size * 0.22f)
                    .clip(RoundedCornerShape(50))
                    .background(AccentMint)
                    .align(Alignment.TopEnd)
            )
        }
    }
}
