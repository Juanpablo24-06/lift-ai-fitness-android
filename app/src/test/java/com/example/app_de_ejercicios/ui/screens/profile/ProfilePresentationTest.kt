package com.example.app_de_ejercicios.ui.screens.profile

import com.example.app_de_ejercicios.types.Equipment
import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfilePresentationTest {

    @Test
    fun activeDaysSummary_returns_abbreviations_for_short_schedules() {
        val summary = activeDaysSummary(
            listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
        )

        assertEquals("Lun · Mié · Vie", summary)
    }

    @Test
    fun activeDaysSummary_returns_weekly_count_for_long_schedules() {
        val summary = activeDaysSummary(
            listOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
            ),
        )

        assertEquals("5 días por semana", summary)
    }

    @Test
    fun equipmentSummary_compacts_long_lists() {
        val summary = equipmentSummary(
            listOf(Equipment.MANCUERNAS, Equipment.MAT_YOGA, Equipment.BANDA_ELASTICA),
        )

        assertEquals("Mancuernas y 2 más", summary)
    }
}
