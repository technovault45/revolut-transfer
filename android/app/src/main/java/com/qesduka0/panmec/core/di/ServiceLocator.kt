package com.qesduka0.panmec.core.di

import android.content.Context
import com.qesduka0.panmec.data.local.RelayPreferences
import com.qesduka0.panmec.data.repository.LevelRepositoryImpl
import com.qesduka0.panmec.data.repository.ProgressRepositoryImpl
import com.qesduka0.panmec.data.repository.SettingsRepositoryImpl
import com.qesduka0.panmec.domain.repository.LevelRepository
import com.qesduka0.panmec.domain.repository.ProgressRepository
import com.qesduka0.panmec.domain.repository.SettingsRepository
import com.qesduka0.panmec.domain.usecase.GenerateBoardUseCase
import com.qesduka0.panmec.domain.usecase.ResolveBeatUseCase
import com.qesduka0.panmec.domain.usecase.ScoreRunUseCase

object ServiceLocator {

    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    private val preferences: RelayPreferences by lazy {
        RelayPreferences(checkNotNull(appContext))
    }

    val progressRepository: ProgressRepository by lazy { ProgressRepositoryImpl(preferences) }

    val settingsRepository: SettingsRepository by lazy { SettingsRepositoryImpl(preferences) }

    val levelRepository: LevelRepository by lazy { LevelRepositoryImpl() }

    val generateBoard: GenerateBoardUseCase by lazy { GenerateBoardUseCase(levelRepository) }

    val resolveBeat: ResolveBeatUseCase by lazy { ResolveBeatUseCase() }

    val scoreRun: ScoreRunUseCase by lazy { ScoreRunUseCase() }
}
