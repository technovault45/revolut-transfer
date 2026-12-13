package com.qesduka0.panmec.domain.repository

import com.qesduka0.panmec.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<GameSettings>
    fun update(settings: GameSettings)
}
