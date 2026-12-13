package com.qesduka0.panmec.presentation.game.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qesduka0.panmec.core.theme.SurfaceCard
import com.qesduka0.panmec.core.ui.HudFrame
import com.qesduka0.panmec.domain.model.SocketVisual

data class SocketUi(
    val cell: Int,
    val labelCode: Int,
    val tokenCode: Int?,
    val ghostCode: Int?,
    val visual: SocketVisual,
    val description: String,
    val stateText: String
)

@Composable
fun RelayPanel(
    chip: String,
    accent: Color,
    sockets: List<SocketUi>,
    socketSize: Dp,
    gap: Dp,
    framePad: Dp,
    frameBorder: Dp,
    reduceGlow: Boolean,
    onSocketTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    HudFrame(
        modifier = modifier,
        accent = accent.copy(alpha = 0.6f),
        bracket = accent,
        container = SurfaceCard.copy(alpha = 0.6f),
        corner = 16.dp,
        borderWidth = frameBorder,
        bracketArm = 14.dp,
        contentPadding = PaddingValues(framePad)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = chip,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                letterSpacing = 4.sp,
                color = accent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                sockets.forEach { socket ->
                    Box {
                        SocketCell(
                            visual = socket.visual,
                            labelCode = socket.labelCode,
                            tokenCode = socket.tokenCode,
                            ghostCode = socket.ghostCode,
                            size = socketSize,
                            description = socket.description,
                            stateText = socket.stateText,
                            reduceGlow = reduceGlow,
                            onTap = { onSocketTap(socket.cell) }
                        )
                    }
                }
            }
        }
    }
}
