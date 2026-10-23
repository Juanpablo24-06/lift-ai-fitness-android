package com.juan.lift.data

import java.time.LocalDate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

/** One calendar source for all projections; inactive screens do not poll independently. */
class CalendarClock(
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    currentDate: () -> LocalDate = LocalDate::now,
) {
    val dates: StateFlow<LocalDate> = flow {
        while (currentCoroutineContext().isActive) {
            emit(currentDate())
            delay(60_000)
        }
    }.distinctUntilChanged().stateIn(scope, SharingStarted.WhileSubscribed(5_000), currentDate())
}
