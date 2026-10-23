package com.juan.lift.data.local

import android.content.Context
import com.juan.lift.data.ActiveWorkoutSessionCodec
import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.ActiveSessionStorage

/** Raw Android adapter. Session lifecycle and clocks belong to the repository. */
class ActiveWorkoutSessionStore(context: Context) : ActiveSessionStorage {
    private val preferences = context.applicationContext.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    override fun read(): ActiveWorkoutSessionSnapshot? =
        ActiveWorkoutSessionCodec.decode(preferences.getString(KEY_SNAPSHOT, null))

    override fun write(snapshot: ActiveWorkoutSessionSnapshot) {
        preferences.edit().putString(KEY_SNAPSHOT, ActiveWorkoutSessionCodec.encode(snapshot)).apply()
    }

    override fun clear() {
        preferences.edit().remove(KEY_SNAPSHOT).apply()
    }

    private companion object {
        const val STORE_NAME = "lift_active_workout"
        const val KEY_SNAPSHOT = "snapshot"
    }
}
