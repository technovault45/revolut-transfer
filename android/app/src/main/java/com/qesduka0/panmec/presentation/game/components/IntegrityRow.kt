package com.qesduka0.panmec.presentation.game.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qesduka0.panmec.core.theme.AccentCrimson
import com.qesduka0.panmec.core.theme.AccentMint
import com.qesduka0.panmec.core.theme.TextMuted
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IntegrityRow(
    label: String,
    intact: Int,
    total: Int,
    stateText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = stateText
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = TextMuted
        )
        for (slot in 0 until total) {
            IntegrityCell(filled = slot < intact)
        }
    }
}

@Composable
private fun IntegrityCell(filled: Boolean) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val path = Path()
        val radius = size.minDimension * 0.5f
        for (corner in 0 until 6) {
            val angle = Math.toRadians(60.0 * corner - 30.0)
            val x = size.width / 2f + radius * cos(angle).toFloat()
            val y = size.height / 2f + radius * sin(angle).toFloat()
            if (corner == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        if (filled) {
            drawPath(path = path, color = AccentMint)
        } else {
            drawPath(
                path = path,
                color = AccentCrimson.copy(alpha = 0.8f),
                style = Stroke(width = 1.5f * density)
            )
        }
    }
}
