package com.qesduka0.panmec.presentation.menu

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.qesduka0.panmec.core.theme.AccentMint
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.SurfaceCard
import com.qesduka0.panmec.core.theme.TextMuted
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

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory.default)
    val state by menuViewModel.uiState.collectAsStateWithLifecycle()
    MenuContent(
        state = state,
        onPlay = { onPlay(state.highestLevel) },
        onRules = onRules,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "menu")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Reverse),
        label = "menuSweep"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "menuBreathe"
    )
    val sweepValue = if (state.reduceGlow) 0.5f else sweep
    val breatheValue = if (state.reduceGlow) 1f else breathe

    val best = formatScore(state.bestScore)
    val links = state.lifetimeDeliveries.toString()
    val runs = state.completedRuns.toString()
    val visibleStats = listOf(best, links, runs).count { it != "0" }

    ScreenBackground(
        overlay = Brush.linearGradient(
            listOf(Color(0x8C120026), Color(0x660D1B2A), Color(0xA60A0014))
        )
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.TopCenter)
                .padding(top = 120.dp)
                .background(
                    Brush.radialGradient(
                        listOf(AccentViolet.copy(alpha = 0.18f), Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            MenuHeader(level = state.highestLevel)
            Spacer(modifier = Modifier.height(18.dp))
            HeroTile(
                sweep = sweepValue,
                breathe = breatheValue,
                onPlay = onPlay
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (visibleStats >= 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_best),
                        value = best,
                        accent = AccentCyan,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    StatCard(
                        label = stringResource(R.string.stat_links),
                        value = links,
                        accent = AccentViolet,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    StatCard(
                        label = stringResource(R.string.stat_runs),
                        value = runs,
                        accent = AccentMint,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.menu_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 18.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RouteTile(
                    label = stringResource(R.string.route_rules),
                    accent = AccentCyan,
                    onClick = onRules,
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
                RouteTile(
                    label = stringResource(R.string.route_settings),
                    accent = AccentViolet,
                    onClick = onSettings,
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (state.lastVerdict != null) {
                Text(
                    text = stringResource(
                        R.string.last_run,
                        stringResource(VerdictArt.text(state.lastVerdict)),
                        formatScore(state.lastScore)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .padding(top = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun MenuHeader(level: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.icon_home),
                contentDescription = stringResource(R.string.cd_relay_hub),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = stringResource(R.string.app_title),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AccentCyan.copy(alpha = 0.2f))
                .border(BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.level_pill, level),
                style = MaterialTheme.typography.labelSmall,
                color = AccentCyan,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeroTile(
    sweep: Float,
    breathe: Float,
    onPlay: () -> Unit
) {
    HudFrame(
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp),
        accent = AccentViolet.copy(alpha = 0.45f + 0.35f * sweep),
        bracket = AccentCyan,
        container = SurfaceCard.copy(alpha = 0.6f),
        corner = 20.dp,
        borderWidth = 1.5.dp,
        bracketArm = 18.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = stringResource(R.string.cd_emblem),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = breathe
                        scaleY = breathe
                    }
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.hero_caption),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    letterSpacing = 4.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryButton(
                    text = stringResource(R.string.cta_play),
                    onClick = onPlay,
                    glyph = GlyphKind.PLAY,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RouteTile(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SecondaryButton(
        text = label,
        onClick = onClick,
        accent = accent,
        height = 76.dp,
        modifier = modifier
    )
}
