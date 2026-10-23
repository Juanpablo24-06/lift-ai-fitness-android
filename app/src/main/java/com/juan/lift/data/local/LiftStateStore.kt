package com.juan.lift.data.local

import android.content.Context
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftStateCodec

interface LiftStateStore {
    fun load(): LiftAppState
    fun save(state: LiftAppState)
    fun saveDurably(state: LiftAppState) = save(state)
}

class SharedPreferencesLiftStateStore(context: Context) : LiftStateStore {
    private val prefs = context.applicationContext.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    override fun load(): LiftAppState =
        LiftStateCodec.decode(prefs.getString(KEY_STATE, null))

    override fun save(state: LiftAppState) {
        prefs.edit().putString(KEY_STATE, LiftStateCodec.encode(state)).apply()
    }

    override fun saveDurably(state: LiftAppState) {
        check(prefs.edit().putString(KEY_STATE, LiftStateCodec.encode(state)).commit()) {
            "Could not persist workout history"
        }
    }

    private companion object {
        const val STORE_NAME = "lift_store"
        const val KEY_STATE = "state"
    }
}
