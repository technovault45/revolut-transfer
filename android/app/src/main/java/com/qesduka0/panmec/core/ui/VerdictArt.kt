package com.qesduka0.panmec.core.ui

import androidx.compose.ui.graphics.Color
import com.qesduka0.panmec.R
import com.qesduka0.panmec.core.theme.AccentAmber
import com.qesduka0.panmec.core.theme.AccentCrimson
import com.qesduka0.panmec.core.theme.AccentMint
import com.qesduka0.panmec.domain.model.Verdict

object VerdictArt {

    fun text(verdict: Verdict): Int = when (verdict) {
        Verdict.LINK_COMPLETE -> R.string.verdict_complete
        Verdict.SIGNAL_LOST -> R.string.verdict_lost
        Verdict.OUT_OF_MOVES -> R.string.verdict_moves
    }

    fun color(verdict: Verdict): Color = when (verdict) {
        Verdict.LINK_COMPLETE -> AccentMint
        Verdict.SIGNAL_LOST -> AccentCrimson
        Verdict.OUT_OF_MOVES -> AccentAmber
    }
}
