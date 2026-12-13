package com.qesduka0.panmec.data.repository

import com.qesduka0.panmec.data.sample.SampleData
import com.qesduka0.panmec.domain.model.FallbackLayout
import com.qesduka0.panmec.domain.model.LevelSpec
import com.qesduka0.panmec.domain.repository.LevelRepository

class LevelRepositoryImpl : LevelRepository {
    override fun specFor(level: Int): LevelSpec = SampleData.specFor(level)
    override fun fallbackFor(level: Int): FallbackLayout = SampleData.fallbackFor(level)
}
