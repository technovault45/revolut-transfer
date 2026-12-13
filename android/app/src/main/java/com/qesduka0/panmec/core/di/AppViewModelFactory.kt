package com.qesduka0.panmec.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.qesduka0.panmec.presentation.app.AppViewModel
import com.qesduka0.panmec.presentation.game.GameViewModel
import com.qesduka0.panmec.presentation.gameover.GameOverViewModel
import com.qesduka0.panmec.presentation.menu.MenuViewModel
import com.qesduka0.panmec.presentation.rules.RulesViewModel
import com.qesduka0.panmec.presentation.settings.SettingsViewModel
import com.qesduka0.panmec.presentation.splash.SplashViewModel

object AppViewModelFactory {

    val default: ViewModelProvider.Factory = viewModelFactory {
        initializer { AppViewModel() }
        initializer { SplashViewModel(ServiceLocator.settingsRepository) }
        initializer {
            MenuViewModel(
                ServiceLocator.progressRepository,
                ServiceLocator.settingsRepository
            )
        }
        initializer { GameOverViewModel(ServiceLocator.progressRepository) }
        initializer { RulesViewModel(ServiceLocator.settingsRepository) }
        initializer {
            SettingsViewModel(
                ServiceLocator.settingsRepository,
                ServiceLocator.progressRepository
            )
        }
    }

    fun game(level: Int, attempt: Int): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            GameViewModel(
                level = level,
                attempt = attempt,
                generateBoard = ServiceLocator.generateBoard,
                resolveBeat = ServiceLocator.resolveBeat,
                scoreRun = ServiceLocator.scoreRun,
                progressRepository = ServiceLocator.progressRepository,
                settingsRepository = ServiceLocator.settingsRepository
            )
        }
    }
}
