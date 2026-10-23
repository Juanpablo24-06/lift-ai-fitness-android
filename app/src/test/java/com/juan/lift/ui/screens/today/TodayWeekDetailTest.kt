package com.juan.lift.ui.screens.today

import com.juan.lift.data.WeekDayStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayWeekDetailTest {
    private val today = LocalDate.of(2026, 7, 12)

    @Test
    fun selectedDayExplainsRegisteredPlanWithActualAndPlannedMinutes() {
        val day = weekDay(
            date = today,
            planned = true,
            plannedMinutes = 45,
            actualMinutes = 32,
        )

        val status = weekDetailStatus(day, today)

        assertEquals("Entrenamiento registrado", status.title)
        assertTrue(status.description.contains("32 de 45 min"))
    }

    @Test
    fun selectedPastPlannedDayDoesNotPretendToBeRecovery() {
        val day = weekDay(
            date = today.minusDays(2),
            planned = true,
            plannedMinutes = 40,
        )

        val status = weekDetailStatus(day, today)

        assertEquals("Sin sesión registrada", status.title)
        assertTrue(status.description.contains("40 min"))
    }

    @Test
    fun selectedFuturePlanAndExtraSessionUseDifferentMessages() {
        val pending = weekDay(
            date = today.plusDays(1),
            planned = true,
            plannedMinutes = 35,
        )
        val extra = weekDay(
            date = today.minusDays(1),
            actualMinutes = 25,
        )

        assertEquals("Plan por completar", weekDetailStatus(pending, today).title)
        assertEquals("Movimiento extra", weekDetailStatus(extra, today).title)
    }

    @Test
    fun weekRangeLabelsCurrentPastAndCrossMonthWeeksClearly() {
        val currentWeek = (0L..6L).map { offset -> weekDay(today.minusDays(6).plusDays(offset)) }
        val pastWeek = (0L..6L).map { offset -> weekDay(LocalDate.of(2026, 6, 1).plusDays(offset)) }
        val crossMonth = (0L..6L).map { offset -> weekDay(LocalDate.of(2026, 6, 29).plusDays(offset)) }

        assertTrue(weekRangeLabel(currentWeek, today).startsWith("Esta semana"))
        assertEquals("1–7 Jun", weekRangeLabel(pastWeek, today))
        assertEquals("29 Jun – 5 Jul", weekRangeLabel(crossMonth, today))
    }

    private fun weekDay(
        date: LocalDate,
        planned: Boolean = false,
        plannedMinutes: Int = 0,
        actualMinutes: Int = 0,
    ) = WeekDayStatus(
        label = "D",
        date = date,
        plannedRoutineIds = if (planned) setOf("routine") else emptySet(),
        completedRoutineIds = emptySet(),
        plannedMinutes = plannedMinutes,
        actualMinutes = actualMinutes,
    )
}
