package com.qesduka0.panmec.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qesduka0.panmec.R
import com.qesduka0.panmec.core.di.AppViewModelFactory
import com.qesduka0.panmec.core.theme.AccentCrimson
import com.qesduka0.panmec.core.theme.AccentCyan
import com.qesduka0.panmec.core.theme.AccentViolet
import com.qesduka0.panmec.core.theme.SurfaceAlt
import com.qesduka0.panmec.core.theme.SurfaceCard
import com.qesduka0.panmec.core.theme.TextMuted
import com.qesduka0.panmec.core.theme.TextPrimary
import com.qesduka0.panmec.core.theme.TextSecondary
import com.qesduka0.panmec.core.ui.HudFrame
import com.qesduka0.panmec.core.ui.ScreenBackground
import com.qesduka0.panmec.core.ui.SecondaryButton
import com.qesduka0.panmec.domain.model.BeatSpeed
import com.qesduka0.panmec.presentation.dialog.ConfirmDialog

@Composable
fun SettingsScreen(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory.default)
    val state by settingsViewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onTogglePreview = settingsViewModel::togglePreview,
        onSelectSpeed = settingsViewModel::selectSpeed,
        onToggleGlow = settingsViewModel::toggleGlow,
        onToggleStrict = settingsViewModel::toggleStrict,
        onRequestReset = settingsViewModel::requestReset,
        onConfirmReset = settingsViewModel::confirmReset,
        onCancelReset = settingsViewModel::cancelReset,
        onMenu = onMenu
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onTogglePreview: () -> Unit,
    onSelectSpeed: (BeatSpeed) -> Unit,
    onToggleGlow: () -> Unit,
    onToggleStrict: () -> Unit,
    onRequestReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onCancelReset: () -> Unit,
    onMenu: () -> Unit
) {
    val on = stringResource(R.string.state_on)
    val off = stringResource(R.string.state_off)

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(Color(0xF20A0014), Color(0xD9120026), Color(0xF20A0014))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))

            SettingRow(
                title = stringResource(R.string.setting_preview),
                hint = stringResource(R.string.setting_preview_hint),
                stateText = if (state.settings.previewLabels) on else off
            ) {
                Switch(
                    checked = state.settings.previewLabels,
                    onCheckedChange = { onTogglePreview() },
                    colors = relaySwitchColors()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            SettingRow(
                title = stringResource(R.string.setting_speed),
                hint = stringResource(R.string.setting_speed_hint),
                stateText = stringResource(speedLabel(state.settings.beatSpeed))
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BeatSpeed.entries.forEach { speed ->
                        SpeedChip(
                            label = stringResource(speedLabel(speed)),
                            selected = state.settings.beatSpeed == speed,
                            onClick = { onSelectSpeed(speed) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            SettingRow(
                title = stringResource(R.string.setting_glow),
                hint = stringResource(R.string.setting_glow_hint),
                stateText = if (state.settings.reduceGlow) on else off
            ) {
                Switch(
                    checked = state.settings.reduceGlow,
                    onCheckedChange = { onToggleGlow() },
                    colors = relaySwitchColors()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            SettingRow(
                title = stringResource(R.string.setting_strict),
                hint = stringResource(R.string.setting_strict_hint),
                stateText = if (state.settings.strictRelay) on else off
            ) {
                Switch(
                    checked = state.settings.strictRelay,
                    onCheckedChange = { onToggleStrict() },
                    colors = relaySwitchColors()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            SettingRow(
                title = stringResource(R.string.setting_reset),
                hint = stringResource(R.string.setting_reset_hint),
                stateText = stringResource(R.string.cta_reset)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_reset),
                    onClick = onRequestReset,
                    accent = AccentCrimson,
                    height = 48.dp,
                    modifier = Modifier.width(120.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                accent = AccentViolet,
                leadingImage = R.drawable.icon_home,
                leadingDescription = stringResource(R.string.cd_relay_hub),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (state.confirmReset) {
            ConfirmDialog(
                title = stringResource(R.string.confirm_reset_title),
                body = stringResource(R.string.confirm_reset_body),
                onConfirm = onConfirmReset,
                onCancel = onCancelReset
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    hint: String,
    stateText: String,
    control: @Composable () -> Unit
) {
    HudFrame(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .semantics { stateDescription = stateText },
        accent = AccentViolet.copy(alpha = 0.35f),
        bracket = AccentCyan,
        container = SurfaceCard.copy(alpha = 0.5f),
        corner = 14.dp,
        borderWidth = 1.dp,
        bracketArm = 10.dp,
        bracketAlpha = 0.5f,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            control()
        }
    }
}

@Composable
private fun SpeedChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = if (selected) AccentCyan else TextMuted
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AccentCyan.copy(alpha = 0.18f) else SurfaceAlt.copy(alpha = 0.4f))
            .border(BorderStroke(1.dp, accent.copy(alpha = 0.7f)), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = if (selected) AccentCyan else TextSecondary
        )
    }
}

@Composable
private fun relaySwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = AccentCyan,
    checkedTrackColor = AccentCyan.copy(alpha = 0.35f),
    checkedBorderColor = AccentCyan,
    uncheckedThumbColor = TextMuted,
    uncheckedTrackColor = SurfaceAlt,
    uncheckedBorderColor = TextMuted
)

private fun speedLabel(speed: BeatSpeed): Int = when (speed) {
    BeatSpeed.CALM -> R.string.speed_calm
    BeatSpeed.STANDARD -> R.string.speed_standard
    BeatSpeed.SWIFT -> R.string.speed_swift
}
