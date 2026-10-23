package com.juan.lift.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.components.LocalScreenMotionState
import com.juan.lift.ui.components.MotionOrigin
import com.juan.lift.ui.components.screenMotionInputShield
import com.juan.lift.ui.components.ScreenMotionMillis
import com.juan.lift.ui.components.ScreenMotionEasing
import com.juan.lift.ui.components.LocalRoutineSourceVisible
import com.juan.lift.ui.components.LocalRoutineTransitionState
import com.juan.lift.ui.components.routineFloatingControlBounds
import com.juan.lift.ui.components.routineMotionPhase
import kotlin.math.roundToInt

// LiftApp owns Entrenar's create menu and callbacks. Its floating
// surface stays above both the expanding routine and the persistent dock.
internal data class QuickCreatePresentation(
    val owner: Any,
    val visible: Boolean,
    val expanded: Boolean,
    val onToggle: () -> Unit,
    val onCreateRoutine: () -> Unit,
    val onCreateExercise: () -> Unit,
)

@Composable
internal fun RegisterQuickCreate(
    visible: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCreateRoutine: () -> Unit,
    onCreateExercise: () -> Unit,
) {
    val dock = LocalRoutineDockState.current ?: return
    val transition = LocalRoutineTransitionState.current
    val sourceVisible = LocalRoutineSourceVisible.current && visible
    val owner = remember { Any() }
    val toggle = rememberUpdatedState(onToggle)
    val createRoutine = rememberUpdatedState(onCreateRoutine)
    val createExercise = rememberUpdatedState(onCreateExercise)
    val callbacks = remember(owner) {
        listOf<() -> Unit>({ toggle.value() }, { createRoutine.value() }, { createExercise.value() })
    }
    val presentation = remember(owner, sourceVisible, expanded) {
        QuickCreatePresentation(owner, sourceVisible, expanded, callbacks[0], callbacks[1], callbacks[2])
    }
    SideEffect {
        dock.quickCreate = presentation
        transition?.quickCreateVisible = sourceVisible
    }
    DisposableEffect(dock, transition, owner) {
        onDispose {
            if (dock.quickCreate?.owner === owner) {
                dock.quickCreate = null
                transition?.quickCreateVisible = false
            }
        }
    }
}

/** Align to the actual persistent surface, including its optional miniplayer. */
internal fun quickCreateAnchor(dock: Rect, controlSize: Float, gap: Float, inset: Float): Rect =
    Rect(dock.right - inset - controlSize, dock.top - gap - controlSize,
        dock.right - inset, dock.top - gap)

