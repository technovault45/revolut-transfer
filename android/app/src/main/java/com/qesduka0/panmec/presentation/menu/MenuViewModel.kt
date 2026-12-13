package com.qesduka0.panmec.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qesduka0.panmec.domain.repository.ProgressRepository
import com.qesduka0.panmec.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val state = MutableStateFlow(MenuUiState())

    val uiState: StateFlow<MenuUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                progressRepository.progress,
                settingsRepository.settings
            ) { progress, settings ->
                MenuUiState(
                    bestScore = progress.bestScore,
                    highestLevel = progress.highestLevel,
                    lifetimeDeliveries = progress.lifetimeDeliveries,
                    completedRuns = progress.completedRuns,
                    lastVerdict = progress.lastVerdict,
                    lastScore = progress.lastScore,
                    reduceGlow = settings.reduceGlow
                )
            }.collect { merged ->
                state.value = merged
            }
        }
    }
}
