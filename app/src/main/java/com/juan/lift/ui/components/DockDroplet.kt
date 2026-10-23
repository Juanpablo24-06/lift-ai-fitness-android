package com.juan.lift.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.cos
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class DockLiquidGeometry(
    val center: Float, val leftCenter: Float, val rightCenter: Float,
    val leftMass: Float, val rightMass: Float, val radius: Float,
)

data class DockLiquidTravel(val from: Float, val to: Float) {
    fun progress(position: Float): Float = if (abs(to - from) < .001f) 1f
        else ((position - from) / (to - from)).coerceIn(0f, 1f)
}

/** One transfer for the entire gesture, including Inicio -> Perfil without restarting at Entrenar. */
fun dockLiquidGeometry(position: Float, itemWidth: Float, radius: Float,
                       travel: DockLiquidTravel? = null): DockLiquidGeometry {
    val p = position.coerceAtLeast(0f)
    val from = travel?.from ?: floor(p)
    val to = travel?.to ?: (from + 1f)
    val t = DockLiquidTravel(from, to).progress(p)
    val share = ((1.0 - cos(PI * t)) * .5).toFloat()
    val r = radius.coerceAtLeast(0f)
    val center = itemWidth * (p + .5f)
    val wave = sin(PI.toFloat() * t)
    // A small transfer of volume: stay connected and avoid two attention-grabbing drops.
    val separation = min(itemWidth * abs(to - from) * .12f, r * .65f) * wave * wave
    val direction = if (to >= from) 1f else -1f
    val source = center - direction * separation * share
    val target = center + direction * separation * (1f - share)
    return if (direction > 0f) DockLiquidGeometry(center, source, target, r * r * (1f - share), r * r * share, r)
        else DockLiquidGeometry(center, target, source, r * r * share, r * r * (1f - share), r)
}

data class DockLiquidOrigin(val leftOffset: Float, val rightOffset: Float, val leftFraction: Float)
fun dockLiquidOrigin(g: DockLiquidGeometry): DockLiquidOrigin = if (g.radius <= 0f) DockLiquidOrigin(0f, 0f, 1f)
    else DockLiquidOrigin((g.leftCenter - g.center) / g.radius, (g.rightCenter - g.center) / g.radius,
        (g.leftMass / (g.radius * g.radius)).coerceIn(0f, 1f))

/** An interrupted gesture starts at its last rendered contour, rather than flashing a circle. */
fun dockLiquidBlend(origin: DockLiquidOrigin?, g: DockLiquidGeometry, progress: Float): DockLiquidGeometry {
    if (origin == null || g.radius <= 0f) return g
    val mix = routineMotionPhase(progress, 0f, .40f)
    val left = origin.leftOffset * g.radius * (1f - mix) + (g.leftCenter - g.center) * mix
    val right = origin.rightOffset * g.radius * (1f - mix) + (g.rightCenter - g.center) * mix
    val mass = g.radius * g.radius
    val leftMass = mass * origin.leftFraction * (1f - mix) + g.leftMass * mix
    return g.copy(leftCenter = g.center + left, rightCenter = g.center + right,
        leftMass = leftMass, rightMass = mass - leftMass)
}

private class LiquidDrawState {
    var travel: DockLiquidTravel? = null
    var origin: DockLiquidOrigin? = null
    var geometry: DockLiquidGeometry? = null
    var position: Float = 0f
    val contours = DockLiquidContourBuffer(samples = 64)
    val path = Path()
    var pathGeometry: DockLiquidGeometry? = null
    var pathCenterY = Float.NaN
}

/** Reused by the renderer: no boxed points or per-frame contour collections. */
internal class DockLiquidContourBuffer(samples: Int = 128) {
    private val samples = samples.coerceAtLeast(8)
    val x = FloatArray((this.samples + 1) * 3)
    val y = FloatArray(x.size)
    val ends = IntArray(this.samples + 1)
    var pointCount = 0
        private set
    var contourCount = 0
        private set

    fun update(g: DockLiquidGeometry) {
        pointCount = 0
        contourCount = 0
        val left = g.leftCenter - g.radius
        val right = g.rightCenter + g.radius
        if (!left.isFinite() || !right.isFinite() || right <= left) return
        val step = (right - left) / samples
        var active = false
        for (index in 0..samples) {
            val position = left + step * index
            val height = dockLiquidHeight(position, g)
            if (height > 0f) {
                if (!active) {
                    add(position - step, 0f)
                    active = true
                }
                add(position, height)
            } else if (active) {
                add(position, 0f)
                ends[contourCount++] = pointCount
                active = false
            }
        }
        if (active) {
            add(right, 0f)
            ends[contourCount++] = pointCount
        }
    }

