package com.juan.lift.ui.screens.routines

import com.juan.lift.domain.routines.*

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import com.juan.lift.ui.components.LiftScreenOverlay
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.draw.drawBehind
import com.juan.lift.ui.components.RoutineExpandingSurface
import com.juan.lift.ui.components.routineExpansionProgress
import com.juan.lift.ui.components.routineDetailReveal
import com.juan.lift.ui.navigation.RegisterRoutineDock
import com.juan.lift.ui.components.routineIsClosing
import com.juan.lift.ui.components.RoutineName
import com.juan.lift.ui.components.RoutineSummary
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key as composeKey
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineExerciseSection
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.estimateRoutineDurationMinutes
import com.juan.lift.reminders.requestNotificationPermissionIfNeeded
import com.juan.lift.ui.components.LiftSearchBar
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.data.RoutineEditorEntry
import com.juan.lift.data.RoutineEditorEntryKey
import com.juan.lift.ui.components.RoutineDragAnchor
import com.juan.lift.ui.components.RoutineDaysSelector
import com.juan.lift.ui.components.RoutineExerciseEditorCard
import com.juan.lift.ui.components.RoutineExerciseSelectionBar
import com.juan.lift.ui.components.RoutineExerciseSwipeContainer
import com.juan.lift.ui.components.RoutineHeaderContentTop
import com.juan.lift.ui.components.RoutineHeaderOverlayHeight
import com.juan.lift.ui.components.RoutineScreenHeader
import com.juan.lift.ui.components.RoutineReminderBottomSheet
import com.juan.lift.data.key
import com.juan.lift.ui.components.hasLiftIllustration
import com.juan.lift.ui.components.liftIllustrationThumbRes
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.ExerciseVisual
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.roundToInt
import androidx.compose.ui.zIndex

private const val DetailExercisePickerPageSize = 70
private val detailPickerFilters = listOf("Todos", "Fuerza", "Movilidad", "Core", "Piernas", "Espalda", "Sin equipo")

private enum class PendingRoutineExitIntent {
    CANCEL_EDIT,
    EXIT_SCREEN,
}

private data class RoutineDetailDragState(
    val uiId: String,
    val sourceSection: RoutineExerciseSection,
    val anchor: RoutineDragAnchor,
    val itemHeight: Float,
    val pointerRootY: Float,
)

private data class RoutineDetailDropTarget(
    val section: RoutineExerciseSection,
    val index: Int,
)

private sealed interface RoutineDetailDisplaySlot {
    data class Exercise(val entry: RoutineEditorEntry) : RoutineDetailDisplaySlot
    data object Placeholder : RoutineDetailDisplaySlot
}

