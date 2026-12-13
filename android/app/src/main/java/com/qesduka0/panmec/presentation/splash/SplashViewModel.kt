package com.qesduka0.panmec.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qesduka0.panmec.core.config.GameConfig
import com.qesduka0.panmec.domain.repository.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SplashViewModel(settingsRepository: SettingsRepository) : ViewModel() {

    private val done = MutableStateFlow(false)

    val finished: StateFlow<Boolean> = done.asStateFlow()

    val reduceGlow: Boolean = settingsRepository.settings.value.reduceGlow

    init {
        viewModelScope.launch {
            delay(GameConfig.LOADER_DURATION_MS)
            done.value = true
        }
    }
}
