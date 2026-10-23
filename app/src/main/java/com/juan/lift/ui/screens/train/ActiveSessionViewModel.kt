package com.juan.lift.ui.screens.train

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.juan.lift.data.*
import com.juan.lift.domain.session.*
import com.juan.lift.training.TrainingCue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SessionFeedback(val id: Long, val cue: TrainingCue, val message: String)

data class ActiveSessionUiState(
    val snapshot: ActiveWorkoutSessionSnapshot?,
    val routine: SavedRoutine?,
    val timer: TimedSetTimerState = TimedSetTimerState(),
    val elapsedSeconds: Int = 0,
    val finishing: Boolean = false,
    val error: String = "",
    val feedback: List<SessionFeedback> = emptyList(),
    val ended: Boolean = false,
)

/** Owns training decisions. Compose owns only geometry, gestures and platform feedback. */
class ActiveSessionViewModel(
    private val sessions: ActiveSessionRepository,
    private val history: LiftRepository,
    private val clock: () -> Long = System::currentTimeMillis,
    private val elapsedClock: () -> Long = SystemClock::elapsedRealtime,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel() {
    private val identity = sessions.current().snapshot
    private var revision = sessions.current().version
    private var dispatching = false
    private var feedbackId = 0L
    private var ticker: Job? = null
    private val mutableState = MutableStateFlow(ActiveSessionUiState(identity, routineFor(identity)))
    val uiState = mutableState.asStateFlow()
    val catalog: ExerciseCatalogSnapshot get() = exerciseCatalogSnapshot(history.state.value.customExercises)

    init {
        identity?.let { expected ->
            sessions.mutate(expected) { snapshot ->
                val routine = routineFor(snapshot) ?: return@mutate snapshot
                val items = snapshot.exercisesOr(routine.exercises)
                val defaults = initialWorkoutSetDrafts(items, catalog)
                snapshot.copy(sessionExercises = items, drafts = defaults + snapshot.drafts.filterKeys { it in defaults })
            }
        }
        refresh(sessions.current(), true)
        viewModelScope.launch(dispatcher) {
            sessions.state.collect { next -> if (!dispatching) refresh(next, next.version != revision) }
        }
        viewModelScope.launch(dispatcher) {
            history.state.collect { refresh(sessions.current(), false) }
        }
    }

    private fun routineFor(snapshot: ActiveWorkoutSessionSnapshot?): SavedRoutine? =
        snapshot?.let { current -> history.state.value.routines.firstOrNull { it.id == current.routineId } }

    private fun owned(snapshot: ActiveWorkoutSessionSnapshot?): Boolean =
        identity != null && snapshot != null && snapshot.routineId == identity.routineId && snapshot.startedAtMillis == identity.startedAtMillis

    private fun restoreTimer(snapshot: ActiveWorkoutSessionSnapshot) = TimedSetTimerState.restored(
        activeSetId = snapshot.activeTimedSetId ?: snapshot.expandedSet.takeIf { snapshot.timerCountUp },
        elapsedSecondsBySet = snapshot.timedSetElapsedSeconds.let { elapsed ->
            val key = snapshot.activeTimedSetId ?: snapshot.expandedSet.takeIf { snapshot.timerCountUp }
            if (key != null && key !in elapsed) elapsed + (key to snapshot.timerSeconds) else elapsed
        },
        running = snapshot.timerCountUp && snapshot.timerRunning,
        nowElapsedRealtimeMillis = elapsedClock(),
    )

    private fun refresh(next: ActiveSessionRevision, restore: Boolean) {
        val now = clock()
        val snapshot = next.snapshot?.takeIf(::owned)?.advancedTo(now)
        revision = next.version
        val old = mutableState.value
        if (identity != null && snapshot == null) {
            // Preserve the outgoing real scene until navigation finishes its reverse transform.
            mutableState.value = old.copy(ended = true)
            return
        }
        val timer = if (snapshot == null) TimedSetTimerState() else if (restore) restoreTimer(snapshot) else old.timer
        val displayed = snapshot?.let { value ->
            if (value.timerCountUp && timer.activeSetId != null) value.copy(
                timerSeconds = (timer.elapsedMillisFor(timer.activeSetId, elapsedClock()) / 1000).toInt(),
            ) else value
        }
        mutableState.value = old.copy(snapshot = displayed, routine = routineFor(displayed), timer = timer, elapsedSeconds = displayed?.sessionElapsedSecondsAt(now) ?: 0)
    }

    fun dispatch(command: SessionCommand) {
        val expected = identity ?: return
        if (mutableState.value.finishing || mutableState.value.ended) return
        var reduction: SessionReduction? = null
        dispatching = true
        try {
            val result = sessions.mutate(expected) { latest ->
                val timer = if (sessions.state.value.version == revision) mutableState.value.timer else restoreTimer(latest)
                TrainingSessionReducer.reduce(latest, timer, command, catalog, clock(), elapsedClock()).also { reduction = it }.snapshot
            }
            reduction?.let { mutableState.value = mutableState.value.copy(timer = it.timer) }
            refresh(result, reduction == null)
            reduction?.cues?.forEach { cue ->
                feedback(when (cue) {
                    SessionCue.SET_COMPLETE -> TrainingCue.SET_COMPLETE
                    SessionCue.REST_STARTED -> TrainingCue.REST_STARTED
                }, "")
            }
        } finally {
            dispatching = false
        }
    }

    fun startTicker() {
        if (ticker?.isActive == true) return
        ticker = viewModelScope.launch(dispatcher) { while (true) { tick(); delay(250) } }
    }

    fun stopTicker() { ticker?.cancel(); ticker = null }

    fun tick() {
        if (mutableState.value.finishing || mutableState.value.ended) return
        val before = mutableState.value.snapshot
        refresh(sessions.current(), false)
        val after = mutableState.value.snapshot ?: return
        if (before?.restRemaining?.let { it > 0 } == true && before.restWasRunning && after.restRemaining == 0) {
            feedback(TrainingCue.REST_FINISHED, "Descanso terminado. La siguiente serie está lista.")
        }
        val key = if (after.automaticMode) nextSessionSet(after.sessionExercises, catalog, after.drafts) else after.expandedSet
        if (key == null || after.timerAlerted || !after.timerStarted) return
        val item = after.sessionExercises.getOrNull(key.exerciseIndex) ?: return
        val exercise = catalog.find(item.exerciseId) ?: return
        if (exercise.trackingMode?.let(::fieldsForTrackingMode)?.duration != true) return
        val finished = if (after.timerCountUp) {
            val target = executableSessionPlans(item).getOrNull(key.setIndex)?.durationSeconds ?: 0
            after.timerRunning && target > 0 && after.timerSeconds >= target
        } else after.timerSeconds == 0 && (after.drafts[key]?.durationSeconds?.toIntOrNull() ?: 0) > 0
        if (finished) {
            val expected = identity ?: return
            dispatching = true
            try { refresh(sessions.mutate(expected) { it.copy(timerAlerted = true) }, false) }
            finally { dispatching = false }
            feedback(TrainingCue.TIMER_FINISHED, if (after.timerCountUp) "Tiempo objetivo alcanzado. Pausa cuando termines la serie." else "Tiempo terminado. Registra la serie para continuar.")
        }
    }

    private fun feedback(cue: TrainingCue, message: String) {
        mutableState.value = mutableState.value.copy(feedback = mutableState.value.feedback + SessionFeedback(++feedbackId, cue, message))
    }

    fun consumeFeedback(id: Long) {
        mutableState.value = mutableState.value.copy(feedback = mutableState.value.feedback.filterNot { it.id == id })
    }

    fun snapshotNow(): ActiveWorkoutSessionSnapshot? {
        if (mutableState.value.ended || mutableState.value.finishing) return null
        tick()
        return mutableState.value.snapshot.takeUnless { mutableState.value.ended || mutableState.value.finishing }
    }

    fun discard(): Boolean {
        val expected = identity ?: return false
        return sessions.discard(expected)
    }

    fun finish(onFinished: (WorkoutSession) -> Unit) {
        val expected = identity ?: return
        if (mutableState.value.finishing || mutableState.value.ended) return
        mutableState.value = mutableState.value.copy(finishing = true, error = "")
        viewModelScope.launch(dispatcher) {
            try {
                val saved = FinishWorkoutSession(sessions, history, clock)(expected)
                if (saved != null) onFinished(saved)
                else mutableState.value = mutableState.value.copy(finishing = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.value = mutableState.value.copy(finishing = false, error = "No pudimos guardar la sesión. Tus datos siguen disponibles.")
            }
        }
    }

    class Factory(private val sessions: ActiveSessionRepository, private val history: LiftRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ActiveSessionViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return ActiveSessionViewModel(sessions, history) as T
        }
    }
}
