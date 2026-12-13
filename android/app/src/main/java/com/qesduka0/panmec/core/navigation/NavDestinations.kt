package com.qesduka0.panmec.core.navigation

import com.qesduka0.panmec.domain.model.Verdict

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Rules : Screen

    data object Settings : Screen

    data class Game(val level: Int, val attempt: Int) : Screen

    data class GameOver(
        val verdict: Verdict,
        val score: Int,
        val locked: Int,
        val total: Int,
        val beats: Int,
        val level: Int,
        val newBest: Boolean
    ) : Screen
}
