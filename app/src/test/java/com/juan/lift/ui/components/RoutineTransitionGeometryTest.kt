package com.juan.lift.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import androidx.compose.runtime.mutableFloatStateOf
import org.junit.Test

class RoutineTransitionGeometryTest {
    @Test fun invalidMeasuredCardsCannotBlockAnOpeningWaitingForMissingLayout() {
        for (bounds in listOf(Rect(20f, 40f, 20f, 120f), Rect(20f, 40f, 120f, 40f),
                              Rect(Float.NaN, 40f, 120f, 140f))) {
            val state = RoutineTransitionState()
            state.cardBounds["routine"] = bounds
            state.quickCreateVisible = true
            state.quickCreateBounds = Rect(320f, 620f, 378f, 678f)
            assertTrue(state.prepare("routine"))
            assertNull(state.origin)
            assertFalse(state.carriesQuickCreate)
            assertEquals(1f, state.animationTarget)
        }
    }

    @Test fun cancellingBeforeAnyLayoutAlwaysReleasesTheOpeningAndRestoresTheSource() {
        val state = RoutineTransitionState()
        val source = Rect(320f, 620f, 378f, 678f)
        state.cardBounds["routine"] = Rect(20f, 240f, 380f, 478f)
        state.quickCreateVisible = true
        state.quickCreateBounds = source
        state.prepare("routine")
        assertNull(state.animationTarget)
        state.requestClose()
        assertEquals(0f, state.animationTarget)
        val owner = Any()
        state.bindAnimation(owner, mutableFloatStateOf(0f))
        state.releaseAnimation(owner)
        assertNull(state.activeRoutineId)
        assertFalse(state.carriesQuickCreate)
        assertEquals(source, state.quickCreateBounds)
    }

    @Test fun resizingAnOpenOrClosingRoutineDoesNotReplayOrResurrectIt() {
        val state = RoutineTransitionState()
        state.prepare("routine", "today")
        val scope = object : androidx.compose.runtime.saveable.SaverScope {
            override fun canBeSaved(value: Any) = true
        }
        fun restore() = RoutineTransitionState.Saver.restore(with(RoutineTransitionState.Saver) { scope.save(state) }!!)!!
        val opened = restore()
        assertEquals(1f, opened.restoredProgress, 0f)
        assertEquals(1f, opened.progress, 0f)
        assertEquals("routine", opened.activeRoutineId)
        assertFalse(routineControlsReady(1f, opened))
        opened.markContentReady("routine")
        assertTrue(routineControlsReady(1f, opened))
        opened.bindAnimation(Any(), mutableFloatStateOf(opened.restoredProgress))
        assertTrue(routineControlsReady(1f, opened))
        state.requestClose()
        val closing = restore()
        assertFalse(closing.expanded)
        assertNull(closing.activeRoutineId)
        assertEquals(0f, closing.progress, 0f)
        assertEquals(0f, closing.animationTarget)
        val owner = Any()
        closing.bindAnimation(owner, mutableFloatStateOf(closing.restoredProgress))
        closing.releaseAnimation(owner)
        assertNull(closing.activeRoutineId)
    }

    @Test fun secondaryVolumeShrinksIntoARoundedSingleActionWithoutASquareFlash() {
        assertEquals(28f, routineDockInnerRadius(56f, 0f, 0f, 28f), 0f)
        assertEquals(0f, routineDockInnerRadius(64f, 64f, 0f, 32f), 0f)
        assertEquals(25f, routineDockInnerRadius(50f, 112f, 1f, 25f), 0f)
        val shrinking = (56 downTo 0).map { routineDockInnerRadius(56f, it.toFloat(), 0f, 28f) }
        shrinking.zipWithNext().forEach { (a,b) ->
            assertTrue(b >= a)
            assertTrue(b - a <= 1.51f)
        }
        assertEquals(shrinking, (0..56).map { routineDockInnerRadius(56f, it.toFloat(), 0f, 28f) }.reversed())
    }
    @Test fun navigationNeckMatchesTheUnsplitSurfaceEvenWithThePlayerHeight() {
        for (height in listOf(68f, 138f)) {
            for (width in listOf(64f, 112f, 160f)) {
                assertEquals(0f, routineDockInnerRadius(height, width, 0f, 34f), 0f)
                assertEquals(0f, routineDockInnerRadius(height, width, .0001f, 34f), 0f)
            }
        }
        // A shrinking secondary volume reaches the single rounded cap smoothly.
        assertTrue(kotlin.math.abs(28f - routineDockInnerRadius(56f, .001f, 0f, 28f)) < .0001f)
    }
    @Test fun measuredSurfaceKeepsItsSourceUntilItsRealContentIsPrepared() {
        val state = RoutineTransitionState()
        val source = Rect(20f, 240f, 380f, 478f)
        state.cardBounds["routine"] = source
        state.prepare("routine", contentReady = false)
        state.markSurfaceReady("routine")
        state.cardBounds["routine"] = Rect(0f, 0f, 1f, 1f)
        assertEquals(source, state.origin)
        assertEquals(0f, state.progress, 0f)
        assertNull(state.animationTarget)
        assertFalse(routineControlsReady(1f, state))
        state.markContentReady("other")
        assertFalse(state.contentReady)
        state.markContentReady("routine")
        assertEquals(1f, state.animationTarget)
    }

