package com.juan.lift

import com.juan.lift.config.AppDefaults
import com.juan.lift.config.SampleData
import com.juan.lift.ui.navigation.AppTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiftV1ContractsTest {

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
            listOf("today", "train", "profile"),
            AppTab.entries.map { it.route },
        )
        assertEquals(
            listOf("Inicio", "Entrenar", "Perfil"),
            AppTab.entries.map { it.label },
        )
    }
}
