package com.juan.lift.ui.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenMotionGeometryTest {
    @Test fun reusableContourStorageKeepsTheAnalyticShapeWithoutRetainingPreviousVolumes() {
        val buffer = DockLiquidContourBuffer(128)
        val x = buffer.x
        val y = buffer.y
        val ends = buffer.ends
        for (frame in 0..200) {
            val geometry = dockLiquidGeometry(frame / 100f, 104f, 24f, DockLiquidTravel(0f, 2f))
            buffer.update(geometry)
            org.junit.Assert.assertSame(x, buffer.x)
            org.junit.Assert.assertSame(y, buffer.y)
            org.junit.Assert.assertSame(ends, buffer.ends)
            assertTrue(buffer.contourCount in 1..2)
            var start = 0
            for (contour in 0 until buffer.contourCount) {
                val end = buffer.ends[contour]
                assertTrue(end - start >= 3)
                assertEquals(0f, buffer.y[start], 0f)
                assertEquals(0f, buffer.y[end - 1], 0f)
                for (index in start + 1 until end - 1) {
                    assertTrue(buffer.x[index].isFinite() && buffer.y[index] > 0f)
                    assertTrue(buffer.x[index] >= buffer.x[index - 1])
                    assertEquals(dockLiquidHeight(buffer.x[index], geometry), buffer.y[index], 0f)
                }
                start = end
            }
            assertEquals(buffer.pointCount, start)
        }
        buffer.update(DockLiquidGeometry(0f, 0f, 0f, 0f, 0f, 0f))
        assertEquals(0, buffer.pointCount)
        assertEquals(0, buffer.contourCount)
    }

    @Test fun homeToProfileHasOneTransferAndDoesNotResetItsShapeAtTrain() {
        val travel = DockLiquidTravel(0f, 2f)
        val middle = dockLiquidGeometry(1f, 104f, 24f, travel)
        assertEquals(1, dockLiquidContours(middle).size)
        assertTrue(middle.rightCenter - middle.leftCenter <= middle.radius * .65f + .001f)
        val before = dockLiquidGeometry(.99999f, 104f, 24f, travel)
        val after = dockLiquidGeometry(1.00001f, 104f, 24f, travel)
        assertEquals(before.leftCenter, after.leftCenter, .01f)
        assertEquals(before.leftMass, after.leftMass, .01f)
        assertTrue(dockLiquidHeight(middle.center, middle) >= middle.radius * .94f)
        for (position in listOf(0f, 2f)) {
            val end = dockLiquidGeometry(position, 104f, 24f, travel)
            assertEquals(24f, dockLiquidHeight(end.center, end), .001f)
        }
    }

    @Test fun fullLiquidJourneyRetracesItsContourAcrossWidthsAndDirections() {
        for (width in listOf(64f, 104f, 240f)) {
            for (frame in 0..100) {
                val p = frame / 50f
                val forward = dockLiquidGeometry(p, width, 24f, DockLiquidTravel(0f, 2f))
                val backward = dockLiquidGeometry(p, width, 24f, DockLiquidTravel(2f, 0f))
                assertEquals(forward.leftCenter, backward.leftCenter, .001f)
                assertEquals(forward.rightCenter, backward.rightCenter, .001f)
                assertEquals(576f, forward.leftMass + forward.rightMass, .001f)
                for (sample in -70..70) {
                    assertEquals(dockLiquidHeight(forward.center + sample, forward),
                        dockLiquidHeight(backward.center + sample, backward), .02f)
                }
            }
        }
    }

    @Test fun interruptingLiquidKeepsTheLastContourAndFinishesAtTheNewTarget() {
        val old = dockLiquidGeometry(.8f, 104f, 24f, DockLiquidTravel(0f, 2f))
        val origin = dockLiquidOrigin(old)
        val first = dockLiquidGeometry(.8f, 104f, 24f, DockLiquidTravel(.8f, 0f))
        val retained = dockLiquidBlend(origin, first, 0f)
        assertEquals(old.leftCenter, retained.leftCenter, .001f)
        assertEquals(old.rightCenter, retained.rightCenter, .001f)
        assertEquals(old.leftMass, retained.leftMass, .001f)
        val last = dockLiquidGeometry(0f, 104f, 24f, DockLiquidTravel(.8f, 0f))
        assertEquals(last, dockLiquidBlend(origin, last, 1f))
        assertEquals(24f, dockLiquidHeight(last.center, last), .001f)
    }

    @Test fun expansionStartsAtMeasuredControlAndEndsAtViewport() {
        val source = Rect(20f, 550f, 270f, 608f)
        val size = Size(360f, 720f)
        assertEquals(source, motionBounds(source, size, 0f))
        assertEquals(Rect(0f, 0f, 360f, 720f), motionBounds(source, size, 1f))
    }

    @Test fun expansionAndCollapseUseIdenticalIntermediateGeometry() {
        val source = Rect(22f, 210f, 338f, 432f)
        val size = Size(360f, 720f)
        val opening = (0..100).map { motionBounds(source, size, it / 100f) }
        val closing = (100 downTo 0).map { motionBounds(source, size, it / 100f) }
        assertEquals(opening, closing.reversed())
        opening.zipWithNext().forEach { (before, after) ->
            assertTrue(after.width >= before.width)
            assertTrue(after.height >= before.height)
        }
    }

    @Test fun invalidOrAbsentSourcesHaveFiniteResponsiveFallback() {
        listOf(Size(320f, 640f), Size(840f, 420f), Size(1280f, 800f)).forEach { size ->
            val invalid = Rect(Float.NaN, 0f, 0f, 0f)
            assertEquals(motionBounds(null, size, .5f), motionBounds(invalid, size, .5f))
            assertEquals(Rect(0f, 0f, size.width, size.height), motionBounds(null, size, 1f))
        }
    }

    @Test fun liquidEndpointsAreExactCircles() {
        for (position in 0..2) {
            val g = dockLiquidGeometry(position.toFloat(), 104f, 24f)
            assertEquals(24f, dockLiquidHeight(g.center, g), .001f)
            assertEquals(0f, dockLiquidHeight(g.center + 24f, g), .001f)
            assertEquals(0f, dockLiquidHeight(g.center - 24f, g), .001f)
        }
    }

    @Test fun liquidStaysConnectedWithSubtleDeformationAcrossScreenWidths() {
        for (width in listOf(64f, 104f, 240f)) {
            val g = dockLiquidGeometry(.5f, width, 24f)
            assertTrue(dockLiquidHeight(g.center, g) >= g.radius * .94f)
            assertTrue(g.rightCenter - g.leftCenter <= g.radius * .65f + .001f)
            assertTrue(dockLiquidHeight(g.leftCenter, g) > 0f)
            assertTrue(dockLiquidHeight(g.rightCenter, g) > 0f)
            val contours = dockLiquidContours(g)
            assertEquals(1, contours.size)
            assertEquals(1, dockLiquidContours(dockLiquidGeometry(0f, width, 24f)).size)
        }
    }

    @Test fun liquidRemainsFiniteAndConservesMassAcrossScreenWidths() {
        for (width in listOf(64f, 104f, 240f)) {
            for (frame in 0..200) {
                val g = dockLiquidGeometry(frame / 100f, width, 24f)
                assertEquals(576f, g.leftMass + g.rightMass, .001f)
                for (sample in -60..60) {
                    val height = dockLiquidHeight(g.center + sample, g)
                    assertTrue(height.isFinite())
                    assertTrue(height in 0f..24.001f)
                }
            }
        }
    }

    @Test fun liquidIsContinuousWhenCrossingTheMiddleTabAndReversing() {
        val before = dockLiquidGeometry(.99999f, 104f, 24f)
        val after = dockLiquidGeometry(1.00001f, 104f, 24f)
        assertEquals(before.center, after.center, .01f)
        // Compare the contour relative to its moving center; a fixed circle tangent
        // amplifies normal subpixel translation, rather than measuring a shape jump.
        for (sample in -30..30) {
            assertEquals(dockLiquidHeight(before.center + sample, before), dockLiquidHeight(after.center + sample, after), .035f)
        }
        val forward = (0..200).map { dockLiquidGeometry(it / 100f, 104f, 24f) }
        val backward = (200 downTo 0).map { dockLiquidGeometry(it / 100f, 104f, 24f) }
        assertEquals(forward, backward.reversed())
    }

}
