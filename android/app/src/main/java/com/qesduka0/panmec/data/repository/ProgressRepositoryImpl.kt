package com.qesduka0.panmec.data.repository

import com.qesduka0.panmec.core.config.GameConfig
import com.qesduka0.panmec.data.local.RelayPreferences
import com.qesduka0.panmec.domain.model.ProgressState
import com.qesduka0.panmec.domain.model.RunResult
import com.qesduka0.panmec.domain.model.Verdict
import com.qesduka0.panmec.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(
    private val preferences: RelayPreferences
) : ProgressRepository {

    private val state = MutableStateFlow(read())

    override val progress: StateFlow<ProgressState> = state.asStateFlow()

    override fun saveRun(result: RunResult): Boolean {
        val current = state.value
        val newBest = result.score > current.bestScore
        val best = if (newBest) result.score else current.bestScore
        val unlocked = if (result.verdict == Verdict.LINK_COMPLETE) {
            maxOf(current.highestLevel, result.level + 1)
        } else {
            current.highestLevel
        }
        val deliveries = current.lifetimeDeliveries + result.locked
        val runs = current.completedRuns + 1
        preferences.writeInt(RelayPreferences.KEY_BEST_SCORE, best)
        preferences.writeInt(RelayPreferences.KEY_HIGHEST_LEVEL, unlocked)
        preferences.writeInt(RelayPreferences.KEY_LIFETIME_DELIVERIES, deliveries)
        preferences.writeInt(RelayPreferences.KEY_COMPLETED_RUNS, runs)
        preferences.writeString(RelayPreferences.KEY_LAST_VERDICT, result.verdict.name)
        preferences.writeInt(RelayPreferences.KEY_LAST_SCORE, result.score)
        state.value = ProgressState(
            bestScore = best,
            highestLevel = unlocked,
            lifetimeDeliveries = deliveries,
            completedRuns = runs,
            lastVerdict = result.verdict,
            lastScore = result.score
        )
        return newBest
    }

    override fun reset() {
        preferences.clearProgress()
        state.value = ProgressState()
    }

    private fun read(): ProgressState {
        val storedVerdict = preferences.readString(RelayPreferences.KEY_LAST_VERDICT)
        return ProgressState(
            bestScore = preferences.readInt(RelayPreferences.KEY_BEST_SCORE, 0),
            highestLevel = preferences.readInt(RelayPreferences.KEY_HIGHEST_LEVEL, 1)
                .coerceIn(1, GameConfig.MAX_LEVEL),
            lifetimeDeliveries = preferences.readInt(RelayPreferences.KEY_LIFETIME_DELIVERIES, 0),
            completedRuns = preferences.readInt(RelayPreferences.KEY_COMPLETED_RUNS, 0),
            lastVerdict = Verdict.entries.firstOrNull { it.name == storedVerdict },
            lastScore = preferences.readInt(RelayPreferences.KEY_LAST_SCORE, 0)
        )
    }
}
