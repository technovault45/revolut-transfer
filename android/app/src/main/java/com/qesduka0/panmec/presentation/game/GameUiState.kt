package com.qesduka0.panmec.presentation.game

import com.qesduka0.panmec.core.config.GameConfig
import com.qesduka0.panmec.domain.model.CELL_COUNT
import com.qesduka0.panmec.domain.model.GameSettings
import com.qesduka0.panmec.domain.model.RelayBoard
import com.qesduka0.panmec.domain.model.RunResult
import com.qesduka0.panmec.domain.model.StagedPass

data class GameUiState(
    val loading: Boolean = true,
    val board: RelayBoard = RelayBoard.blank(),
    val nextLabels: List<Int> = List(CELL_COUNT) { 0 },
    val selected: Int? = null,
    val legalTargets: Set<Int> = emptySet(),
    val staged: List<StagedPass> = emptyList(),
    val level: Int = 1,
    val beat: Int = 1,
    val moves: Int = 0,
    val score: Int = 0,
    val integrity: Int = GameConfig.MAX_INTEGRITY,
    val charge: Int = 0,
    val phaseLockArmed: Boolean = false,
    val resolving: Boolean = false,
    val paused: Boolean = false,
    val totalTokens: Int = 0,
    val lockedTokens: Int = 0,
    val syncFlash: Boolean = false,
    val desyncFlash: Boolean = false,
    val blockedCell: Int? = null,
    val seed: Int = 0,
    val settings: GameSettings = GameSettings()
) {
    val changedCells: Set<Int>
        get() {
            val changed = HashSet<Int>()
            for (cell in 0 until CELL_COUNT) {
                if (nextLabels.size == CELL_COUNT && board.labels[cell] != nextLabels[cell]) {
                    changed.add(cell)
                }
            }
            return changed
        }

    val stagedTargets: Set<Int>
        get() = staged.map { it.toCell }.toSet()

    val stagedSources: Set<Int>
        get() = staged.map { it.fromCell }.toSet()

    val canCommit: Boolean
        get() = !loading && !resolving && !paused

    val canClear: Boolean
        get() = staged.isNotEmpty() && !resolving && !paused

    val canPhaseLock: Boolean
        get() = charge >= GameConfig.MAX_CHARGE && !resolving && !paused
}

sealed interface GameEvent {
    data class Finished(val result: RunResult, val newBest: Boolean) : GameEvent
}
