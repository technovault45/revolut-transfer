package com.qesduka0.panmec.domain.model

const val PANEL_SOCKETS = 5
const val PANEL_COUNT = 2
const val CELL_COUNT = PANEL_SOCKETS * PANEL_COUNT
const val CODE_COUNT = 5
const val EMPTY_TOKEN = -1

enum class PanelId(val slot: Int) {
    ALPHA(0),
    BETA(1)
}

enum class Verdict {
    LINK_COMPLETE,
    SIGNAL_LOST,
    OUT_OF_MOVES
}

enum class BeatSpeed(val millis: Int) {
    CALM(420),
    STANDARD(260),
    SWIFT(140)
}

enum class SocketVisual {
    EMPTY,
    HOLDING,
    SELECTED,
    LEGAL_TARGET,
    STAGED_SOURCE,
    STAGED_GHOST,
    LOCKED
}

data class RelayBoard(
    val labels: List<Int>,
    val tokens: List<Int>,
    val locked: List<Boolean>
) {
    val liveTokens: Int
        get() {
            var count = 0
            for (cell in 0 until CELL_COUNT) {
                if (tokens[cell] >= 0 && !locked[cell]) count++
            }
            return count
        }

    val lockedTokens: Int
        get() {
            var count = 0
            for (cell in 0 until CELL_COUNT) {
                if (locked[cell]) count++
            }
            return count
        }

    companion object {
        fun blank(): RelayBoard = RelayBoard(
            labels = List(CELL_COUNT) { 0 },
            tokens = List(CELL_COUNT) { EMPTY_TOKEN },
            locked = List(CELL_COUNT) { false }
        )
    }
}

data class StagedPass(
    val panel: Int,
    val from: Int,
    val toPanel: Int,
    val toIndex: Int
) {
    val fromCell: Int get() = panel * PANEL_SOCKETS + from
    val toCell: Int get() = toPanel * PANEL_SOCKETS + toIndex
}

data class BeatApplication(
    val board: RelayBoard,
    val delivered: List<Int>
)

data class BeatOutcome(
    val board: RelayBoard,
    val delivered: List<Int>,
    val scoreGained: Int,
    val synced: Boolean,
    val movesSpent: Int,
    val integrityLost: Boolean,
    val chargeGained: Int
)

data class LevelSpec(
    val level: Int,
    val tokens: Int,
    val codes: Int,
    val slack: Int
)

data class FallbackLayout(
    val board: RelayBoard,
    val budget: Int
)

data class GeneratedBoard(
    val board: RelayBoard,
    val budget: Int,
    val seed: Int,
    val solveMoves: Int,
    val fallback: Boolean
)

data class GameSettings(
    val previewLabels: Boolean = true,
    val beatSpeed: BeatSpeed = BeatSpeed.STANDARD,
    val reduceGlow: Boolean = false,
    val strictRelay: Boolean = false
)

data class RunResult(
    val verdict: Verdict,
    val score: Int,
    val locked: Int,
    val total: Int,
    val beats: Int,
    val level: Int
)

data class ProgressState(
    val bestScore: Int = 0,
    val highestLevel: Int = 1,
    val lifetimeDeliveries: Int = 0,
    val completedRuns: Int = 0,
    val lastVerdict: Verdict? = null,
    val lastScore: Int = 0
)
