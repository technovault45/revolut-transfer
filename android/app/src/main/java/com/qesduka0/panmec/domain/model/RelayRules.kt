package com.qesduka0.panmec.domain.model

import kotlin.math.abs

object RelayRules {

    fun cellOf(panel: Int, index: Int): Int = panel * PANEL_SOCKETS + index

    fun panelOf(cell: Int): Int = cell / PANEL_SOCKETS

    fun indexOf(cell: Int): Int = cell % PANEL_SOCKETS

    fun legalTargets(board: RelayBoard, cell: Int, strict: Boolean): List<Int> {
        val panel = panelOf(cell)
        val index = indexOf(cell)
        val targets = ArrayList<Int>(3)
        if (index > 0) {
            val left = cellOf(panel, index - 1)
            if (board.tokens[left] < 0) targets.add(left)
        }
        if (index < PANEL_SOCKETS - 1) {
            val right = cellOf(panel, index + 1)
            if (board.tokens[right] < 0) targets.add(right)
        }
        if (!strict) {
            val mirror = cellOf(1 - panel, index)
            if (board.tokens[mirror] < 0) targets.add(mirror)
        }
        return targets
    }

    fun rotatedLabels(labels: List<Int>, passes: List<StagedPass>): List<Int> {
        if (passes.isEmpty()) return labels
        val next = labels.toMutableList()
        for (pass in passes) {
            if (pass.from > 0) {
                val left = cellOf(pass.panel, pass.from - 1)
                next[left] = (next[left] + 1) % CODE_COUNT
            }
            if (pass.from < PANEL_SOCKETS - 1) {
                val right = cellOf(pass.panel, pass.from + 1)
                next[right] = (next[right] + 1) % CODE_COUNT
            }
            val mirror = cellOf(1 - pass.panel, pass.from)
            next[mirror] = (next[mirror] + 1) % CODE_COUNT
        }
        return next
    }

    fun applyBeat(board: RelayBoard, passes: List<StagedPass>, skipRotation: Boolean): BeatApplication {
        val tokens = board.tokens.toMutableList()
        val locked = board.locked.toMutableList()
        for (pass in passes) {
            tokens[pass.toCell] = tokens[pass.fromCell]
            tokens[pass.fromCell] = EMPTY_TOKEN
            locked[pass.toCell] = locked[pass.fromCell]
            locked[pass.fromCell] = false
        }
        val labels = if (skipRotation) board.labels else rotatedLabels(board.labels, passes)
        val delivered = ArrayList<Int>(2)
        for (cell in 0 until CELL_COUNT) {
            if (tokens[cell] >= 0 && !locked[cell] && tokens[cell] == labels[cell]) {
                locked[cell] = true
                delivered.add(cell)
            }
        }
        return BeatApplication(RelayBoard(labels, tokens, locked), delivered)
    }

    fun passesFor(board: RelayBoard, panel: Int, strict: Boolean): List<StagedPass> {
        val result = ArrayList<StagedPass>(9)
        for (index in 0 until PANEL_SOCKETS) {
            val source = cellOf(panel, index)
            if (board.tokens[source] < 0 || board.locked[source]) continue
            for (target in legalTargets(board, source, strict)) {
                result.add(StagedPass(panel, index, panelOf(target), indexOf(target)))
            }
        }
        return result
    }

    fun distanceScore(board: RelayBoard, strict: Boolean): Int {
        var total = 0
        for (source in 0 until CELL_COUNT) {
            val code = board.tokens[source]
            if (code < 0 || board.locked[source]) continue
            val panel = panelOf(source)
            val index = indexOf(source)
            var best = Int.MAX_VALUE
            for (target in 0 until CELL_COUNT) {
                if (target != source && board.tokens[target] >= 0) continue
                val targetPanel = panelOf(target)
                if (strict && targetPanel != panel) continue
                val steps = abs(indexOf(target) - index) + if (targetPanel != panel) 1 else 0
                val turns = (code - board.labels[target] + CODE_COUNT) % CODE_COUNT
                val cost = steps + turns
                if (cost < best) best = cost
            }
            total += if (best == Int.MAX_VALUE) CODE_COUNT * 2 else best
        }
        return total
    }

    fun signature(board: RelayBoard): String {
        val builder = StringBuilder(CELL_COUNT * 2)
        for (cell in 0 until CELL_COUNT) {
            builder.append('0' + board.labels[cell])
            val token = board.tokens[cell]
            builder.append(
                when {
                    token < 0 -> '.'
                    board.locked[cell] -> 'A' + token
                    else -> 'a' + token
                }
            )
        }
        return builder.toString()
    }
}
