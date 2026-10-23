package com.juan.lift.domain.session

import com.juan.lift.data.*

sealed interface SessionCommand {
    data class EditSet(val key: WorkoutSetKey, val value: WorkoutSetDraft) : SessionCommand
    data class EditNote(val index: Int, val value: String) : SessionCommand
    data class ExpandSet(val key: WorkoutSetKey?) : SessionCommand
    data class SetAutomaticMode(val enabled: Boolean) : SessionCommand
    data class ToggleSet(val key: WorkoutSetKey) : SessionCommand
    data class ToggleCountUp(val key: WorkoutSetKey) : SessionCommand
    data class ToggleCountdown(val key: WorkoutSetKey) : SessionCommand
    data class ResetCountdown(val key: WorkoutSetKey?) : SessionCommand
    data object TogglePause : SessionCommand
    data object ToggleRestPause : SessionCommand
    data object StopRest : SessionCommand
    data class AdjustRest(val deltaSeconds: Int) : SessionCommand
    data class EditRest(val index: Int, val seconds: Int) : SessionCommand
    data class MoveExercise(val from: Int, val to: Int) : SessionCommand
    data class RemoveExercise(val index: Int) : SessionCommand
    data class AddSet(val index: Int) : SessionCommand
    data class MoveSet(val exerciseIndex: Int, val from: Int, val to: Int) : SessionCommand
    data class RemoveSet(val key: WorkoutSetKey) : SessionCommand
}

enum class SessionCue { SET_COMPLETE, REST_STARTED }

data class SessionReduction(
    val snapshot: ActiveWorkoutSessionSnapshot,
    val timer: TimedSetTimerState,
    val cues: List<SessionCue> = emptyList(),
)

