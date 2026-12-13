package com.qesduka0.panmec.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.qesduka0.panmec.core.theme.AccentAmber
import com.qesduka0.panmec.core.theme.AccentCrimson
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.AccentMint
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.TextPrimary
import com.qesduka0.panmec.core.theme.TextSecondary
import com.qesduka0.panmec.core.ui.GlyphKind
import com.qesduka0.panmec.core.ui.PrimaryButton
import com.qesduka0.panmec.core.ui.ScreenBackground
import com.qesduka0.panmec.core.ui.SecondaryButton
import com.qesduka0.panmec.core.ui.StatCard
import com.qesduka0.panmec.core.ui.StationArt
import com.qesduka0.panmec.core.ui.formatScore
import com.qesduka0.panmec.domain.model.PANEL_SOCKETS
import com.qesduka0.panmec.domain.model.RelayRules
import com.qesduka0.panmec.domain.model.RunResult
import com.qesduka0.panmec.domain.model.SocketVisual
import com.qesduka0.panmec.presentation.dialog.PauseDialog
import com.qesduka0.panmec.presentation.game.components.ChargePips
import com.qesduka0.panmec.presentation.game.components.IntegrityRow
import com.qesduka0.panmec.presentation.game.components.PreviewStrip
import com.qesduka0.panmec.presentation.game.components.RelayBridge
import com.qesduka0.panmec.presentation.game.components.RelayPanel
import com.qesduka0.panmec.presentation.game.components.SocketUi
import kotlin.math.floor

@Composable
fun GameScreen(
    level: Int,
    attempt: Int,
    onGameOver: (RunResult, Boolean) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = "game-$level-$attempt",
        factory = AppViewModelFactory.game(level, attempt)
    )
    val state by gameViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.result, event.newBest)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onSocketTap = gameViewModel::onSocketTap,
        onCommit = gameViewModel::onCommit,
        onClear = gameViewModel::onClear,
        onPhaseLock = gameViewModel::onPhaseLock,
        onPause = gameViewModel::onPause,
        onResume = gameViewModel::onResume,
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onSocketTap: (Int) -> Unit,
    onCommit: () -> Unit,
    onClear: () -> Unit,
    onPhaseLock: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val movesColor = when {
        state.moves <= 2 -> AccentCrimson
        state.moves <= 4 -> AccentAmber
        else -> AccentCyan
    }
    val flash = when {
        state.desyncFlash -> AccentCrimson.copy(alpha = 0.18f)
        state.syncFlash -> AccentCyan.copy(alpha = 0.16f)
        else -> Color.Transparent
    }

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(Color(0xF20A0014), Color(0xCC0D1B2A), Color(0xF20A0014))
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().background(flash))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                beat = state.beat,
                level = state.level,
                moves = state.moves,
                movesColor = movesColor,
                onPause = onPause
            )
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val boardMax = minOf(maxWidth - 32.dp, 380.dp)
                val framePad = 10.dp
                val frameBorder = 2.dp
                val frame = framePad + frameBorder
                val gap = 8.dp
                val rawSocket = (boardMax - frame * 2 - gap * (PANEL_SOCKETS - 1)) / PANEL_SOCKETS
                val socket = minOf(floor(rawSocket.value).dp, 56.dp)
                val panelWidth = socket * PANEL_SOCKETS + gap * (PANEL_SOCKETS - 1) + frame * 2

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    RelayPanel(
                        chip = stringResource(R.string.panel_alpha),
                        accent = AccentViolet,
                        sockets = socketsFor(0, state),
                        socketSize = socket,
                        gap = gap,
                        framePad = framePad,
                        frameBorder = frameBorder,
                        reduceGlow = state.settings.reduceGlow,
                        onSocketTap = onSocketTap,
                        modifier = Modifier.width(panelWidth)
                    )
                    RelayBridge(
                        activeIndex = state.selected?.let { RelayRules.indexOf(it) },
                        linkEnabled = !state.settings.strictRelay,
                        caption = stringResource(R.string.bridge_caption),
                        reduceGlow = state.settings.reduceGlow,
                        modifier = Modifier
                            .width(panelWidth)
                            .height(44.dp)
                    )
                    RelayPanel(
                        chip = stringResource(R.string.panel_beta),
                        accent = AccentCyan,
                        sockets = socketsFor(1, state),
                        socketSize = socket,
                        gap = gap,
                        framePad = framePad,
                        frameBorder = frameBorder,
                        reduceGlow = state.settings.reduceGlow,
                        onSocketTap = onSocketTap,
                        modifier = Modifier.width(panelWidth)
                    )
                    Text(
                        text = stringResource(R.string.game_hint),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(panelWidth)
                    )
                    if (state.settings.previewLabels) {
                        PreviewStrip(
                            caption = stringResource(R.string.preview_caption),
                            nextLabels = state.nextLabels,
                            changed = state.changedCells,
                            reduceGlow = state.settings.reduceGlow,
                            modifier = Modifier.width(panelWidth)
                        )
                    }
                }
            }
            GameControls(
                state = state,
                onCommit = onCommit,
                onClear = onClear,
                onPhaseLock = onPhaseLock
            )
        }
        if (state.paused) {
            PauseDialog(onResume = onResume, onMenu = onMenu)
        }
    }
}

