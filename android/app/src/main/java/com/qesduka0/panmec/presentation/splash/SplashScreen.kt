package com.qesduka0.panmec.presentation.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qesduka0.panmec.R
import com.qesduka0.panmec.core.di.AppViewModelFactory
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.DisabledSurface
import com.qesduka0.panmec.core.theme.TextMuted
import com.qesduka0.panmec.core.theme.TextPrimary
import com.qesduka0.panmec.core.theme.TextSecondary
import com.qesduka0.panmec.core.ui.ScreenBackground
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory.default)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    LaunchedEffect(finished) {
        if (finished) onFinished()
    }
    SplashContent(reduceGlow = splashViewModel.reduceGlow)
}

@Composable
private fun SplashContent(reduceGlow: Boolean) {
    val transition = rememberInfiniteTransition(label = "splash")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep"
    )
    val breath by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "spin"
    )
    val sweepValue = if (reduceGlow) 0.5f else sweep
    val breathValue = if (reduceGlow) 0.6f else breath
    val spinValue = if (reduceGlow) 0f else spin
    val dust = remember {
        val random = Random(7919)
        List(18) { Offset(random.nextFloat(), random.nextFloat()) }
    }

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(Color(0xE60A0014), Color(0xF5120026), Color(0xFA0A0014))
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            dust.forEach { point ->
                drawCircle(
                    color = AccentCyan.copy(alpha = 0.10f + 0.30f * breathValue),
                    radius = 1.5f * density,
                    center = Offset(point.x * size.width, point.y * size.height)
                )
            }
            val bandY = size.height * sweepValue
            drawLine(
                color = AccentCyan.copy(alpha = 0.35f * (1f - abs(sweepValue - 0.5f) * 2f)),
                start = Offset(0f, bandY),
                end = Offset(size.width, bandY),
                strokeWidth = 2f * density,
                cap = StrokeCap.Square
            )
            val arm = 28f * density
            val inset = 18f * density
            val right = size.width - inset
            val bottom = size.height - inset
            val tint = AccentViolet.copy(alpha = breathValue)
            val stroke = 2f * density
            drawLine(tint, Offset(inset, inset), Offset(inset + arm, inset), stroke)
            drawLine(tint, Offset(inset, inset), Offset(inset, inset + arm), stroke)
            drawLine(tint, Offset(right, inset), Offset(right - arm, inset), stroke)
            drawLine(tint, Offset(right, inset), Offset(right, inset + arm), stroke)
            drawLine(tint, Offset(inset, bottom), Offset(inset + arm, bottom), stroke)
            drawLine(tint, Offset(inset, bottom), Offset(inset, bottom - arm), stroke)
            drawLine(tint, Offset(right, bottom), Offset(right - arm, bottom), stroke)
            drawLine(tint, Offset(right, bottom), Offset(right, bottom - arm), stroke)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(
                    modifier = Modifier
                        .size(168.dp)
                        .graphicsLayer { rotationZ = spinValue }
                ) {
                    val path = Path()
                    val radius = size.minDimension * 0.46f
                    for (corner in 0 until 6) {
                        val angle = Math.toRadians(60.0 * corner - 30.0)
                        val x = size.width / 2f + radius * cos(angle).toFloat()
                        val y = size.height / 2f + radius * sin(angle).toFloat()
                        if (corner == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = AccentCyan.copy(alpha = 0.6f),
                        style = Stroke(width = 2f * density)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_emblem),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(132.dp)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    shadow = Shadow(color = Color(0x998B00FF), blurRadius = 24f)
                ),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 12.sp,
                letterSpacing = 6.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(40.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(3.dp),
                color = AccentCyan,
                trackColor = DisabledSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                letterSpacing = 5.sp,
                color = TextMuted
            )
        }
    }
}