    private fun add(position: Float, height: Float) {
        x[pointCount] = position
        y[pointCount] = height
        pointCount++
    }
}

/** Allocating snapshot for geometry consumers; drawing uses the reusable buffer directly. */
fun dockLiquidContours(g: DockLiquidGeometry, samples: Int = 128): List<List<Offset>> {
    val buffer = DockLiquidContourBuffer(samples)
    buffer.update(g)
    var start = 0
    return List(buffer.contourCount) { contour ->
        val end = buffer.ends[contour]
        val points = List(end - start) { index -> Offset(buffer.x[start + index], buffer.y[start + index]) }
        start = end
        points
    }
}

/** Upper contour of m1/(dx1 squared + y squared) + m2/(dx2 squared + y squared) = 1.
 * Conserving the summed mass makes either settled endpoint an exact circle.
 * Field reference: https://varun.ca/metaballs/
 */
fun dockLiquidHeight(x: Float, g: DockLiquidGeometry): Float {
    val dx1 = x.toDouble() - g.leftCenter
    val dx2 = x.toDouble() - g.rightCenter
    val a = dx1 * dx1
    val b = dx2 * dx2
    val coefficient = a + b - g.leftMass - g.rightMass
    val constant = a * b - g.leftMass * b - g.rightMass * a
    val discriminant = coefficient * coefficient - 4.0 * constant
    if (discriminant < 0.0) return 0f
    return sqrt(((-coefficient + sqrt(discriminant)) * .5).coerceAtLeast(0.0)).toFloat()
}

@Composable
fun DockDroplet(position: () -> Float, itemCount: Int, color: () -> Color, modifier: Modifier = Modifier,
                travel: () -> DockLiquidTravel? = { null }) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val frame = remember { LiquidDrawState() }
    Canvas(modifier) {
        val itemWidth = size.width / itemCount.coerceAtLeast(1)
        val radius = min(24.dp.toPx(), itemWidth * .44f)
        val p = position().coerceIn(0f, (itemCount - 1).coerceAtLeast(0).toFloat())
        val journey = travel()
        val tint = color()
        if (frame.travel != journey) {
            val interrupted = frame.travel?.let { abs(frame.position - it.to) > .001f } == true
            frame.origin = frame.geometry?.takeIf { interrupted && journey != null }?.let(::dockLiquidOrigin)
            frame.travel = journey
        }
        val geometry = dockLiquidBlend(frame.origin, dockLiquidGeometry(p, itemWidth, radius, journey),
            journey?.progress(p) ?: 1f)
        frame.geometry = geometry
        frame.position = p
        scale(if (rtl) -1f else 1f, 1f) {
            if (abs(geometry.rightCenter - geometry.leftCenter) < .01f) {
                drawCircle(tint, radius, Offset(geometry.center, size.height / 2f))
            } else {
                val centerY = size.height / 2f
                if (frame.pathGeometry != geometry || frame.pathCenterY != centerY) {
                    frame.contours.update(geometry)
                    frame.path.reset()
                    var start = 0
                    for (contour in 0 until frame.contours.contourCount) {
                        val last = frame.contours.ends[contour] - 1
                        with(frame.path) {
                            moveTo(frame.contours.x[start], centerY)
                            appendLiquidContour(frame.contours, start, last, 1, centerY, -1f)
                            appendLiquidContour(frame.contours, last, start, -1, centerY, 1f)
                            close()
                        }
                        start = last + 1
                    }
                    frame.pathGeometry = geometry
                    frame.pathCenterY = centerY
                }
                drawPath(frame.path, tint)
            }
        }
    }
}

/** Vertical endpoint tangents keep each volume rounded instead of drawing pointed sample caps. */
private fun Path.appendLiquidContour(points: DockLiquidContourBuffer, first: Int, last: Int,
                                     step: Int, centerY: Float, sign: Float) {
    var index = first
    while (index != last) {
        val nextIndex = index + step
        val previous = if (index == first) index else index - step
        val next = if (nextIndex == last) nextIndex else nextIndex + step
        val ax = points.x[index]
        val ay = points.y[index]
        val bx = points.x[nextIndex]
        val by = points.y[nextIndex]
        val c1x = if (index == first) ax else ax + (bx - points.x[previous]) / 6f
        val c1y = if (index == first) ay + (by - ay) * .55f else ay + (by - points.y[previous]) / 6f
        val c2x = if (nextIndex == last) bx else bx - (points.x[next] - ax) / 6f
        val c2y = if (nextIndex == last) by + (ay - by) * .55f else by - (points.y[next] - ay) / 6f
        cubicTo(c1x, centerY + sign * c1y, c2x, centerY + sign * c2y, bx, centerY + sign * by)
        index = nextIndex
    }
}
