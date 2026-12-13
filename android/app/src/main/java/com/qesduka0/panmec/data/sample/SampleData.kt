package com.qesduka0.panmec.data.sample

import com.qesduka0.panmec.domain.model.CELL_COUNT
import com.qesduka0.panmec.domain.model.CODE_COUNT
import com.qesduka0.panmec.domain.model.EMPTY_TOKEN
import com.qesduka0.panmec.domain.model.FallbackLayout
import com.qesduka0.panmec.domain.model.LevelSpec
import com.qesduka0.panmec.domain.model.RelayBoard
import com.qesduka0.panmec.domain.model.RelayRules

object SampleData {

    val levelTable: List<LevelSpec> = listOf(
        LevelSpec(level = 1, tokens = 3, codes = 3, slack = 6),
        LevelSpec(level = 2, tokens = 4, codes = 3, slack = 5),
        LevelSpec(level = 3, tokens = 4, codes = 4, slack = 5),
        LevelSpec(level = 4, tokens = 5, codes = 4, slack = 4),
        LevelSpec(level = 5, tokens = 6, codes = 5, slack = 4)
    )

    private val safeRoutes: List<Pair<Int, Int>> = listOf(
        RelayRules.cellOf(0, 0) to RelayRules.cellOf(0, 1),
        RelayRules.cellOf(0, 3) to RelayRules.cellOf(0, 4),
        RelayRules.cellOf(1, 0) to RelayRules.cellOf(1, 1),
        RelayRules.cellOf(1, 3) to RelayRules.cellOf(1, 4)
    )

    fun specFor(level: Int): LevelSpec {
        val table = levelTable
        if (level <= table.size) return table[level - 1]
        val last = table.last()
        return last.copy(level = level, slack = 3)
    }

    fun fallbackFor(level: Int): FallbackLayout {
        val routes = safeRoutes.take(if (level <= 1) 3 else 4)
        val labels = MutableList(CELL_COUNT) { (it + level) % CODE_COUNT }
        val tokens = MutableList(CELL_COUNT) { EMPTY_TOKEN }
        routes.forEachIndexed { slot, route ->
            val code = (level + slot) % CODE_COUNT
            tokens[route.first] = code
            labels[route.second] = (code + CODE_COUNT - 1) % CODE_COUNT
            if (labels[route.first] == code) {
                labels[route.first] = (code + 2) % CODE_COUNT
            }
        }
        val board = RelayBoard(labels, tokens, List(CELL_COUNT) { false })
        return FallbackLayout(board, routes.size + specFor(level).slack)
    }
}
