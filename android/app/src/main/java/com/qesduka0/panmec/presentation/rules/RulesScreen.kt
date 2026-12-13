package com.qesduka0.panmec.presentation.rules

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.qesduka0.panmec.core.theme.SurfaceCard
import com.qesduka0.panmec.core.theme.TextPrimary
import com.qesduka0.panmec.core.theme.TextSecondary
import com.qesduka0.panmec.core.ui.HudFrame
import com.qesduka0.panmec.core.ui.ScreenBackground
import com.qesduka0.panmec.core.ui.SecondaryButton
import com.qesduka0.panmec.core.ui.SectionCaption
import com.qesduka0.panmec.core.ui.StationArt

@Composable
fun RulesScreen(onMenu: () -> Unit) {
    val rulesViewModel: RulesViewModel = viewModel(factory = AppViewModelFactory.default)
    val state by rulesViewModel.uiState.collectAsStateWithLifecycle()
    RulesContent(state = state, onMenu = onMenu)
}

@Composable
private fun RulesContent(state: RulesUiState, onMenu: () -> Unit) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(Color(0xF2120026), Color(0xD90D1B2A), Color(0xF20A0014))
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
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))

            RuleCard(
                title = stringResource(R.string.rules_card_link_title),
                body = stringResource(R.string.rules_card_link_body)
            )
            Spacer(modifier = Modifier.height(10.dp))
            RuleCard(
                title = stringResource(R.string.rules_card_pass_title),
                body = if (state.strictRelay) {
                    stringResource(R.string.rules_card_pass_strict)
                } else {
                    stringResource(R.string.rules_card_pass_body)
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            RuleCard(
                title = stringResource(R.string.rules_card_twist_title),
                body = stringResource(R.string.rules_card_twist_body)
            )
            Spacer(modifier = Modifier.height(10.dp))

            HudFrame(
                modifier = Modifier.fillMaxWidth(),
                accent = AccentCyan.copy(alpha = 0.4f),
                bracket = AccentCyan,
                container = SurfaceCard.copy(alpha = 0.55f),
                corner = 14.dp,
                borderWidth = 1.dp,
                bracketArm = 12.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionCaption(text = stringResource(R.string.rules_legend_title))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        state.codes.forEach { code ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(StationArt.sprite(code)),
                                    contentDescription = stringResource(StationArt.word(code)),
                                    contentScale = ContentScale.Fit,
                                    colorFilter = ColorFilter.tint(StationArt.tint(code)),
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(StationArt.word(code)),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = StationArt.tint(code)
                                )
                            }
                        }
                    }
                }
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
    }
}

@Composable
private fun RuleCard(title: String, body: String) {
    HudFrame(
        modifier = Modifier.fillMaxWidth(),
        accent = AccentViolet.copy(alpha = 0.4f),
        bracket = AccentCyan,
        container = SurfaceCard.copy(alpha = 0.5f),
        corner = 14.dp,
        borderWidth = 1.dp,
        bracketArm = 12.dp,
        bracketAlpha = 0.6f,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionCaption(text = title, color = AccentCyan)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
    }
}
