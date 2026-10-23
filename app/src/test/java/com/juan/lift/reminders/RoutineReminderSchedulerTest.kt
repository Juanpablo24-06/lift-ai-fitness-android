package com.juan.lift.reminders

import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftProfile
import com.juan.lift.data.SavedRoutine
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineReminderSchedulerTest {
    private val zone = ZoneId.of("America/Argentina/Buenos_Aires")

    @Test
    fun choosesTodayWhenItsTrainingDayAndTimeIsStillAhead() {
        val now = ZonedDateTime.of(2026, 8, 24, 7, 0, 0, 0, zone)

        val next = nextRoutineReminderAt(routine(days = setOf(1), time = "08:15"), now)

        assertEquals(ZonedDateTime.of(2026, 8, 24, 8, 15, 0, 0, zone), next)
    }

    @Test
    fun movesToNextPlannedDayAfterTodaysTimePassed() {
        val now = ZonedDateTime.of(2026, 8, 24, 9, 0, 0, 0, zone)

        val next = nextRoutineReminderAt(routine(days = setOf(1, 3), time = "08:15"), now)

        assertEquals(ZonedDateTime.of(2026, 8, 26, 8, 15, 0, 0, zone), next)
    }

    @Test
    fun ignoresPausedAndMalformedReminders() {
        val now = ZonedDateTime.of(2026, 8, 24, 7, 0, 0, 0, zone)

        assertNull(nextRoutineReminderAt(routine(days = setOf(1), time = "08:15", enabled = false), now))
        assertNull(nextRoutineReminderAt(routine(days = setOf(1), time = "mañana"), now))
    }

    @Test
    fun receiverOnlyDeliversForAnEnabledCurrentRoutineOnTodaysTrainingDay() {
        val monday = LocalDate.of(2026, 8, 24)
        val valid = routine(days = setOf(1), time = "08:15")
        val enabledState = LiftAppState(
            onboardingCompleted = true,
            profile = LiftProfile(notificationsEnabled = true),
        )

        assertTrue(shouldDeliverRoutineReminder(enabledState, valid, monday))
        assertFalse(shouldDeliverRoutineReminder(enabledState, valid.copy(trainingDays = setOf(2)), monday))
        assertFalse(shouldDeliverRoutineReminder(enabledState, valid.copy(isEnabled = false), monday))
        assertFalse(shouldDeliverRoutineReminder(enabledState, valid.copy(endDate = "2026-08-23"), monday))
        assertFalse(shouldDeliverRoutineReminder(enabledState.copy(profile = LiftProfile(notificationsEnabled = false)), valid, monday))
    }

    private fun routine(days: Set<Int>, time: String, enabled: Boolean = true) = SavedRoutine(
        id = "routine",
        name = "Fuerza",
        objective = "",
        level = "",
        daysPerWeek = days.size,
        durationMinutes = 35,
        trainingDays = days,
        suggestedTime = time,
        exercises = emptyList(),
        restSeconds = 60,
        isEnabled = enabled,
    )
}
