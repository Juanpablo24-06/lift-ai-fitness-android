package com.juan.lift.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.min

const val ScreenMotionMillis = 320
val ScreenMotionEasing = CubicBezierEasing(0.22f, 0f, 0.28f, 1f)

// All phases consume expansion (0 = origin, 1 = full screen), in either direction.
// The origin is restored before the overlay is disposed, not on its disposal frame.
internal fun screenMotionSourceAlpha(expansion: Float): Float =
    1f - routineMotionPhase(expansion, .08f, .90f)

internal fun screenMotionSurfaceAlpha(expansion: Float): Float =
    routineMotionPhase(expansion, 0f, .12f)

internal fun screenMotionContentAlpha(expansion: Float): Float =
    routineMotionPhase(expansion, .12f, .80f)

internal fun screenMotionControlsAlpha(expansion: Float): Float =
    routineMotionPhase(expansion, .16f, .84f)

data class MotionOrigin(val bounds: Rect, val color: Color? = null)

/** A short-lived click measurement, never a second copy of screen/domain state. */
class ScreenMotionState {
    var viewportOrigin: Offset = Offset.Zero
    private var pending: MotionOrigin? = null
    private var capturedAt = 0L

    fun capture(origin: MotionOrigin) {
        pending = origin
        capturedAt = SystemClock.uptimeMillis()
    }

    fun takeOrigin(): MotionOrigin? {
        val result = pending?.takeIf { SystemClock.uptimeMillis() - capturedAt <= 500L }
        pending = null
        return result
    }
}

val LocalScreenMotionState = staticCompositionLocalOf<ScreenMotionState?> { null }

private class ClickBounds { var value: LayoutCoordinates? = null }
data class MotionClick(val modifier: Modifier, val onClick: () -> Unit)

@Composable
fun rememberMotionClick(onClick: () -> Unit, color: Color? = null): MotionClick {
    val state = LocalScreenMotionState.current
    val bounds = remember { ClickBounds() }
    val currentClick by rememberUpdatedState(onClick)
    return MotionClick(
        Modifier.onGloballyPositioned { bounds.value = it },
        {
            bounds.value?.takeIf { it.isAttached }?.boundsInRoot()?.let { state?.capture(MotionOrigin(it, color)) }
            currentClick()
        },
    )
}

/** Normalized geometry also used by the reverse transition. */
fun motionBounds(source: Rect?, size: Size, progress: Float): Rect {
    val end = Rect(Offset.Zero, size)
    val start = source?.takeIf {
        it.left.isFinite() && it.top.isFinite() && it.right.isFinite() && it.bottom.isFinite() &&
            it.width > 0f && it.height > 0f
    } ?: Rect(size.width * .08f, size.height * .12f, size.width * .92f, size.height * .94f)
    val p = progress.coerceIn(0f, 1f)
    fun mix(a: Float, b: Float) = a + (b - a) * p
    return Rect(mix(start.left, end.left), mix(start.top, end.top), mix(start.right, end.right), mix(start.bottom, end.bottom))
}

private class MotionSurfaceShape(private val origin: Rect?, private val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val bounds = motionBounds(origin, size, progress)
        val sourceRadius = min(origin?.height ?: (64f * density.density), origin?.width ?: size.width) / 2f
        val radius = sourceRadius.coerceAtMost(32f * density.density) * (1f - progress)
        return Outline.Rounded(RoundRect(bounds, CornerRadius(radius, radius)))
    }
}

/** Clips the real, interactive destination; at 1 there is no scale, offset or extra surface. */
@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun MotionSurface(
    progress: Float,
    origin: MotionOrigin?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = LocalScreenMotionState.current
    var rootPosition by remember { mutableStateOf(state?.viewportOrigin ?: Offset.Zero) }
    val p = progress.coerceIn(0f, 1f)
    val localBounds = origin?.bounds?.translate(-rootPosition)
    val background = MaterialTheme.colorScheme.background
    val sourceColor = origin?.color ?: MaterialTheme.colorScheme.surfaceContainerLow
    Box(
        modifier.fillMaxSize()
            .onGloballyPositioned { rootPosition = it.positionInRoot() }
            .graphicsLayer { alpha = screenMotionSurfaceAlpha(p) }
            .clip(MotionSurfaceShape(localBounds, p))
            .screenMotionInputShield(p)
            .background(lerp(sourceColor, background, routineMotionPhase(p, .15f, .85f))),
    ) {
        Box(Modifier.fillMaxSize().graphicsLayer {
            val reveal = screenMotionContentAlpha(p)
            alpha = reveal
            // Settle before the endpoint. Another shared element starting/finishing must
            // never toggle the transform of this entire screen.
            translationY = (1f - reveal) * 8f * density
        }) { content() }
    }
}

fun Modifier.screenMotionInputShield(progress: Float): Modifier =
    if (progress >= .999f) this else pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
    }

private class OverlayOpening {
    var visible = false
    var origin: MotionOrigin? = null
}

@Composable
fun AnimatedVisibilityScope.screenMotionProgress(label: String): Float {
    val value by transition.animateFloat(
        transitionSpec = { tween(ScreenMotionMillis, easing = ScreenMotionEasing) },
        label = label,
    ) { if (it == EnterExitState.Visible) 1f else 0f }
    return value
}

/** Local full-screen overlays use the same clock as navigation and retain content until exit ends. */
@Composable
fun LiftScreenOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = LocalScreenMotionState.current
    val opening = remember { OverlayOpening() }
    if (visible && !opening.visible) opening.origin = state?.takeOrigin() ?: opening.origin
    opening.visible = visible
    AnimatedVisibility(visible, modifier, enter = EnterTransition.None, exit = ExitTransition.None) {
        SharedMotionDestination(this) {
            MotionSurface(screenMotionProgress("localScreenExpansion"), opening.origin, content = content)
        }
    }
}