@Composable
fun RoutineDetailScreen(
    state: LiftAppState,
    model: RoutineDetailViewModel,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    onStart: () -> Unit,
    activeSessionRoutineId: String? = null,
) {
    val activity = LocalActivity.current
    val modelState by model.uiState.collectAsStateWithLifecycle()
    val latestState by rememberUpdatedState(modelState)
    val routine = modelState.routine
    val original = routine
    val editorEntries = modelState.entries
    val editMode = modelState.editing
    val activationRequested = modelState.activationRequested
    val error = modelState.error
    val exerciseCatalog by model.exerciseCatalog.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var expandedExerciseIds by remember(original?.id) { mutableStateOf(editorEntries.map { it.uiId }.toSet()) }
    var expandedBeforeDrag by remember(original?.id) { mutableStateOf<Set<String>?>(null) }
    var pickerSection by remember(original?.id) { mutableStateOf<RoutineExerciseSection?>(null) }
    var renderedPickerSection by remember(original?.id) { mutableStateOf<RoutineExerciseSection?>(null) }
    var reminderSheetOpen by remember(original?.id) { mutableStateOf(false) }
    var editCueSignal by remember(original?.id) { mutableStateOf(0) }
    var selectedExerciseIds by remember(original?.id) { mutableStateOf(emptySet<String>()) }
    var expandedKeysBeforeEditing by remember(original?.id) { mutableStateOf<Set<RoutineEditorEntryKey>?>(null) }
    var confirmDelete by remember(original?.id) { mutableStateOf(false) }
    var pendingExitIntent by remember(original?.id) { mutableStateOf<PendingRoutineExitIntent?>(null) }

    fun cancelEditing() {
        val keys = expandedKeysBeforeEditing ?: latestState.entries
            .filter { it.uiId in expandedExerciseIds }.map(RoutineEditorEntry::key).toSet()
        expandedExerciseIds = model.cancelEditing(keys)
        expandedBeforeDrag = null
        pickerSection = null
        reminderSheetOpen = false
        selectedExerciseIds = emptySet()
        confirmDelete = false
        pendingExitIntent = null
        expandedKeysBeforeEditing = null
    }

    fun requestEditingExit(intent: PendingRoutineExitIntent) {
        if (!editMode) {
            if (intent == PendingRoutineExitIntent.EXIT_SCREEN) onBack()
            return
        }
        if (model.hasDraftChanges()) {
            pendingExitIntent = intent
        } else {
            cancelEditing()
            if (intent == PendingRoutineExitIntent.EXIT_SCREEN) onBack()
        }
    }

    fun beginEditing(requestActivation: Boolean = false) {
        expandedKeysBeforeEditing = latestState.entries
            .filter { it.uiId in expandedExerciseIds }.map(RoutineEditorEntry::key).toSet()
        if (requestActivation) model.requestSchedule() else model.beginEditing()
    }

    fun saveEditing() {
        if (model.saveEditing()) {
            confirmDelete = false
            pendingExitIntent = null
            selectedExerciseIds = emptySet()
            expandedKeysBeforeEditing = null
        }
    }

    BackHandler(enabled = pickerSection != null || editMode) {
        if (pickerSection != null) {
            pickerSection = null
        } else if (selectedExerciseIds.isNotEmpty()) {
            selectedExerciseIds = emptySet()
        } else {
            requestEditingExit(PendingRoutineExitIntent.CANCEL_EDIT)
        }
    }

    val addSection = pickerSection
    val current = routine
    val readyCatalog = exerciseCatalog

    if (current == null) {
        RoutineMissingScreen(onBack = onBack)
        return
    }

    RegisterRoutineDock(
        routineId = current.id,
        editing = editMode,
        canStart = editorEntries.isNotEmpty() && readyCatalog != null,
        startLabel = when {
            activeSessionRoutineId == current.id -> "Continuar"
            activeSessionRoutineId != null -> "Ver sesión en curso"
            else -> routineStartLabel(current.routineStatus(LocalDate.now()))
        },
        editCueSignal = editCueSignal,
        hidden = addSection != null || (editMode && selectedExerciseIds.isNotEmpty()),
        onStart = {
            if (current.trainingDays.isEmpty()) {
                beginEditing(requestActivation = true)
            } else onStart()
        },
        onEdit = { if (readyCatalog != null) beginEditing() },
        onCancel = ::cancelEditing,
        onSave = ::saveEditing,
    )

    val estimatedMinutes = remember(current.exercises, readyCatalog) {
        readyCatalog?.let { estimateRoutineDurationMinutes(current, it.all) } ?: current.durationMinutes
    }
    val today = LocalDate.now()
    val currentStatus = current.routineStatus(today)

    val expansion = if (com.juan.lift.ui.components.LocalRoutineTransitionState.current?.activeRoutineId == current.id) routineExpansionProgress(expanded = true) else 1f
    val transition = com.juan.lift.ui.components.LocalRoutineTransitionState.current
    val headerVisible = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
    androidx.compose.runtime.SideEffect {
        if (transition?.activeRoutineId == current.id) {
            transition.headerReadyForCollapse = headerVisible
            if (readyCatalog != null) transition.markContentReady(current.id)
        }
    }
    val closing = routineIsClosing()
    LaunchedEffect(closing) {
        if (closing && (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0)) {
            listState.animateScrollToItem(0)
        }
    }
    val navigationInset = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    Box(Modifier.fillMaxSize()) {
        RoutineExpandingSurface(current.id, expansion) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(bottom = navigationInset * expansion),
            contentPadding = PaddingValues(start = 0.dp, top = if (editMode) RoutineHeaderContentTop else 0.dp, end = 0.dp, bottom = 136.dp),
            userScrollEnabled = expansion >= 0.99f && !closing,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                if (editMode) {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        RoutineDetailHero(
                            routine = current,
                            estimatedMinutes = estimatedMinutes,
                            editing = true,
                            onNameChange = model::changeName,
                        )
                    }
                } else {
                    RoutinePlanHero(
                        routine = current,
                        expansion = expansion,
                        sharedSessionName = true,
                        minutes = (current.durationMinutes + (estimatedMinutes - current.durationMinutes) * expansion).roundToInt(),
                        sessionRunning = activeSessionRoutineId == current.id,
                        completedToday = state.sessions.any { it.routineId == current.id && it.date == today.toString() },
                        onLockedDays = { editCueSignal += 1 },
                    )
                }
            }
            if (editMode) item {
                RoutineDaysSelector(
                    trainingDays = current.trainingDays,
                    editable = true,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    onChange = model::changeDays,
                )
            }
            if (editMode && activationRequested && current.trainingDays.isEmpty()) {
                item { Box(Modifier.padding(horizontal = 20.dp)) { RoutineScheduleNotice() } }
            }
            if (editMode || current.suggestedTime.isNotBlank()) {
                item {
                    Box(Modifier.padding(horizontal = 20.dp).routineDetailReveal()) {
                RoutineReminderCard(
                        time = current.suggestedTime,
                        editing = editMode,
                        onClick = {
                            if (editMode) reminderSheetOpen = true else editCueSignal += 1
                        },
                    )
                }
                }
            }
            item {
                Box(Modifier.padding(horizontal = 20.dp).routineDetailReveal()) {
                AnimatedVisibility(
                    visible = readyCatalog != null,
                    enter = if (transition?.restoredProgress == 1f) fadeIn(tween(com.juan.lift.ui.components.ScreenMotionMillis, easing = com.juan.lift.ui.components.ScreenMotionEasing)) else androidx.compose.animation.EnterTransition.None,
                    exit = androidx.compose.animation.ExitTransition.None,
                ) {
                readyCatalog?.let { catalog ->
                RoutineDetailExerciseSections(
                    entries = editorEntries,
                    exerciseCatalog = catalog,
                    editing = editMode,
                    expandedIds = expandedExerciseIds,
                    onExpandedChange = { expandedExerciseIds = it },
                    onReorderStart = {
                        expandedBeforeDrag = expandedExerciseIds
                        expandedExerciseIds = emptySet()
                    },
                    onReorderCommit = model::moveEntry,
                    onReorderEnd = {
                        expandedExerciseIds = expandedBeforeDrag.orEmpty()
                        expandedBeforeDrag = null
                    },
                    onReorderAutoScroll = { delta ->
                        coroutineScope.launch { listState.scrollBy(delta) }
                    },
                    onAdd = { section -> model.picker.reset(); renderedPickerSection = section; pickerSection = section },
                    onExerciseChange = model::editEntry,
                    onExerciseRemove = { uiId ->
                        model.deleteEntries(setOf(uiId))
                        expandedExerciseIds = expandedExerciseIds - uiId
                    },
                    onLockedInteraction = { editCueSignal += 1 },
                    onSeriesDragAutoScroll = { delta ->
                        coroutineScope.launch { listState.scrollBy(delta) }
                    },
                    selectedIds = selectedExerciseIds,
                    onSelectedIdsChange = { selectedExerciseIds = it },
                )
                }
                }
                if (readyCatalog == null && expansion >= .99f) {
                    Text("Cargando ejercicios…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                }
            }
            if (editMode) {
                item {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                    RoutineDeleteCard(
                        confirmDelete = confirmDelete,
                        onClick = {
                            if (confirmDelete) {
                                model.deleteRoutine()
                                onDeleted()
                                onBack()
                            } else {
                                confirmDelete = true
                            }
                        },
                    )
                    }
                }
            }
            if (error.isNotBlank()) {
                item { Box(Modifier.padding(horizontal = 20.dp)) { RoutineDetailError(text = error) } }
            }
        }

        RoutineDetailHeader(
            editing = editMode,
            onBack = {
                requestEditingExit(
                    if (editMode) PendingRoutineExitIntent.CANCEL_EDIT else PendingRoutineExitIntent.EXIT_SCREEN,
                )
            },
            modifier = Modifier.align(Alignment.TopCenter).routineDetailReveal(),
        )

        }

        if (editMode && selectedExerciseIds.isNotEmpty()) {
            RoutineExerciseSelectionBar(
                count = selectedExerciseIds.size,
                onDeleteClick = {
                    model.deleteEntries(selectedExerciseIds)
                    expandedExerciseIds = expandedExerciseIds - selectedExerciseIds
                    selectedExerciseIds = emptySet()
                },
                onCancel = { selectedExerciseIds = emptySet() },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        LiftScreenOverlay(visible = pickerSection != null, modifier = Modifier.fillMaxSize()) {
            renderedPickerSection?.takeIf { readyCatalog != null }?.let { addSection ->
        RoutineDetailAddExercisePicker(
            searchState = model.picker,
            section = addSection,
            existingExerciseIds = editorEntries
                .filter { it.item.section == addSection }
                .map { it.item.exerciseId }
                .toSet(),
            onBack = { pickerSection = null },
            onAdd = { exercise ->
                model.addExercise(exercise, addSection)?.let { expandedExerciseIds = expandedExerciseIds + it }
            },
        )
            }
        }

        if (reminderSheetOpen) {
            RoutineReminderBottomSheet(
                time = current.suggestedTime.ifBlank { "07:30" },
                onConfirm = { confirmedTime ->
                    model.setReminder(confirmedTime)
                    reminderSheetOpen = false
                    requestNotificationPermissionIfNeeded(activity, state.profile.notificationsEnabled, 4103)
                },
                onRemove = {
                    model.setReminder("")
                    reminderSheetOpen = false
                },
                onDismiss = { reminderSheetOpen = false },
            )
        }

        pendingExitIntent?.let { intent ->
            RoutineDiscardChangesDialog(
                onContinueEditing = { pendingExitIntent = null },
                onDiscard = {
                    cancelEditing()
                    if (intent == PendingRoutineExitIntent.EXIT_SCREEN) onBack()
                },
            )
        }
        if (confirmDelete) {
            RoutineDeleteDialog(
                onDismiss = { confirmDelete = false },
                onConfirm = {
                    confirmDelete = false
                    model.deleteRoutine()
                    onDeleted()
                    onBack()
                },
            )
        }
    }
}

