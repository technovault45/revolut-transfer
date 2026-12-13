package com.qesduka0.panmec.presentation.app

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qesduka0.panmec.core.di.AppViewModelFactory
import com.qesduka0.panmec.core.navigation.Screen
import com.qesduka0.panmec.core.theme.BgBase
import com.qesduka0.panmec.presentation.game.GameScreen
import com.qesduka0.panmec.presentation.gameover.GameOverScreen
import com.qesduka0.panmec.presentation.menu.MenuScreen
import com.qesduka0.panmec.presentation.rules.RulesScreen
import com.qesduka0.panmec.presentation.settings.SettingsScreen
import com.qesduka0.panmec.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory.default)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = screen !is Screen.Splash) {
        if (!appViewModel.back()) {
            (context as? ComponentActivity)?.finish()
        }
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(300)) },
        modifier = Modifier.fillMaxSize().background(BgBase),
        label = "appRoot"
    ) { target ->
        when (target) {
            Screen.Splash -> SplashScreen(
                onFinished = { appViewModel.replace(Screen.Menu) }
            )

            Screen.Menu -> MenuScreen(
                onPlay = { level -> appViewModel.startGame(level, fromMenu = true) },
                onRules = { appViewModel.push(Screen.Rules) },
                onSettings = { appViewModel.push(Screen.Settings) }
            )

            Screen.Rules -> RulesScreen(onMenu = { appViewModel.back() })

            Screen.Settings -> SettingsScreen(onMenu = { appViewModel.back() })

            is Screen.Game -> GameScreen(
                level = target.level,
                attempt = target.attempt,
                onGameOver = { result, newBest ->
                    appViewModel.replace(
                        Screen.GameOver(
                            verdict = result.verdict,
                            score = result.score,
                            locked = result.locked,
                            total = result.total,
                            beats = result.beats,
                            level = result.level,
                            newBest = newBest
                        )
                    )
                },
                onMenu = { appViewModel.toMenu() }
            )

            is Screen.GameOver -> GameOverScreen(
                result = target,
                onPlayAgain = { level -> appViewModel.startGame(level, fromMenu = false) },
                onMenu = { appViewModel.toMenu() }
            )
        }
    }
}
