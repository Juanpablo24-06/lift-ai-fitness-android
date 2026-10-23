package com.juan.lift.ui.navigation

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateObserver
import org.junit.Assert.*
import org.junit.Test

class DockIndicatorStateTest {
    @Test fun animationFramesInvalidateDrawingWithoutInvalidatingTheShellPresentation() {
        val indicator = DockIndicatorState(0f)
        val observer = SnapshotStateObserver { it() }
        val shell = Any()
        val drawing = Any()
        var shellInvalidations = 0
        var drawingInvalidations = 0
        var presentation: MainDockPresentation? = null
        observer.start()
        try {
            observer.observeReads(shell, { shellInvalidations++ }) {
                presentation = MainDockPresentation("today", indicator, true, null)
            }
            observer.observeReads(drawing, { drawingInvalidations++ }) { indicator.position }
            indicator.beginTravel(2f)
            for (frame in 1..120) indicator.updatePosition(frame / 60f)
            Snapshot.sendApplyNotifications()
            assertEquals(0, shellInvalidations)
            assertTrue(drawingInvalidations > 0)
            assertSame(indicator, presentation!!.indicator)
            assertEquals(2f, presentation!!.indicator.position, 0f)
        } finally {
            observer.stop()
            observer.clear()
        }
    }

    @Test fun retargetingStartsAtTheActualPagerPositionAndRepeatedFramesKeepTheSameTravel() {
        val indicator = DockIndicatorState(0f)
        indicator.beginTravel(2f)
        indicator.updatePosition(.72f)
        indicator.beginTravel(0f)
        assertEquals(.72f, indicator.travel!!.from, 0f)
        assertEquals(0f, indicator.travel!!.to, 0f)
        indicator.followTravel(1f, 0f)
        val journey = indicator.travel
        repeat(120) { indicator.followTravel(1f, 0f) }
        assertSame(journey, indicator.travel)
    }

    @Test fun invalidFramesCannotResetOrMoveTheIndicatorOutOfItsMeasuredTabs() {
        val indicator = DockIndicatorState(Float.NaN)
        assertEquals(0f, indicator.position, 0f)
        indicator.updatePosition(4f)
        indicator.updatePosition(Float.NaN)
        assertEquals(2f, indicator.position, 0f)
        indicator.beginTravel(Float.POSITIVE_INFINITY)
        assertNull(indicator.travel)
        indicator.updatePosition(-1f)
        assertEquals(0f, indicator.position, 0f)
    }
}