@Composable
private fun socketsFor(panel: Int, state: GameUiState): List<SocketUi> {
    val panelName = stringResource(
        if (panel == 0) R.string.panel_alpha else R.string.panel_beta
    )
    return (0 until PANEL_SOCKETS).map { index ->
        val cell = RelayRules.cellOf(panel, index)
        val token = state.board.tokens[cell]
        val locked = state.board.locked[cell]
        val ghostPass = state.staged.firstOrNull { it.toCell == cell }
        val ghost = ghostPass?.let { state.board.tokens[it.fromCell] }
        val visual = when {
            locked -> SocketVisual.LOCKED
            state.selected == cell -> SocketVisual.SELECTED
            state.stagedSources.contains(cell) -> SocketVisual.STAGED_SOURCE
            ghost != null -> SocketVisual.STAGED_GHOST
            state.legalTargets.contains(cell) -> SocketVisual.LEGAL_TARGET
            token >= 0 -> SocketVisual.HOLDING
            else -> SocketVisual.EMPTY
        }
        val labelCode = state.board.labels[cell]
        val stateText = stringResource(
            when (visual) {
                SocketVisual.LOCKED -> R.string.socket_state_locked
                SocketVisual.SELECTED -> R.string.socket_state_selected
                SocketVisual.LEGAL_TARGET -> R.string.socket_state_target
                SocketVisual.STAGED_GHOST -> R.string.socket_state_staged
                SocketVisual.STAGED_SOURCE -> R.string.socket_state_staged
                SocketVisual.HOLDING -> R.string.socket_state_holding
                else -> R.string.socket_state_empty
            }
        )
        SocketUi(
            cell = cell,
            labelCode = labelCode,
            tokenCode = if (token >= 0) token else null,
            ghostCode = ghost,
            visual = visual,
            description = stringResource(
                R.string.cd_socket,
                panelName,
                index + 1,
                stringResource(StationArt.word(labelCode))
            ),
            stateText = stateText
        )
    }
}

@Composable
private fun GameHeader(
    beat: Int,
    level: Int,
    moves: Int,
    movesColor: Color,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color(0xB3120026))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(BorderStroke(1.dp, AccentViolet), RoundedCornerShape(10.dp))
                .clickable(onClick = onPause),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = stringResource(R.string.beat_status, beat, level),
            style = MaterialTheme.typography.titleMedium,
            fontSize = 15.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        Text(
            text = stringResource(R.string.moves_label, moves),
            style = MaterialTheme.typography.titleMedium,
            fontSize = 15.sp,
            color = movesColor,
            maxLines = 1,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Composable
private fun GameControls(
    state: GameUiState,
    onCommit: () -> Unit,
    onClear: () -> Unit,
    onPhaseLock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(Color(0xD9120026))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                label = stringResource(R.string.stat_score),
                value = formatScore(state.score),
                accent = AccentCyan,
                modifier = Modifier.weight(1f).fillMaxSize()
            )
            StatCard(
                label = stringResource(R.string.stat_locked),
                value = stringResource(R.string.ratio, state.lockedTokens, state.totalTokens),
                accent = AccentMint,
                modifier = Modifier.weight(1f).fillMaxSize()
            )
            StatCard(
                label = stringResource(R.string.stat_charge),
                value = stringResource(R.string.ratio, state.charge, GameConfig.MAX_CHARGE),
                accent = AccentViolet,
                modifier = Modifier.weight(1f).fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IntegrityRow(
                label = stringResource(R.string.integrity),
                intact = state.integrity,
                total = GameConfig.MAX_INTEGRITY,
                stateText = stringResource(
                    R.string.ratio,
                    state.integrity,
                    GameConfig.MAX_INTEGRITY
                )
            )
            ChargePips(
                charge = state.charge,
                max = GameConfig.MAX_CHARGE,
                stateText = stringResource(R.string.ratio, state.charge, GameConfig.MAX_CHARGE)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.commit_caption),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        PrimaryButton(
            text = stringResource(R.string.cta_go),
            onClick = onCommit,
            enabled = state.canCommit,
            glyph = GlyphKind.ARROW,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.cta_phase_lock),
                onClick = onPhaseLock,
                enabled = state.canPhaseLock,
                accent = if (state.phaseLockArmed) AccentMint else AccentViolet,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = stringResource(R.string.cta_clear),
                onClick = onClear,
                enabled = state.canClear,
                accent = AccentCyan,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
