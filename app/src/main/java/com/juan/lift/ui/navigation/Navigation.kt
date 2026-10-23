package com.juan.lift.ui.navigation

import android.net.Uri
import com.juan.lift.ui.components.screenMotionInputShield
import com.juan.lift.ui.components.DockDroplet
import com.juan.lift.ui.components.ScreenMotionMillis
import com.juan.lift.ui.components.ScreenMotionEasing
import androidx.compose.animation.core.LinearEasing
import com.juan.lift.ui.components.RoutineDockSeparation
import com.juan.lift.ui.components.routineDockGap
import androidx.compose.animation.animateColor
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.juan.lift.data.ActiveWorkoutSessionPreview
import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.SavedExercise
import com.juan.lift.ui.components.ExerciseVisual
import com.juan.lift.ui.components.sharedLiftElement
import com.juan.lift.ui.components.sharedLiftText
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.liftIsDark
import kotlinx.coroutines.delay
import com.juan.lift.ui.components.RoutineDockShape
import com.juan.lift.ui.components.routineMotionPhase
import com.juan.lift.ui.components.screenMotionSourceAlpha
import com.juan.lift.ui.components.screenMotionControlsAlpha
import com.juan.lift.ui.theme.LiftAccentGreen
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ime
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.PI

// ── Destinations ─────────────────────────────────────────────────────────

enum class AppTab(
    val route: String,
    val label: String,
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    HOY("today", "Inicio", Icons.Outlined.Home, Icons.Rounded.Home),
    ENTRENAR("train", "Entrenar", Icons.Outlined.FitnessCenter, Icons.Rounded.FitnessCenter),
    PERFIL("profile", "Perfil", Icons.Outlined.Person, Icons.Rounded.Person),
}

object AppRoute {
    const val RUTINAS = "routines"
    const val PROGRESO = "progress"
    const val PROGRESS_SESSIONS = "progress_sessions"
    const val PROGRESS_TIME = "progress_time"
    const val PROGRESS_STREAK = "progress_streak"
    const val PROGRESS_VOLUME = "progress_volume"
    const val WEEK_DETAIL = "week_detail"
    const val CREAR_RUTINA_1 = "create_routine_step_1"
    const val CREAR_RUTINA_ADD_EXERCISE = "create_routine_add_exercise/{section}"
    const val BIBLIOTECA_EJERCICIOS = "exercise_library"
    const val CREAR_EJERCICIO = "create_exercise"
    const val CREAR_EJERCICIO_EQUIPMENT = "create_exercise/equipment"
    const val CREAR_EJERCICIO_PRIMARY_MUSCLE = "create_exercise/primary_muscle"
    const val CREAR_EJERCICIO_SECONDARY_MUSCLES = "create_exercise/secondary_muscles"
    const val CREAR_EJERCICIO_TRACKING_TYPE = "create_exercise/tracking_type"
    const val ADD_MEASURE = "add_measure"
    const val ACTIVE_SESSION = "active_session"
    const val ROUTINE_DETAIL = "routine_detail/{routineId}?activateAfterSchedule={activateAfterSchedule}"
    fun createRoutineAddExercise(section: String): String = "create_routine_add_exercise/${Uri.encode(section)}"
    fun routineDetail(routineId: String, activateAfterSchedule: Boolean = false): String =
        "routine_detail/${Uri.encode(routineId)}?activateAfterSchedule=$activateAfterSchedule"
}

// ── Bottom Navigation Bar ────────────────────────────────────────────────

private object BottomDockDimensions {
    // Product contract: keep the active-session dock compact. These values
    // deliberately exclude the Android navigation inset and must not grow to
    // accommodate new actions; controls adapt inside the fixed session row.
    val SessionRowHeight = 70.dp
    val NavigationRowHeight = 68.dp
    val ExpandedOverlayHeight = 162.dp
    val ExpandedScrimHeight = 154.dp
}

