package com.qesduka0.panmec.presentation.menu

import com.qesduka0.panmec.domain.model.Verdict

data class MenuUiState(
    val bestScore: Int = 0,
    val highestLevel: Int = 1,
    val lifetimeDeliveries: Int = 0,
    val completedRuns: Int = 0,
    val lastVerdict: Verdict? = null,
    val lastScore: Int = 0,
    val reduceGlow: Boolean = false
)
