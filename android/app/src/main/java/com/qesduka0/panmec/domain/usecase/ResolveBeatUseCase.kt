package com.qesduka0.panmec.domain.usecase

import com.qesduka0.panmec.core.config.GameConfig
import com.qesduka0.panmec.domain.model.BeatOutcome
import com.qesduka0.panmec.domain.model.RelayBoard
import com.qesduka0.panmec.domain.model.RelayRules
import com.qesduka0.panmec.domain.model.StagedPass

class ResolveBeatUseCase {

    operator fun invoke(
        board: RelayBoard,
        passes: List<StagedPass>,
        phaseLocked: Boolean,
        level: Int
    ): BeatOutcome {
        val application = RelayRules.applyBeat(board, passes, phaseLocked)
        val delivered = application.delivered
        val onAlpha = delivered.any { RelayRules.panelOf(it) == 0 }
        val onBeta = delivered.any { RelayRules.panelOf(it) == 1 }
        val synced = onAlpha && onBeta
        val perToken = GameConfig.DELIVERY_SCORE * level
        val base = delivered.size * perToken
        val gained = if (synced) base * 2 else base
        return BeatOutcome(
            board = application.board,
            delivered = delivered,
            scoreGained = gained,
            synced = synced,
            movesSpent = passes.size,
            integrityLost = passes.isEmpty(),
            chargeGained = delivered.size
        )
    }
}