    @Test fun cancellingCatalogPreparationCannotHoldOrResurrectTheOpening() {
        val state = RoutineTransitionState()
        state.prepare("routine", allowCardOrigin = false, contentReady = false)
        assertNull(state.animationTarget)
        state.requestClose()
        assertEquals(0f, state.animationTarget)
        state.markContentReady("routine")
        assertFalse(state.expanded)
        assertEquals(0f, state.animationTarget)
        val owner = Any()
        state.bindAnimation(owner, mutableFloatStateOf(0f))
        state.releaseAnimation(owner)
        state.markContentReady("routine")
        assertNull(state.activeRoutineId)
        assertEquals(0f, state.progress, 0f)
    }

    private val origin = Rect(20f, 240f, 380f, 478f)
    private val viewport = Size(400f, 800f)

    @Test fun floatingControlKeepsItsEndpointsAndRetracesTheSamePath() {
        val create = Rect(320f, 620f, 378f, 678f)
        val edit = Rect(320f, 720f, 384f, 784f)
        assertEquals(create, routineFloatingControlBounds(create, edit, 0f))
        assertEquals(edit, routineFloatingControlBounds(create, edit, 1f))
        val halfway = routineFloatingControlBounds(create, edit, 0.5f)
        assertEquals(Rect(320f, 670f, 381f, 731f), halfway)
        assertEquals(halfway, routineFloatingControlBounds(edit, create, 0.5f))
    }

    @Test fun createControlWaitsForTheRealEditSlotAndRetainsItsSourceDuringClosing() {
        val state = RoutineTransitionState()
        val source = Rect(320f, 620f, 378f, 678f)
        state.cardBounds["routine"] = origin
        state.quickCreateVisible = true
        state.quickCreateBounds = source
        state.prepare("routine")
        state.markSurfaceReady("routine")
        assertTrue(state.carriesQuickCreate)
        assertNull(state.animationTarget)
        state.quickCreateBounds = Rect(0f, 0f, 58f, 58f)
        assertEquals(source, state.quickCreateOrigin)
        state.editControlBounds = Rect(320f, 720f, 384f, 784f)
        assertEquals(1f, state.animationTarget)
        state.requestClose()
        assertEquals(0f, state.animationTarget)
        assertEquals(source, state.quickCreateOrigin)
        state.abort()
        assertFalse(state.carriesQuickCreate)
        assertEquals(source, state.quickCreateBounds)
        assertNull(state.quickCreateOrigin)
        assertNull(state.editControlBounds)
    }

    @Test fun hiddenCreateControlsAndUnmeasuredCardsUseTheRegularEditAction() {
        val state = RoutineTransitionState()
        state.quickCreateBounds = Rect(320f, 620f, 378f, 678f)
        state.cardBounds["routine"] = origin
        state.quickCreateVisible = false
        state.prepare("routine")
        assertFalse(state.carriesQuickCreate)
        state.abort()
        state.quickCreateVisible = true
        state.prepare("missing")
        assertFalse(state.carriesQuickCreate)
        assertEquals(1f, state.animationTarget)
    }

    @Test fun endpointsMatchTheRealCardAndViewport() {
        assertEquals(origin, routineSurfaceBounds(origin, viewport, 0f))
        assertEquals(Rect(0f, 0f, 400f, 800f), routineSurfaceBounds(origin, viewport, 1f))
    }

    @Test fun midpointMovesAndExpandsWithoutOvershoot() {
        assertEquals(Rect(10f, 120f, 390f, 639f), routineSurfaceBounds(origin, viewport, 0.5f))
        assertEquals(origin, routineSurfaceBounds(origin, viewport, -1f))
        assertEquals(Rect(0f, 0f, 400f, 800f), routineSurfaceBounds(origin, viewport, 2f))
    }

    @Test fun sourceCoordinatesAccountForInsetsAndRemainFrozenAfterTap() {
        val state = RoutineTransitionState()
        state.viewportOrigin = Offset(0f, 24f)
        state.cardBounds["routine"] = origin
        state.prepare("routine")
        state.cardBounds["routine"] = Rect(0f, 0f, 1f, 1f)
        assertEquals(origin.translate(Offset(0f, -24f)), state.origin)
        assertEquals("routine", state.activeRoutineId)
    }

    @Test fun missingSourceUsesTheRegularDetailInsteadOfInventingAnOrigin() {
        val state = RoutineTransitionState()
        state.prepare("missing")
        assertNull(state.origin)
        assertEquals("missing", state.activeRoutineId)
    }

