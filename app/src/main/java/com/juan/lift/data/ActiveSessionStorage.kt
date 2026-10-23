package com.juan.lift.data

/** Raw recoverable state. Time advancement and lifecycle belong to the repository. */
interface ActiveSessionStorage {
    fun read(): ActiveWorkoutSessionSnapshot?
    fun write(snapshot: ActiveWorkoutSessionSnapshot)
    fun clear()
}
