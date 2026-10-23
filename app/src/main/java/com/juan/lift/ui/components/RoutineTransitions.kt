package com.juan.lift.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.State
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

internal const val RoutineTransformMillis = ScreenMotionMillis
internal val RoutineTransformEasing = ScreenMotionEasing
internal val RoutineDockSeparation = 18.dp
internal fun routineDockGap(progress: Float) = RoutineDockSeparation * routineMotionPhase(progress, 0.60f, 1f)

// Transient scene selection and presentation geometry. Routine data retains
// its existing owner; origins are frozen on tap, never re-read mid-animation.
internal class RoutineTransitionState {
    val cardBounds = mutableMapOf<String, Rect>()
    var viewportOrigin: Offset = Offset.Zero
    var activeRoutineId by mutableStateOf<String?>(null)
    var origin: Rect? = null
    var quickCreateBounds by mutableStateOf<Rect?>(null)
    var quickCreateVisible = false
    var quickCreateOrigin: Rect? = null
        private set
    var editControlBounds by mutableStateOf<Rect?>(null)
    val carriesQuickCreate: Boolean get() = activeRoutineId != null && quickCreateOrigin != null
    var sourceRoute: String = ""
    var sourceHasNavigation: Boolean = false
    var activateAfterSchedule: Boolean = false
    var expanded by mutableStateOf(false)
    var surfaceReady by mutableStateOf(false)
        private set
    var headerReadyForCollapse by mutableStateOf(true)
    var contentReady by mutableStateOf(true)
        private set
    private var animationOwner: Any? = null
    private var expansionState by mutableStateOf<State<Float>?>(null)
    var restoredProgress: Float = 0f
        private set
    val progress: Float get() = expansionState?.value ?: restoredProgress
    val animationTarget: Float? get() = when {
        // A cancelled opening must always be able to leave, even before either control is laid out.
        !expanded && progress <= .001f -> 0f
        expanded && !contentReady -> null
        origin != null && !surfaceReady -> null
        carriesQuickCreate && editControlBounds == null -> null
        !expanded && !headerReadyForCollapse -> null
        expanded -> 1f
        else -> 0f
    }

    fun bindAnimation(owner: Any, expansion: State<Float>) {
        animationOwner = owner
        expansionState = expansion
    }

    fun releaseAnimation(owner: Any) {
        if (animationOwner === owner) abort()
    }

    fun abort() {
        activeRoutineId = null
        origin = null
        // Restore the exact shared endpoint before releasing scene ownership.
        quickCreateOrigin?.let { quickCreateBounds = it }
        quickCreateOrigin = null
        editControlBounds = null
        surfaceReady = false
        headerReadyForCollapse = true
        contentReady = true
        expanded = false
        expansionState = null
        animationOwner = null
        restoredProgress = 0f
    }

    fun markSurfaceReady(id: String) {
        if (activeRoutineId == id) surfaceReady = true
    }

    fun markContentReady(id: String) {
        if (activeRoutineId == id) contentReady = true
    }

    fun requestClose() { expanded = false }

    fun prepare(id: String, route: String = "", activate: Boolean = false, allowCardOrigin: Boolean = true, sourceHasNavigation: Boolean = allowCardOrigin, contentReady: Boolean = true): Boolean {
        if (activeRoutineId != null) return false
        origin = if (activate || !allowCardOrigin) null else cardBounds[id]?.takeIf { it.width > 0f && it.height > 0f &&
            it.left.isFinite() && it.top.isFinite() && it.right.isFinite() && it.bottom.isFinite() }?.translate(-viewportOrigin)
        quickCreateOrigin = quickCreateBounds.takeIf { origin != null && quickCreateVisible && sourceHasNavigation }
        editControlBounds = null
        sourceRoute = route
        this.sourceHasNavigation = sourceHasNavigation
        activateAfterSchedule = activate
        surfaceReady = false
        headerReadyForCollapse = true
        this.contentReady = contentReady
        expanded = true
        activeRoutineId = id
        return true
    }

    companion object {
        val Saver = androidx.compose.runtime.saveable.listSaver<RoutineTransitionState, Any?>(
            save = { listOf(it.activeRoutineId, it.sourceRoute, it.activateAfterSchedule, it.sourceHasNavigation, it.expanded) },
            restore = { saved -> RoutineTransitionState().apply {
                activeRoutineId = saved[0] as String?
                sourceRoute = saved[1] as String
                activateAfterSchedule = saved[2] as Boolean
                sourceHasNavigation = saved.getOrNull(3) as? Boolean ?: true
                expanded = activeRoutineId != null && (saved.getOrNull(4) as? Boolean ?: true)
                contentReady = activeRoutineId == null
                restoredProgress = if (expanded) 1f else 0f
                if (!expanded) activeRoutineId = null
            } },
        )
    }
}
internal fun routineControlsReady(expansion: Float, state: RoutineTransitionState?): Boolean =
    expansion >= .99f && state?.expanded != false &&
        state?.contentReady != false &&
        (state?.activeRoutineId == null || state.progress >= .99f)

internal val LocalRoutineTransitionState = staticCompositionLocalOf<RoutineTransitionState?> { null }
internal val LocalRoutineSourceVisible = staticCompositionLocalOf { true }

@Composable
internal fun Modifier.routineCardOrigin(id: String): Modifier {
    val state = LocalRoutineTransitionState.current ?: return this
    val visibleSource = LocalRoutineSourceVisible.current
    // The expanding surface already occludes the card. Retaining its drawing underneath
    // lets the surface blend back into the real card before releasing scene ownership.
    return onGloballyPositioned { if (visibleSource) state.cardBounds[id] = Rect(it.positionInRoot(), Size(it.size.width.toFloat(), it.size.height.toFloat())) }
}