    @Test fun aPartiallyScrolledCardAndDifferentViewportKeepExactEndpoints() {
        val partiallyVisible = Rect(20f, -90f, 300f, 148f)
        val landscape = Size(800f, 400f)
        assertEquals(partiallyVisible, routineSurfaceBounds(partiallyVisible, landscape, 0f))
        assertEquals(Rect(0f, 0f, 800f, 400f), routineSurfaceBounds(partiallyVisible, landscape, 1f))
    }

    @Test fun closingKeepsTheOriginUntilTheSceneReleasesIt() {
        val state = RoutineTransitionState()
        val owner = Any()
        val clock = mutableFloatStateOf(1f)
        state.cardBounds["routine"] = origin
        state.prepare("routine")
        state.bindAnimation(owner, clock)

        state.requestClose()
        assertFalse(state.expanded)
        clock.floatValue = 0f
        assertEquals(0f, state.progress)
        assertEquals("routine", state.activeRoutineId)
        assertEquals(origin, routineSurfaceBounds(state.origin!!, viewport, state.progress))

        state.releaseAnimation(owner)
        assertNull(state.activeRoutineId)
        assertNull(state.origin)
    }

    @Test fun anOldDestinationCannotClearTheNewDestinationAnimation() {
        val state = RoutineTransitionState()
        val oldOwner = Any()
        val newOwner = Any()
        state.cardBounds["routine"] = origin
        state.prepare("routine")
        state.bindAnimation(oldOwner, mutableFloatStateOf(0.3f))
        state.bindAnimation(newOwner, mutableFloatStateOf(0.6f))
        state.releaseAnimation(oldOwner)

        assertEquals("routine", state.activeRoutineId)
        assertEquals(0.6f, state.progress)
        assertEquals(origin, state.origin)
    }

    @Test fun theSourceStaysVisibleUntilItsRealSurfaceIsPlaced() {
        val state = RoutineTransitionState()
        state.cardBounds["routine"] = origin
        state.prepare("routine")
        assertFalse(state.surfaceReady)
        assertNull(state.animationTarget)
        state.markSurfaceReady("other")
        assertFalse(state.surfaceReady)
        state.markSurfaceReady("routine")
        assertTrue(state.surfaceReady)
        assertEquals(1f, state.animationTarget)
        state.abort()
        assertFalse(state.surfaceReady)
    }

    @Test fun closingAfterScrollingRetainsItsSurfaceWhileTheHeaderReturns() {
        val state = RoutineTransitionState()
        state.cardBounds["routine"] = origin
        state.prepare("routine")
        state.markSurfaceReady("routine")
        state.bindAnimation(Any(), mutableFloatStateOf(1f))
        state.headerReadyForCollapse = false
        state.requestClose()
        assertFalse(state.expanded)
        assertFalse(state.headerReadyForCollapse)
        assertNull(state.animationTarget)
        assertEquals("routine", state.activeRoutineId)
        assertEquals(1f, state.progress)
        state.headerReadyForCollapse = true
        assertEquals(0f, state.animationTarget)
        assertEquals(origin, state.origin)
    }

    @Test fun dockGapOpensOnlyAfterTheNeckFinishesAndMatchesTheRealActionSpacing() {
        assertEquals(0.dp, routineDockGap(0.60f))
        assertEquals(9f, routineDockGap(0.80f).value, 0.001f)
        assertEquals(RoutineDockSeparation, routineDockGap(1f))
        assertEquals(RoutineDockSeparation, routineDockGap(2f))
    }

    @Test fun aRapidSecondTapCannotReplaceTheClosingCardOrigin() {
        val state = RoutineTransitionState()
        state.cardBounds["routine"] = origin
        state.cardBounds["second"] = Rect(20f, 500f, 380f, 738f)
        state.prepare("routine")

        assertFalse(state.prepare("second"))
        assertEquals("routine", state.activeRoutineId)
        assertEquals(origin, state.origin)
    }

    @Test fun routineLinksDoNotReuseGeometryOfAHiddenCardOrCreateButton() {
        val state = RoutineTransitionState()
        state.cardBounds["routine"] = Rect(20f, 210f, 380f, 432f)
        state.quickCreateBounds = Rect(320f, 620f, 378f, 678f)
        state.quickCreateVisible = true
        assertTrue(state.prepare("routine", "library", allowCardOrigin = false))
        assertNull(state.origin)
        assertFalse(state.carriesQuickCreate)
        assertEquals("library", state.sourceRoute)
        assertFalse(state.sourceHasNavigation)
    }

    @Test fun contextualControlsWaitForTheRealSceneClock() {
        val state = RoutineTransitionState()
        state.prepare("routine", "library", allowCardOrigin = false)
        val clock = mutableFloatStateOf(.5f)
        state.bindAnimation(Any(), clock)
        // The contextual dock is already in its final shape, but the scene is still opening.
        assertFalse(routineControlsReady(1f, state))
        clock.floatValue = 1f
        assertTrue(routineControlsReady(1f, state))
        state.requestClose()
        assertFalse(routineControlsReady(1f, state))
    }

}
