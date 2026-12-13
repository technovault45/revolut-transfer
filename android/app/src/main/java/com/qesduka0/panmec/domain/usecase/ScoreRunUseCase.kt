package com.qesduka0.panmec.domain.usecase

import com.qesduka0.panmec.core.config.GameConfig
import com.qesduka0.panmec.domain.model.GameSettings
import com.qesduka0.panmec.domain.model.Verdict

class ScoreRunUseCase {

    operator fun invoke(
        baseScore: Int,
        remainingMoves: Int,
        unusedLocks: Int,
        verdict: Verdict,
        settings: GameSettings
    ): Int {
        var total = baseScore
        if (verdict == Verdict.LINK_COMPLETE) {
            total += remainingMoves * GameConfig.WIN_MOVE_BONUS
            total += unusedLocks * GameConfig.WIN_LOCK_BONUS
        }
        var multiplier = 1f
        if (!settings.previewLabels) multiplier *= GameConfig.BLIND_SCORE_MULT
        if (settings.strictRelay) multiplier *= GameConfig.STRICT_SCORE_MULT
        return (total * multiplier).toInt()
    }
}