@Composable
internal fun BottomNavBar(
    contextPresentation: ContextDockPresentation? = null,
    contextPending: Boolean = false,
    controlsEnabled: Boolean = true,
    routinePresentation: RoutineDockPresentation? = null,
    routineProgress: Float = 0f,
    currentRoute: String,
    indicator: DockIndicatorState?,
    onNavigate: (String) -> Unit,
    activeSessionPreview: ActiveWorkoutSessionPreview? = null,
    activeSessionSnapshot: ActiveWorkoutSessionSnapshot? = null,
    activeExercise: SavedExercise? = null,
    onOpenActiveSession: () -> Unit = {},
    onOpenSessionExercise: (SavedExercise) -> Unit = {},
    onToggleSessionPause: () -> Unit = {},
    onSubtractRest: () -> Unit = {},
    onAddRest: () -> Unit = {},
    onAdvanceStage: () -> Unit = {},
    onRequestFinish: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val dockState = LocalRoutineDockState.current
    val navBottom = with(density) { dockNavigationInset(WindowInsets.navigationBars.getBottom(this), WindowInsets.ime.getBottom(this)).toDp() }
    val tabs = AppTab.entries
    val fallbackIndicator = remember { DockIndicatorState(tabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0).toFloat()) }
    val indicatorState = indicator ?: fallbackIndicator
    val navSurface = MaterialTheme.colorScheme.surfaceContainerLow
    val dockBackground = MaterialTheme.colorScheme.background
    val indicatorAccents = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
    )
    var retainedSessionPreview by remember { mutableStateOf(activeSessionPreview) }
    var retainedContext by remember { mutableStateOf(contextPresentation) }
    var retainedRoutine by remember { mutableStateOf(routinePresentation) }
    SideEffect {
        activeSessionPreview?.let { retainedSessionPreview = it }
        contextPresentation?.let { retainedContext = it }
        routinePresentation?.let { retainedRoutine = it }
    }
    val displayedSessionPreview = activeSessionPreview ?: retainedSessionPreview
    val displayedContext = contextPresentation ?: retainedContext
    val displayedRoutine = routinePresentation ?: retainedRoutine
    val p = routineProgress.coerceIn(0f, 1f)
    val layoutDirection = LocalLayoutDirection.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .height(navBottom + BottomDockDimensions.ExpandedOverlayHeight),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Keep a comfortable 16 dp side margin on phones while allowing the
        // dock to use the width available on wider screens.
        val capsuleWidth = (maxWidth - 32.dp).coerceAtMost(392.dp)
        val capsuleLift = 8.dp
        val computedGeometry = dockGeometry(capsuleWidth.value, p, routinePresentation?.editing == true,
            activeSessionPreview != null, contextPresentation)
        val routineColor = when {
            routinePresentation == null || routinePresentation.editing -> navSurface
            routinePresentation.canStart -> LiftAccentGreen
            else -> MaterialTheme.colorScheme.surfaceContainerHighest
        }
        val computed = DockVisualTarget(computedGeometry,
            contextPresentation?.primary?.color ?: lerp(navSurface, routineColor, routineMotionPhase(p, .15f, .95f)),
            contextPresentation?.secondary?.color ?: if (routinePresentation?.editing == true)
                lerp(navSurface, LiftAccentGreen, p) else navSurface,
            if (contextPresentation != null) computedGeometry.rowHeight / 2f
            else (if (activeSessionPreview != null) 26f else 34f) * (1f - p) + 32f * p,
            34f * (1f - computedGeometry.contextMix) + computedGeometry.rowHeight / 2f * computedGeometry.contextMix)
        var lastResolved by remember { mutableStateOf(computed) }
        SideEffect { if (!contextPending) lastResolved = computed }
        // Registration may arrive one composition after the destination. Keep the old surface
        // instead of hiding it or growing a newly created miniplayer for that single frame.
        val target = if (contextPending) lastResolved else computed
        val routineScene = com.juan.lift.ui.components.LocalRoutineTransitionState.current
        val followsCardClock = routineScene?.activeRoutineId != null && routineScene.sourceHasNavigation &&
            contextPresentation == null && !contextPending
        val clock = updateTransition(target, label = "persistentDockGeometry")
        val millis = if (followsCardClock) 0 else ScreenMotionMillis
        val animatedRowHeight by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "rowHeight") { it.geometry.rowHeight }
        val animatedPlayerHeight by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "playerHeight") { it.geometry.playerHeight }
        val animatedSecondaryWidth by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "secondaryWidth") { it.geometry.secondaryWidth }
        val animatedSplit by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "split") { it.geometry.split }
        val animatedRoutineMix by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "routineControls") { it.geometry.routineMix }
        val animatedContextMix by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "contextControls") { it.geometry.contextMix }
        val animatedTopRadius by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "topRadius") { it.topRadius }
        val animatedBottomRadius by clock.animateFloat({ tween(millis, easing = ScreenMotionEasing) }, label = "bottomRadius") { it.bottomRadius }
        val animatedPrimaryColor by clock.animateColor({ tween(millis, easing = ScreenMotionEasing) }, label = "primaryColor") { it.primaryColor }
        val animatedSecondaryColor by clock.animateColor({ tween(millis, easing = ScreenMotionEasing) }, label = "secondaryColor") { it.secondaryColor }
        // A changing card frame is already animated. Feeding it through another Transition
        // deferred its rendering by a frame and changed clocks again at the endpoints.
        val rowHeight = if (followsCardClock) target.geometry.rowHeight else animatedRowHeight
        val playerHeight = if (followsCardClock) target.geometry.playerHeight else animatedPlayerHeight
        val secondaryWidth = if (followsCardClock) target.geometry.secondaryWidth else animatedSecondaryWidth
        val split = if (followsCardClock) target.geometry.split else animatedSplit
        val routineMix = if (followsCardClock) target.geometry.routineMix else animatedRoutineMix
        val contextMix = if (followsCardClock) target.geometry.contextMix else animatedContextMix
        val topRadius = if (followsCardClock) target.topRadius else animatedTopRadius
        val bottomRadius = if (followsCardClock) target.bottomRadius else animatedBottomRadius
        val primaryColor = if (followsCardClock) target.primaryColor else animatedPrimaryColor
        val secondaryColor = if (followsCardClock) target.secondaryColor else animatedSecondaryColor
        val gap = routineDockGap(split).value
        val shape = RoutineDockShape(split,
            with(density) { (secondaryWidth + gap / 2f).dp.toPx() },
            with(density) { topRadius.dp.toPx() }, with(density) { bottomRadius.dp.toPx() })
        SideEffect {
            // Dispose only after the actual geometry has settled, including retargeting.
            // A wall-clock delay can expire a frame before the last contraction is drawn.
            if (!clock.isRunning) {
                if (activeSessionPreview == null && playerHeight == 0f) retainedSessionPreview = null
                if (contextPresentation == null && contextMix == 0f) retainedContext = null
                if (routinePresentation == null && routineMix == 0f) retainedRoutine = null
            }
        }
        val ready = controlsEnabled && !contextPending && (followsCardClock || !clock.isRunning) &&
            (p == 0f || p >= .999f) && (routineScene?.activeRoutineId == null ||
            (routineScene.expanded && routineScene.progress >= .999f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // This layer belongs to the full edge-to-edge overlay. It must
                // continue through the system navigation area to the screen
                // edge; anchoring it above navBottom creates a visible cutoff.
                .height(navBottom + BottomDockDimensions.ExpandedScrimHeight)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to dockBackground.copy(alpha = 0f),
                            0.30f to dockBackground.copy(alpha = 0f),
                            0.42f to dockBackground.copy(alpha = 0.02f),
                            0.62f to dockBackground.copy(alpha = 0.35f),
                            0.78f to dockBackground.copy(alpha = 0.75f),
                            1f to dockBackground,
                        ),
                    ),
                ),
        )
        Surface(
            modifier = Modifier
                        .width(capsuleWidth)
                        .height((playerHeight + rowHeight).dp)
                // Keep the capsule just above Android's real bottom inset,
                // with only a small product-level visual lift.
                .offset(y = -navBottom - capsuleLift)
                .clip(shape)
                .onGloballyPositioned {
                    if (routineMix == 0f && contextMix == 0f) {
                        dockState?.navigationBounds = androidx.compose.ui.geometry.Rect(it.positionInRoot(),
                            Size(it.size.width.toFloat(), it.size.height.toFloat()))
                    }
                }
                .screenMotionInputShield(if (ready) 1f else 0f)
                .background(navSurface)
                .drawBehind {
                    val primaryWidth = (size.width - (secondaryWidth + gap).dp.toPx()).coerceAtLeast(0f)
                    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - primaryWidth else 0f
                    drawRect(primaryColor, topLeft = androidx.compose.ui.geometry.Offset(x, 0f), size = Size(primaryWidth, size.height))
                    val sx = if (layoutDirection == LayoutDirection.Rtl) 0f else size.width - secondaryWidth.dp.toPx()
                    drawRect(secondaryColor, topLeft = androidx.compose.ui.geometry.Offset(sx, 0f), size = Size(secondaryWidth.dp.toPx(), size.height))
                    // A single-action footer fills the whole continuing capsule.
                    if (split <= 0f && contextMix > 0f) drawRect(primaryColor)

                },
            shape = shape,
            color = Color.Transparent,
        ) {
            Column(Modifier.fillMaxSize().clipToBounds()) {
                displayedSessionPreview?.let { preview ->
                    SessionMiniRow(
                        preview = preview, rowHeight = playerHeight.dp,
                        rowAlpha = (playerHeight / 70f).coerceIn(0f, 1f),
                        onOpen = onOpenActiveSession, activeSessionSnapshot = activeSessionSnapshot,
                        activeExercise = activeExercise, onToggleSessionPause = onToggleSessionPause,
                        onOpenExercise = onOpenSessionExercise,
                        onSubtractRest = onSubtractRest, onAddRest = onAddRest,
                        onAdvanceStage = onAdvanceStage, onRequestFinish = onRequestFinish,
                    )
                }
                Box(Modifier.height(rowHeight.dp).fillMaxWidth()) {
                    val leaving = maxOf(routineMix, contextMix)
                    if (leaving < .90f) DockNavigationItems(
                        currentRoute, indicatorState, indicatorAccents, navSurface,
                        onNavigate = { if (ready && leaving == 0f) onNavigate(it) },
                        modifier = Modifier.graphicsLayer {
                            alpha = screenMotionSourceAlpha(leaving)
                            translationY = -6.dp.toPx() * leaving
                        })
                    displayedRoutine?.let { actions ->
                        val reveal = screenMotionControlsAlpha(routineMix)
                        // Keep the real Edit slot measured even before the first animation frame.
                        // The card and floating + need its coordinates to start their shared journey.
                        RoutineDockActions(actions, routineMix, Modifier.graphicsLayer {
                            alpha = reveal
                            translationY = 6.dp.toPx() * (1f - reveal)
                        }, secondaryWidth = secondaryWidth, gap = gap)
                    }
                    displayedContext?.let { actions ->
                        val reveal = screenMotionControlsAlpha(contextMix)
                        if (reveal > 0f) ContextDockActions(actions, secondaryWidth, gap, ready,
                            Modifier.graphicsLayer { alpha = reveal; translationY = 6.dp.toPx() * (1f - reveal) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionMiniRow(
    preview: ActiveWorkoutSessionPreview,
    rowHeight: androidx.compose.ui.unit.Dp,
    rowAlpha: Float,
    onOpen: () -> Unit,
    activeSessionSnapshot: ActiveWorkoutSessionSnapshot?,
    activeExercise: SavedExercise?,
    onOpenExercise: (SavedExercise) -> Unit,
    onToggleSessionPause: () -> Unit,
    onSubtractRest: () -> Unit,
    onAddRest: () -> Unit,
    onAdvanceStage: () -> Unit,
    onRequestFinish: () -> Unit,
) {
    var nowMillis by remember(preview.startedAtMillis) {
        mutableLongStateOf(System.currentTimeMillis())
    }
    LaunchedEffect(preview.startedAtMillis) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000)
        }
    }

    val liveSnapshot = activeSessionSnapshot?.advancedTo(nowMillis)
    val sessionElapsedSeconds = liveSnapshot?.sessionElapsedSecondsAt(nowMillis)
        ?: ((nowMillis - preview.startedAtMillis) / 1_000L)
            .coerceAtLeast(0L)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
    val progressLabel = "${preview.completedSets} de ${preview.totalSets} series"
    // Match the active-session surface: visible remaining time is the source
    // of truth for whether the compact panel must enter rest mode. Requiring
    // the auxiliary running flag here could leave both surfaces out of sync.
    val restActive = (liveSnapshot?.restRemaining ?: 0) > 0
    val sessionPaused = liveSnapshot?.sessionPaused == true
    val restSeconds = liveSnapshot?.restRemaining ?: 0
    val openMotion = com.juan.lift.ui.components.rememberMotionClick(onOpen,
        color = MaterialTheme.colorScheme.surfaceContainerLow)
    val exerciseMotion = com.juan.lift.ui.components.rememberMotionClick(
        { activeExercise?.let(onOpenExercise) }, MaterialTheme.colorScheme.surfaceContainerLow,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .then(openMotion.modifier)
            .clipToBounds()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClickLabel = "Abrir sesión activa",
                onClick = openMotion.onClick,
            )
            .semantics {
                this.contentDescription = "Sesión activa"
                this.stateDescription = buildString {
                    append(progressLabel)
                    append(", ${formatMiniPlayerTime(sessionElapsedSeconds)}")
                    if (restActive) append(", descanso ${formatMiniPlayerTime(restSeconds)}")
                    if (sessionPaused) append(", pausada")
                }
            },
    ) {
        val denseWidth = maxWidth < 300.dp
        // A permanent exercise target leaves the status block available for
        // opening the session, including during rest and on narrow phones.
        val exerciseIconSize = 36.dp
        val pauseActionSize = 44.dp
        val nextActionSize = 44.dp
        val finishActionSize = 44.dp
        val contentPadding = if (denseWidth) 4.dp else 8.dp
        val actionSpacing = if (denseWidth) 2.dp else 4.dp
        val statusPadding = if (denseWidth) 0.dp else 4.dp
        val restAdjustmentWidth = 32.dp
        val restAdjustmentHeight = 32.dp

        Row(
            modifier = Modifier
                .fillMaxSize()
                .alpha(rowAlpha)
                .padding(horizontal = contentPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(44.dp).then(exerciseMotion.modifier)
                .clickable(enabled = activeExercise != null,
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                    role = Role.Button, onClickLabel = "Ver ejercicio", onClick = exerciseMotion.onClick),
                contentAlignment = Alignment.Center) {
                if (activeExercise != null) {
                    Box(Modifier.sharedLiftElement("sessionExercise:${activeExercise.id}:visual")) {
                        ExerciseVisual(exercise = activeExercise, size = exerciseIconSize)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(exerciseIconSize)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            MiniSessionTimeStatus(
                title = activeExercise?.name ?: preview.routineName,
                sharedMotionKey = activeExercise?.let { "sessionExercise:${it.id}" },
                compact = denseWidth,
                sessionElapsedSeconds = sessionElapsedSeconds,
                restActive = restActive,
                restSeconds = restSeconds,
                sessionPaused = sessionPaused,
                onSubtractRest = onSubtractRest,
                onAddRest = onAddRest,
                restAdjustmentWidth = restAdjustmentWidth,
                restAdjustmentHeight = restAdjustmentHeight,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .padding(horizontal = statusPadding),
            )
            MiniIconAction(
                icon = if (sessionPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                label = if (sessionPaused) "Reanudar rutina" else "Pausar rutina",
                emphasized = true,
                actionSize = pauseActionSize,
                leadingSpace = actionSpacing,
                onClick = onToggleSessionPause,
            )
            MiniIconAction(
                icon = Icons.Rounded.SkipNext,
                label = if (restActive) "Terminar descanso" else "Siguiente etapa",
                actionSize = nextActionSize,
                leadingSpace = actionSpacing,
                onClick = onAdvanceStage,
            )
            MiniIconAction(
                icon = Icons.Rounded.Flag,
                label = "Finalizar rutina",
                destructive = true,
                actionSize = finishActionSize,
                leadingSpace = actionSpacing,
                onClick = onRequestFinish,
            )
        }
    }
}

@Composable
private fun MiniSessionTimeStatus(
    title: String,
    sharedMotionKey: String?,
    compact: Boolean,
    sessionElapsedSeconds: Int,
    restActive: Boolean,
    restSeconds: Int,
    sessionPaused: Boolean,
    onSubtractRest: () -> Unit,
    onAddRest: () -> Unit,
    restAdjustmentWidth: androidx.compose.ui.unit.Dp,
    restAdjustmentHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            modifier = Modifier.sharedLiftText("$sharedMotionKey:name", enabled = sharedMotionKey != null),
            style = MaterialTheme.typography.labelSmall,
            color = if (sessionPaused) LiftAccentOrange else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
        if (restActive) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiniRestAdjustment("−15", "Restar 15 segundos al descanso", restAdjustmentWidth, restAdjustmentHeight, onSubtractRest)
                Text(
                    text = formatMiniPlayerTime(restSeconds),
                    modifier = Modifier.weight(1f).semantics { contentDescription = "Descanso restante" },
                    style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
                    color = LiftAccentOrange,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1,
                )
                MiniRestAdjustment("+15", "Añadir 15 segundos al descanso", restAdjustmentWidth, restAdjustmentHeight, onAddRest)
            }
        } else {
            Text(
                text = formatMiniPlayerTime(sessionElapsedSeconds),
                style = if (compact) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
                color = if (sessionPaused) LiftAccentOrange else MaterialTheme.colorScheme.onSurface,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MiniRestAdjustment(
    label: String,
    description: String,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .height(height)
            .width(width)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClickLabel = description,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MiniIconAction(
    icon: ImageVector,
    label: String,
    emphasized: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
    actionSize: androidx.compose.ui.unit.Dp,
    leadingSpace: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val actionShape = if (destructive) RoundedCornerShape(15.dp) else CircleShape
    val color = when {
        destructive -> MaterialTheme.colorScheme.surfaceContainerHigh
        emphasized -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    Surface(
        modifier = Modifier
            .padding(start = leadingSpace)
            .size(actionSize)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick,
            ),
        shape = actionShape,
        color = color,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = icon,
                transitionSpec = {
                    (fadeIn(tween(120)) + scaleIn(tween(140), initialScale = 0.82f)) togetherWith
                        (fadeOut(tween(90)) + scaleOut(tween(100), targetScale = 0.82f))
                },
                contentAlignment = Alignment.Center,
                label = "mini-session-action-icon",
            ) { displayedIcon ->
                Icon(
                    imageVector = displayedIcon,
                    contentDescription = label,
                    modifier = Modifier.size(20.dp),
                    tint = when {
                        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        emphasized -> MaterialTheme.colorScheme.onPrimary
                        destructive -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }
    }
}

private fun formatMiniPlayerTime(totalSeconds: Int): String =
    "%02d:%02d".format(totalSeconds.coerceAtLeast(0) / 60, totalSeconds.coerceAtLeast(0) % 60)

@Composable
private fun NavItem(
    tab: AppTab,
    isSelected: Boolean,
    selectionProgress: () -> Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val restingTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    val selectedTint = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .height(54.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClickLabel = "Abrir ${tab.label}",
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {
                this.contentDescription = tab.label
                this.selected = isSelected
            }
            .padding(horizontal = 4.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val scale = (1f + .02f * selectionProgress()) * if (isPressed) .94f else 1f
                    scaleX = scale
                    scaleY = scale
                }
                .size(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = tab.outlinedIcon,
                contentDescription = null,
                tint = restingTint,
                modifier = Modifier.size(24.dp).graphicsLayer { alpha = 1f - selectionProgress() },
            )
            Icon(
                imageVector = tab.filledIcon,
                contentDescription = null,
                tint = selectedTint,
                modifier = Modifier.size(24.dp).graphicsLayer { alpha = selectionProgress() },
            )
        }
    }
}


@Composable
private fun DockNavigationItems(
    currentRoute: String,
    indicator: DockIndicatorState,
    indicatorAccents: List<Color>,
    navSurface: Color,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = AppTab.entries
    val accentAlpha = if (liftIsDark()) .3f else .14f
    Box(modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)) {
        DockDroplet(
            position = { indicator.position },
            itemCount = tabs.size,
            color = {
                val position = indicator.position
                val lower = position.toInt().coerceIn(0, tabs.lastIndex)
                val upper = (lower + 1).coerceAtMost(tabs.lastIndex)
                lerp(indicatorAccents[lower], indicatorAccents[upper], (position - lower).coerceIn(0f, 1f))
                    .copy(alpha = accentAlpha).compositeOver(navSurface)
            },
            travel = { indicator.travel },
            modifier = Modifier.fillMaxSize(),
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                NavItem(
                    tab = tab,
                    isSelected = currentRoute == tab.route,
                    selectionProgress = { (1f - abs(indicator.position - index)).coerceIn(0f, 1f) },
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(tab.route) },
                )
            }
        }
    }
}
