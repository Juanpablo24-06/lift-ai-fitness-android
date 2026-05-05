package com.example.app_de_ejercicios

import com.example.app_de_ejercicios.config.AppDefaults
import com.example.app_de_ejercicios.config.SampleData
import com.example.app_de_ejercicios.ui.navigation.AppTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EthosV1ContractsTest {

    @Test
    fun app_defaults_and_sample_home_state_remain_stable() {
        assertEquals(60, AppDefaults.REST_SECONDS)
        assertEquals(5, AppDefaults.WARMUP_MINUTES)
        assertEquals(45, AppDefaults.SESSION_MINUTES)

        assertEquals("Juan", SampleData.profile.name)
        assertEquals(5, SampleData.todayPlan.exercises.size)
        assertEquals("Fuerza A (Básico)", SampleData.todayPlan.label)
        assertEquals(6, SampleData.weekPlan.days.size)
        assertTrue(SampleData.currentStreak > 0)
        assertFalse(SampleData.sessionLogs.isEmpty())
    }

    @Test
    fun bottom_navigation_routes_keep_the_expected_order() {
        assertEquals(
            listOf("today", "routines", "train", "progress", "profile"),
            AppTab.entries.map { it.route },
        )
        assertEquals(
            listOf("Hoy", "Rutinas", "Entrenar", "Progreso", "Perfil"),
            AppTab.entries.map { it.label },
        )
    }
}
