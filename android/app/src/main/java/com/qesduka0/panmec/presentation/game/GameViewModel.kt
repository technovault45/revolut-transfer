package com.qesduka0.panmec.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qesduka0.panmec.core.config.GameConfig
import com.qesduka0.panmec.domain.model.RelayRules
import com.qesduka0.panmec.domain.model.RunResult
import com.qesduka0.panmec.domain.model.StagedPass
import com.qesduka0.panmec.domain.model.Verdict
import com.qesduka0.panmec.domain.repository.ProgressRepository
import com.qesduka0.panmec.domain.repository.SettingsRepository
import com.qesduka0.panmec.domain.usecase.GenerateBoardUseCase
import com.qesduka0.panmec.domain.usecase.ResolveBeatUseCase
import com.qesduka0.panmec.domain.usecase.ScoreRunUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(
    private val level: Int,
    private val attempt: Int,
    private val generateBoard: GenerateBoardUseCase,
    private val resolveBeat: ResolveBeatUseCase,
    private val scoreRun: ScoreRunUseCase,
    private val progressRepository: ProgressRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val state = MutableStateFlow(
        GameUiState(level = level, settings = settingsRepository.settings.value)
    )

    val uiState: StateFlow<GameUiState> = state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)

    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private var deliveryProgress = 0
    private var finished = false
    private var beatJob: Job? = null

    init {
        viewModelScope.launch {
            val strict = state.value.settings.strictRelay
            val generated = withContext(Dispatchers.Default) {
                generateBoard(level, attempt, strict)
            }
            state.update { current ->
                current.copy(
                    loading = false,
                    board = generated.board,
                    nextLabels = generated.board.labels,
                    moves = generated.budget,
                    totalTokens = generated.board.liveTokens,
                    seed = generated.seed
                )
            }
        }
    }

    fun onSocketTap(cell: Int) {
        val current = state.value
        if (current.loading || current.resolving || current.paused) return
        val strict = current.settings.strictRelay
        val selected = current.selected
        if (selected == cell) {
            state.update { it.copy(selected = null, legalTargets = emptySet(), blockedCell = null) }
            return
        }
        if (selected != null && current.legalTargets.contains(cell)) {
            stage(selected, cell)
            return
        }
        val token = current.board.tokens[cell]
        if (token >= 0 && !current.board.locked[cell]) {
            val blockedTargets = current.staged
                .filter { it.fromCell != cell }
                .map { it.toCell }
                .toSet()
            val targets = RelayRules.legalTargets(current.board, cell, strict)
                .filterNot { blockedTargets.contains(it) }
                .toSet()
            state.update { it.copy(selected = cell, legalTargets = targets, blockedCell = null) }
            return
        }
        state.update { it.copy(blockedCell = cell, selected = null, legalTargets = emptySet()) }
    }

    private fun stage(source: Int, target: Int) {
        val current = state.value
        val pass = StagedPass(
            panel = RelayRules.panelOf(source),
            from = RelayRules.indexOf(source),
            toPanel = RelayRules.panelOf(target),
            toIndex = RelayRules.indexOf(target)
        )
        val kept = current.staged.filter { it.panel != pass.panel }
        if (kept.size + 1 > current.moves) {
            state.update { it.copy(blockedCell = target, selected = null, legalTargets = emptySet()) }
            return
        }
        val staged = kept + pass
        state.update {
            it.copy(
                staged = staged,
                nextLabels = RelayRules.rotatedLabels(it.board.labels, staged),
                selected = null,
                legalTargets = emptySet(),
                blockedCell = null
            )
        }
    }

    fun onClear() {
        val current = state.value
        if (!current.canClear) return
        state.update {
            it.copy(
                staged = emptyList(),
                nextLabels = it.board.labels,
                selected = null,
                legalTargets = emptySet(),
                blockedCell = null
            )
        }
    }

    fun onPhaseLock() {
        val current = state.value
        if (!current.canPhaseLock) return
        state.update { it.copy(phaseLockArmed = !it.phaseLockArmed) }
    }

    fun onCommit() {
        val current = state.value
        if (!current.canCommit || finished) return
        if (beatJob?.isActive == true) return
        beatJob = viewModelScope.launch {
            val snapshot = state.value
            val passes = snapshot.staged
            val locked = snapshot.phaseLockArmed
            state.update { it.copy(resolving = true, selected = null, legalTargets = emptySet(), blockedCell = null) }
            delay(snapshot.settings.beatSpeed.millis.toLong())
            val outcome = resolveBeat(snapshot.board, passes, locked, level)
            deliveryProgress += outcome.chargeGained
            if (locked) deliveryProgress = 0
            val charge = (deliveryProgress / GameConfig.DELIVERIES_PER_CHARGE)
                .coerceAtMost(GameConfig.MAX_CHARGE)
            val integrity = if (outcome.integrityLost) snapshot.integrity - 1 else snapshot.integrity
            var moves = snapshot.moves - outcome.movesSpent
            if (outcome.synced) moves += GameConfig.SYNC_MOVE_REFUND
            state.update {
                it.copy(
                    board = outcome.board,
                    nextLabels = outcome.board.labels,
                    staged = emptyList(),
                    beat = it.beat + 1,
                    moves = moves.coerceAtLeast(0),
                    score = it.score + outcome.scoreGained,
                    integrity = integrity.coerceAtLeast(0),
                    charge = charge,
                    phaseLockArmed = false,
                    lockedTokens = outcome.board.lockedTokens,
                    syncFlash = outcome.synced,
                    desyncFlash = outcome.integrityLost
                )
            }
            delay(GameConfig.RESOLVE_TAIL_MS)
            state.update { it.copy(resolving = false, syncFlash = false, desyncFlash = false) }
            evaluate()
        }
    }

    private suspend fun evaluate() {
        val current = state.value
        when {
            current.board.liveTokens == 0 -> {
                delay(GameConfig.WIN_SWEEP_MS)
                finish(Verdict.LINK_COMPLETE)
            }

            current.integrity <= 0 -> finish(Verdict.SIGNAL_LOST)
            current.moves <= 0 -> finish(Verdict.OUT_OF_MOVES)
        }
    }

    private suspend fun finish(verdict: Verdict) {
        if (finished) return
        finished = true
        val current = state.value
        val unusedLocks = if (current.charge >= GameConfig.MAX_CHARGE) 1 else 0
        val total = scoreRun(
            baseScore = current.score,
            remainingMoves = current.moves,
            unusedLocks = unusedLocks,
            verdict = verdict,
            settings = current.settings
        )
        val result = RunResult(
            verdict = verdict,
            score = total,
            locked = current.board.lockedTokens,
            total = current.totalTokens,
            beats = (current.beat - 1).coerceAtLeast(1),
            level = level
        )
        val newBest = progressRepository.saveRun(result)
        eventChannel.send(GameEvent.Finished(result, newBest))
    }

    fun onPause() {
        if (state.value.paused) return
        beatJob?.cancel()
        state.update { it.copy(paused = true, resolving = false) }
    }

    fun onResume() {
        state.update { it.copy(paused = false) }
    }

    fun pause() {
        beatJob?.cancel()
    }
}