@Composable
internal fun routineExpansionProgress(expanded: Boolean): Float {
    val state = LocalRoutineTransitionState.current
    if (state?.activeRoutineId == null || state.origin == null) return if (expanded) 1f else 0f
    return state.progress
}

@Composable
internal fun routineIsClosing(): Boolean {
    val state = LocalRoutineTransitionState.current
    return state?.activeRoutineId != null && !state.expanded
}

internal fun routineMotionPhase(progress: Float, start: Float, end: Float): Float {
    val t = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal fun routineFloatingControlBounds(source: Rect, destination: Rect, progress: Float): Rect =
    androidx.compose.ui.geometry.lerp(source, destination, routineMotionPhase(progress, 0.06f, 0.94f))

// Only the source scene leaves. The real expanding surface and persistent
// controls live in their own root layers and keep their full opacity.
@Composable
internal fun Modifier.routineSourceDeparture(route: String?): Modifier {
    val state = LocalRoutineTransitionState.current ?: return this
    return graphicsLayer {
        val p = if (state.activeRoutineId != null && state.origin != null && state.sourceRoute == route) state.progress else 0f
        alpha = screenMotionSourceAlpha(p)
    }
}

internal fun routineSurfaceBounds(origin: Rect, size: Size, progress: Float): Rect {
    val p = progress.coerceIn(0f, 1f)
    return androidx.compose.ui.geometry.lerp(origin, Rect(Offset.Zero, size), p)
}

@Composable
internal fun RoutineExpandingSurface(routineId: String, progress: Float, content: @Composable BoxScope.() -> Unit) {
    val state = LocalRoutineTransitionState.current
    val origin = state?.origin.takeIf { state?.activeRoutineId == routineId }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val size = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val bounds = routineSurfaceBounds(origin ?: Rect(Offset.Zero, size), size, progress)
        val shape = RoundedCornerShape(32.dp * (1f - progress))
        val colorProgress = routineMotionPhase(progress, 0.38f, 1f)
        Box(
            Modifier.width(with(density) { bounds.width.toDp() })
                .height(with(density) { bounds.height.toDp() })
                .onGloballyPositioned { if (it.size.width > 0 && it.size.height > 0) state?.markSurfaceReady(routineId) }
                .graphicsLayer {
                    translationX = bounds.left
                    translationY = bounds.top
                    alpha = screenMotionSurfaceAlpha(progress)
                    this.shape = shape
                    clip = true
                }
                .background(lerp(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.colorScheme.background, colorProgress)),
            content = content,
        )
    }
}

@Composable
internal fun Modifier.routineDetailReveal(): Modifier {
    val progress = routineExpansionProgress(expanded = true)
    return graphicsLayer { alpha = screenMotionContentAlpha(progress) }
}

// A continuous capsule thins its neck before opening a real gap. All geometry
// is based on the measured dock; no bitmap, blur, physics simulation or overlay.
/** Restore the outer cap as a secondary volume shrinks away, instead of exposing a square edge. */
internal fun routineDockInnerRadius(height: Float, secondaryWidth: Float, progress: Float, outerRadius: Float): Float {
    val r = (height / 2f).coerceAtLeast(0f)
    val outer = outerRadius.coerceIn(0f, r)
    // A navigation slot wider than the outer radius must keep an exactly closed neck.
    // Growing a tiny inner cap there left a notch that vanished on the final frame.
    val disappearingCap = if (outer > 0f) outer * routineMotionPhase(1f - secondaryWidth / outer, 0f, 1f) else 0f
    return maxOf(r * routineMotionPhase(progress, .06f, .60f), disappearingCap)
}

internal class RoutineDockShape(private val progress: Float, private val actionWidth: Float, private val sourceTopRadius: Float = 0f, private val sourceBottomRadius: Float = 0f) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val p = progress.coerceIn(0f, 1f)
        val r = size.height / 2f
        // Width follows the real animated controls, including a secondary action shrinking to zero.
        // The miniplayer adds height, so height cannot impose a minimum action width here.
        val split = size.width - actionWidth.coerceIn(0f, size.width)
        val gap = with(density) { routineDockGap(p).toPx() }
        val left = split - gap / 2f
        val right = split + gap / 2f
        val topRadius = CornerRadius(if (sourceTopRadius > 0f) sourceTopRadius + (r - sourceTopRadius) * p else r)
        val bottomRadius = CornerRadius(if (sourceBottomRadius > 0f) sourceBottomRadius + (r - sourceBottomRadius) * p else r)
        val innerRadius = CornerRadius(routineDockInnerRadius(size.height, size.width - right, p,
            maxOf(topRadius.x, bottomRadius.x)))
        val path = Path().apply {
            addRoundRect(RoundRect(0f, 0f, left, size.height, topRadius, innerRadius, innerRadius, bottomRadius))
            addRoundRect(RoundRect(right, 0f, size.width, size.height, innerRadius, topRadius, bottomRadius, innerRadius))
            // The inner radii grow while the two volumes still touch. Their
            // shared neck reaches zero at .60, then the gap opens with zero
            // initial velocity. No temporary bridge is cut out of the path.
        }
        if (layoutDirection == LayoutDirection.Rtl) {
            val matrix = androidx.compose.ui.graphics.Matrix()
            matrix.translate(size.width, 0f)
            matrix.scale(-1f, 1f)
            path.transform(matrix)
        }
        return Outline.Generic(path)
    }
}