@Composable
internal fun QuickCreateControlHost(visible: Boolean, modifier: Modifier = Modifier, controlsEnabled: Boolean = true) {
    val transition = LocalRoutineTransitionState.current ?: return
    val dock = LocalRoutineDockState.current ?: return
    val create = dock.quickCreate
    val carrying = transition.carriesQuickCreate
    val active = transition.activeRoutineId != null
    val density = LocalDensity.current
    val screenMotion = LocalScreenMotionState.current
    val anchor = dock.navigationBounds?.let {
        with(density) { quickCreateAnchor(it, 58.dp.toPx(), 18.dp.toPx(), 6.dp.toPx()) }
    }
    SideEffect {
        if (!active && create?.visible == true && anchor != null) transition.quickCreateBounds = anchor
    }
    // Remain mounted at the exact source endpoint until both surfaces exist.
    val source = if (carrying) transition.quickCreateOrigin else anchor
    val destination = transition.editControlBounds
    val presentation = dock.routine.takeIf { carrying }
    val p = if (carrying) transition.progress else 0f
    val bounds = source?.let {
        if (carrying && destination != null) routineFloatingControlBounds(it, destination, p) else it
    }
    val show = visible && bounds != null && (carrying || (!active && create?.visible == true))
    val visibility by animateFloatAsState(if (show) 1f else 0f,
        tween(ScreenMotionMillis, easing = ScreenMotionEasing), label = "quickCreateVisibility")
    val controlAlpha = if (carrying) 1f else routineMotionPhase(visibility, 0f, .80f)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var hostOrigin by remember { mutableStateOf(Offset.Zero) }
    Box(modifier.fillMaxSize().zIndex(3f).onGloballyPositioned { hostOrigin = it.positionInRoot() }) {
        if (bounds != null && (show || visibility > 0f)) {
            val colorPhase = routineMotionPhase(p, 0.40f, 0.96f)
            val background = androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.surfaceContainerLow, colorPhase)
            AnimatedVisibility(
                visible = show && controlsEnabled && !active && create?.expanded == true,
                modifier = Modifier.align(AbsoluteAlignment.TopLeft).absoluteOffset {
                    IntOffset(((if (rtl) bounds.left else bounds.right) - hostOrigin.x).roundToInt(),
                        (bounds.top - hostOrigin.y - with(density) { 12.dp.toPx() }).roundToInt())
                }.graphicsLayer {
                    translationX = if (rtl) 0f else -size.width
                    translationY = -size.height
                },
                enter = fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.96f),
                exit = fadeOut(tween(150)) + scaleOut(tween(180), targetScale = 0.97f),
            ) {
                Column(Modifier.width(IntrinsicSize.Max), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // The menu closes when navigating. Both journeys must return to the
                    // real +, rather than to a disappearing option's label or icon.
                    QuickCreateAction("Nuevo ejercicio", Icons.Rounded.FitnessCenter, {
                        screenMotion?.capture(MotionOrigin(bounds, background))
                        create?.onCreateExercise?.invoke()
                    })
                    QuickCreateAction("Nueva rutina", Icons.Rounded.Edit, {
                        screenMotion?.capture(MotionOrigin(bounds, background))
                        create?.onCreateRoutine?.invoke()
                    })
                }
            }
            Box(
                Modifier.align(AbsoluteAlignment.TopLeft).absoluteOffset { IntOffset((bounds.left - hostOrigin.x).roundToInt(), (bounds.top - hostOrigin.y).roundToInt()) }
                    .width(with(density) { bounds.width.toDp() })
                    .height(with(density) { bounds.height.toDp() })
                    .graphicsLayer { alpha = controlAlpha }
                    .screenMotionInputShield(if (show && controlsEnabled && controlAlpha >= .999f) 1f else 0f),
            ) {
                RoutineSecondaryControl(
                    presentation = presentation,
                    expansion = p,
                    modifier = Modifier.fillMaxSize(),
                    background = background,
                    morphFromCreate = true,
                    createExpanded = create?.expanded == true && !active,
                    onCreateToggle = { create?.onToggle?.invoke() },
                )
            }
        }
    }
}

// Both arms remain visible: they turn into the pencil's two edges. The cap
// and nib join as the movement finishes, rather than swapping two icons.
@Composable
internal fun CreateEditGlyph(progress: Float, tint: Color, description: String, modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = description }) {
        val p = progress.coerceIn(0f, 1f)
        fun point(x: Float, y: Float) = Offset(x * size.width / 24f, y * size.height / 24f)
        fun moving(x: Float, y: Float, endX: Float, endY: Float) =
            androidx.compose.ui.geometry.lerp(point(x, y), point(endX, endY), p)
        val firstStart = moving(12f, 4f, 5f, 16f)
        val firstEnd = moving(12f, 20f, 16f, 5f)
        val secondStart = moving(4f, 12f, 8f, 19f)
        val secondEnd = moving(20f, 12f, 19f, 8f)
        val stroke = 2f * size.width / 24f
        drawLine(tint, firstStart, firstEnd, stroke, StrokeCap.Round)
        drawLine(tint, secondStart, secondEnd, stroke, StrokeCap.Round)
        val joinAlpha = routineMotionPhase(p, 0.38f, 1f)
        val joins = Path().apply {
            moveTo(firstStart.x, firstStart.y)
            val nib = point(4f, 20f)
            lineTo(nib.x, nib.y)
            lineTo(secondStart.x, secondStart.y)
            moveTo(firstEnd.x, firstEnd.y)
            lineTo(secondEnd.x, secondEnd.y)
            val capStart = point(14f, 7f)
            val capEnd = point(17f, 10f)
            moveTo(capStart.x, capStart.y)
            lineTo(capEnd.x, capEnd.y)
        }
        drawPath(joins, tint, alpha = joinAlpha, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
@Composable
internal fun QuickCreateAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.noRippleClickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 3.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
        }
    }
}