@Composable
private fun RoutineMissingScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        RoutineBackButton(onClick = onBack)
        Text("No encontramos esta rutina.", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RoutineDetailHeader(
    editing: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoutineScreenHeader(
        title = if (editing) "Editando" else "Rutina",
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
private fun RoutineBackButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(52.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(25.dp))
        }
    }
}

@Composable
private fun RoutineDetailHero(
    routine: SavedRoutine,
    estimatedMinutes: Int,
    editing: Boolean,
    onNameChange: (String) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().animateContentSize(tween(180, easing = FastOutSlowInEasing)),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AnimatedVisibility(
            visible = editing,
            enter = fadeIn(tween(130)) + slideInVertically(tween(180, easing = FastOutSlowInEasing)) { -it / 3 },
            exit = fadeOut(tween(90)) + slideOutVertically(tween(150, easing = FastOutSlowInEasing)) { -it / 3 },
        ) {
            OutlinedTextField(
                value = routine.name,
                onValueChange = onNameChange,
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        if (!editing) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RoutineName(routine)
                RoutineSummary(routine, estimatedMinutes)
            }
        }
    }
}

@Composable
private fun RoutineScheduleNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f),
        border = BorderStroke(1.dp, LiftAccentViolet.copy(alpha = 0.3f)),
        shadowElevation = 0.dp,
    ) {
        Text(
            text = "Elige al menos un día. Al guardar, la rutina quedará activada.",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun RoutineReminderCard(time: String, editing: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.24f),
        border = BorderStroke(1.dp, LiftAccentViolet.copy(alpha = 0.35f)),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(LiftAccentViolet.copy(alpha = 0.28f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(23.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(if (time.isBlank()) "Añadir recordatorio" else "Recordatorio activo", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(
                    when {
                        time.isNotBlank() && editing -> "A las $time · toca para cambiar"
                        time.isNotBlank() -> "A las $time"
                        else -> "Elige una hora para esta rutina"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RoutineDetailExerciseSections(
    entries: List<RoutineEditorEntry>,
    exerciseCatalog: ExerciseCatalogSnapshot,
    editing: Boolean,
    expandedIds: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    onReorderStart: () -> Unit,
    onReorderCommit: (String, RoutineExerciseSection, Int) -> Unit,
    onReorderEnd: () -> Unit,
    onReorderAutoScroll: (Float) -> Unit,
    onAdd: (RoutineExerciseSection) -> Unit,
    onExerciseChange: (String, RoutineExercise) -> Unit,
    onExerciseRemove: (String) -> Unit,
    onLockedInteraction: () -> Unit,
    onSeriesDragAutoScroll: (Float) -> Unit,
    selectedIds: Set<String>,
    onSelectedIdsChange: (Set<String>) -> Unit,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val cardBounds = remember { mutableStateMapOf<String, Rect>() }
    val headerBounds = remember { mutableStateMapOf<String, Rect>() }
    val sectionBounds = remember { mutableStateMapOf<RoutineExerciseSection, Rect>() }
    val collapsedCardHeightPx = with(density) { 112.dp.toPx() }
    val autoScrollTopEdgePx = with(density) { RoutineHeaderOverlayHeight.toPx() }
    val autoScrollBottomEdgePx = with(density) { 112.dp.toPx() }
    val autoScrollStepPx = with(density) { 18.dp.toPx() }
    var hostOrigin by remember { mutableStateOf(Offset.Zero) }
    var hostHeight by remember { mutableFloatStateOf(0f) }
    var dragState by remember { mutableStateOf<RoutineDetailDragState?>(null) }

    fun resolveDropTarget(state: RoutineDetailDragState): RoutineDetailDropTarget {
        val draggedCenterRootY = state.pointerRootY - state.anchor.grabOffsetY + state.itemHeight / 2f
        val targetSection = if (
            sectionBounds[RoutineExerciseSection.MAIN]?.let { draggedCenterRootY >= it.top } == true
        ) {
            RoutineExerciseSection.MAIN
        } else {
            RoutineExerciseSection.WARMUP
        }
        val visibleEntries = entries.filter {
            it.uiId != state.uiId && it.item.section == targetSection
        }
        val insertionIndex = visibleEntries.count { entry ->
            cardBounds[entry.uiId]?.center?.y?.let { draggedCenterRootY > it } == true
        }
        return RoutineDetailDropTarget(
            section = targetSection,
            index = insertionIndex.coerceIn(0, visibleEntries.size),
        )
    }

    fun startReorder(uiId: String, pointerRootY: Float): Boolean {
        val entry = entries.firstOrNull { it.uiId == uiId } ?: return false
        val bounds = cardBounds[uiId] ?: return false
        dragState = RoutineDetailDragState(
            uiId = uiId,
            sourceSection = entry.item.section,
            anchor = RoutineDragAnchor.capture(
                pointerRootY = pointerRootY,
                itemTopRootY = bounds.top,
            ),
            itemHeight = bounds.height
                .coerceAtMost(collapsedCardHeightPx)
                .coerceAtLeast(collapsedCardHeightPx * 0.78f),
            pointerRootY = pointerRootY,
        )
        onReorderStart()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        return true
    }

    fun updateReorder(pointerRootY: Float) {
        val current = dragState ?: return
        dragState = current.copy(
            pointerRootY = pointerRootY
                .coerceIn(hostOrigin.y, hostOrigin.y + hostHeight),
        )
    }

    fun finishReorder(commit: Boolean) {
        val current = dragState ?: return
        val target = resolveDropTarget(current)
        dragState = null
        if (commit) onReorderCommit(current.uiId, target.section, target.index)
        onReorderEnd()
    }

    val currentDrag = dragState
    val currentTarget = currentDrag?.let(::resolveDropTarget)

    fun displaySlots(section: RoutineExerciseSection): List<RoutineDetailDisplaySlot> {
        val slots = entries
            .filter { it.item.section == section && it.uiId != currentDrag?.uiId }
            .mapTo(mutableListOf<RoutineDetailDisplaySlot>()) { RoutineDetailDisplaySlot.Exercise(it) }
        if (currentDrag != null && currentTarget?.section == section) {
            slots.add(
                currentTarget.index.coerceIn(0, slots.size),
                RoutineDetailDisplaySlot.Placeholder,
            )
        }
        return slots
    }

    LaunchedEffect(currentDrag?.uiId, currentDrag?.pointerRootY) {
        while (true) {
            val activeDrag = dragState ?: break
            val delta = when {
                activeDrag.pointerRootY < autoScrollTopEdgePx -> -autoScrollStepPx
                activeDrag.pointerRootY > view.height - autoScrollBottomEdgePx -> autoScrollStepPx
                else -> 0f
            }
            if (delta == 0f) break
            onReorderAutoScroll(delta)
            delay(32)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                hostOrigin = coordinates.positionInRoot()
                hostHeight = coordinates.size.height.toFloat()
            }
            .pointerInput(editing, selectedIds.isEmpty()) {
                if (!editing || selectedIds.isNotEmpty()) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downRoot = Offset(hostOrigin.x + down.position.x, hostOrigin.y + down.position.y)
                    val hitId = headerBounds.entries
                        .firstOrNull { (_, bounds) -> bounds.contains(downRoot) }
                        ?.key ?: return@awaitEachGesture
                    val longPress = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                    if (!startReorder(hitId, downRoot.y)) return@awaitEachGesture

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == longPress.id }
                            ?: event.changes.firstOrNull()
                        if (change == null) {
                            finishReorder(commit = false)
                            return@awaitEachGesture
                        }
                        if (!change.pressed) break
                        if (change.position != down.position) {
                            change.consume()
                            updateReorder(hostOrigin.y + change.position.y)
                        }
                    }
                    finishReorder(commit = true)
                }
            },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            listOf(RoutineExerciseSection.WARMUP, RoutineExerciseSection.MAIN).forEach { section ->
                val accent = if (section == RoutineExerciseSection.WARMUP) LiftAccentViolet else LiftAccentOrange
                val slots = displaySlots(section)
                Box(
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        sectionBounds[section] = coordinates.boundsInRoot()
                    },
                ) {
                    RoutineDetailSectionBlock(
                        title = sectionLabel(section),
                        count = slots.size,
                        accent = accent,
                        editing = editing,
                        onAdd = { onAdd(section) },
                    ) {
                        if (slots.isEmpty()) {
                            RoutineDetailEmptySection(section = section, editing = editing)
                        } else {
                            slots.forEachIndexed { visualIndex, slot ->
                                val slotKey = when (slot) {
                                    is RoutineDetailDisplaySlot.Exercise -> slot.entry.uiId
                                    RoutineDetailDisplaySlot.Placeholder -> "routine-placeholder-${section.name}"
                                }
                                composeKey(slotKey) {
                                    if (visualIndex > 0) Spacer(Modifier.height(10.dp))
                                    when (slot) {
                                        RoutineDetailDisplaySlot.Placeholder -> RoutineDetailExerciseDragPlaceholder(
                                            height = with(density) {
                                                (currentDrag?.itemHeight ?: collapsedCardHeightPx).toDp()
                                            },
                                            accent = accent,
                                        )

                                        is RoutineDetailDisplaySlot.Exercise -> {
                                            val entry = slot.entry
                                            val exercise = exerciseCatalog.find(entry.item.exerciseId)
                                            val selected = entry.uiId in selectedIds
                                            RoutineExerciseSwipeContainer(
                                                modifier = Modifier.onGloballyPositioned { coordinates ->
                                                    cardBounds[entry.uiId] = coordinates.boundsInRoot()
                                                },
                                                enabled = editing && selectedIds.isEmpty() && currentDrag == null,
                                                accent = accent,
                                                onDeleteSwipe = {
                                                    onExerciseRemove(entry.uiId)
                                                    onSelectedIdsChange(selectedIds - entry.uiId)
                                                },
                                                onSelectSwipe = {
                                                    onSelectedIdsChange(
                                                        if (selected) selectedIds - entry.uiId else selectedIds + entry.uiId,
                                                    )
                                                },
                                            ) { swipeModifier ->
                                                RoutineExerciseEditorCard(
                                                    modifier = swipeModifier,
                                                    exercise = exercise,
                                                    item = entry.item,
                                                    accent = accent,
                                                    expanded = entry.uiId in expandedIds && selectedIds.isEmpty(),
                                                    selected = selected,
                                                    isDragging = false,
                                                    editable = editing,
                                                    headerModifier = Modifier.onGloballyPositioned { coordinates ->
                                                        headerBounds[entry.uiId] = coordinates.boundsInRoot()
                                                    },
                                                    onToggle = {
                                                        if (selectedIds.isNotEmpty() && editing) {
                                                            onSelectedIdsChange(
                                                                if (selected) selectedIds - entry.uiId else selectedIds + entry.uiId,
                                                            )
                                                        } else {
                                                            onExpandedChange(
                                                                if (entry.uiId in expandedIds) expandedIds - entry.uiId else expandedIds + entry.uiId,
                                                            )
                                                        }
                                                    },
                                                    onChange = { onExerciseChange(entry.uiId, it) },
                                                    onRemove = {
                                                        onExerciseRemove(entry.uiId)
                                                        onSelectedIdsChange(selectedIds - entry.uiId)
                                                    },
                                                    onLockedInteraction = onLockedInteraction,
                                                    onSeriesDragAutoScroll = onSeriesDragAutoScroll,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val draggedEntry = currentDrag?.let { state -> entries.firstOrNull { it.uiId == state.uiId } }
        if (currentDrag != null && draggedEntry != null) {
            val dragTop = currentDrag.anchor.overlayTop(currentDrag.pointerRootY, hostOrigin.y)
            val overlayAccent = if (currentTarget?.section == RoutineExerciseSection.WARMUP) {
                LiftAccentViolet
            } else {
                LiftAccentOrange
            }
            RoutineExerciseEditorCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(0, dragTop.roundToInt()) }
                    .zIndex(4f),
                exercise = exerciseCatalog.find(draggedEntry.item.exerciseId),
                item = draggedEntry.item,
                accent = overlayAccent,
                expanded = false,
                selected = false,
                isDragging = true,
                editable = false,
                onToggle = {},
                onChange = {},
                onRemove = {},
                onLockedInteraction = {},
            )
        }
    }
}

@Composable
private fun RoutineDetailExerciseDragPlaceholder(
    height: androidx.compose.ui.unit.Dp,
    accent: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(height),
        shape = MaterialTheme.shapes.extraLarge,
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
    ) {
        Box(Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxWidth(0.34f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.58f)),
            )
        }
    }
}

@Composable
private fun RoutineDetailSectionBlock(
    title: String,
    count: Int,
    accent: Color,
    editing: Boolean,
    onAdd: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            }
            Text(title, modifier = Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Text("$count", modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            }
            if (editing) {
                Spacer(Modifier.width(10.dp))
                Surface(modifier = Modifier.size(52.dp).noRippleClickable(onClick = onAdd), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Añadir ejercicio", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(27.dp))
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(0.dp), content = content)
    }
}

@Composable
private fun RoutineDetailEmptySection(section: RoutineExerciseSection, editing: Boolean) {
    Surface(modifier = Modifier.fillMaxWidth().height(92.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(18.dp)) {
            Text(
                if (editing) "Añade ejercicios a ${sectionLabel(section).lowercase()}." else "Sin ejercicios en ${sectionLabel(section).lowercase()}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RoutineDeleteCard(confirmDelete: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(25.dp))
            Column(Modifier.padding(start = 12.dp)) {
                Text("Eliminar rutina", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                Text(
                    if (confirmDelete) "Confirma esta acción en el diálogo." else "Esta acción quita la rutina guardada.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RoutineDetailError(text: String) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)) {
        Text(text, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RoutineDiscardChangesDialog(
    onContinueEditing: () -> Unit,
    onDiscard: () -> Unit,
) {
    Dialog(onDismissRequest = onContinueEditing) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(LiftAccentOrange.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = LiftAccentOrange, modifier = Modifier.size(29.dp))
                }
                Text(
                    "¿Descartar cambios?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "Los cambios realizados en esta rutina no se guardarán.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth().height(54.dp).noRippleClickable(onClick = onContinueEditing),
                    shape = CircleShape,
                    color = LiftAccentGreen,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Continuar editando", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().height(52.dp).noRippleClickable(onClick = onDiscard),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Descartar cambios", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineDeleteDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(28.dp))
                }
                Text(
                    "¿Eliminar rutina?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "Se eliminarán el plan y su configuración. Las sesiones ya registradas seguirán en Progreso.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f).height(52.dp).noRippleClickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Cancelar", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).height(52.dp).noRippleClickable(onClick = onConfirm),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Eliminar", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineDetailAddExercisePicker(
    searchState: com.juan.lift.ui.ExercisePickerState,
    section: RoutineExerciseSection,
    existingExerciseIds: Set<String>,
    onBack: () -> Unit,
    onAdd: (SavedExercise) -> Unit,
) {
    val search by searchState.uiState.collectAsStateWithLifecycle()
    val query = search.query
    val filter = search.filter
    val available = search.exercises
    val loading = search.loading
    val hasMore = search.hasMore
    var openedExercise by remember(section) { mutableStateOf<SavedExercise?>(null) }

    var renderedExercise by remember(section) { mutableStateOf<SavedExercise?>(null) }
    if (openedExercise != null) BackHandler { openedExercise = null }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 28.dp, end = 20.dp, bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    RoutineBackButton(onClick = onBack)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Añadir ejercicio", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(sectionLabel(section), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LiftSearchBar(query, searchState::changeQuery, "Buscar ejercicio o músculo")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            items(detailPickerFilters, key = { it }) { option ->
                                PickerChip(option, filter == option) { searchState.chooseFilter(option) }
                            }
                        }
                    }
                }
            }
            if (loading && available.isEmpty()) {
                item { PickerStateCard("Preparando ejercicios...") }
            } else if (available.isEmpty()) {
                item { PickerStateCard("No encontramos ejercicios con ese filtro.") }
            } else {
                items(available, key = { it.id }, contentType = { "routine-detail-add-exercise" }) { exercise ->
                    val alreadyAdded = exercise.id in existingExerciseIds
                    RoutineDetailPickerRow(
                        exercise = exercise,
                        selected = alreadyAdded,
                        onOpen = { renderedExercise = exercise; openedExercise = exercise },
                        onClick = {
                            if (!alreadyAdded) onAdd(exercise)
                        },
                    )
                }
                if (hasMore) {
                    item {
                        LiftSecondaryButton("Mostrar más", { searchState.showMore() })
                    }
                }
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 20.dp)
                .height(62.dp)
                .noRippleClickable(onClick = onBack),
            shape = CircleShape,
            color = LiftAccentGreen,
        ) {
            Row(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                Text("Listo", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        LiftScreenOverlay(visible = openedExercise != null, modifier = Modifier.fillMaxSize()) {
            renderedExercise?.let { exercise ->
                LiftExerciseDetailScreen(exercise = exercise, onBack = { openedExercise = null })
            }
        }
    }
}

@Composable
private fun PickerChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(modifier = Modifier.height(38.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun PickerStateCard(text: String) {
    Surface(modifier = Modifier.fillMaxWidth().height(120.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(18.dp)) {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun RoutineDetailPickerRow(
    exercise: SavedExercise,
    selected: Boolean,
    onOpen: () -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onOpen),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ExerciseThumb(exercise = exercise, accent = LiftAccentViolet)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(exercise.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${exercise.mainMuscle} · ${exercise.equipment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(exercise.registerMethod, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
                modifier = Modifier.size(42.dp).noRippleClickable(enabled = !selected, onClick = onClick),
                shape = CircleShape,
                color = if (selected) liftTintedSurface(LiftAccentGreen, darkAlpha = 0.16f) else LiftAccentGreen,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (selected) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = null, tint = if (selected) LiftAccentGreen else Color.White)
                }
            }
        }
    }
}

@Composable
private fun ExerciseThumb(exercise: SavedExercise, accent: Color = LiftAccentViolet) {
    ExerciseVisual(exercise = exercise, size = 58.dp)
}

private fun sectionLabel(section: RoutineExerciseSection): String = when (section) {
    RoutineExerciseSection.WARMUP -> "Calentamiento"
    RoutineExerciseSection.MAIN -> "Principal"
}

private fun exerciseCountLabel(count: Int): String =
    "$count ${if (count == 1) "ejercicio" else "ejercicios"}"
