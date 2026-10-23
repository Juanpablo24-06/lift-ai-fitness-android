package com.juan.lift.ui.navigation

import androidx.compose.ui.geometry.Rect
import androidx.compose.runtime.saveable.SaverScope
import com.juan.lift.ui.components.MotionOrigin
import com.juan.lift.ui.components.screenMotionSourceAlpha
import org.junit.Assert.*
import org.junit.Test

class NavigationMotionStateTest {
    @Test fun sessionEntryWithoutAnOriginHidesTheListBeforeItsFirstFrame() {
        val state = NavigationMotionState()
        state.moveTo("home", null, AppTab.HOY.route)
        state.moveTo("session", null, AppRoute.ACTIVE_SESSION)
        assertFalse(state.sessionLayerVisible)
        assertEquals(0f, state.surfaceProgress, 0f)
        assertEquals(0f, state.sourceAlphaFor("home", behindRoutineScene = true), 0f)
        assertEquals(1f, state.sourceAlphaFor("home"), 0f)
        // Back before the first frame must not leave the list permanently hidden.
        state.moveTo("home", null, AppTab.HOY.route)
        assertEquals(1f, state.sourceAlphaFor("home", behindRoutineScene = true), 0f)
    }

    @Test fun leavingSessionRestoresTheListBeforeTheRetainedRoutineCloses() {
        val state = NavigationMotionState()
        state.moveTo("home", null, AppTab.HOY.route)
        state.moveTo("session", null, AppRoute.ACTIVE_SESSION)
        state.updateSessionLayer("session", true)
        state.updateSurfaceProgress("session", 1f)
        state.moveTo("home", null, AppTab.HOY.route)
        state.updateSurfaceProgress("session", .4f)
        val returningAlpha = state.sourceAlphaFor("home", behindRoutineScene = true)
        assertTrue(returningAlpha > 0f && returningAlpha < 1f)
        state.updateSurfaceProgress("session", 0f)
        state.updateSessionLayer("session", false)
        assertTrue(state.sessionJourney)
        assertEquals(1f, state.sourceAlphaFor("home", behindRoutineScene = true), 0f)
    }

    @Test fun rapidBackFromSessionAndRoutineKeepsNeighborsContinuousThroughLayerRelease() {
        val state = NavigationMotionState()
        state.moveTo("home", null, AppTab.HOY.route)
        state.moveTo("session", null, AppRoute.ACTIVE_SESSION)
        state.updateSessionLayer("session", true)
        state.updateSurfaceProgress("session", 1f)
        state.moveTo("home", null, AppTab.HOY.route)

        // The second Back contracts the retained routine while the session is still exiting.
        var previousAlpha = 0f
        for (frame in 0..60) {
            val sessionProgress = (1f - frame / 30f).coerceAtLeast(0f)
            val routineProgress = 1f - frame / 60f
            state.updateSurfaceProgress("session", sessionProgress)
            fun combinedAlpha() = state.sourceAlphaFor("home", behindRoutineScene = true) *
                screenMotionSourceAlpha(routineProgress)
            val alpha = combinedAlpha()
            if (frame == 15) assertTrue("Neighbors should already be returning", alpha > 0f)
            if (frame == 30) {
                state.updateSessionLayer("session", false)
                state.releaseSessionLayer("session")
                assertEquals("Releasing the outgoing layer must not change opacity", alpha, combinedAlpha(), 0f)
            }
            assertTrue("The overlapping returns must stay continuous", alpha - previousAlpha < .1f)
            assertTrue(alpha >= previousAlpha)
            previousAlpha = alpha
        }
        assertEquals(1f, previousAlpha, 0f)
    }

