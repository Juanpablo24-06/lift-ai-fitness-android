package com.juan.lift.ui.components

import org.junit.Assert.*
import org.junit.Test

class ScreenMotionChoreographyTest {
    @Test fun originObjectsReturnDuringContractionInsteadOfAtDisposal() {
        val quarterClose = 1f - ScreenMotionEasing.transform(.25f)
        assertTrue(screenMotionSourceAlpha(quarterClose) > .05f)
        assertTrue(screenMotionSourceAlpha(quarterClose) < 1f)
        // Both surfaces are still alive when the original list and controls are restored.
        assertEquals(1f, screenMotionSourceAlpha(.06f), 0f)
        assertTrue(screenMotionSurfaceAlpha(.06f) > 0f)
        assertEquals(0f, screenMotionSurfaceAlpha(0f), 0f)
    }

    @Test fun labelsAndControlsAreAlreadyPresentBeforeExpansionFinishes() {
        assertTrue(screenMotionContentAlpha(.4f) > 0f)
        assertTrue(screenMotionControlsAlpha(.4f) > 0f)
        assertEquals(1f, screenMotionContentAlpha(.85f), 0f)
        assertEquals(1f, screenMotionControlsAlpha(.85f), 0f)
        assertTrue(screenMotionSourceAlpha(.85f) > 0f)
    }

    @Test fun allPhasesRetraceAndStayContinuousAcrossTheWholeJourney() {
        val phases = listOf(::screenMotionSourceAlpha, ::screenMotionSurfaceAlpha,
            ::screenMotionContentAlpha, ::screenMotionControlsAlpha)
        for (phase in phases) {
            val opening = (0..1000).map { phase(it / 1000f) }
            val closing = (1000 downTo 0).map { phase(it / 1000f) }
            assertEquals(opening, closing.reversed())
            opening.forEach { assertTrue(it.isFinite() && it in 0f..1f) }
            opening.zipWithNext().forEach { (a, b) -> assertTrue(kotlin.math.abs(b - a) < .014f) }
            assertEquals(phase(0f), phase(-1f), 0f)
            assertEquals(phase(1f), phase(2f), 0f)
        }
    }

    @Test fun endpointHandoffHasNoResidualSurfaceOrOpacityChange() {
        assertEquals(1f, screenMotionSourceAlpha(0f), 0f)
        assertEquals(0f, screenMotionSourceAlpha(1f), 0f)
        assertEquals(0f, screenMotionContentAlpha(0f), 0f)
        assertEquals(0f, screenMotionControlsAlpha(0f), 0f)
        assertEquals(1f, screenMotionSurfaceAlpha(1f), 0f)
        // Smoothstep arrives with zero slope, so removing the final invisible layer
        // cannot introduce a visible step in the last frame of the return.
        assertTrue(screenMotionSurfaceAlpha(.0001f) < .00001f)
        assertEquals(1f, screenMotionSourceAlpha(.0001f), 0f)
    }
}
