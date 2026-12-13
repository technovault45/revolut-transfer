package com.qesduka0.panmec.core.ui

import androidx.compose.ui.graphics.Color
import com.qesduka0.panmec.R
import com.qesduka0.panmec.core.theme.StationTints
import com.qesduka0.panmec.domain.model.CODE_COUNT

object StationArt {

    fun sprite(code: Int): Int = when (code.mod(CODE_COUNT)) {
        0 -> R.drawable.sprite_1
        1 -> R.drawable.sprite_2
        2 -> R.drawable.sprite_3
        3 -> R.drawable.sprite_4
        else -> R.drawable.sprite_5
    }

    fun word(code: Int): Int = when (code.mod(CODE_COUNT)) {
        0 -> R.string.code_vector
        1 -> R.string.code_prism
        2 -> R.string.code_helix
        3 -> R.string.code_quanta
        else -> R.string.code_nexus
    }

    fun tint(code: Int): Color = StationTints[code.mod(CODE_COUNT)]
}