    @Test fun returningRestoresObjectsFromTheOutgoingClockBeforeTheExitEnds() {
        val state = NavigationMotionState()
        state.moveTo("home", null)
        state.moveTo("detail", null)
        state.updateSurfaceProgress("detail", 1f)
        state.moveTo("home", null)
        assertEquals(0f, state.sourceAlphaFor("home"), 0f)
        // The incoming entry has not completed its enter animation. Its objects still
        // reappear while the actual detail surface is shrinking, not when it is disposed.
        state.updateDestinationProgress("home", .2f)
        state.updateSurfaceProgress("detail", .60f)
        assertTrue(state.sourceAlphaFor("home") > 0f)
        assertTrue(state.sourceAlphaFor("home") < 1f)
        state.updateSurfaceProgress("detail", .06f)
        assertEquals(1f, state.sourceAlphaFor("home"), 0f)
        assertEquals(.2f, state.destinationProgress, 0f)
    }

    @Test fun backDuringOpeningKeepsTheLastDrawnFrameAndSourceOpacity() {
        val state = NavigationMotionState()
        state.moveTo("home", null)
        state.moveTo("create", null)
        state.updateSurfaceProgress("create", .37f)
        val sourceAlpha = state.sourceAlphaFor("home")
        state.moveTo("home", null)
        assertEquals(.37f, state.surfaceProgress, 0f)
        assertEquals(sourceAlpha, state.sourceAlphaFor("home"), 0f)
        state.updateSurfaceProgress("home", 1f)
        assertEquals(.37f, state.surfaceProgress, 0f)
        state.updateSurfaceProgress("create", .18f)
        assertTrue(state.sourceAlphaFor("home") > sourceAlpha)
    }

    @Test fun anInterruptedJourneyCannotPaintOrAdvanceAnObsoleteScreen() {
        val state = NavigationMotionState()
        state.moveTo("home", null)
        state.moveTo("old-detail", null)
        state.updateSurfaceProgress("old-detail", .4f)
        state.moveTo("home", null)
        state.moveTo("new-detail", null)
        state.updateSurfaceProgress("new-detail", .6f)
        val alpha = state.sourceAlphaFor("home")
        state.updateSurfaceProgress("old-detail", 0f)
        assertEquals(.6f, state.surfaceProgress, 0f)
        assertEquals(alpha, state.sourceAlphaFor("home"), 0f)
        assertEquals(0f, state.sourceAlphaFor("old-detail"), 0f)
    }

    @Test fun nestedCreationSelectorsPreserveThePersistentPlusOriginOnReturn() {
        val state = NavigationMotionState()
        val plus = MotionOrigin(quickCreateAnchor(Rect(16f, 632f, 344f, 700f), 58f, 18f, 6f))
        state.moveTo("main", null, AppTab.HOY.route)
        state.moveTo("create", plus, AppRoute.CREAR_EJERCICIO)
        state.moveTo("equipment", MotionOrigin(Rect(20f, 220f, 300f, 270f)), AppRoute.CREAR_EJERCICIO_EQUIPMENT)
        state.moveTo("create", null, AppRoute.CREAR_EJERCICIO)
        assertTrue(state.journey!!.returning)
        assertEquals(plus, state.originFor("create"))
        val scope = object : SaverScope { override fun canBeSaved(value: Any) = true }
        val restored = NavigationMotionState.Saver.restore(with(NavigationMotionState.Saver) { scope.save(state) }!!)!!
        assertEquals(plus, restored.originFor("create"))
        restored.moveTo("main", null, AppTab.HOY.route)
        assertEquals(ScreenJourney("create", "main", true), restored.journey)
    }
    @Test fun outgoingProgressCannotDisableIncomingDock() {
        val state = NavigationMotionState()
        state.moveTo("home", null)
        state.moveTo("session-1", null, AppRoute.ACTIVE_SESSION)
        state.updateDestinationProgress("session-1", 1f)
        state.updateDestinationProgress("home", 0f)
        assertEquals(1f, state.destinationProgress, 0f)
        state.moveTo("home", null)
        state.moveTo("session-2", null, AppRoute.ACTIVE_SESSION)
        assertEquals(0f, state.destinationProgress, 0f)
        state.updateDestinationProgress("session-2", .5f)
        state.updateDestinationProgress("session-1", 0f)
        assertEquals(.5f, state.destinationProgress, 0f)
    }
    @Test fun forwardAndBackAreTrackedByEntryRatherThanRoute() {
        val state = NavigationMotionState()
        state.moveTo("home", null, AppTab.HOY.route)
        val firstOrigin = MotionOrigin(Rect(20f, 30f, 100f, 90f))
        state.moveTo("detail-1", firstOrigin, "detail")
        state.moveTo("detail-2", null, "detail")
        assertFalse(state.journey!!.returning)
        state.moveTo("detail-1", null, "detail")
        assertEquals(ScreenJourney("detail-2", "detail-1", true), state.journey)
        assertEquals(firstOrigin, state.originFor("detail-1"))
        assertNull(state.originFor("detail-2"))
    }

