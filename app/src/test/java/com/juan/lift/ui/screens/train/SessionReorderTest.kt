package com.juan.lift.ui.screens.train

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionReorderTest {
    @Test
    fun `keeps target stable while pointer jitters around midpoint`() {
        val step = 100f

        val moved = reorderTargetWithHysteresis(0, 0, 61f, step, 3)
        assertEquals(1, moved)
        assertEquals(1, reorderTargetWithHysteresis(0, moved, 54f, step, 3))
        assertEquals(1, reorderTargetWithHysteresis(0, moved, 41f, step, 3))
        assertEquals(0, reorderTargetWithHysteresis(0, moved, 39f, step, 3))
    }

    @Test
    fun `can cross several slots in one update and remains bounded`() {
        assertEquals(3, reorderTargetWithHysteresis(0, 0, 370f, 100f, 4))
        assertEquals(0, reorderTargetWithHysteresis(3, 3, -370f, 100f, 4))
    }

    @Test
    fun `returns source for invalid geometry`() {
        assertEquals(2, reorderTargetWithHysteresis(2, 2, 100f, 0f, 4))
        assertEquals(2, reorderTargetWithHysteresis(2, 2, 100f, 40f, 0))
    }
}
