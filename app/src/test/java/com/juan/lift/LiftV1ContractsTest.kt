package com.juan.lift

import com.juan.lift.config.AppDefaults
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.ThemePreference
import com.juan.lift.ui.navigation.AppTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LiftV1ContractsTest {

    @Test
    fun appDefaultsAndLocalFirstStateRemainStable() {
        assertEquals(60, AppDefaults.REST_SECONDS)
        assertEquals(5, AppDefaults.WARMUP_MINUTES)
        assertEquals(45, AppDefaults.SESSION_MINUTES)

        val state = LiftAppState()
        assertFalse(state.onboardingCompleted)
        assertEquals(ThemePreference.DARK, state.profile.theme)
        assertEquals(null, state.activeRoutine)
        assertFalse(state.hasRealProgress)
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
