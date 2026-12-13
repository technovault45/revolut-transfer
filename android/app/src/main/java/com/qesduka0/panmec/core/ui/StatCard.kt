package com.qesduka0.panmec.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qesduka0.panmec.core.theme.SurfaceAlt
import com.qesduka0.panmec.core.theme.TextSecondary

@Composable
fun StatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    pips: Int? = null,
    pipsMax: Int = 3
) {
    if (value == ZERO) return
    HudFrame(
        modifier = modifier,
        accent = accent.copy(alpha = 0.45f),
        bracket = accent,
        container = SurfaceAlt.copy(alpha = 0.55f),
        corner = 14.dp,
        borderWidth = 1.dp,
        bracketArm = 10.dp,
        bracketAlpha = 0.7f,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            if (pips != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (slot in 0 until pipsMax) {
                        DiamondPip(filled = slot < pips, accent = accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiamondPip(filled: Boolean, accent: Color) {
    Canvas(modifier = Modifier.size(10.dp)) {
        val path = Path().apply {
            moveTo(size.width / 2f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(size.width / 2f, size.height)
            lineTo(0f, size.height / 2f)
            close()
        }
        if (filled) {
            drawPath(path = path, color = accent)
        } else {
            drawPath(path = path, color = accent.copy(alpha = 0.35f), style = Stroke(width = 1.5f * density))
        }
    }
}

private const val ZERO = "0"