    @Test fun duplicateDestinationNotificationDoesNotRestartJourney() {
        val state = NavigationMotionState()
        state.moveTo("home", null)
        state.moveTo("session", null, AppRoute.ACTIVE_SESSION)
        val journey = state.journey
        state.moveTo("session", null, AppRoute.ACTIVE_SESSION)
        assertSame(journey, state.journey)
        assertTrue(state.sessionJourney)
    }

    @Test fun sessionReturnAndImmediateReopenRemainCoherent() {
        val state = NavigationMotionState()
        state.moveTo("home", null, AppTab.HOY.route)
        state.moveTo("session-1", null, AppRoute.ACTIVE_SESSION)
        state.moveTo("home", null, AppTab.HOY.route)
        assertTrue(state.journey!!.returning)
        assertTrue(state.sessionJourney)
        state.moveTo("session-2", null, AppRoute.ACTIVE_SESSION)
        assertFalse(state.journey!!.returning)
        assertEquals("home", state.journey!!.from)
    }

    @Test fun restoredStackKeepsSourceAndRecognizesBackNavigation() {
        val state = NavigationMotionState()
        state.moveTo("home", null, AppTab.HOY.route)
        val origin = MotionOrigin(Rect(20f, 40f, 200f, 100f))
        state.moveTo("session", origin, AppRoute.ACTIVE_SESSION)
        val scope = object : SaverScope { override fun canBeSaved(value: Any) = true }
        val saved = with(NavigationMotionState.Saver) { scope.save(state) }!!
        val restored = NavigationMotionState.Saver.restore(saved)!!
        assertEquals(origin, restored.originFor("session"))
        restored.moveTo("session", null, AppRoute.ACTIVE_SESSION)
        restored.moveTo("home", null, AppTab.HOY.route)
        assertTrue(restored.journey!!.returning)
        assertTrue(restored.sessionJourney)
        assertEquals("session", restored.journey!!.from)
        restored.updateSurfaceProgress("session", 0f)
        assertEquals(1f, restored.sourceAlphaFor("home", behindRoutineScene = true), 0f)
    }


    @Test fun sessionLayerIsReleasedWithoutLettingAnOldExitHideAReopenedSession() {
        val state = NavigationMotionState()
        state.moveTo("home", null, AppTab.HOY.route)
        state.moveTo("session-1", null, AppRoute.ACTIVE_SESSION)
        state.updateSessionLayer("session-1", true)
        state.moveTo("home", null, AppTab.HOY.route)
        state.releaseSessionLayer("session-1")
        assertFalse(state.sessionLayerVisible)
        state.moveTo("session-2", null, AppRoute.ACTIVE_SESSION)
        state.updateSessionLayer("session-2", true)
        state.updateSessionLayer("session-1", false)
        state.releaseSessionLayer("session-1")
        assertTrue(state.sessionLayerVisible)
        state.releaseSessionLayer("session-2")
        assertFalse(state.sessionLayerVisible)
    }

}
