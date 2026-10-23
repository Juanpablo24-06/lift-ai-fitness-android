package com.juan.lift.app

import android.app.Application
import android.content.Context
import com.juan.lift.data.LiftRepository
import com.juan.lift.data.ActiveSessionRepository
import com.juan.lift.data.local.ActiveWorkoutSessionStore
import com.juan.lift.data.local.SharedPreferencesLiftStateStore

/** Application lifetime dependencies. Loading happens on IO in the host. */
class LiftApplication : Application() {
    val container: LiftContainer by lazy { LiftContainer(this) }
}

class LiftContainer(context: Context) {
    val calendar by lazy { com.juan.lift.data.CalendarClock() }
    val repository = LiftRepository(SharedPreferencesLiftStateStore(context.applicationContext))
    val activeSessions by lazy { ActiveSessionRepository(ActiveWorkoutSessionStore(context.applicationContext)) }
}
