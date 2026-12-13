package com.qesduka0.panmec.presentation.gameover

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qesduka0.panmec.R
import com.qesduka0.panmec.core.config.GameConfig
import com.qesduka0.panmec.core.di.AppViewModelFactory
import com.qesduka0.panmec.core.navigation.Screen
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.AccentMint
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.SurfaceCard
import com.qesduka0.panmec.core.theme.TextPrimary
import com.qesduka0.panmec.core.theme.TextSecondary
import com.qesduka0.panmec.core.ui.GlyphKind
import com.qesduka0.panmec.core.ui.HudFrame
import com.qesduka0.panmec.core.ui.PrimaryButton
import com.qesduka0.panmec.core.ui.ScreenBackground
import com.qesduka0.panmec.core.ui.SecondaryButton
import com.qesduka0.panmec.core.ui.StatCard
import com.qesduka0.panmec.core.ui.VerdictArt
import com.qesduka0.panmec.core.ui.formatScore
import com.qesduka0.panmec.domain.model.Verdict
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameOverScreen(
    result: Screen.GameOver,
    onPlayAgain: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory.default)
    val progress by gameOverViewModel.progress.collectAsStateWithLifecycle()
    val nextLevel = if (result.verdict == Verdict.LINK_COMPLETE) {
        minOf(result.level + 1, progress.highestLevel, GameConfig.MAX_LEVEL)
    } else {
        result.level
    }
    GameOverContent(
        result = result,
        onPlayAgain = { onPlayAgain(nextLevel) },
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: Screen.GameOver,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val accent = VerdictArt.color(result.verdict)
    val score = formatScore(result.score)
    val locked = stringResource(R.string.ratio, result.locked, result.total)
    val beats = result.beats.toString()
    val visibleStats = listOf(score, locked, beats).count { it != "0" }

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(Color(0xF20A0014), Color(0xE6120026), Color(0xF20A0014))
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.20f), Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(VerdictArt.text(result.verdict)),
                style = MaterialTheme.typography.displaySmall.copy(
                    shadow = Shadow(color = accent.copy(alpha = 0.6f), blurRadius = 22f)
                ),
                fontSize = 36.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(118.dp)) {
                    val path = Path()
                    val radius = size.minDimension * 0.47f
                    for (corner in 0 until 6) {
                        val angle = Math.toRadians(60.0 * corner - 30.0)
                        val x = size.width / 2f + radius * cos(angle).toFloat()
                        val y = size.height / 2f + radius * sin(angle).toFloat()
                        if (corner == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = accent.copy(alpha = 0.7f),
                        style = Stroke(width = 2f * density)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_emblem),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(88.dp)
                        .alpha(0.9f)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            HudFrame(
                modifier = Modifier.fillMaxWidth(),
                accent = accent.copy(alpha = 0.5f),
                bracket = accent,
                container = SurfaceCard.copy(alpha = 0.6f),
                corner = 20.dp,
                borderWidth = 1.dp,
                bracketArm = 16.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                if (visibleStats >= 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            label = stringResource(R.string.stat_score),
                            value = score,
                            accent = AccentCyan,
                            modifier = Modifier.weight(1f).fillMaxSize()
                        )
                        StatCard(
                            label = stringResource(R.string.stat_locked),
                            value = locked,
                            accent = AccentMint,
                            modifier = Modifier.weight(1f).fillMaxSize()
                        )
                        StatCard(
                            label = stringResource(R.string.stat_beats),
                            value = beats,
                            accent = AccentViolet,
                            modifier = Modifier.weight(1f).fillMaxSize()
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.gameover_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp)
                    )
                }
            }

            if (result.newBest) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(AccentMint.copy(alpha = 0.2f))
                        .border(
                            BorderStroke(1.dp, AccentMint),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.new_best),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 12.sp,
                        color = AccentMint
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = stringResource(R.string.cta_play_again),
                onClick = onPlayAgain,
                glyph = GlyphKind.PLAY,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                accent = AccentCyan,
                leadingImage = R.drawable.icon_home,
                leadingDescription = stringResource(R.string.cd_relay_hub),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
