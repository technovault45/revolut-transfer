package com.qesduka0.panmec.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qesduka0.panmec.domain.model.BeatSpeed
import com.qesduka0.panmec.domain.model.GameSettings
import com.qesduka0.panmec.domain.repository.ProgressRepository
import com.qesduka0.panmec.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: GameSettings = GameSettings(),
    val confirmReset: Boolean = false,
    val cleared: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val state = MutableStateFlow(SettingsUiState(settingsRepository.settings.value))

    val uiState: StateFlow<SettingsUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                state.update { it.copy(settings = settings) }
            }
        }
    }

    fun togglePreview() {
        val current = state.value.settings
        settingsRepository.update(current.copy(previewLabels = !current.previewLabels))
    }

    fun selectSpeed(speed: BeatSpeed) {
        val current = state.value.settings
        if (current.beatSpeed == speed) return
        settingsRepository.update(current.copy(beatSpeed = speed))
    }

    fun toggleGlow() {
        val current = state.value.settings
        settingsRepository.update(current.copy(reduceGlow = !current.reduceGlow))
    }

    fun toggleStrict() {
        val current = state.value.settings
        settingsRepository.update(current.copy(strictRelay = !current.strictRelay))
    }

    fun requestReset() {
        state.update { it.copy(confirmReset = true) }
    }

    fun cancelReset() {
        state.update { it.copy(confirmReset = false) }
    }

    fun confirmReset() {
        progressRepository.reset()
        state.update { it.copy(confirmReset = false, cleared = true) }
    }
}
