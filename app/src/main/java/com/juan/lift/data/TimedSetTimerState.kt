package com.juan.lift.data

/**
 * Single source of truth for the count-up timers used by timed workout sets.
 * The saved target remains in [RoutineSetPlan]; this state only owns elapsed work.
 */
data class TimedSetTimerState(
    val activeSetId: WorkoutSetKey? = null,
    val elapsedMillisBySet: Map<WorkoutSetKey, Long> = emptyMap(),
    val startedAtElapsedRealtimeMillis: Long? = null,
) {
    val isRunning: Boolean
        get() = activeSetId != null && startedAtElapsedRealtimeMillis != null

    fun elapsedMillisFor(key: WorkoutSetKey, nowElapsedRealtimeMillis: Long): Long {
        val accumulated = elapsedMillisBySet[key].orZero()
        if (key != activeSetId) return accumulated
        val startedAt = startedAtElapsedRealtimeMillis ?: return accumulated
        return accumulated + (nowElapsedRealtimeMillis - startedAt).coerceAtLeast(0L)
    }

    fun pause(nowElapsedRealtimeMillis: Long): TimedSetTimerState {
        val key = activeSetId ?: return this
        val startedAt = startedAtElapsedRealtimeMillis ?: return this
        val elapsed = elapsedMillisBySet[key].orZero() +
            (nowElapsedRealtimeMillis - startedAt).coerceAtLeast(0L)
        return copy(
            elapsedMillisBySet = elapsedMillisBySet + (key to elapsed),
            startedAtElapsedRealtimeMillis = null,
        )
    }

    /** Pauses the previous owner, then starts or resumes [key]. */
    fun play(key: WorkoutSetKey, nowElapsedRealtimeMillis: Long): TimedSetTimerState {
        val paused = pause(nowElapsedRealtimeMillis)
        return paused.copy(
            activeSetId = key,
            elapsedMillisBySet = if (key in paused.elapsedMillisBySet) {
                paused.elapsedMillisBySet
            } else {
                paused.elapsedMillisBySet + (key to 0L)
            },
            startedAtElapsedRealtimeMillis = nowElapsedRealtimeMillis,
        )
    }

    fun toggle(key: WorkoutSetKey, nowElapsedRealtimeMillis: Long): TimedSetTimerState =
        if (activeSetId == key && isRunning) pause(nowElapsedRealtimeMillis)
        else play(key, nowElapsedRealtimeMillis)

    fun setElapsedSeconds(key: WorkoutSetKey, seconds: Int): TimedSetTimerState = copy(
        elapsedMillisBySet = elapsedMillisBySet + (key to seconds.coerceAtLeast(0) * 1_000L),
        startedAtElapsedRealtimeMillis = if (key == activeSetId) null else startedAtElapsedRealtimeMillis,
    )

    fun removeSet(exerciseIndex: Int, setIndex: Int): TimedSetTimerState = remapRemaining { key ->
        when {
            key.exerciseIndex != exerciseIndex -> key
            key.setIndex == setIndex -> null
            key.setIndex > setIndex -> key.copy(setIndex = key.setIndex - 1)
            else -> key
        }
    }

    fun removeExercise(exerciseIndex: Int): TimedSetTimerState = remapRemaining { key ->
        when {
            key.exerciseIndex == exerciseIndex -> null
            key.exerciseIndex > exerciseIndex -> key.copy(exerciseIndex = key.exerciseIndex - 1)
            else -> key
        }
    }

    private fun remapRemaining(remap: (WorkoutSetKey) -> WorkoutSetKey?): TimedSetTimerState {
        val owner = activeSetId?.let(remap)
        return copy(
            activeSetId = owner,
            elapsedMillisBySet = elapsedMillisBySet.mapNotNull { (key, value) ->
                remap(key)?.let { it to value }
            }.toMap(),
            startedAtElapsedRealtimeMillis = startedAtElapsedRealtimeMillis.takeIf { owner != null },
        )
    }

    /** Keeps elapsed time and timer ownership attached to a set when its position changes. */
    fun moveSet(exerciseIndex: Int, fromIndex: Int, toIndex: Int): TimedSetTimerState {
        if (fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) return this

        fun WorkoutSetKey.remapped(): WorkoutSetKey {
            if (this.exerciseIndex != exerciseIndex) return this
            val nextIndex = when {
                setIndex == fromIndex -> toIndex
                fromIndex < toIndex && setIndex in (fromIndex + 1)..toIndex -> setIndex - 1
                toIndex < fromIndex && setIndex in toIndex until fromIndex -> setIndex + 1
                else -> setIndex
            }
            return copy(setIndex = nextIndex)
        }

        return copy(
            activeSetId = activeSetId?.remapped(),
            elapsedMillisBySet = elapsedMillisBySet.mapKeys { (key, _) -> key.remapped() },
        )
    }

    /** Keeps timer ownership attached when the exercise containing a set moves. */
    fun moveExercise(fromIndex: Int, toIndex: Int): TimedSetTimerState {
        if (fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) return this

        fun WorkoutSetKey.remapped(): WorkoutSetKey {
            val nextIndex = when {
                exerciseIndex == fromIndex -> toIndex
                fromIndex < toIndex && exerciseIndex in (fromIndex + 1)..toIndex -> exerciseIndex - 1
                toIndex < fromIndex && exerciseIndex in toIndex until fromIndex -> exerciseIndex + 1
                else -> exerciseIndex
            }
            return copy(exerciseIndex = nextIndex)
        }

        return copy(
            activeSetId = activeSetId?.remapped(),
            elapsedMillisBySet = elapsedMillisBySet.mapKeys { (key, _) -> key.remapped() },
        )
    }

    companion object {
        fun restored(
            activeSetId: WorkoutSetKey?,
            elapsedSecondsBySet: Map<WorkoutSetKey, Int>,
            running: Boolean,
            nowElapsedRealtimeMillis: Long,
        ): TimedSetTimerState = TimedSetTimerState(
            activeSetId = activeSetId,
            elapsedMillisBySet = elapsedSecondsBySet.mapValues { (_, seconds) ->
                seconds.coerceAtLeast(0) * 1_000L
            },
            startedAtElapsedRealtimeMillis = nowElapsedRealtimeMillis.takeIf {
                running && activeSetId != null
            },
        )
    }
}

private fun Long?.orZero(): Long = this ?: 0L
