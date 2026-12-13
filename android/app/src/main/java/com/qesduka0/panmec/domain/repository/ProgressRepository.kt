package com.qesduka0.panmec.domain.repository

import com.qesduka0.panmec.domain.model.ProgressState
import com.qesduka0.panmec.domain.model.RunResult
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<ProgressState>
    fun saveRun(result: RunResult): Boolean
    fun reset()
}
