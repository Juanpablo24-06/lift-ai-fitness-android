package com.juan.lift.training

import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.WorkoutSetKey
import com.juan.lift.data.effectiveSetPlans

/** Actions exposed by the ongoing training notification. */
enum class TrainingNotificationAction {
    COMPLETE_CURRENT_SET,
    TOGGLE_TIMER,
    TOGGLE_SESSION_PAUSE,
    SUBTRACT_REST_15,
    ADD_REST_15,
    SKIP_REST,
    NEXT_EXERCISE,
    NEXT_STAGE,
}

data class TrainingNotificationMutation(
    val snapshot: ActiveWorkoutSessionSnapshot,
    val changed: Boolean,
    val message: String? = null,
)

/**
 * Applies notification commands to the same recoverable session snapshot used
 * by the active screen. Keeping this reducer free of Android APIs makes the
 * process-recreated path deterministic and easy to exercise with unit tests.
 */
object TrainingNotificationActions {
    fun apply(
        action: TrainingNotificationAction,
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
        restSource: String = "",
    ): TrainingNotificationMutation = when (action) {
        TrainingNotificationAction.COMPLETE_CURRENT_SET -> completeCurrentSet(snapshot, routine, restSource)
        TrainingNotificationAction.TOGGLE_TIMER -> toggleTimer(snapshot)
        TrainingNotificationAction.TOGGLE_SESSION_PAUSE -> toggleSessionPause(snapshot)
        TrainingNotificationAction.SUBTRACT_REST_15 -> adjustRest(snapshot, -15)
        TrainingNotificationAction.ADD_REST_15 -> adjustRest(snapshot, 15)
        TrainingNotificationAction.SKIP_REST -> skipRest(snapshot)
        TrainingNotificationAction.NEXT_EXERCISE -> nextExercise(snapshot, routine)
        TrainingNotificationAction.NEXT_STAGE -> nextStage(snapshot, routine)
    }

    private fun completeCurrentSet(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
        restSource: String,
    ): TrainingNotificationMutation {
        if (snapshot.restWasRunning && snapshot.restRemaining > 0) {
            return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        }
        val currentKey = snapshot.activeTimedSetId
            ?.takeIf { isValidPendingKey(snapshot, routine, it) }
            ?: currentIncompleteKey(snapshot, routine)
            ?: return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        val timerStopped = snapshot.pauseActiveTimedSet()
        val currentDraft = timerStopped.drafts[currentKey]
            ?: return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        val nextKey = currentIncompleteKey(timerStopped, routine, excluding = currentKey)
        val sessionExercises = timerStopped.exercisesOr(routine?.exercises.orEmpty())
        val restSeconds = sessionExercises
            .getOrNull(currentKey.exerciseIndex)
            ?.effectiveSetPlans()
            ?.getOrNull(currentKey.setIndex)
            ?.restSeconds
            ?.coerceAtLeast(0)
            ?: 0
        val startsRest = nextKey != null && restSeconds > 0
        val updated = timerStopped.copy(
            drafts = timerStopped.drafts + (currentKey to currentDraft.copy(completed = true)),
            expandedSet = nextKey,
            restRemaining = if (startsRest) restSeconds else 0,
            restPaused = false,
            restWasRunning = startsRest,
            restSource = if (startsRest) restSource else "",
            timerRunning = false,
            timerStarted = false,
            timerAlerted = false,
            timerCountUp = false,
            activeTimedSetId = null,
        )
        return TrainingNotificationMutation(
            snapshot = updated,
            changed = true,
            message = if (startsRest) "Serie registrada. Descanso iniciado." else "Serie registrada.",
        )
    }

    private fun toggleTimer(snapshot: ActiveWorkoutSessionSnapshot): TrainingNotificationMutation {
        val updated = when {
            snapshot.restWasRunning && snapshot.restRemaining > 0 -> snapshot.copy(
                restPaused = !snapshot.restPaused,
            )
            snapshot.timerStarted -> snapshot.copy(
                timerRunning = !snapshot.timerRunning,
            )
            else -> snapshot
        }
        return TrainingNotificationMutation(
            snapshot = updated,
            changed = updated != snapshot,
            message = when {
                updated == snapshot -> null
                updated.restWasRunning -> if (updated.restPaused) "Descanso pausado." else "Descanso reanudado."
                updated.timerRunning -> "Temporizador iniciado."
                else -> "Temporizador pausado."
            },
        )
    }

    private fun toggleSessionPause(snapshot: ActiveWorkoutSessionSnapshot): TrainingNotificationMutation {
        val nowMillis = snapshot.savedAtMillis.coerceAtLeast(snapshot.startedAtMillis)
        val restActive = snapshot.restWasRunning && snapshot.restRemaining > 0
        val updated = if (snapshot.sessionPaused) {
            val pauseStartedAt = snapshot.sessionPausedAtMillis.takeIf { it > 0L } ?: nowMillis
            snapshot.copy(
                sessionPaused = false,
                sessionPausedAtMillis = 0L,
                accumulatedPausedMillis = snapshot.accumulatedPausedMillis +
                    (nowMillis - pauseStartedAt).coerceAtLeast(0L),
                restPaused = if (restActive) false else snapshot.restPaused,
            )
        } else {
            snapshot.copy(
                sessionPaused = true,
                sessionPausedAtMillis = nowMillis,
                restPaused = if (restActive) true else snapshot.restPaused,
            )
        }
        return TrainingNotificationMutation(
            snapshot = updated,
            changed = true,
            message = if (updated.sessionPaused) "Rutina pausada." else "Rutina reanudada.",
        )
    }

