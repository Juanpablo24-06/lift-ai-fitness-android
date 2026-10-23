package com.juan.lift.ui.screens.train

import com.juan.lift.ui.navigation.registerContextDock
import com.juan.lift.ui.navigation.DockAction
import com.juan.lift.ui.navigation.AppRoute
import com.juan.lift.ui.components.sharedLiftElement
import com.juan.lift.ui.components.sharedLiftText
import android.Manifest
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import com.juan.lift.ui.components.LiftScreenOverlay
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import com.juan.lift.domain.session.SessionCommand
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.data.ActiveWorkoutDraft
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineSetPlan
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.TrackingMode
import com.juan.lift.data.UnitPreference
import com.juan.lift.data.WorkoutSession
import com.juan.lift.data.WorkoutSetDraft
import com.juan.lift.data.WorkoutSetKey
import com.juan.lift.data.TimedSetTimerState
import com.juan.lift.data.buildWorkoutExerciseLogs
import com.juan.lift.data.buildWorkoutSessionFromLogs
import com.juan.lift.data.countLabel
import com.juan.lift.data.effectiveSetPlans
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.data.fieldsForTrackingMode
import com.juan.lift.data.formatRoutineRest
import com.juan.lift.data.formatRoutineRestCompact
import com.juan.lift.data.initialWorkoutSetDrafts
import com.juan.lift.data.previousWorkoutSetDraft
import com.juan.lift.data.routineForSession
import com.juan.lift.data.withRoutineRestSeconds
import com.juan.lift.training.TrainingCue
import com.juan.lift.training.TrainingCuePlayer
import com.juan.lift.training.TrainingSessionNotificationService
import com.juan.lift.ui.components.ExerciseVisual
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.RoutineHeaderContentTop
import com.juan.lift.ui.components.RoutineScreenHeader
import com.juan.lift.ui.components.RoutineExerciseSwipeContainer
import com.juan.lift.ui.components.RoutineExerciseSwipeAction
import com.juan.lift.ui.components.RoutineExerciseSwipeDirection
import com.juan.lift.ui.components.RoutineExerciseSwipeSpec
import com.juan.lift.ui.components.RoutineExerciseCardHeader
import com.juan.lift.ui.components.RoutineRestPickerDialog
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun ActiveSessionScreen(
    state: LiftAppState,
    model: ActiveSessionViewModel,
    onBack: () -> Unit,
    onFinish: (WorkoutSession) -> Unit,
    onMinimize: (ActiveWorkoutSessionSnapshot) -> Unit = {},
    onSessionCleared: () -> Unit = {},
    finishConfirmationRequested: Boolean = false,
    onFinishConfirmationRequestConsumed: () -> Unit = {},
) {
    val context = LocalContext.current
    val screenFocusManager = LocalFocusManager.current
    val sessionUi by model.uiState.collectAsStateWithLifecycle()
    val persistedSession = sessionUi.snapshot
    val routine = sessionUi.routine
    if (routine == null) {
        SessionUnavailableScreen(
            title = "Rutina no disponible",
            message = if (persistedSession != null) {
                "La rutina de la sesión guardada ya no existe. Al volver se descartará ese borrador y podrás comenzar una nueva."
            } else {
                "No hay una rutina activa para registrar. Vuelve a Entrenar y elige una rutina vigente."
            },
            onBack = {
                TrainingSessionNotificationService.stop(context)
                if (persistedSession != null) {
                    model.discard()
                    onSessionCleared()
                }
                onBack()
            },
        )
        return
    }

    val weightUnit = if (state.profile.units == UnitPreference.LB) "lb" else "kg"
    val catalog = model.catalog
    val snapshot = requireNotNull(sessionUi.snapshot)
    val sessionItems by rememberUpdatedState(snapshot.sessionExercises)
    val totalSets = sessionItems.sumOf { item ->
            if (catalog.find(item.exerciseId) == null) 0 else executableSetPlans(item).size
    }
    if (totalSets == 0) {
        SessionUnavailableScreen(
            title = if (routine.exercises.isEmpty()) "Rutina sin ejercicios" else "No hay series para registrar",
            message = if (routine.exercises.isEmpty()) {
                "Esta rutina no tiene ejercicios configurados. Vuelve atrás sin guardar una sesión vacía."
            } else {
                "Los ejercicios configurados ya no están disponibles o no tienen series válidas. Vuelve atrás sin guardar datos ficticios."
            },
            onBack = {
                TrainingSessionNotificationService.stop(context)
                model.discard()
                onSessionCleared()
                onBack()
            },
        )
        return
    }

    KeepWorkoutScreenOn()
    val activity = LocalActivity.current
    val drafts by rememberUpdatedState(snapshot.drafts)
    val notes by rememberUpdatedState(snapshot.notes)
    val startedAt = snapshot.startedAtMillis
    val cuePlayer = remember { TrainingCuePlayer(context.applicationContext) }
    val sessionPaused by rememberUpdatedState(snapshot.sessionPaused)
    val elapsedSeconds by rememberUpdatedState(sessionUi.elapsedSeconds)
    val expandedSet by rememberUpdatedState(snapshot.expandedSet)
    var organizing by remember(routine.id) { mutableStateOf(false) }
    // UI-only identities survive index changes while the session draft remains
    // keyed by exercise/set indices for persistence compatibility.
    val exerciseUiKeys = remember(routine.id) {
        mutableStateListOf<String>().apply {
            addAll(sessionItems.mapIndexed { index, item -> "${item.exerciseId}#$index" })
        }
    }
    var draggingExerciseKey by remember(routine.id) { mutableStateOf<String?>(null) }
    var draggingExerciseSourceIndex by remember(routine.id) { mutableIntStateOf(-1) }
    var draggingExerciseTargetIndex by remember(routine.id) { mutableIntStateOf(-1) }
    var draggingOffsetPx by remember(routine.id) { mutableFloatStateOf(0f) }
    var draggingPointerRootY by remember(routine.id) { mutableFloatStateOf(0f) }
    var draggingAnchorInCardY by remember(routine.id) { mutableFloatStateOf(0f) }
    var settlingExerciseDrop by remember(routine.id) { mutableStateOf(false) }
    val exerciseCardBounds = remember(routine.id) { mutableStateMapOf<String, Rect>() }
    var sessionLayoutOrigin by remember(routine.id) { mutableStateOf(Offset.Zero) }
    val exerciseReorderScope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val automaticMode by rememberUpdatedState(snapshot.automaticMode)
    var showFinishConfirmation by remember { mutableStateOf(false) }
    LaunchedEffect(finishConfirmationRequested) {
        if (finishConfirmationRequested) {
            showFinishConfirmation = true
            onFinishConfirmationRequestConsumed()
        }
    }
    val finishing by rememberUpdatedState(sessionUi.finishing)
    val restRemaining by rememberUpdatedState(snapshot.restRemaining)
    val restPaused by rememberUpdatedState(snapshot.restPaused)
    val restSource by rememberUpdatedState(snapshot.restSource)
    val timerSeconds by rememberUpdatedState(snapshot.timerSeconds)
    val timerRunning by rememberUpdatedState(snapshot.timerRunning)
    val timerCountUp by rememberUpdatedState(snapshot.timerCountUp)
    val timedSetTimer by rememberUpdatedState(sessionUi.timer)
    var openedExercise by remember(routine.id) { mutableStateOf<SavedExercise?>(null) }
    var renderedExercise by remember(routine.id) { mutableStateOf<SavedExercise?>(null) }
    var restPickerExerciseIndex by remember(routine.id) { mutableStateOf<Int?>(null) }
    var deletingExerciseIndex by remember(routine.id) { mutableStateOf<Int?>(null) }

    val completedSets = sessionItems.mapIndexed { index, item ->
        if (catalog.find(item.exerciseId) == null) 0 else executableSetPlans(item).indices.count { set -> drafts[WorkoutSetKey(index, set)]?.completed == true }
    }.sum()
    val automaticKey by remember(sessionItems, catalog, drafts) {
        derivedStateOf { nextExecutableIncompleteSet(sessionItems, catalog, drafts) }
    }
    val editingKey = if (automaticMode) automaticKey else expandedSet

    fun updateDraft(key: WorkoutSetKey, value: WorkoutSetDraft) = model.dispatch(SessionCommand.EditSet(key, value))
    fun planSecondsFor(key: WorkoutSetKey): Int = sessionItems.getOrNull(key.exerciseIndex)?.let { executableSetPlans(it).getOrNull(key.setIndex)?.durationSeconds } ?: 0
    // Ultimo aviso enviado al servicio: se reenvia ante cambios o cada 5 s
    // como maximo para no spamear IPC en cada tick del temporizador.
    var lastNotifDriveElapsed by remember { mutableLongStateOf(0L) }
    var lastNotifDriveKey by remember { mutableStateOf<Triple<String, Boolean, WorkoutSetKey?>>(Triple("", false, null)) }

    fun resetTimerFor(key: WorkoutSetKey?) = model.dispatch(SessionCommand.ResetCountdown(key))
    fun resetTimer() = resetTimerFor(editingKey)
    fun toggleTimerFor(key: WorkoutSetKey?) { key?.let { model.dispatch(SessionCommand.ToggleCountdown(it)) } }
    fun toggleSetTimer(key: WorkoutSetKey?) { key?.let { model.dispatch(SessionCommand.ToggleCountUp(it)) } }
    fun toggleTimer() = toggleTimerFor(editingKey)
    fun announceCue(cue: TrainingCue, message: String) {
        val appVisible = (activity as? LifecycleOwner)
            ?.lifecycle
            ?.currentState
            ?.isAtLeast(Lifecycle.State.STARTED) == true
        if (appVisible) cuePlayer.play(cue)
        TrainingSessionNotificationService.alert(context, message, audible = !appVisible)
    }

    fun stopRest() = model.dispatch(SessionCommand.StopRest)
    fun adjustRest(deltaSeconds: Int) = model.dispatch(SessionCommand.AdjustRest(deltaSeconds))
    fun toggleSessionPause() = model.dispatch(SessionCommand.TogglePause)
    fun toggleSet(key: WorkoutSetKey) = model.dispatch(SessionCommand.ToggleSet(key))
    fun beginOrganizing() {
        if (!organizing) {
            organizing = true
            model.dispatch(SessionCommand.ExpandSet(null))
        }
    }

    fun resetExerciseDragState() {
        draggingExerciseKey = null
        draggingExerciseSourceIndex = -1
        draggingExerciseTargetIndex = -1
        draggingOffsetPx = 0f
        draggingPointerRootY = 0f
        draggingAnchorInCardY = 0f
        settlingExerciseDrop = false
    }

    fun finishOrganizing() {
        resetExerciseDragState()
        organizing = false
    }

    fun commitExerciseMove(uiKey: String, fromIndex: Int, target: Int) {
        if (fromIndex !in sessionItems.indices || target !in sessionItems.indices || target == fromIndex) return
        if (exerciseUiKeys.getOrNull(fromIndex) != uiKey) return
        model.dispatch(SessionCommand.MoveExercise(fromIndex, target))
        Snapshot.withMutableSnapshot {
            val movedKey = exerciseUiKeys.removeAt(fromIndex)
            exerciseUiKeys.add(target, movedKey)
            resetExerciseDragState()
        }
    }
    fun moveSet(exerciseIndex: Int, fromIndex: Int, toIndex: Int) = model.dispatch(SessionCommand.MoveSet(exerciseIndex, fromIndex, toIndex))
    fun removeExercise(index: Int) {
        if (sessionItems.size <= 1 || index !in sessionItems.indices) return
        model.dispatch(SessionCommand.RemoveExercise(index))
        val removedKey = exerciseUiKeys.removeAt(index)
        exerciseCardBounds.remove(removedKey)
    }
    fun updateRest(exerciseIndex: Int, seconds: Int) = model.dispatch(SessionCommand.EditRest(exerciseIndex, seconds))
    fun addSet(exerciseIndex: Int) = model.dispatch(SessionCommand.AddSet(exerciseIndex))
    fun removeSet(key: WorkoutSetKey) = model.dispatch(SessionCommand.RemoveSet(key))
    fun finishAndSave() {
        model.finish { record ->
            announceCue(TrainingCue.WORKOUT_FINISHED, "Entrenamiento terminado. La sesión se guardó.")
            TrainingSessionNotificationService.stop(context)
            onSessionCleared()
            onFinish(record)
        }
    }
    fun notificationDetails(): Triple<String, Int, Boolean> {
        val item = editingKey?.let { key -> sessionItems.getOrNull(key.exerciseIndex) }
        val exercise = item?.let { catalog.find(it.exerciseId) }
        val durationTracking = exercise?.trackingMode?.let(::fieldsForTrackingMode)?.duration == true
        val phase = when {
            restRemaining > 0 -> if (restPaused) "Descanso en pausa" else "Descanso"
            sessionPaused -> "Rutina en pausa"
            durationTracking && timerRunning -> "Temporizador · ${exercise?.name.orEmpty()}"
            exercise != null -> exercise.name
            else -> "Entrenando"
        }
        val remaining = when {
            restRemaining > 0 -> restRemaining
            durationTracking && timerRunning -> timerSeconds
            else -> 0
        }
        val countdownActive = !sessionPaused && ((restRemaining > 0 && !restPaused) ||
            (durationTracking && timerRunning && timerSeconds > 0)
            )
        return Triple(phase, remaining, countdownActive)
    }

    fun minimizeSession() {
        // Persist synchronously from the current Compose state before popping
        // the route. The collector is intentionally supplementary: a back
        // press must never race the last text/check/timer edit.
        if (finishing || sessionUi.ended) return
        val snapshot = model.snapshotNow() ?: return
        val (phase, remaining, countdownActive) = notificationDetails()
        TrainingSessionNotificationService.startOrUpdate(
            context = context,
            routineName = routine.name,
            startedAt = startedAt,
            phase = phase,
            remaining = remaining,
            backgroundCountdown = countdownActive,
            routineId = routine.id,
            targetKey = editingKey,
            countUp = timerCountUp && restRemaining <= 0,
        )
        onMinimize(snapshot)
        onBack()
    }

    BackHandler {
        if (finishing) return@BackHandler
        if (openedExercise != null) {
            openedExercise = null
        } else if (organizing) {
            finishOrganizing()
        } else if (automaticMode) {
            model.dispatch(SessionCommand.SetAutomaticMode(false))
            model.dispatch(SessionCommand.ExpandSet(automaticKey))
        } else {
            minimizeSession()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            activity?.let {
                ActivityCompat.requestPermissions(it, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 4101)
            }
        }
    }
    LaunchedEffect(routine.id, restRemaining, restPaused, editingKey, timerSeconds, timerRunning) {
        val (phase, remaining, countdownActive) = notificationDetails()
        val driveKey = Triple(phase, countdownActive, editingKey)
        val nowElapsed = SystemClock.elapsedRealtime()
        if (driveKey != lastNotifDriveKey || nowElapsed - lastNotifDriveElapsed >= 5_000L) {
            lastNotifDriveKey = driveKey
            lastNotifDriveElapsed = nowElapsed
            TrainingSessionNotificationService.startOrUpdate(
                context = context,
                routineName = routine.name,
                startedAt = startedAt,
                phase = phase,
                remaining = remaining,
                routineId = routine.id,
                targetKey = editingKey,
                countUp = timerCountUp && restRemaining <= 0,
            )
        }
    }
    LifecycleStartEffect(model) {
        model.startTicker()
        onStopOrDispose {
            model.stopTicker()
            val latest = model.snapshotNow()
            if (latest != null) {
                val target = if (latest.automaticMode) nextExecutableIncompleteSet(latest.sessionExercises, catalog, latest.drafts)
                    else latest.activeTimedSetId ?: latest.expandedSet
                val restActive = latest.restWasRunning && latest.restRemaining > 0
                val remaining = if (restActive) latest.restRemaining else latest.timerSeconds
                val running = !latest.sessionPaused && if (restActive) !latest.restPaused else latest.timerRunning
                TrainingSessionNotificationService.startOrUpdate(
                    context = context, routineName = routine.name, startedAt = latest.startedAtMillis,
                    phase = when {
                        restActive -> if (latest.restPaused) "Descanso en pausa" else "Descanso"
                        latest.sessionPaused -> "Rutina en pausa"
                        latest.timerRunning -> "Temporizador"
                        else -> "Entrenando"
                    },
                    remaining = remaining, backgroundCountdown = running,
                    routineId = latest.routineId, targetKey = target,
                    countUp = latest.timerCountUp && !restActive,
                )
            }
        }
    }
    val feedback = sessionUi.feedback.firstOrNull()
    LaunchedEffect(feedback?.id) {
        feedback?.let {
            if (it.message.isBlank()) cuePlayer.play(it.cue) else announceCue(it.cue, it.message)
            model.consumeFeedback(it.id)
        }
    }
    DisposableEffect(cuePlayer) { onDispose { cuePlayer.release() } }

    val latestOrganizing by rememberUpdatedState(organizing)
    val latestExerciseDropSettling by rememberUpdatedState(settlingExerciseDrop)
    val exerciseStepPx = with(density) { 94.dp.toPx() }
    val exerciseReorderModifier = Modifier
        .onGloballyPositioned { coordinates -> sessionLayoutOrigin = coordinates.positionInRoot() }
        .pointerInput(routine.id) {
            val initialReorderHoldMillis = 420L
            val organizedSelectionHoldMillis = 150L
            val collapsedHeaderHeightPx = 84.dp.toPx()
            awaitEachGesture {
                if (latestExerciseDropSettling) return@awaitEachGesture
                val down = awaitFirstDown(requireUnconsumed = false)
                val downInRoot = sessionLayoutOrigin + down.position
                val hit = exerciseCardBounds.entries.firstOrNull { (_, bounds) ->
                    bounds.contains(downInRoot) &&
                        (latestOrganizing || downInRoot.y <= bounds.top + collapsedHeaderHeightPx)
                } ?: return@awaitEachGesture
                val draggedUiKey = hit.key
                var cancelledBeforeHold = false
                var pointerRootY = downInRoot.y
                val touchSlop = viewConfiguration.touchSlop
                val holdMillis = if (latestOrganizing) organizedSelectionHoldMillis else initialReorderHoldMillis

                withTimeoutOrNull(holdMillis) {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) {
                            cancelledBeforeHold = true
                            return@withTimeoutOrNull
                        }
                        val movement = change.position - down.position
                        pointerRootY = sessionLayoutOrigin.y + change.position.y
                        if (movement.getDistance() > touchSlop) {
                            // Leave the gesture untouched so LazyColumn scroll
                            // or the horizontal delete swipe can claim it.
                            cancelledBeforeHold = true
                            return@withTimeoutOrNull
                        }
                    }
                }
                if (cancelledBeforeHold) return@awaitEachGesture

                // The detector belongs to the stable screen container rather
                // than the card that collapses. Recomposition can therefore
                // replace/reorder list items without cancelling the pointer.
                beginOrganizing()
                val sourceIndex = exerciseUiKeys.indexOf(draggedUiKey)
                if (sourceIndex !in sessionItems.indices) return@awaitEachGesture
                draggingExerciseKey = draggedUiKey
                draggingExerciseSourceIndex = sourceIndex
                draggingExerciseTargetIndex = sourceIndex
                settlingExerciseDrop = false
                draggingPointerRootY = pointerRootY
                draggingAnchorInCardY = downInRoot.y - hit.value.top
                draggingOffsetPx = pointerRootY - draggingAnchorInCardY - hit.value.top
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id }
                        ?: event.changes.firstOrNull()
                    if (change == null) break
                    change.consume()
                    if (!change.pressed) break
                    val nextPointerRootY = sessionLayoutOrigin.y + change.position.y
                    if (nextPointerRootY != draggingPointerRootY) {
                        draggingPointerRootY = nextPointerRootY
                        val currentBounds = exerciseCardBounds[draggedUiKey] ?: hit.value
                        val anchoredOffset = draggingPointerRootY - draggingAnchorInCardY - currentBounds.top
                        draggingOffsetPx = anchoredOffset
                        draggingExerciseTargetIndex = reorderTargetWithHysteresis(
                            sourceIndex = draggingExerciseSourceIndex,
                            currentTargetIndex = draggingExerciseTargetIndex,
                            dragDistancePx = anchoredOffset,
                            itemStepPx = exerciseStepPx,
                            itemCount = sessionItems.size,
                        )
                    }
                }
                settlingExerciseDrop = true
                val from = draggingExerciseSourceIndex
                val to = draggingExerciseTargetIndex
                draggingOffsetPx = if (from in sessionItems.indices && to in sessionItems.indices) {
                    (to - from) * exerciseStepPx
                } else {
                    0f
                }
                exerciseReorderScope.launch {
                    delay(145)
                    if (from in sessionItems.indices && to in sessionItems.indices && from != to) {
                        commitExerciseMove(draggedUiKey, from, to)
                    } else {
                        resetExerciseDragState()
                    }
                }
            }
        }

    val usesContextDock = registerContextDock(
        route = AppRoute.ACTIVE_SESSION,
        primary = DockAction(
            label = if (organizing) "Listo" else "Finalizar",
            icon = if (organizing) Icons.Rounded.Check else Icons.Rounded.Flag,
            color = if (!automaticMode || completedSets == totalSets) MaterialTheme.colorScheme.primary
                else liftTintedSurface(LiftAccentViolet, darkAlpha = .24f),
            contentColor = if (!automaticMode || completedSets == totalSets) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
            onClick = {
                screenFocusManager.clearFocus()
                if (organizing) finishOrganizing() else showFinishConfirmation = true
            },
        ),
        secondary = if (automaticMode || organizing) null else DockAction(
            "Enfoque", liftTintedSurface(LiftAccentViolet, darkAlpha = .16f), MaterialTheme.colorScheme.onSurface,
            icon = Icons.Rounded.GpsFixed,
            onClick = {
                screenFocusManager.clearFocus()
                model.dispatch(SessionCommand.SetAutomaticMode(true))
            },
        ),
        rowHeight = if (automaticMode) 56f else 50f,
        hidden = openedExercise != null,
    )

    if (automaticMode) {
        AutomaticSessionLayout(
            routineName = routine.name,
            sharedRoutineId = routine.id,
            sharedFooter = usesContextDock,
            elapsedSeconds = elapsedSeconds,
            sessionPaused = sessionPaused,
            completedSets = completedSets,
            totalSets = totalSets,
            key = automaticKey,
            routineItems = sessionItems.toList(),
            catalog = catalog,
            drafts = drafts,
            notes = notes,
            timerSeconds = timerSeconds,
            timerRunning = timerRunning,
            weightUnit = weightUnit,
            restRemaining = restRemaining,
            restSource = restSource,
            restPaused = restPaused || sessionPaused,
            onExitAutomatic = {
                model.dispatch(SessionCommand.SetAutomaticMode(false))
                model.dispatch(SessionCommand.ExpandSet(automaticKey))
            },
            onMinimize = ::minimizeSession,
            onFinish = { showFinishConfirmation = true },
            onDraftChange = ::updateDraft,
            onNoteChange = { index, value -> model.dispatch(SessionCommand.EditNote(index, value)) },
            onTimerToggle = ::toggleTimer,
            onTimerReset = ::resetTimer,
            onComplete = automaticKey?.let { key -> { toggleSet(key) } },
            onSubtractRest = { adjustRest(-15) },
            onAddRest = { adjustRest(15) },
            onToggleSessionPause = ::toggleSessionPause,
            onSkipRest = ::stopRest,
        )
    } else {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .pointerInput(screenFocusManager) {
                    detectTapGestures(onTap = { screenFocusManager.clearFocus() })
                }
                .then(exerciseReorderModifier),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    top = 64.dp,
                    end = 12.dp,
                    bottom = if (restRemaining > 0) 182.dp else 108.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    SessionSummary(
                        routineName = routine.name,
                        sharedRoutineId = routine.id,
                        elapsedSeconds = elapsedSeconds,
                        sessionPaused = sessionPaused,
                        completedSets = completedSets,
                        totalSets = totalSets,
                        onToggleSessionPause = ::toggleSessionPause,
                    )
                }
                sessionItems.forEachIndexed { exerciseIndex, item ->
                    val uiKey = exerciseUiKeys.getOrNull(exerciseIndex)
                        ?: "${item.exerciseId}#$exerciseIndex"
                    item(key = "active-exercise-$uiKey") {
                        val draggingThisExercise = draggingExerciseKey == uiKey
                        val exerciseTargetShift = when {
                            draggingExerciseSourceIndex < draggingExerciseTargetIndex &&
                                exerciseIndex in (draggingExerciseSourceIndex + 1)..draggingExerciseTargetIndex -> -exerciseStepPx
                            draggingExerciseTargetIndex in 0 until draggingExerciseSourceIndex &&
                                exerciseIndex in draggingExerciseTargetIndex until draggingExerciseSourceIndex -> exerciseStepPx
                            else -> 0f
                        }
                        val animatedExerciseShift by animateFloatAsState(
                            targetValue = exerciseTargetShift,
                            animationSpec = if (draggingExerciseKey == null) snap() else tween(120, easing = FastOutSlowInEasing),
                            label = "active-exercise-reorder-shift",
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    // A committed move already changes layout coordinates. Never
                                    // render the previous preview offset on top of the new order.
                                    translationY = if (draggingThisExercise || draggingExerciseKey == null) 0f else animatedExerciseShift
                                }
                                .onGloballyPositioned { coordinates ->
                                    // boundsInRoot clips off-screen cards; their full layout
                                    // origin is required to keep the grab point under the finger.
                                    val origin = coordinates.positionInRoot()
                                    val bounds = Rect(origin.x, origin.y, origin.x + coordinates.size.width, origin.y + coordinates.size.height)
                                    exerciseCardBounds[uiKey] = bounds
                                    if (draggingThisExercise && !settlingExerciseDrop) {
                                        draggingOffsetPx = draggingPointerRootY - draggingAnchorInCardY - bounds.top
                                    }
                                }
                                .zIndex(if (draggingThisExercise) 3f else 0f),
                        ) {
                            if (draggingThisExercise) {
                                val targetOffset = if (
                                    draggingExerciseSourceIndex in sessionItems.indices &&
                                    draggingExerciseTargetIndex in sessionItems.indices
                                ) {
                                    (draggingExerciseTargetIndex - draggingExerciseSourceIndex) * exerciseStepPx
                                } else {
                                    0f
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(84.dp)
                                        .align(Alignment.TopCenter)
                                        .graphicsLayer { translationY = targetOffset },
                                    shape = RoundedCornerShape(34.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
                                    ),
                                    shadowElevation = 3.dp,
                                    content = {},
                                )
                            }
                            WorkoutExerciseCard(
                            stableKey = uiKey,
                            exerciseIndex = exerciseIndex,
                            item = item,
                            exercise = catalog.find(item.exerciseId),
                            drafts = drafts,
                            note = notes[exerciseIndex].orEmpty(),
                            sessions = state.sessions,
                            weightUnit = weightUnit,
                            organizing = organizing,
                            expandedSet = expandedSet,
                            timerSeconds = timerSeconds,
                            timerRunning = timerRunning,
                            activeTimedSetId = timedSetTimer.activeSetId,
                            timedSetElapsedSeconds = timedSetTimer.elapsedMillisBySet.mapValues { (key, millis) ->
                                if (key == timedSetTimer.activeSetId && timedSetTimer.isRunning) timerSeconds
                                else (millis / 1_000L).toInt()
                            },
                            onTimerToggle = ::toggleSetTimer,
                            dragging = draggingThisExercise,
                            settlingDrop = draggingThisExercise && settlingExerciseDrop,
                            reorderOffsetPx = if (draggingThisExercise) draggingOffsetPx else 0f,
                            onOpenExercise = { catalog.find(item.exerciseId)?.let { renderedExercise = it; openedExercise = it } },
                            canDeleteExercise = sessionItems.size > 1,
                            onDeleteExerciseSwipe = {
                                if (sessionItems.size > 1) deletingExerciseIndex = exerciseIndex
                            },
                            onRestClick = { restPickerExerciseIndex = exerciseIndex },
                            onToggleSet = ::toggleSet,
                            onDraftChange = ::updateDraft,
                            onNoteChange = { model.dispatch(SessionCommand.EditNote(exerciseIndex, it)) },
                            onAddSet = { addSet(exerciseIndex) },
                            onDeleteSet = ::removeSet,
                            onMoveSet = ::moveSet,
                        )
                        }
                    }
                }
            }

            RoutineScreenHeader(
                title = "Rutina en progreso",
                onBack = ::minimizeSession,
                compact = true,
                modifier = Modifier.align(Alignment.TopCenter),
            )

            if (restRemaining > 0 && !organizing) {
                CompactRestControls(
                    seconds = restRemaining,
                    source = restSource,
                    paused = restPaused || sessionPaused,
                    onSubtract = { adjustRest(-15) },
                    onAdd = { adjustRest(15) },
                    onTogglePause = {
                        if (restPaused && !sessionPaused) model.dispatch(SessionCommand.ToggleRestPause)
                        else toggleSessionPause()
                    },
                    onSkip = ::stopRest,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 62.dp),
                )
            }

            if (!usesContextDock) SessionFooterActions(
                organizing = organizing,
                onDone = {
                    screenFocusManager.clearFocus()
                    finishOrganizing()
                },
                onFinish = {
                    screenFocusManager.clearFocus()
                    showFinishConfirmation = true
                },
                onFocus = {
                    screenFocusManager.clearFocus()
                    model.dispatch(SessionCommand.SetAutomaticMode(true))
                    model.dispatch(SessionCommand.ExpandSet(null))
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    if (showFinishConfirmation) {
        FinishWorkoutDialog(
            completedSets = completedSets,
            totalSets = totalSets,
            onDismiss = { showFinishConfirmation = false },
            saving = sessionUi.finishing,
            error = sessionUi.error,
            onSave = ::finishAndSave,
            onDiscard = {
                TrainingSessionNotificationService.stop(context)
                model.discard()
                onSessionCleared()
                onBack()
            },
        )
    }

    restPickerExerciseIndex?.let { exerciseIndex ->
        val item = sessionItems.getOrNull(exerciseIndex)
        if (item != null) {
            RoutineRestPickerDialog(
                currentRestSeconds = item.restSeconds,
                onDismiss = { restPickerExerciseIndex = null },
                onConfirm = { seconds ->
                    updateRest(exerciseIndex, seconds)
                    restPickerExerciseIndex = null
                },
            )
        }
    }

    deletingExerciseIndex?.let { exerciseIndex ->
        val exerciseName = sessionItems.getOrNull(exerciseIndex)
            ?.let { catalog.find(it.exerciseId)?.name }
            .orEmpty()
        if (exerciseName.isNotBlank()) {
            DeleteSessionExerciseDialog(
                exerciseName = exerciseName,
                onDismiss = { deletingExerciseIndex = null },
                onConfirm = {
                    removeExercise(exerciseIndex)
                    deletingExerciseIndex = null
                },
            )
        } else {
            deletingExerciseIndex = null
        }
    }

    LiftScreenOverlay(
        visible = openedExercise != null,
        modifier = Modifier.fillMaxSize().zIndex(8f),
    ) {
        // Keep this detail surface local to the session route so the draft,
        // timer and notification state stay mounted underneath it.
        renderedExercise?.let { exercise ->
            LiftExerciseDetailScreen(
                exercise = exercise,
                state = state,
                onBack = { openedExercise = null },
                bottomPadding = 32.dp,
            )
        }
    }
}

@Composable
private fun AutomaticSessionLayout(
    routineName: String,
    sharedFooter: Boolean = false,
    sharedRoutineId: String? = null,
    elapsedSeconds: Int,
    sessionPaused: Boolean,
    completedSets: Int,
    totalSets: Int,
    key: WorkoutSetKey?,
    routineItems: List<RoutineExercise>,
    catalog: ExerciseCatalogSnapshot,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    notes: Map<Int, String>,
    timerSeconds: Int,
    timerRunning: Boolean,
    weightUnit: String,
    restRemaining: Int,
    restSource: String,
    restPaused: Boolean,
    onExitAutomatic: () -> Unit,
    onMinimize: () -> Unit,
    onFinish: () -> Unit,
    onDraftChange: (WorkoutSetKey, WorkoutSetDraft) -> Unit,
    onNoteChange: (Int, String) -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onComplete: (() -> Unit)?,
    onSubtractRest: () -> Unit,
    onAddRest: () -> Unit,
    onToggleSessionPause: () -> Unit,
    onSkipRest: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val progress = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets
    val nextItem = key?.let { routineItems.getOrNull(it.exerciseIndex) }
    val nextExercise = nextItem?.let { catalog.find(it.exerciseId) }
    val nextExerciseSetCount = nextItem?.let(::executableSetPlans)?.size ?: 0
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(focusManager) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, top = RoutineHeaderContentTop + 6.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                routineName,
                                modifier = Modifier.sharedLiftText("session:$sharedRoutineId:name", enabled = sharedRoutineId != null),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "$completedSets de ${countLabel(totalSets, "serie", "series")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            formatWorkoutTime(elapsedSeconds),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (sessionPaused) LiftAccentOrange else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Black,
                        )
                        SessionPauseButton(
                            paused = sessionPaused,
                            onClick = onToggleSessionPause,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(LiftAccentGreen),
                        )
                    }
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val compact = maxHeight < 560.dp || LocalDensity.current.fontScale > 1.1f
                if (restRemaining > 0) {
                    FocusRestPanel(
                        seconds = restRemaining,
                        source = restSource,
                        paused = restPaused,
                        nextExerciseName = nextExercise?.name.orEmpty(),
                        nextSetNumber = key?.setIndex?.plus(1) ?: 0,
                        nextSetCount = nextExerciseSetCount,
                        onSubtract = onSubtractRest,
                        onAdd = onAddRest,
                        onTogglePause = onToggleSessionPause,
                        onSkip = onSkipRest,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    AutomaticWorkoutCard(
                        key = key,
                        routineItems = routineItems,
                        catalog = catalog,
                        drafts = drafts,
                        notes = notes,
                        timerSeconds = timerSeconds,
                        timerRunning = timerRunning,
                        weightUnit = weightUnit,
                        compact = compact,
                        modifier = Modifier.fillMaxSize(),
                        onDraftChange = onDraftChange,
                        onNoteChange = onNoteChange,
                        onTimerToggle = onTimerToggle,
                        onTimerReset = onTimerReset,
                        onComplete = onComplete,
                    )
                }
            }
        }
        RoutineScreenHeader(
            title = "Enfoque",
            onBack = onMinimize,
            trailing = {
                TextButton(onClick = onExitAutomatic) {
                    Text("Ver rutina")
                }
            },
            modifier = Modifier.align(Alignment.TopCenter),
        )
        if (!sharedFooter) FinishSessionButton(
            readyToFinish = completedSets == totalSets,
            onClick = onFinish,
            label = "Finalizar",
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun FocusRestPanel(
    seconds: Int,
    source: String,
    paused: Boolean,
    nextExerciseName: String,
    nextSetNumber: Int,
    nextSetCount: Int,
    onSubtract: () -> Unit,
    onAdd: () -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, LiftAccentOrange.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        ) {
            Surface(shape = CircleShape, color = LiftAccentOrange.copy(alpha = 0.14f)) {
                Icon(
                    Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = LiftAccentOrange,
                    modifier = Modifier.padding(12.dp).size(28.dp),
                )
            }
            Text("Recupera el aire", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text(
                formatWorkoutTime(seconds),
                style = MaterialTheme.typography.displayLarge,
                color = LiftAccentOrange,
                fontWeight = FontWeight.Black,
            )
            if (source.isNotBlank()) {
                Text(
                    "Después de $source",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
            if (nextExerciseName.isNotBlank() && nextSetNumber > 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            "A CONTINUACIÓN",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiftAccentViolet,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            nextExerciseName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "Serie $nextSetNumber de $nextSetCount",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactSessionButton("−15 s", onSubtract, Modifier.weight(1f))
                CompactSessionButton("+15 s", onAdd, Modifier.weight(1f))
                CompactSessionButton(if (paused) "Reanudar" else "Pausar", onTogglePause, Modifier.weight(1f))
                CompactSessionButton("Saltar", onSkip, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SessionPauseButton(
    paused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .size(38.dp)
            .semantics {
                role = Role.Button
                contentDescription = if (paused) "Reanudar rutina" else "Pausar rutina"
            }
            .noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = if (paused) {
            LiftAccentOrange.copy(alpha = 0.18f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
    ) {
        AnimatedContent(
            targetState = paused,
            transitionSpec = {
                (fadeIn(tween(120)) + scaleIn(tween(140), initialScale = 0.84f)) togetherWith
                    (fadeOut(tween(90)) + scaleOut(tween(100), targetScale = 0.84f))
            },
            contentAlignment = Alignment.Center,
            label = "session-pause-icon",
        ) { isPaused ->
            Icon(
                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = if (isPaused) LiftAccentOrange else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun SessionSummary(
    routineName: String,
    sharedRoutineId: String? = null,
    elapsedSeconds: Int,
    sessionPaused: Boolean,
    completedSets: Int,
    totalSets: Int,
    onToggleSessionPause: () -> Unit,
) {
    val progress = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            routineName,
            modifier = Modifier.sharedLiftText("session:$sharedRoutineId:name", enabled = sharedRoutineId != null),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                formatWorkoutTime(elapsedSeconds),
                style = MaterialTheme.typography.titleLarge,
                color = if (sessionPaused) LiftAccentOrange else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black,
            )
            SessionPauseButton(
                paused = sessionPaused,
                onClick = onToggleSessionPause,
                modifier = Modifier.padding(start = 8.dp),
            )
            AnimatedVisibility(visible = sessionPaused) {
                Text(
                    "Pausada",
                    modifier = Modifier.padding(start = 7.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = LiftAccentOrange,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                " · ",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "$completedSets de $totalSets ${if (totalSets == 1) "serie" else "series"}",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

@Composable
private fun CompactRestControls(
    seconds: Int,
    source: String,
    paused: Boolean,
    onSubtract: () -> Unit,
    onAdd: () -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Timer, contentDescription = null, tint = LiftAccentOrange, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Descanso · ${formatWorkoutTime(seconds)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = LiftAccentOrange,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                )
                if (source.isNotBlank()) {
                    Text(
                        source,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            CompactRestAction(label = "−15", onClick = onSubtract)
            CompactRestAction(label = "+15", onClick = onAdd)
            CompactRestAction(
                icon = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                description = if (paused) "Reanudar descanso" else "Pausar descanso",
                onClick = onTogglePause,
            )
            CompactRestAction(icon = Icons.Rounded.SkipNext, description = "Saltar descanso", onClick = onSkip)
        }
    }
}

@Composable
private fun CompactRestAction(
    onClick: () -> Unit,
    label: String? = null,
    icon: ImageVector? = null,
    description: String = label.orEmpty(),
) {
    Surface(
        modifier = Modifier.size(40.dp).noRippleClickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = description, modifier = Modifier.size(20.dp))
            } else {
                Text(label.orEmpty(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun WorkoutExerciseCard(
    stableKey: String,
    exerciseIndex: Int,
    item: RoutineExercise,
    exercise: SavedExercise?,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    note: String,
    sessions: List<WorkoutSession>,
    weightUnit: String,
    organizing: Boolean,
    expandedSet: WorkoutSetKey?,
    timerSeconds: Int,
    timerRunning: Boolean,
    activeTimedSetId: WorkoutSetKey?,
    timedSetElapsedSeconds: Map<WorkoutSetKey, Int>,
    onTimerToggle: (WorkoutSetKey?) -> Unit,
    dragging: Boolean,
    settlingDrop: Boolean,
    reorderOffsetPx: Float,
    onOpenExercise: () -> Unit,
    canDeleteExercise: Boolean,
    onDeleteExerciseSwipe: () -> Unit,
    onRestClick: () -> Unit,
    onToggleSet: (WorkoutSetKey) -> Unit,
    onDraftChange: (WorkoutSetKey, WorkoutSetDraft) -> Unit,
    onNoteChange: (String) -> Unit,
    onAddSet: () -> Unit,
    onDeleteSet: (WorkoutSetKey) -> Unit,
    onMoveSet: (Int, Int, Int) -> Unit,
) {
    val plans = executableSetPlans(item)
    val density = LocalDensity.current
    val setUiKeys = remember(stableKey) {
        mutableStateListOf<String>().apply {
            addAll(plans.indices.map { index -> "$stableKey-set-$index" })
        }
    }
    LaunchedEffect(plans.size) {
        while (setUiKeys.size < plans.size) setUiKeys.add("$stableKey-set-${setUiKeys.size}-${System.nanoTime()}")
        while (setUiKeys.size > plans.size) setUiKeys.removeAt(setUiKeys.lastIndex)
    }
    var draggingSetKey by remember(stableKey) { mutableStateOf<String?>(null) }
    var draggingSetSourceIndex by remember(stableKey) { mutableIntStateOf(-1) }
    var draggingSetTargetIndex by remember(stableKey) { mutableIntStateOf(-1) }
    var draggingSetOffset by remember(stableKey, plans.size) { mutableFloatStateOf(0f) }
    var settlingSetDrop by remember(stableKey) { mutableStateOf(false) }
    var setRowStepPx by remember(stableKey) { mutableFloatStateOf(with(density) { 46.dp.toPx() }) }
    var focusedSetIndex by remember(stableKey) { mutableIntStateOf(-1) }
    var editingNote by remember(stableKey) { mutableStateOf(false) }
    var noteReceivedFocus by remember(stableKey) { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val noteFocusRequester = remember(stableKey) { androidx.compose.ui.focus.FocusRequester() }
    val reorderScope = rememberCoroutineScope()
    LaunchedEffect(editingNote) {
        if (editingNote) noteFocusRequester.requestFocus()
    }
    val visibleReorderOffset by animateFloatAsState(
        targetValue = reorderOffsetPx,
        animationSpec = if (settlingDrop) tween(140, easing = FastOutSlowInEasing) else snap(),
        label = "active-exercise-drop-offset",
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = when {
                    !dragging -> 0f
                    settlingDrop -> visibleReorderOffset
                    else -> reorderOffsetPx
                }
                scaleX = if (dragging) 1.008f else 1f
                scaleY = if (dragging) 1.008f else 1f
                shadowElevation = if (dragging) 6f else 0f
            },
        shape = RoundedCornerShape(34.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = null,
        shadowElevation = if (dragging) 6.dp else 0.dp,
    ) {
        Column {
            RoutineExerciseSwipeContainer(
                modifier = Modifier.fillMaxWidth().height(84.dp),
                enabled = !organizing && exercise != null && canDeleteExercise,
                accent = LiftAccentOrange,
                swipeActions = listOf(
                    RoutineExerciseSwipeSpec(
                        direction = RoutineExerciseSwipeDirection.RIGHT,
                        action = RoutineExerciseSwipeAction.DELETE,
                        onTriggered = onDeleteExerciseSwipe,
                    ),
                ),
            ) { headerSwipeModifier ->
                RoutineExerciseCardHeader(
                    exercise = exercise,
                    restSeconds = item.restSeconds,
                    accent = LiftAccentOrange,
                    modifier = headerSwipeModifier.fillMaxSize().combinedClickable(
                        enabled = !organizing, onClick = onOpenExercise, onLongClick = null),
                    showRest = !organizing,
                    onRestClick = { if (exercise != null) onRestClick() },
                )
            }
            AnimatedVisibility(
                visible = !organizing,
                enter = expandVertically(
                    animationSpec = tween(220),
                    expandFrom = Alignment.Top,
                ) + fadeIn(tween(140, delayMillis = 35)),
                // Drag slots are header-sized: settle the layout before previewing
                // movement instead of changing every slot's height under the finger.
                exit = shrinkVertically(animationSpec = snap(), shrinkTowards = Alignment.Top),
            ) {
                Column(
                    Modifier.padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
            if (exercise != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 32.dp)
                        .noRippleClickable {
                            noteReceivedFocus = false
                            editingNote = true
                        },
                ) {
                    if (editingNote) {
                        BasicTextField(
                            value = note,
                            onValueChange = { onNoteChange(it.take(500)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 32.dp)
                                .focusRequester(noteFocusRequester)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        noteReceivedFocus = true
                                    } else if (noteReceivedFocus && editingNote) {
                                        editingNote = false
                                        noteReceivedFocus = false
                                    }
                                },
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                editingNote = false
                                focusManager.clearFocus()
                            }),
                            singleLine = true,
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (note.isBlank()) {
                                        Text(
                                            "Escribe una nota",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.EditNote,
                                contentDescription = "Nota",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                if (note.isBlank()) "Añadir nota" else note,
                                modifier = Modifier.padding(start = 6.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            if (exercise == null) {
                Text(
                    "Este ejercicio ya no está disponible y sus series no se registrarán.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            } else if (plans.isEmpty()) {
                Text(
                    "Este ejercicio no tiene series configuradas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SessionSetHeader(exercise = exercise, weightUnit = weightUnit)
            plans.forEachIndexed { setIndex, _ ->
                val key = WorkoutSetKey(exerciseIndex, setIndex)
                val draft = drafts[key] ?: return@forEachIndexed
                val setUiKey = setUiKeys.getOrNull(setIndex) ?: "$stableKey-set-$setIndex"
                key(setUiKey) {
                    val draggingThisSet = draggingSetKey == setUiKey
                    val setStepPx = setRowStepPx
                    val targetShift = when {
                        draggingSetSourceIndex < draggingSetTargetIndex &&
                            setIndex in (draggingSetSourceIndex + 1)..draggingSetTargetIndex -> -setStepPx
                        draggingSetTargetIndex in 0 until draggingSetSourceIndex &&
                            setIndex in draggingSetTargetIndex until draggingSetSourceIndex -> setStepPx
                        else -> 0f
                    }
                    val boundedDrag = if (draggingSetSourceIndex in plans.indices) {
                        draggingSetOffset.coerceIn(
                            -draggingSetSourceIndex * setStepPx,
                            (plans.lastIndex - draggingSetSourceIndex) * setStepPx,
                        )
                    } else {
                        0f
                    }
                    val animatedSetShift by animateFloatAsState(
                        targetValue = targetShift,
                        animationSpec = if (draggingSetKey == null) {
                            snap()
                        } else {
                            tween(130, easing = FastOutSlowInEasing)
                        },
                        label = "active-set-reorder-shift",
                    )
                    val settledDragTarget = if (
                        draggingSetSourceIndex in plans.indices && draggingSetTargetIndex in plans.indices
                    ) {
                        (draggingSetTargetIndex - draggingSetSourceIndex) * setStepPx
                    } else {
                        boundedDrag
                    }
                    val animatedDraggedOffset by animateFloatAsState(
                        targetValue = if (draggingThisSet && settlingSetDrop) settledDragTarget else boundedDrag,
                        animationSpec = if (settlingSetDrop) {
                            tween(140, easing = FastOutSlowInEasing)
                        } else {
                            snap()
                        },
                        label = "active-set-drop-offset",
                    )
                    val visibleSetOffset = when {
                        draggingSetKey == null -> 0f
                        draggingThisSet && settlingSetDrop -> animatedDraggedOffset
                        draggingThisSet -> boundedDrag
                        else -> animatedSetShift
                    }
                    val visualSetIndex = when {
                        draggingThisSet && draggingSetTargetIndex in plans.indices -> draggingSetTargetIndex
                        draggingSetSourceIndex < draggingSetTargetIndex &&
                            setIndex in (draggingSetSourceIndex + 1)..draggingSetTargetIndex -> setIndex - 1
                        draggingSetTargetIndex in 0 until draggingSetSourceIndex &&
                            setIndex in draggingSetTargetIndex until draggingSetSourceIndex -> setIndex + 1
                        else -> setIndex
                    }
                    RoutineExerciseSwipeContainer(
                        modifier = Modifier
                            .zIndex(if (draggingThisSet) 3f else 0f)
                            .onGloballyPositioned { coordinates ->
                                setRowStepPx = coordinates.size.height.toFloat() + with(density) { 2.dp.toPx() }
                            }
                            .graphicsLayer {
                                translationY = visibleSetOffset
                                scaleX = if (draggingThisSet) 1.008f else 1f
                                scaleY = if (draggingThisSet) 1.008f else 1f
                                shape = RoundedCornerShape(17.dp)
                            },
                        enabled = exercise != null && plans.size > 1 && focusedSetIndex != setIndex,
                        accent = LiftAccentGreen,
                        swipeActions = listOf(
                            RoutineExerciseSwipeSpec(
                                direction = RoutineExerciseSwipeDirection.RIGHT,
                                action = RoutineExerciseSwipeAction.DELETE,
                                onTriggered = {
                                    focusManager.clearFocus()
                                    // Remove the identity of the deleted row, not the last row.
                                    Snapshot.withMutableSnapshot {
                                        setUiKeys.removeAt(setIndex)
                                        onDeleteSet(key)
                                    }
                                },
                            ),
                        ),
                    ) { swipeModifier ->
                    val rowGesturesEnabled = exercise != null &&
                        plans.size > 1 &&
                        focusedSetIndex != setIndex &&
                        !settlingSetDrop
                    WorkoutSetRow(
                        modifier = swipeModifier,
                        number = visualSetIndex + 1,
                        exercise = exercise,
                        draft = draft,
                        previous = previousWorkoutSetDraft(sessions, exercise?.id.orEmpty(), setIndex + 1),
                        weightUnit = weightUnit,
                        enabled = exercise != null,
                        gesturesEnabled = rowGesturesEnabled,
                        onToggle = {
                            focusManager.clearFocus()
                            onToggleSet(key)
                        },
                        onDraftChange = { onDraftChange(key, it) },
                        dragging = draggingThisSet,
                        onDragStart = {
                            focusManager.clearFocus()
                            settlingSetDrop = false
                            draggingSetKey = setUiKey
                            draggingSetSourceIndex = setIndex
                            draggingSetTargetIndex = setIndex
                            draggingSetOffset = 0f
                        },
                        onDrag = { amount ->
                            if (draggingSetSourceIndex in plans.indices) {
                                draggingSetOffset += amount
                                draggingSetTargetIndex = reorderTargetWithHysteresis(
                                    sourceIndex = draggingSetSourceIndex,
                                    currentTargetIndex = draggingSetTargetIndex,
                                    dragDistancePx = draggingSetOffset,
                                    itemStepPx = setStepPx,
                                    itemCount = plans.size,
                                )
                            }
                        },
                        onDragEnd = {
                            if (!settlingSetDrop) {
                                val from = draggingSetSourceIndex
                                val to = draggingSetTargetIndex
                                if (from in plans.indices && to in plans.indices) {
                                    settlingSetDrop = true
                                    reorderScope.launch {
                                        delay(145)
                                        Snapshot.withMutableSnapshot {
                                            if (from != to && from in setUiKeys.indices) {
                                                val movedKey = setUiKeys.removeAt(from)
                                                setUiKeys.add(to.coerceIn(0, setUiKeys.size), movedKey)
                                                onMoveSet(exerciseIndex, from, to)
                                            }
                                            draggingSetKey = null
                                            draggingSetSourceIndex = -1
                                            draggingSetTargetIndex = -1
                                            draggingSetOffset = 0f
                                            settlingSetDrop = false
                                        }
                                    }
                                } else {
                                    draggingSetKey = null
                                    draggingSetSourceIndex = -1
                                    draggingSetTargetIndex = -1
                                    draggingSetOffset = 0f
                                    settlingSetDrop = false
                                }
                            }
                        },
                        onDragCancel = {
                            if (!settlingSetDrop) {
                                draggingSetKey = null
                                draggingSetSourceIndex = -1
                                draggingSetTargetIndex = -1
                                draggingSetOffset = 0f
                                settlingSetDrop = false
                            }
                        },
                        timerSeconds = if (activeTimedSetId == key) {
                            timerSeconds
                        } else {
                            timedSetElapsedSeconds[key] ?: draft.durationSeconds.toIntOrNull()?.coerceAtLeast(0) ?: 0
                        },
                        timerRunning = timerRunning && activeTimedSetId == key,
                        timerEngaged = key in timedSetElapsedSeconds,
                        onDurationCellFocus = {
                            focusedSetIndex = setIndex
                        },
                        onFieldFocusChanged = { focused ->
                            focusedSetIndex = if (focused) setIndex else -1
                        },
                        onTimerToggle = {
                            focusManager.clearFocus()
                            onTimerToggle(key)
                        },
                    )
                    }
                }
            }
            if (exercise != null) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(CircleShape)
                            .noRippleClickable {
                                focusManager.clearFocus()
                                onAddSet()
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        Text(
                            "Añadir serie",
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            }
        }
    }
}
}

@Composable
private fun WorkoutSetRow(
    modifier: Modifier = Modifier,
    number: Int,
    exercise: SavedExercise?,
    draft: WorkoutSetDraft,
    previous: WorkoutSetDraft?,
    weightUnit: String,
    enabled: Boolean,
    gesturesEnabled: Boolean,
    onToggle: () -> Unit,
    onDraftChange: (WorkoutSetDraft) -> Unit,
    dragging: Boolean,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    timerSeconds: Int,
    timerRunning: Boolean,
    timerEngaged: Boolean,
    onDurationCellFocus: () -> Unit,
    onFieldFocusChanged: (Boolean) -> Unit,
    onTimerToggle: () -> Unit,
) {
    val fields = sessionFieldColumns(exercise, weightUnit, draft = draft)
    val latestSetDragStart by rememberUpdatedState(onDragStart)
    val latestSetDrag by rememberUpdatedState(onDrag)
    val latestSetDragEnd by rememberUpdatedState(onDragEnd)
    val latestSetDragCancel by rememberUpdatedState(onDragCancel)
    val rowColor by animateColorAsState(
        targetValue = if (draft.completed) {
            liftTintedSurface(LiftAccentGreen, darkAlpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0f)
        },
        label = "session-set-row-color",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (draft.completed) 1f else 0.9f,
        label = "session-set-check-scale",
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = if (dragging) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
        border = if (dragging) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.34f))
        } else {
            null
        },
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(rowColor)
                .pointerInput(gesturesEnabled) {
                    if (!gesturesEnabled) return@pointerInput
                    detectDragGesturesAfterLongPress(
                        onDragStart = { latestSetDragStart() },
                        onDragEnd = { latestSetDragEnd() },
                        onDragCancel = { latestSetDragCancel() },
                        onDrag = { change, amount ->
                            if (kotlin.math.abs(amount.y) >= kotlin.math.abs(amount.x)) {
                                change.consume()
                                latestSetDrag(amount.y)
                            }
                        },
                    )
                }
                .padding(start = 8.dp, end = 4.dp),
        ) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    number.toString(),
                    modifier = Modifier.width(36.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (draft.completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                fields.forEach { field ->
                    SessionEditableCell(
                        field = field,
                        modifier = Modifier.weight(field.layoutWeight),
                        enabled = enabled,
                        onValueChange = { value -> onDraftChange(draft.withSessionField(field.kind, value)) },
                        onFocusChanged = { focused ->
                            onFieldFocusChanged(focused)
                            if (field.kind == SessionFieldKind.DURATION && focused) onDurationCellFocus()
                        },
                        timerSeconds = timerSeconds,
                        timerRunning = timerRunning,
                        timerEngaged = timerEngaged,
                        onTimerToggle = onTimerToggle,
                    )
                }
                Text(
                    previous?.let { sessionSetSummary(exercise, it, weightUnit) } ?: "—",
                    modifier = Modifier.weight(1.1f).padding(horizontal = 3.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer { scaleX = checkScale; scaleY = checkScale }
                        .semantics {
                            role = Role.Checkbox
                            contentDescription = "Serie $number"
                            stateDescription = if (draft.completed) "Completada" else "Pendiente"
                        }
                        .noRippleClickable(enabled = enabled, onClick = onToggle),
                    shape = CircleShape,
                    color = if (draft.completed) LiftAccentGreen else MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (draft.completed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionEditableCell(
    field: SessionFieldCell,
    modifier: Modifier,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit = {},
    timerSeconds: Int,
    timerRunning: Boolean,
    timerEngaged: Boolean,
    onTimerToggle: () -> Unit,
) {
    var editingNow by remember { mutableStateOf(false) }
    var editValue by remember { mutableStateOf(TextFieldValue()) }
    var fieldHasFocus by remember { mutableStateOf(false) }
    val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val focusManager = LocalFocusManager.current
    val isDuration = field.kind == SessionFieldKind.DURATION
    val durationCounting = isDuration && timerEngaged && timerRunning
    val displayValue = when {
        durationCounting -> formatWorkoutTime(timerSeconds)
        isDuration -> formatWorkoutTime(field.value.toIntOrNull() ?: 0)
        else -> field.value.ifBlank { "—" }
    }
    LaunchedEffect(editingNow) {
        if (editingNow) focusRequester.requestFocus()
    }
    LaunchedEffect(durationCounting) {
        if (durationCounting && editingNow) focusManager.clearFocus()
    }
    Row(
        modifier = modifier.height(42.dp).padding(horizontal = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isDuration) {
            Surface(
                modifier = Modifier
                    .size(30.dp)
                    .noRippleClickable(enabled = enabled, onClick = onTimerToggle),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (timerRunning) "Pausar temporizador" else "Iniciar temporizador",
                        modifier = Modifier.size(18.dp),
                        tint = if (timerRunning) LiftAccentOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = if (isDuration) 4.dp else 0.dp),
            contentAlignment = Alignment.Center,
        ) {
            val textStyle = MaterialTheme.typography.titleSmall.copy(
                color = if (durationCounting) LiftAccentOrange else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            if (editingNow) {
                BasicTextField(
                    value = editValue,
                    onValueChange = { proposed ->
                        editValue = normalizeSessionNumberInput(
                            proposed,
                            decimal = field.keyboardType == KeyboardType.Decimal,
                            maxLength = when (field.kind) {
                                SessionFieldKind.DURATION -> 5
                                SessionFieldKind.REPETITIONS -> 4
                                SessionFieldKind.DISTANCE -> 6
                                else -> 6
                            },
                        )
                        onValueChange(editValue.text)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { state ->
                            if (!state.isFocused) {
                                // Ignore the initial unfocused attachment; only close
                                // after the requested focus has actually been acquired.
                                if (fieldHasFocus) editingNow = false
                            }
                            fieldHasFocus = state.isFocused
                            onFocusChanged(state.isFocused)
                        }
                        .semantics { contentDescription = if (isDuration) "Tiempo en segundos" else field.label },
                    singleLine = true,
                    textStyle = textStyle,
                    keyboardOptions = KeyboardOptions(keyboardType = field.keyboardType, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { contentDescription = if (isDuration) "Editar tiempo en segundos" else "Editar ${field.label.lowercase()}" }
                        .noRippleClickable(enabled = enabled) {
                            if (durationCounting) {
                                onTimerToggle()
                            } else {
                                val raw = field.value
                                editValue = TextFieldValue(raw, TextRange(0, raw.length))
                                editingNow = true
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(displayValue, style = textStyle, maxLines = 1)
                }
            }
        }
    }
}

private fun WorkoutSetDraft.withSessionField(kind: SessionFieldKind, value: String): WorkoutSetDraft = when (kind) {
    SessionFieldKind.WEIGHT -> copy(weight = value.decimalInput())
    SessionFieldKind.ASSISTANCE -> copy(assistance = value.decimalInput())
    SessionFieldKind.REPETITIONS -> copy(repetitions = value.filter(Char::isDigit).take(4))
    SessionFieldKind.DURATION -> copy(durationSeconds = value.toIntOrNull()?.coerceAtLeast(0)?.toString().orEmpty())
    SessionFieldKind.DISTANCE -> copy(distance = value.decimalInput().take(8))
}

private const val WORKOUT_TIMER_TAG = "WorkoutTimer"

private fun logWorkoutTimer(
    exerciseId: String,
    setId: WorkoutSetKey,
    action: String,
    before: TimedSetTimerState,
    after: TimedSetTimerState,
    nowElapsed: Long,
) {
    val beforeElapsed = before.activeSetId?.let { before.elapsedMillisFor(it, nowElapsed) } ?: 0L
    val afterElapsed = after.activeSetId?.let { after.elapsedMillisFor(it, nowElapsed) } ?: 0L
    Log.d(
        WORKOUT_TIMER_TAG,
        "exerciseId=$exerciseId setId=$setId action=$action " +
            "oldRunning=${before.isRunning} newRunning=${after.isRunning} " +
            "oldActive=${before.activeSetId} newActive=${after.activeSetId} " +
            "oldAccumulatedMs=$beforeElapsed newAccumulatedMs=$afterElapsed " +
            "startedAtElapsed=${after.startedAtElapsedRealtimeMillis}",
    )
}

private enum class SessionFieldKind {
    WEIGHT,
    ASSISTANCE,
    REPETITIONS,
    DURATION,
    DISTANCE,
}

private data class SessionFieldCell(
    val kind: SessionFieldKind,
    val label: String,
    val value: String,
    val keyboardType: KeyboardType,
    val layoutWeight: Float,
)

@Composable
private fun SessionSetHeader(exercise: SavedExercise?, weightUnit: String = "kg") {
    val fields = sessionFieldColumns(exercise, weightUnit)
    Row(
        modifier = Modifier.fillMaxWidth().height(24.dp).padding(start = 8.dp, end = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "SERIE",
            modifier = Modifier.width(36.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        fields.forEach { field ->
            Text(
                field.label,
                modifier = Modifier.weight(field.layoutWeight).padding(horizontal = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            "ANTERIOR",
            modifier = Modifier.weight(1.1f).padding(horizontal = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun sessionFieldColumns(
    exercise: SavedExercise?,
    weightUnit: String,
    draft: WorkoutSetDraft? = null,
): List<SessionFieldCell> {
    val fields = fieldsForTrackingMode(exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS)
    return buildList {
        if (fields.weight) add(SessionFieldCell(SessionFieldKind.WEIGHT, "PESO ($weightUnit)", draft?.weight.orEmpty(), KeyboardType.Decimal, 1f))
        if (fields.assistance) add(SessionFieldCell(SessionFieldKind.ASSISTANCE, "ASIST. ($weightUnit)", draft?.assistance.orEmpty(), KeyboardType.Decimal, 1f))
        if (fields.repetitions) add(SessionFieldCell(SessionFieldKind.REPETITIONS, "REPS", draft?.repetitions.orEmpty(), KeyboardType.Number, 0.82f))
        if (fields.duration) add(SessionFieldCell(SessionFieldKind.DURATION, "TIEMPO", draft?.durationSeconds.orEmpty(), KeyboardType.Number, 1.35f))
        if (fields.distance) add(SessionFieldCell(SessionFieldKind.DISTANCE, "DIST. (m)", draft?.distance.orEmpty(), KeyboardType.Decimal, 1.05f))
    }
}

private fun sessionSetSummary(exercise: SavedExercise?, draft: WorkoutSetDraft, weightUnit: String): String {
    val fields = fieldsForTrackingMode(exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS)
    return buildList {
        if (fields.weight && draft.weight.isNotBlank()) add("${draft.weight} $weightUnit")
        if (fields.assistance && draft.assistance.isNotBlank()) add("${draft.assistance} $weightUnit")
        if (fields.repetitions && draft.repetitions.isNotBlank()) add(draft.repetitions)
        if (fields.duration && draft.durationSeconds.isNotBlank()) add(formatWorkoutTime(draft.durationSeconds.toIntOrNull() ?: 0))
        if (fields.distance && draft.distance.isNotBlank()) add("${draft.distance} m")
    }.joinToString(" × ").ifBlank { "—" }
}

@Composable
private fun AutomaticWorkoutCard(
    key: WorkoutSetKey?,
    routineItems: List<RoutineExercise>,
    catalog: ExerciseCatalogSnapshot,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
    notes: Map<Int, String>,
    timerSeconds: Int,
    timerRunning: Boolean,
    weightUnit: String,
    compact: Boolean,
    modifier: Modifier = Modifier,
    onDraftChange: (WorkoutSetKey, WorkoutSetDraft) -> Unit,
    onNoteChange: (Int, String) -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onComplete: (() -> Unit)?,
) {
    if (key == null) {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.extraLarge,
            color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Rutina completada", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text(
                    "Todas las series disponibles están registradas. Ya puedes guardar la sesión.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }
    val item = routineItems.getOrNull(key.exerciseIndex) ?: return
    val exercise = catalog.find(item.exerciseId) ?: return
    val draft = drafts[key] ?: return
    val plans = executableSetPlans(item)
    val completedExerciseSets = plans.indices.count { setIndex ->
        drafts[WorkoutSetKey(key.exerciseIndex, setIndex)]?.completed == true
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, LiftAccentViolet.copy(alpha = 0.24f)),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(if (compact) 14.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = LiftAccentViolet.copy(alpha = 0.14f),
                ) {
                    ExerciseVisual(
                        exercise,
                        if (compact) 48.dp else 62.dp,
                        modifier = Modifier.padding(if (compact) 7.dp else 9.dp),
                    )
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(
                        "EJERCICIO ACTUAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = LiftAccentViolet,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        exercise.name,
                        style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${trackingModeName(exercise.trackingMode)} · $completedExerciseSets de ${plans.size} listas",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Serie ${key.setIndex + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        "${key.setIndex + 1} / ${plans.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    plans.indices.forEach { setIndex ->
                        val completed = drafts[WorkoutSetKey(key.exerciseIndex, setIndex)]?.completed == true
                        Box(
                            Modifier
                                .weight(1f)
                                .height(if (setIndex == key.setIndex) 6.dp else 4.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        completed -> LiftAccentGreen
                                        setIndex == key.setIndex -> LiftAccentViolet
                                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                ),
                        )
                    }
                }
            }
            if (!compact && exercise.instructions.isNotEmpty()) {
                Text(
                    exercise.instructions.first(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                WorkoutSetEditor(
                    exercise = exercise,
                    draft = draft,
                    timerSeconds = timerSeconds,
                    timerRunning = timerRunning,
                    weightUnit = weightUnit,
                    onChange = { onDraftChange(key, it) },
                    onTimerToggle = onTimerToggle,
                    onTimerReset = onTimerReset,
                    modifier = Modifier.padding(if (compact) 10.dp else 14.dp),
                )
            }
            if (!compact) {
                OutlinedTextField(
                    value = notes[key.exerciseIndex].orEmpty(),
                    onValueChange = { onNoteChange(key.exerciseIndex, it.take(500)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nota del ejercicio") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                )
            }
            LiftPrimaryButton(
                "Completar serie y seguir",
                onClick = { onComplete?.invoke() },
                icon = Icons.Rounded.Check,
            )
        }
    }
}

@Composable
private fun WorkoutSetEditor(
    exercise: SavedExercise,
    draft: WorkoutSetDraft,
    timerSeconds: Int,
    timerRunning: Boolean,
    weightUnit: String,
    onChange: (WorkoutSetDraft) -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fields = fieldsForTrackingMode(exercise.trackingMode)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (fields.duration) {
            val configuredDuration = draft.durationSeconds.toIntOrNull()?.coerceAtLeast(0) ?: 0
            Text(
                formatWorkoutTime(timerSeconds),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )
            SessionNumberField(
                value = draft.durationSeconds,
                label = "Duración",
                suffix = "s",
                keyboardType = KeyboardType.Number,
                onChange = { onChange(draft.copy(durationSeconds = it.filter(Char::isDigit).take(4))) },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactSessionButton(
                    text = when {
                        timerRunning -> "Pausar"
                        timerSeconds == 0 -> "Repetir"
                        else -> "Iniciar"
                    },
                    onClick = onTimerToggle,
                    modifier = Modifier.weight(1f),
                    enabled = configuredDuration > 0,
                )
                CompactSessionButton(
                    text = "Reiniciar",
                    onClick = onTimerReset,
                    modifier = Modifier.weight(1f),
                    enabled = configuredDuration > 0,
                )
            }
        }
        if (fields.repetitions) {
            SessionNumberField(
                value = draft.repetitions,
                label = "Repeticiones",
                keyboardType = KeyboardType.Number,
                onChange = { onChange(draft.copy(repetitions = it.filter(Char::isDigit).take(4))) },
            )
        }
        if (fields.weight) {
            SessionNumberField(
                value = draft.weight,
                label = if (exercise.trackingMode == TrackingMode.BODYWEIGHT_ADDED_WEIGHT) "Peso añadido" else "Peso",
                suffix = weightUnit,
                keyboardType = KeyboardType.Decimal,
                onChange = { onChange(draft.copy(weight = it.decimalInput())) },
            )
        }
        if (fields.assistance) {
            SessionNumberField(
                value = draft.assistance,
                label = "Asistencia",
                suffix = weightUnit,
                keyboardType = KeyboardType.Decimal,
                onChange = { onChange(draft.copy(assistance = it.decimalInput())) },
            )
        }
        if (fields.distance) {
            SessionNumberField(
                value = draft.distance,
                label = "Distancia",
                suffix = "m",
                keyboardType = KeyboardType.Decimal,
                onChange = { onChange(draft.copy(distance = it.decimalInput().take(8))) },
            )
        }
    }
}

@Composable
private fun SessionNumberField(
    value: String,
    label: String,
    keyboardType: KeyboardType,
    onChange: (String) -> Unit,
    suffix: String = "",
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        suffix = suffix.takeIf(String::isNotBlank)?.let { unit -> { Text(unit) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = MaterialTheme.shapes.large,
    )
}

@Composable
private fun CompactSessionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier.height(48.dp).noRippleClickable(enabled = enabled, onClick = onClick),
        shape = CircleShape,
        color = if (enabled) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SessionFooterActions(
    organizing: Boolean,
    onDone: () -> Unit,
    onFinish: () -> Unit,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = updateTransition(
        targetState = organizing,
        label = "session-footer-organization",
    )
    val focusWidth by transition.animateDp(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            )
        },
        label = "session-footer-focus-width",
    ) { active -> if (active) 0.dp else 112.dp }
    val actionGap by transition.animateDp(
        transitionSpec = { tween(170) },
        label = "session-footer-action-gap",
    ) { active -> if (active) 0.dp else 10.dp }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .noRippleClickable(onClick = if (organizing) onDone else onFinish),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
            ) {
                AnimatedContent(
                    targetState = organizing,
                    transitionSpec = {
                        (fadeIn(tween(150)) + scaleIn(tween(180), initialScale = 0.9f)) togetherWith
                            (fadeOut(tween(100)) + scaleOut(tween(120), targetScale = 0.9f))
                    },
                    contentAlignment = Alignment.Center,
                    label = "session-footer-primary-content",
                ) { arranging ->
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (arranging) Icons.Rounded.Check else Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            if (arranging) "Listo" else "Finalizar",
                            modifier = Modifier.padding(start = 8.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.width(actionGap))
            Box(
                modifier = Modifier.width(focusWidth).height(50.dp).clipToBounds(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                SessionFooterButton(
                    text = "Enfoque",
                    icon = Icons.Rounded.GpsFixed,
                    onClick = onFocus,
                    color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.16f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(112.dp),
                )
            }
        }
    }
}

@Composable
private fun SessionFooterButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    color: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(50.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = color,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text,
                modifier = Modifier.padding(start = 8.dp),
                color = contentColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
            )
        }
    }
}

@Composable
private fun FinishSessionButton(
    readyToFinish: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(56.dp).noRippleClickable(onClick = onClick),
            shape = CircleShape,
            color = if (readyToFinish) MaterialTheme.colorScheme.primary else liftTintedSurface(LiftAccentViolet, darkAlpha = 0.24f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    label ?: if (readyToFinish) "Guardar sesión" else "Terminar sesión",
                    color = if (readyToFinish) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

@Composable
internal fun FinishWorkoutDialog(
    completedSets: Int,
    totalSets: Int,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    saving: Boolean = false,
    error: String = "",
) {
    Dialog(onDismissRequest = { if (!saving) onDismiss() }) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Terminar entrenamiento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    if (completedSets > 0) {
                        if (completedSets == totalSets) {
                            if (totalSets == 1) {
                                "Completaste la serie planificada. Guarda el entrenamiento para sumarlo a tu progreso."
                            } else {
                                "Completaste las $totalSets series planificadas. Guarda el entrenamiento para sumarlo a tu progreso."
                            }
                        } else {
                            "Completaste $completedSets de ${countLabel(totalSets, "serie", "series")}. Puedes guardar lo realizado o seguir entrenando."
                        }
                    } else {
                        "Todavía no hay series completadas. Descarta la sesión para salir sin guardar datos vacíos."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                if (completedSets > 0) {
                    LiftPrimaryButton(if (saving) "Guardando…" else "Guardar y terminar", { if (!saving) onSave() })
                }
                LiftSecondaryButton("Seguir entrenando", { if (!saving) onDismiss() })
                Surface(
                    modifier = Modifier.fillMaxWidth().height(50.dp).noRippleClickable(onClick = { if (!saving) onDiscard() }),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.13f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Descartar sesión", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteSessionExerciseDialog(
    exerciseName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Eliminar ejercicio?", fontWeight = FontWeight.Bold) },
        text = { Text("Se quitará $exerciseName de esta sesión. La rutina guardada no cambiará.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

private fun workoutSetSummary(exercise: SavedExercise?, draft: WorkoutSetDraft, weightUnit: String): String {
    val fields = fieldsForTrackingMode(exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS)
    return buildList {
        if (fields.repetitions) add("${draft.repetitions.ifBlank { "—" }} reps")
        if (fields.duration) add("${draft.durationSeconds.ifBlank { "—" }} s")
        if (fields.weight) add("${draft.weight.ifBlank { "—" }} $weightUnit")
        if (fields.assistance) add("${draft.assistance.ifBlank { "—" }} $weightUnit asistencia")
        if (fields.distance) add("${draft.distance.ifBlank { "—" }} m")
    }.joinToString(" · ")
}

private fun trackingModeName(mode: TrackingMode): String = when (mode) {
    TrackingMode.WEIGHT_REPS -> "Peso y repeticiones"
    TrackingMode.BODYWEIGHT_REPS -> "Peso corporal y repeticiones"
    TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> "Peso corporal con peso añadido"
    TrackingMode.BODYWEIGHT_ASSISTED -> "Peso corporal asistido"
    TrackingMode.DURATION -> "Duración"
    TrackingMode.DURATION_WEIGHT -> "Duración y peso"
    TrackingMode.DISTANCE_DURATION -> "Distancia y duración"
    TrackingMode.WEIGHT_DISTANCE -> "Peso y distancia"
}

private fun formatWorkoutTime(totalSeconds: Int): String =
    "%02d:%02d".format(totalSeconds.coerceAtLeast(0) / 60, totalSeconds.coerceAtLeast(0) % 60)

private fun String.decimalInput(): String {
    var separatorFound = false
    return filter { character ->
        when {
            character.isDigit() -> true
            (character == '.' || character == ',') && !separatorFound -> {
                separatorFound = true
                true
            }
            else -> false
        }
    }.take(6)
}

private fun executableSetPlans(item: RoutineExercise): List<RoutineSetPlan> =
    if (item.setPlans.isEmpty() && item.sets <= 0) emptyList() else item.effectiveSetPlans()

private fun nextExecutableIncompleteSet(
    items: List<RoutineExercise>,
    catalog: ExerciseCatalogSnapshot,
    drafts: Map<WorkoutSetKey, WorkoutSetDraft>,
): WorkoutSetKey? {
    items.forEachIndexed { exerciseIndex, item ->
        if (catalog.find(item.exerciseId) == null) return@forEachIndexed
        executableSetPlans(item).indices.forEach { setIndex ->
            val key = WorkoutSetKey(exerciseIndex, setIndex)
            if (drafts[key]?.completed != true) return key
        }
    }
    return null
}

@Composable
private fun SessionUnavailableScreen(
    title: String,
    message: String,
    onBack: () -> Unit,
) {
    registerContextDock(AppRoute.ACTIVE_SESSION,
        DockAction("Volver", MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface, onClick = onBack), hidden = true)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, top = RoutineHeaderContentTop, end = 20.dp, bottom = 32.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    LiftPrimaryButton("Volver", onBack)
                }
            }
        }
        RoutineScreenHeader(title = title, onBack = onBack, modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun KeepWorkoutScreenOn() {
    val activity = LocalActivity.current
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}