/** Pure training decisions shared by the presentation controller and tests. */
object TrainingSessionReducer {
    fun reduce(
        snapshot: ActiveWorkoutSessionSnapshot,
        timer: TimedSetTimerState,
        command: SessionCommand,
        catalog: ExerciseCatalogSnapshot,
        nowMillis: Long,
        nowElapsedMillis: Long,
    ): SessionReduction {
        var next = snapshot
        var nextTimer = timer
        val cues = mutableListOf<SessionCue>()
        val items = snapshot.sessionExercises

        fun valid(key: WorkoutSetKey): Boolean {
            val item = items.getOrNull(key.exerciseIndex) ?: return false
            return catalog.find(item.exerciseId) != null && key.setIndex in executableSessionPlans(item).indices
        }

        fun stopRest() { next = next.copy(restRemaining = 0, restPaused = false, restWasRunning = false, restSource = "") }

        fun applyDraft(draft: ActiveWorkoutDraft) {
            next = next.copy(sessionExercises = draft.exercises, drafts = draft.drafts, notes = draft.notes, expandedSet = draft.expandedSet)
        }

        fun draft() = ActiveWorkoutDraft(next.sessionExercises, next.drafts, next.notes, next.expandedSet)

        fun resetCountdown(key: WorkoutSetKey?) {
            next = next.copy(
                timerSeconds = key?.let(next.drafts::get)?.durationSeconds?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                timerRunning = false, timerStarted = false, timerAlerted = false, timerCountUp = false,
            )
        }

        when (command) {
            is SessionCommand.EditSet -> {
                if (!valid(command.key)) return SessionReduction(snapshot, timer)
                val durationChanged = next.drafts[command.key]?.durationSeconds != command.value.durationSeconds
                next = next.copy(drafts = next.drafts + (command.key to command.value))
                if (durationChanged && command.key in nextTimer.elapsedMillisBySet) {
                    val seconds = command.value.durationSeconds.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    nextTimer = nextTimer.setElapsedSeconds(command.key, seconds)
                    if (command.key == nextTimer.activeSetId) next = next.copy(timerSeconds = seconds, timerRunning = false)
                }
            }
            is SessionCommand.EditNote -> if (command.index in items.indices) {
                next = next.copy(notes = next.notes + (command.index to command.value))
            }
            is SessionCommand.ExpandSet -> next = next.copy(expandedSet = command.key?.takeIf(::valid))
            is SessionCommand.SetAutomaticMode -> {
                if (command.enabled && !next.automaticMode) {
                    val active = nextTimer.activeSetId
                    if (nextTimer.isRunning && active != null) {
                        nextTimer = nextTimer.pause(nowElapsedMillis)
                        next.drafts[active]?.let { value ->
                            next = next.copy(drafts = next.drafts + (active to value.copy(
                                durationSeconds = (nextTimer.elapsedMillisFor(active, nowElapsedMillis) / 1000).toString(),
                            )))
                        }
                    }
                    val target = nextSessionSet(next.sessionExercises, catalog, next.drafts)
                    next = next.copy(automaticMode = true, expandedSet = target)
                    resetCountdown(target)
                } else if (!command.enabled && next.automaticMode) {
                    next = next.copy(automaticMode = false, timerRunning = false, timerStarted = false, timerAlerted = false)
                }
            }
            is SessionCommand.ToggleCountUp -> {
                if (!valid(command.key)) return SessionReduction(snapshot, timer)
                val previous = nextTimer.activeSetId
                val wasRunning = nextTimer.isRunning
                nextTimer = nextTimer.toggle(command.key, nowElapsedMillis)
                if (previous != null && wasRunning) {
                    next.drafts[previous]?.let { value ->
                        next = next.copy(drafts = next.drafts + (previous to value.copy(
                            durationSeconds = (nextTimer.elapsedMillisFor(previous, nowElapsedMillis) / 1000).toString(),
                        )))
                    }
                }
                next = next.copy(
                    expandedSet = command.key, timerSeconds = (nextTimer.elapsedMillisFor(command.key, nowElapsedMillis) / 1000).toInt(),
                    timerStarted = command.key in nextTimer.elapsedMillisBySet, timerAlerted = false,
                    timerRunning = nextTimer.isRunning, timerCountUp = true,
                )
            }
            is SessionCommand.ToggleCountdown -> {
                if (!valid(command.key)) return SessionReduction(snapshot, timer)
                val editingKey = if (next.automaticMode) nextSessionSet(next.sessionExercises, catalog, next.drafts) else next.expandedSet
                if (command.key != editingKey) {
                    next = next.copy(expandedSet = command.key)
                    resetCountdown(command.key)
                }
                if (next.timerRunning) next = next.copy(timerRunning = false)
                else {
                    val seconds = next.drafts[command.key]?.durationSeconds?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    if (seconds > 0) next = next.copy(timerSeconds = seconds, timerStarted = true, timerAlerted = false, timerRunning = true, timerCountUp = false)
                }
            }
            is SessionCommand.ResetCountdown -> resetCountdown(command.key)
            SessionCommand.TogglePause -> {
                val restActive = next.restWasRunning && next.restRemaining > 0
                next = if (next.sessionPaused) next.copy(
                    sessionPaused = false, sessionPausedAtMillis = 0,
                    accumulatedPausedMillis = next.accumulatedPausedMillis + (nowMillis - next.sessionPausedAtMillis.takeIf { it > 0 }.orNow(nowMillis)).coerceAtLeast(0),
                    restPaused = if (restActive) false else next.restPaused,
                ) else next.copy(sessionPaused = true, sessionPausedAtMillis = nowMillis, restPaused = if (restActive) true else next.restPaused)
            }
            SessionCommand.ToggleRestPause -> if (next.restWasRunning && next.restRemaining > 0) next = next.copy(restPaused = !next.restPaused)
            SessionCommand.StopRest -> stopRest()
            is SessionCommand.AdjustRest -> if (next.restWasRunning && next.restRemaining > 0) {
                val seconds = (next.restRemaining + command.deltaSeconds).coerceAtLeast(0)
                if (seconds == 0) stopRest() else next = next.copy(restRemaining = seconds)
            }
            is SessionCommand.EditRest -> items.getOrNull(command.index)?.let { item ->
                next = next.copy(sessionExercises = items.mapIndexed { index, current -> if (index == command.index) item.withRoutineRestSeconds(command.seconds) else current })
            }
            is SessionCommand.ToggleSet -> {
                if (!valid(command.key)) return SessionReduction(snapshot, timer)
                val value = next.drafts[command.key] ?: return SessionReduction(snapshot, timer)
                val completing = !value.completed
                next = next.copy(drafts = next.drafts + (command.key to value.copy(completed = completing)))
                if (completing) {
                    cues += SessionCue.SET_COMPLETE
                    if (!next.automaticMode && nextTimer.activeSetId == command.key && nextTimer.isRunning) {
                        nextTimer = nextTimer.pause(nowElapsedMillis)
                        val seconds = (nextTimer.elapsedMillisFor(command.key, nowElapsedMillis) / 1000).toInt()
                        next = next.copy(timerSeconds = seconds, drafts = next.drafts + (command.key to value.copy(completed = true, durationSeconds = seconds.toString())))
                    }
                    next = next.copy(timerRunning = false, expandedSet = if (!next.automaticMode && next.expandedSet == command.key) null else next.expandedSet)
                    val nextKey = nextSessionSet(items, catalog, next.drafts)
                    if (next.automaticMode) {
                        next = next.copy(expandedSet = nextKey)
                        resetCountdown(nextKey)
                    }
                    if (nextKey == null) stopRest()
                    else {
                        stopRest()
                        val rest = items.getOrNull(command.key.exerciseIndex)?.let { executableSessionPlans(it).getOrNull(command.key.setIndex) }?.restSeconds ?: 0
                        if (rest > 0) {
                            next = next.copy(restRemaining = rest, restPaused = next.sessionPaused, restWasRunning = true, restSource = catalog.find(items[command.key.exerciseIndex].exerciseId)?.name.orEmpty())
                            cues += SessionCue.REST_STARTED
                        }
                    }
                } else {
                    val name = catalog.find(items[command.key.exerciseIndex].exerciseId)?.name.orEmpty()
                    if (next.restRemaining > 0 && name == next.restSource) stopRest()
                    if (!next.automaticMode) next = next.copy(expandedSet = command.key)
                }
            }
            is SessionCommand.MoveExercise -> {
                if (command.from !in items.indices || command.to !in items.indices) return SessionReduction(snapshot, timer)
                applyDraft(draft().moveExercise(command.from, command.to))
                nextTimer = nextTimer.moveExercise(command.from, command.to)
            }
            is SessionCommand.RemoveExercise -> {
                if (items.size <= 1 || command.index !in items.indices) return SessionReduction(snapshot, timer)
                applyDraft(draft().removeExercise(command.index))
                nextTimer = nextTimer.removeExercise(command.index)
            }
            is SessionCommand.AddSet -> {
                val exercise = items.getOrNull(command.index)?.let { catalog.find(it.exerciseId) }
                applyDraft(draft().addSet(command.index, exercise))
            }
            is SessionCommand.MoveSet -> {
                if (command.exerciseIndex !in items.indices) return SessionReduction(snapshot, timer)
                val plans = executableSessionPlans(items[command.exerciseIndex])
                if (command.from !in plans.indices || command.to !in plans.indices) return SessionReduction(snapshot, timer)
                applyDraft(draft().moveSet(command.exerciseIndex, command.from, command.to))
                nextTimer = nextTimer.moveSet(command.exerciseIndex, command.from, command.to)
            }
            is SessionCommand.RemoveSet -> {
                if (!valid(command.key)) return SessionReduction(snapshot, timer)
                val before = draft()
                val after = before.removeSet(command.key.exerciseIndex, command.key.setIndex)
                if (after == before) return SessionReduction(snapshot, timer)
                applyDraft(after)
                nextTimer = nextTimer.removeSet(command.key.exerciseIndex, command.key.setIndex)
            }
        }
        if (next.timerCountUp && nextTimer.activeSetId == null) next = next.copy(timerRunning = false, timerSeconds = 0)
        return SessionReduction(next.copy(
            timerSeconds = if (next.timerCountUp && nextTimer.isRunning) {
                nextTimer.activeSetId?.let { (nextTimer.elapsedMillisFor(it, nowElapsedMillis) / 1000).toInt() } ?: next.timerSeconds
            } else next.timerSeconds,
            activeTimedSetId = nextTimer.activeSetId.takeIf { next.timerCountUp },
            timedSetElapsedSeconds = nextTimer.elapsedMillisBySet.mapValues { (key, millis) ->
                if (key == nextTimer.activeSetId && nextTimer.isRunning) (nextTimer.elapsedMillisFor(key, nowElapsedMillis) / 1000).toInt()
                else (millis / 1000).toInt()
            },
        ), nextTimer, cues)
    }
}

private fun Long?.orNow(now: Long): Long = this ?: now

fun executableSessionPlans(item: RoutineExercise): List<RoutineSetPlan> =
    if (item.setPlans.isEmpty() && item.sets <= 0) emptyList() else item.effectiveSetPlans()

fun nextSessionSet(items: List<RoutineExercise>, catalog: ExerciseCatalogSnapshot, drafts: Map<WorkoutSetKey, WorkoutSetDraft>): WorkoutSetKey? {
    items.forEachIndexed { index, item ->
        if (catalog.find(item.exerciseId) != null) executableSessionPlans(item).indices.forEach { set ->
            val key = WorkoutSetKey(index, set)
            if (drafts[key]?.completed != true) return key
        }
    }
    return null
}
