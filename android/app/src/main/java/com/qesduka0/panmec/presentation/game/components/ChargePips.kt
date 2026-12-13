package com.qesduka0.panmec.presentation.game.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.qesduka0.panmec.core.theme.AccentViolet

@Composable
fun ChargePips(
    charge: Int,
    max: Int,
    stateText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics { stateDescription = stateText },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (slot in 0 until max) {
            Canvas(modifier = Modifier.size(10.dp)) {
                val path = Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(0f, size.height / 2f)
                    close()
                }
                if (slot < charge) {
                    drawPath(path = path, color = AccentViolet)
                } else {
                    drawPath(
                        path = path,
                        color = AccentViolet.copy(alpha = 0.35f),
                        style = Stroke(width = 1.5f * density)
                    )
                }
            }
        }
    }
}
