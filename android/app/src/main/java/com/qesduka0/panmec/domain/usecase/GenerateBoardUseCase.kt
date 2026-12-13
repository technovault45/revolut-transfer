package com.qesduka0.panmec.domain.usecase

import com.qesduka0.panmec.domain.model.CELL_COUNT
import com.qesduka0.panmec.domain.model.CODE_COUNT
import com.qesduka0.panmec.domain.model.EMPTY_TOKEN
import com.qesduka0.panmec.domain.model.GeneratedBoard
import com.qesduka0.panmec.domain.model.LevelSpec
import com.qesduka0.panmec.domain.model.PANEL_SOCKETS
import com.qesduka0.panmec.domain.model.RelayBoard
import com.qesduka0.panmec.domain.model.RelayRules
import com.qesduka0.panmec.domain.repository.LevelRepository
import kotlin.random.Random

class GenerateBoardUseCase(private val levels: LevelRepository) {

    operator fun invoke(level: Int, attempt: Int, strict: Boolean): GeneratedBoard {
        val spec = levels.specFor(level)
        val seed = spec.level * SEED_PRIME_A xor (attempt * SEED_PRIME_B)
        val searchLimit = spec.tokens * SEARCH_FACTOR + SEARCH_BASE
        for (round in 0 until LAYOUT_ATTEMPTS) {
            val random = Random(seed + round * ROUND_STEP)
            val board = layout(random, spec) ?: continue
            val cost = solve(board, strict, searchLimit)
            if (cost > 0) {
                val bonus = if (strict) STRICT_BUDGET_BONUS else 0
                return GeneratedBoard(board, cost + spec.slack + bonus, seed, cost, false)
            }
        }
        val fallback = levels.fallbackFor(spec.level)
        val bonus = if (strict) STRICT_BUDGET_BONUS else 0
        return GeneratedBoard(fallback.board, fallback.budget + bonus, seed, fallback.budget, true)
    }

    private fun layout(random: Random, spec: LevelSpec): RelayBoard? {
        val labels = MutableList(CELL_COUNT) { random.nextInt(CODE_COUNT) }
        val tokens = MutableList(CELL_COUNT) { EMPTY_TOKEN }
        val order = (0 until CELL_COUNT).shuffled(random)
        var placed = 0
        var alpha = 0
        var beta = 0
        for (cell in order) {
            if (placed == spec.tokens) break
            val options = (0 until spec.codes).filter { it != labels[cell] }
            if (options.isEmpty()) continue
            tokens[cell] = options[random.nextInt(options.size)]
            if (cell < PANEL_SOCKETS) alpha++ else beta++
            placed++
        }
        if (placed < spec.tokens) return null
        if (spec.tokens >= 2 && (alpha == 0 || beta == 0)) return null
        return RelayBoard(labels, tokens, List(CELL_COUNT) { false })
    }

    private fun solve(start: RelayBoard, strict: Boolean, limit: Int): Int {
        val buckets = Array(HEURISTIC_SLOTS) { ArrayList<SearchNode>() }
        val seen = HashSet<String>()
        seen.add(RelayRules.signature(start))
        buckets[slotFor(start, strict)].add(SearchNode(start, 0))
        var expanded = 0
        while (expanded < NODE_CAP) {
            var slot = -1
            for (candidate in buckets.indices) {
                if (buckets[candidate].isNotEmpty()) {
                    slot = candidate
                    break
                }
            }
            if (slot < 0) return -1
            val bucket = buckets[slot]
            val node = bucket.removeAt(bucket.size - 1)
            if (node.board.liveTokens == 0) return node.cost
            expanded++
            if (node.cost >= limit) continue
            for (step in successors(node.board, strict)) {
                val key = RelayRules.signature(step.board)
                if (!seen.add(key)) continue
                buckets[slotFor(step.board, strict)].add(SearchNode(step.board, node.cost + step.cost))
            }
        }
        return -1
    }

    private fun slotFor(board: RelayBoard, strict: Boolean): Int {
        val raw = RelayRules.distanceScore(board, strict) + board.liveTokens
        return raw.coerceIn(0, HEURISTIC_SLOTS - 1)
    }

    private fun successors(board: RelayBoard, strict: Boolean): List<SearchNode> {
        val alpha = RelayRules.passesFor(board, 0, strict)
        val beta = RelayRules.passesFor(board, 1, strict)
        val result = ArrayList<SearchNode>(alpha.size + beta.size + alpha.size * beta.size)
        for (pass in alpha) {
            result.add(SearchNode(RelayRules.applyBeat(board, listOf(pass), false).board, 1))
        }
        for (pass in beta) {
            result.add(SearchNode(RelayRules.applyBeat(board, listOf(pass), false).board, 1))
        }
        for (first in alpha) {
            for (second in beta) {
                if (first.toCell == second.toCell) continue
                result.add(SearchNode(RelayRules.applyBeat(board, listOf(first, second), false).board, 2))
            }
        }
        return result
    }

    private data class SearchNode(val board: RelayBoard, val cost: Int)

    private companion object {
        const val SEED_PRIME_A = 7919
        const val SEED_PRIME_B = 104729
        const val ROUND_STEP = 31
        const val LAYOUT_ATTEMPTS = 20
        const val NODE_CAP = 6000
        const val HEURISTIC_SLOTS = 96
        const val SEARCH_FACTOR = 6
        const val SEARCH_BASE = 8
        const val STRICT_BUDGET_BONUS = 4
    }
}