    private fun adjustRest(
        snapshot: ActiveWorkoutSessionSnapshot,
        deltaSeconds: Int,
    ): TrainingNotificationMutation {
        if (!snapshot.restWasRunning || snapshot.restRemaining <= 0) {
            return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        }
        val adjusted = (snapshot.restRemaining + deltaSeconds).coerceAtLeast(0)
        val finished = adjusted == 0
        val updated = snapshot.copy(
            restRemaining = adjusted,
            restWasRunning = if (finished) false else snapshot.restWasRunning,
            restPaused = if (finished) false else snapshot.restPaused,
            restSource = if (finished) "" else snapshot.restSource,
        )
        return TrainingNotificationMutation(
            snapshot = updated,
            changed = updated != snapshot,
        )
    }

    private fun skipRest(snapshot: ActiveWorkoutSessionSnapshot): TrainingNotificationMutation {
        if (!snapshot.restWasRunning && snapshot.restRemaining <= 0) {
            return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        }
        return TrainingNotificationMutation(
            snapshot = snapshot.copy(
                restRemaining = 0,
                restPaused = false,
                restWasRunning = false,
                restSource = "",
            ),
            changed = true,
            message = "Descanso omitido. La siguiente serie está lista.",
        )
    }

    private fun nextExercise(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
    ): TrainingNotificationMutation {
        val currentKey = snapshot.activeTimedSetId
            ?: snapshot.expandedSet
            ?: currentIncompleteKey(snapshot, routine)
            ?: return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        val nextKey = snapshot.drafts.keys
            .asSequence()
            .filter { it.exerciseIndex > currentKey.exerciseIndex }
            .sortedWith(compareBy<WorkoutSetKey> { it.exerciseIndex }.thenBy { it.setIndex })
            .firstOrNull { isValidPendingKey(snapshot, routine, it) }
            ?: return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        val timerStopped = snapshot.pauseActiveTimedSet()
        return TrainingNotificationMutation(
            snapshot = timerStopped.copy(
                expandedSet = nextKey,
                restRemaining = 0,
                restPaused = false,
                restWasRunning = false,
                restSource = "",
                timerSeconds = 0,
                timerRunning = false,
                timerStarted = false,
                timerAlerted = false,
                timerCountUp = false,
                activeTimedSetId = null,
            ),
            changed = true,
            message = "Siguiente ejercicio listo.",
        )
    }

    private fun nextStage(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
    ): TrainingNotificationMutation {
        if (snapshot.restRemaining > 0) return skipRest(snapshot)
        val currentKey = snapshot.activeTimedSetId
            ?: snapshot.expandedSet
            ?: currentIncompleteKey(snapshot, routine)
            ?: return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        val nextKey = snapshot.drafts.keys
            .asSequence()
            .sortedWith(compareBy<WorkoutSetKey> { it.exerciseIndex }.thenBy { it.setIndex })
            .filter { key ->
                key.exerciseIndex > currentKey.exerciseIndex ||
                    (key.exerciseIndex == currentKey.exerciseIndex && key.setIndex > currentKey.setIndex)
            }
            .firstOrNull { isValidPendingKey(snapshot, routine, it) }
            ?: return TrainingNotificationMutation(snapshot = snapshot, changed = false)
        val timerStopped = snapshot.pauseActiveTimedSet()
        return TrainingNotificationMutation(
            snapshot = timerStopped.copy(
                expandedSet = nextKey,
                timerSeconds = 0,
                timerRunning = false,
                timerStarted = false,
                timerAlerted = false,
                timerCountUp = false,
                activeTimedSetId = null,
            ),
            changed = true,
            message = "Siguiente serie lista.",
        )
    }

    private fun ActiveWorkoutSessionSnapshot.pauseActiveTimedSet(): ActiveWorkoutSessionSnapshot {
        val key = activeTimedSetId ?: return copy(timerRunning = false)
        if (!timerCountUp) return copy(timerRunning = false)
        val elapsed = timerSeconds.coerceAtLeast(0)
        val draft = drafts[key]
        return copy(
            drafts = if (draft == null) drafts else drafts + (key to draft.copy(durationSeconds = elapsed.toString())),
            timedSetElapsedSeconds = timedSetElapsedSeconds + (key to elapsed),
            timerRunning = false,
        )
    }

    private fun currentIncompleteKey(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
        excluding: WorkoutSetKey? = null,
    ): WorkoutSetKey? {
        val expanded = snapshot.expandedSet
        if (expanded != null && expanded != excluding && isValidPendingKey(snapshot, routine, expanded)) {
            return expanded
        }
        return snapshot.drafts.keys
            .asSequence()
            .filter { it != excluding }
            .sortedWith(compareBy<WorkoutSetKey> { it.exerciseIndex }.thenBy { it.setIndex })
            .firstOrNull { isValidPendingKey(snapshot, routine, it) }
    }

    private fun isValidPendingKey(
        snapshot: ActiveWorkoutSessionSnapshot,
        routine: SavedRoutine?,
        key: WorkoutSetKey,
    ): Boolean {
        val draft = snapshot.drafts[key] ?: return false
        if (draft.completed) return false
        val items = snapshot.sessionExercises
            .takeIf { it.isNotEmpty() }
            ?: routine?.exercises
            ?: return false
        val item: RoutineExercise = items.getOrNull(key.exerciseIndex) ?: return false
        return key.setIndex in item.effectiveSetPlans().indices
    }
}
