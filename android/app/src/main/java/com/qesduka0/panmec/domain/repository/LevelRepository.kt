package com.qesduka0.panmec.domain.repository

import com.qesduka0.panmec.domain.model.FallbackLayout
import com.qesduka0.panmec.domain.model.LevelSpec

interface LevelRepository {
    fun specFor(level: Int): LevelSpec
    fun fallbackFor(level: Int): FallbackLayout
}
