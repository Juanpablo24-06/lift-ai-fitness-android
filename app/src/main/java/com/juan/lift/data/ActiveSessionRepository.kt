package com.juan.lift.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A revision belongs to a session identity, never to a mounted screen. */
data class ActiveSessionRevision(val version: Long, val snapshot: ActiveWorkoutSessionSnapshot?)

/** Serializes every writer and prevents an outgoing screen from reviving a finished session. */
class ActiveSessionRepository(
    private val storage: ActiveSessionStorage,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val mutableState = MutableStateFlow(ActiveSessionRevision(0, storage.read()))
    val state: StateFlow<ActiveSessionRevision> = mutableState.asStateFlow()
    private var lastStartedAtMillis = mutableState.value.snapshot?.startedAtMillis ?: -1L
    private var closing = false

    @Synchronized
    fun current(): ActiveSessionRevision = mutableState.value.let { revision ->
        revision.copy(snapshot = revision.snapshot?.advancedTo(clock()))
    }

    @Synchronized
    fun beginIfAbsent(routineId: String): ActiveSessionRevision {
        current().takeIf { it.snapshot != null }?.let { return it }
        val now = clock()
        // Identity must remain distinct even when two starts share a clock tick.
        val startedAt = maxOf(now, lastStartedAtMillis + 1)
        lastStartedAtMillis = startedAt
        return publish(ActiveWorkoutSessionSnapshot(
            routineId = routineId, startedAtMillis = startedAt, drafts = emptyMap(),
            notes = emptyMap(), savedAtMillis = now,
        ))
    }

    /** Stale projections must be reconciled, never silently overwrite external commands. */
    @Synchronized
    fun edit(expectedVersion: Long, snapshot: ActiveWorkoutSessionSnapshot): ActiveSessionRevision {
        val current = mutableState.value
        if (closing || current.version != expectedVersion || !sameSession(current.snapshot, snapshot)) return current()
        return publish(snapshot.copy(savedAtMillis = clock()))
    }

    @Synchronized
    fun mutate(
        expected: ActiveWorkoutSessionSnapshot,
        transform: (ActiveWorkoutSessionSnapshot) -> ActiveWorkoutSessionSnapshot,
    ): ActiveSessionRevision {
        val current = current()
        val snapshot = current.snapshot ?: return current
        if (closing || !sameSession(snapshot, expected)) return current
        val next = transform(snapshot)
        require(sameSession(snapshot, next)) { "A command cannot replace the active session identity" }
        return if (next == snapshot) current else publish(next.copy(savedAtMillis = clock()))
    }

    /** Save history before clearing recovery data. A failing save keeps the session intact. */
    @Synchronized
    fun finish(expected: ActiveWorkoutSessionSnapshot, save: (ActiveWorkoutSessionSnapshot) -> Unit): Boolean {
        val current = current().snapshot ?: return false
        if (closing || !sameSession(current, expected)) return false
        save(current)
        publish(null)
        return true
    }

    @Synchronized
    fun discard(expected: ActiveWorkoutSessionSnapshot): Boolean {
        val current = mutableState.value.snapshot ?: return false
        if (closing || !sameSession(current, expected)) return false
        publish(null)
        return true
    }

    /** Freeze commands while committing history; failure/cancellation preserves recovery. */
    suspend fun complete(expected: ActiveWorkoutSessionSnapshot, save: suspend (ActiveWorkoutSessionSnapshot) -> Unit): Boolean {
        val snapshot = synchronized(this) {
            val current = current().snapshot
            if (closing || current == null || !sameSession(current, expected)) return false
            closing = true
            current
        }
        try {
            save(snapshot)
            synchronized(this) { publish(null) }
            return true
        } finally {
            synchronized(this) { closing = false }
        }
    }

    private fun publish(snapshot: ActiveWorkoutSessionSnapshot?): ActiveSessionRevision {
        if (snapshot == null) storage.clear() else storage.write(snapshot)
        return ActiveSessionRevision(mutableState.value.version + 1, snapshot).also { mutableState.value = it }
    }

    private fun sameSession(a: ActiveWorkoutSessionSnapshot?, b: ActiveWorkoutSessionSnapshot): Boolean =
        a != null && a.routineId == b.routineId && a.startedAtMillis == b.startedAtMillis
}
