package com.qesduka0.panmec.presentation.gameover

import androidx.lifecycle.ViewModel
import com.qesduka0.panmec.domain.model.ProgressState
import com.qesduka0.panmec.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.StateFlow

class GameOverViewModel(
    progressRepository: ProgressRepository
) : ViewModel() {

    val progress: StateFlow<ProgressState> = progressRepository.progress
}
