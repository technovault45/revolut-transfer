package com.qesduka0.panmec.presentation.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qesduka0.panmec.domain.model.CODE_COUNT
import com.qesduka0.panmec.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RulesUiState(
    val codes: List<Int> = (0 until CODE_COUNT).toList(),
    val reduceGlow: Boolean = false,
    val strictRelay: Boolean = false
)

class RulesViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val state = MutableStateFlow(RulesUiState())

    val uiState: StateFlow<RulesUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                state.value = state.value.copy(
                    reduceGlow = settings.reduceGlow,
                    strictRelay = settings.strictRelay
                )
            }
        }
    }
}
