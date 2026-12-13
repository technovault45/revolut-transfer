package com.qesduka0.panmec.data.repository

import com.qesduka0.panmec.data.local.RelayPreferences
import com.qesduka0.panmec.domain.model.BeatSpeed
import com.qesduka0.panmec.domain.model.GameSettings
import com.qesduka0.panmec.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val preferences: RelayPreferences
) : SettingsRepository {

    private val state = MutableStateFlow(read())

    override val settings: StateFlow<GameSettings> = state.asStateFlow()

    override fun update(settings: GameSettings) {
        preferences.writeBoolean(RelayPreferences.KEY_PREVIEW_LABELS, settings.previewLabels)
        preferences.writeInt(RelayPreferences.KEY_BEAT_SPEED, settings.beatSpeed.ordinal)
        preferences.writeBoolean(RelayPreferences.KEY_REDUCE_GLOW, settings.reduceGlow)
        preferences.writeBoolean(RelayPreferences.KEY_STRICT_RELAY, settings.strictRelay)
        state.value = settings
    }

    private fun read(): GameSettings {
        val speedOrdinal = preferences
            .readInt(RelayPreferences.KEY_BEAT_SPEED, BeatSpeed.STANDARD.ordinal)
            .coerceIn(0, BeatSpeed.entries.size - 1)
        return GameSettings(
            previewLabels = preferences.readBoolean(RelayPreferences.KEY_PREVIEW_LABELS, true),
            beatSpeed = BeatSpeed.entries[speedOrdinal],
            reduceGlow = preferences.readBoolean(RelayPreferences.KEY_REDUCE_GLOW, false),
            strictRelay = preferences.readBoolean(RelayPreferences.KEY_STRICT_RELAY, false)
        )
    }
}
