package com.juan.lift.ui.screens.flows

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberUpdatedState
import com.juan.lift.ui.navigation.registerContextDock
import com.juan.lift.ui.navigation.DockAction
import com.juan.lift.ui.navigation.AppRoute
import com.juan.lift.ui.components.LiftScreenOverlay

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.LiftStateCodec
import com.juan.lift.data.LiftValidators
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineExerciseSection
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.buildRoutineExercise
import com.juan.lift.reminders.requestNotificationPermissionIfNeeded
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.ExerciseVisual
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.ui.components.LiftSearchBar
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.data.RoutineEditorEntry
import com.juan.lift.ui.components.RoutineDragAnchor
import com.juan.lift.ui.components.RoutineDaysSelector
import com.juan.lift.ui.components.RoutineExerciseEditorCard
import com.juan.lift.ui.components.RoutineExerciseSelectionBar
import com.juan.lift.ui.components.RoutineExerciseSwipeContainer
import com.juan.lift.ui.components.RoutineHeaderContentTop
import com.juan.lift.ui.components.RoutineScreenHeader
import com.juan.lift.ui.components.RoutineReminderBottomSheet
import com.juan.lift.ui.components.liftIllustrationThumbRes
import com.juan.lift.ui.components.hasLiftIllustration
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.data.toRoutineEditorEntry
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import kotlin.math.roundToInt
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalFocusManager

private const val ExercisePickerPageSize = 40

private data class RoutineEditorBounds(
    val uiId: String = "",
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val height: Float get() = bottom - top
    val centerY: Float get() = (top + bottom) / 2f
    fun contains(position: Offset): Boolean = position.x in left..right && position.y in top..bottom
}

private data class RoutineDropTarget(
    val section: RoutineExerciseSection,
    val index: Int,
)

private data class RoutineSelectionUi(
    val active: Boolean = false,
    val count: Int = 0,
)

private data class PendingExerciseDelete(
    val ids: List<String>,
)

private data class RoutineDragState(
    val uiId: String,
    val sourceSection: RoutineExerciseSection,
    val anchor: RoutineDragAnchor,
    val itemHeight: Float,
    val pointerRootY: Float,
)

private sealed interface RoutineDisplaySlot {
    data class Exercise(val entry: RoutineEditorEntry) : RoutineDisplaySlot
    data object Placeholder : RoutineDisplaySlot
}

@Composable
private fun FlowScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    floatingContent: (@Composable () -> Unit)? = null,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = 44.dp,
                end = 20.dp,
                bottom = if (floatingContent == null) 36.dp else 120.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atras", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                            .noRippleClickable(onClick = onBack),
                    ) {
                        Text(title, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            content()
        }
        if (floatingContent != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 20.dp),
            ) {
                floatingContent()
            }
        }
    }
}

@Composable
fun CreateRoutineStep1Screen(
    model: CreateRoutineViewModel,
    notificationsEnabled: Boolean,
    onBack: () -> Unit,
    onAddExercise: (RoutineExerciseSection) -> Unit,
    onSave: (SavedRoutine) -> Unit,
) {
    val activity = LocalActivity.current
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val draft by model.uiState.collectAsStateWithLifecycle()
    val name = draft.name
    val states = (1..7).map { if (it in draft.trainingDays) DayColumnState.TRAIN else DayColumnState.REST }
    val time = draft.suggestedTime
    val reminderEnabled = draft.reminderEnabled
    val warmupAdded = draft.entries(RoutineExerciseSection.WARMUP)
    val mainAdded = draft.entries(RoutineExerciseSection.MAIN)
    val expandedUiIds = draft.expandedIds
    var reminderSheetOpen by remember { mutableStateOf(false) }
    val isSubmitting = draft.submitting
    val error = draft.error
    val exerciseCatalog by model.exerciseCatalog.collectAsStateWithLifecycle()
    var selectionUi by remember { mutableStateOf(RoutineSelectionUi()) }
    var bulkDeleteSignal by remember { mutableStateOf(0) }
    var clearSelectionSignal by remember { mutableStateOf(0) }
    val clearFocusOnScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available != Offset.Zero) focusManager.clearFocus()
                return Offset.Zero
            }
        }
    }

    fun saveRoutine() = model.submit(exerciseCatalog, onSave)

    BackHandler(enabled = !reminderSheetOpen && selectionUi.active) {
        clearSelectionSignal += 1
    }
    BackHandler(enabled = !reminderSheetOpen && !selectionUi.active) {
        onBack()
    }

    val usesContextDock = registerContextDock(
        AppRoute.CREAR_RUTINA_1,
        primary = if (selectionUi.active) DockAction(
            "Eliminar (${selectionUi.count})", MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError,
            enabled = selectionUi.count > 0, onClick = { bulkDeleteSignal += 1 },
        ) else DockAction(
            if (isSubmitting) "Guardando…" else "Crear rutina",
            if (warmupAdded.isNotEmpty() || mainAdded.isNotEmpty()) LiftAccentGreen else liftTintedSurface(LiftAccentGreen, darkAlpha = .08f),
            if (warmupAdded.isNotEmpty() || mainAdded.isNotEmpty()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            icon = if (isSubmitting) Icons.Rounded.Check else Icons.Rounded.Add,
            enabled = (warmupAdded.isNotEmpty() || mainAdded.isNotEmpty()) && !isSubmitting,
            onClick = { focusManager.clearFocus(); saveRoutine() },
        ),
        secondary = if (selectionUi.active) DockAction(
            "Cancelar", MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface,
            onClick = { clearSelectionSignal += 1 },
        ) else DockAction(
            if (reminderEnabled) time else "", liftTintedSurface(LiftAccentViolet, darkAlpha = if (reminderEnabled) .78f else .22f),
            if (reminderEnabled) Color.White else LiftAccentViolet,
            icon = Icons.Rounded.Notifications, description = "Recordatorio",
            onClick = { focusManager.clearFocus(); reminderSheetOpen = true },
        ),
        rowHeight = 64f, secondaryWidth = if (selectionUi.active) 112f else if (reminderEnabled) 148f else 68f,
    )

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().navigationBarsPadding().nestedScroll(clearFocusOnScroll),
            contentPadding = PaddingValues(start = 20.dp, top = RoutineHeaderContentTop, end = 20.dp, bottom = 136.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                RoutineNameEditor(
                    name = name,
                    onNameChange = model::changeName,
                )
            }
            item {
                CompactWeekSelector(states = states, onChange = { index ->
                    focusManager.clearFocus()
                    model.toggleDay(index)
                })
            }
            item {
                RoutineExerciseSectionsEditor(
                    warmupEntries = warmupAdded,
                    mainEntries = mainAdded,
                    exerciseById = exerciseCatalog?.byId.orEmpty(),
                    hostListState = listState,
                    initialExpandedIds = expandedUiIds,
                    onExpandedIdsChanged = model::setExpandedIds,
                    onAddWarmup = {
                        focusManager.clearFocus()
                        onAddExercise(RoutineExerciseSection.WARMUP)
                    },
                    onAddMain = {
                        focusManager.clearFocus()
                        onAddExercise(RoutineExerciseSection.MAIN)
                    },
                    onMoveEntry = model::moveEntry,
                    onDeleteEntries = model::deleteEntries,
                    onEditEntry = model::editEntry,
                    onClearFocus = { focusManager.clearFocus() },
                    bulkDeleteSignal = bulkDeleteSignal,
                    clearSelectionSignal = clearSelectionSignal,
                    onSelectionChanged = { active, count ->
                        selectionUi = RoutineSelectionUi(active = active, count = count)
                    },
                )
            }
            if (error.isNotBlank()) {
                item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }

        if (!usesContextDock && selectionUi.active) {
            RoutineExerciseSelectionBar(
                count = selectionUi.count,
                onDeleteClick = { bulkDeleteSignal += 1 },
                onCancel = { clearSelectionSignal += 1 },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        } else if (!usesContextDock) {
            CreateRoutineBottomBar(
                reminderEnabled = reminderEnabled,
                time = time,
                canSave = warmupAdded.isNotEmpty() || mainAdded.isNotEmpty(),
                isSubmitting = isSubmitting,
                onReminderClick = {
                    focusManager.clearFocus()
                    reminderSheetOpen = true
                },
                onSave = {
                    focusManager.clearFocus()
                    saveRoutine()
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        RoutineScreenHeader(
            title = "Nueva rutina",
            onBack = {
                        onBack()
            },
            modifier = Modifier.align(Alignment.TopCenter),
        )

        if (reminderSheetOpen) {
            RoutineReminderBottomSheet(
                time = time,
                onConfirm = { confirmedTime ->
                    model.setReminder(confirmedTime)
                    reminderSheetOpen = false
                    requestNotificationPermissionIfNeeded(activity, notificationsEnabled, 4102)
                },
                onRemove = {
                    model.removeReminder()
                    reminderSheetOpen = false
                },
                onDismiss = {
                    reminderSheetOpen = false
                },
            )
        }
    }
}

@Composable
private fun RoutineNameEditor(
    name: String,
    onNameChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val nameFocusRequester = remember { FocusRequester() }
    var nameFocused by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(nameFocusRequester)
                        .onFocusChanged { nameFocused = it.isFocused },
                    placeholder = {
                        if (name.isBlank() && !nameFocused) {
                            Text(
                                "Nombre",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 46.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            )
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.displaySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Black,
                        fontSize = 46.sp,
                        letterSpacing = 0.sp,
                    ),
                    shape = MaterialTheme.shapes.extraLarge,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        cursorColor = LiftAccentGreen,
                    ),
                )
                Surface(
                    modifier = Modifier
                        .size(56.dp)
                        .noRippleClickable {
                            nameFocusRequester.requestFocus()
                            keyboardController?.show()
                        },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    shadowElevation = 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar nombre", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(25.dp))
                    }
                }
            }
    }
}

@Composable
private fun CompactWeekSelector(states: List<DayColumnState>, onChange: (Int) -> Unit) {
    val trainingDays = states.mapIndexedNotNull { index, state ->
        (index + 1).takeIf { state == DayColumnState.TRAIN }
    }.toSet()
    RoutineDaysSelector(
        trainingDays = trainingDays,
        editable = true,
        onChange = { nextDays ->
            states.indices.forEach { index ->
                val nextState = if (index + 1 in nextDays) DayColumnState.TRAIN else DayColumnState.REST
                if (states[index] != nextState) onChange(index)
            }
        },
    )
}

@Composable
private fun RoutineExerciseSectionsEditor(
    warmupEntries: List<RoutineEditorEntry>,
    mainEntries: List<RoutineEditorEntry>,
    exerciseById: Map<String, SavedExercise>,
    hostListState: LazyListState,
    initialExpandedIds: Set<String>,
    onExpandedIdsChanged: (Set<String>) -> Unit,
    onAddWarmup: () -> Unit,
    onAddMain: () -> Unit,
    onMoveEntry: (String, RoutineExerciseSection, Int) -> Unit,
    onDeleteEntries: (Set<String>) -> Unit,
    onEditEntry: (String, RoutineExercise) -> Unit,
    onClearFocus: () -> Unit,
    bulkDeleteSignal: Int,
    clearSelectionSignal: Int,
    onSelectionChanged: (Boolean, Int) -> Unit,
) {
    val warmupExercises by rememberUpdatedState(warmupEntries)
    val mainExercises by rememberUpdatedState(mainEntries)
    val moveEntry by rememberUpdatedState(onMoveEntry)
    val deleteEntriesAction by rememberUpdatedState(onDeleteEntries)
    val editEntry by rememberUpdatedState(onEditEntry)
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val expandedIds = remember { mutableStateListOf<String>().apply { addAll(initialExpandedIds) } }
    val cardBounds = remember { mutableStateMapOf<String, RoutineEditorBounds>() }
    val sectionBounds = remember { mutableStateMapOf<RoutineExerciseSection, RoutineEditorBounds>() }
    val selectedIds = remember { mutableStateListOf<String>() }
    var editorOrigin by remember { mutableStateOf(Offset.Zero) }
    var editorHeight by remember { mutableStateOf(0f) }
    var dragState by remember { mutableStateOf<RoutineDragState?>(null) }
    var dragTarget by remember { mutableStateOf<RoutineDropTarget?>(null) }
    var expandedBeforeDrag by remember { mutableStateOf<Set<String>?>(null) }
    var multiSelectMode by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PendingExerciseDelete?>(null) }
    val collapsedCardHeightPx = with(density) { 112.dp.toPx() }
    val autoScrollEdgePx = with(density) { 112.dp.toPx() }
    val autoScrollStepPx = with(density) { 24.dp.toPx() }

    LaunchedEffect(initialExpandedIds) {
        if (dragState == null && expandedIds.toSet() != initialExpandedIds) {
            expandedIds.clear()
            expandedIds.addAll(initialExpandedIds)
        }
    }
    LaunchedEffect(expandedIds.toList()) {
        onExpandedIdsChanged(expandedIds.toSet())
    }

    LaunchedEffect(multiSelectMode, selectedIds.size) {
        onSelectionChanged(multiSelectMode, selectedIds.size)
    }

    LaunchedEffect(clearSelectionSignal) {
        if (clearSelectionSignal > 0) {
            selectedIds.clear()
            multiSelectMode = false
        }
    }

    LaunchedEffect(bulkDeleteSignal) {
        if (bulkDeleteSignal > 0 && selectedIds.isNotEmpty()) {
            pendingDelete = PendingExerciseDelete(selectedIds.distinct())
        }
    }

    fun orderedItems(): List<RoutineEditorEntry> = warmupExercises + mainExercises

    fun sectionEntries(section: RoutineExerciseSection): List<RoutineEditorEntry> =
        if (section == RoutineExerciseSection.WARMUP) warmupExercises else mainExercises

    fun boundsFromRoot(uiId: String = "", bounds: androidx.compose.ui.geometry.Rect): RoutineEditorBounds =
        RoutineEditorBounds(
            uiId = uiId,
            left = bounds.left - editorOrigin.x,
            top = bounds.top - editorOrigin.y,
            right = bounds.right - editorOrigin.x,
            bottom = bounds.bottom - editorOrigin.y,
        )

    fun resolveDropTarget(state: RoutineDragState): RoutineDropTarget {
        val draggedCenter = state.anchor.overlayTop(state.pointerRootY, editorOrigin.y) + state.itemHeight / 2f
        val targetSection = if (sectionBounds[RoutineExerciseSection.MAIN]?.let { draggedCenter >= it.top } == true) {
            RoutineExerciseSection.MAIN
        } else {
            RoutineExerciseSection.WARMUP
        }
        val visibleEntries = sectionEntries(targetSection).filterNot { it.uiId == state.uiId }
        val insertionIndex = visibleEntries.count { entry ->
            cardBounds[entry.uiId]?.centerY?.let { draggedCenter > it } == true
        }
        return RoutineDropTarget(targetSection, insertionIndex.coerceIn(0, visibleEntries.size))
    }

    fun requestHostAutoScroll(pointerInRoot: Float) {
        val scrollDelta = when {
            pointerInRoot < autoScrollEdgePx -> -autoScrollStepPx
            pointerInRoot > view.height - autoScrollEdgePx -> autoScrollStepPx
            else -> 0f
        }
        if (scrollDelta != 0f) coroutineScope.launch { hostListState.scrollBy(scrollDelta) }
    }

    fun startDrag(uiId: String, pointerPosition: Offset) {
        val entry = orderedItems().firstOrNull { it.uiId == uiId } ?: return
        val bounds = cardBounds[uiId] ?: return
        val sourceSection = if (warmupExercises.any { it.uiId == uiId }) RoutineExerciseSection.WARMUP else RoutineExerciseSection.MAIN
        val pointerRootY = editorOrigin.y + pointerPosition.y
        val nextState = RoutineDragState(
            uiId = uiId,
            sourceSection = sourceSection,
            anchor = RoutineDragAnchor.capture(
                pointerRootY = pointerRootY,
                itemTopRootY = editorOrigin.y + bounds.top,
            ),
            itemHeight = bounds.height.coerceAtMost(collapsedCardHeightPx).coerceAtLeast(collapsedCardHeightPx * 0.82f),
            pointerRootY = pointerRootY,
        )
        onClearFocus()
        expandedBeforeDrag = expandedIds.toSet()
        expandedIds.clear()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        dragState = nextState
        dragTarget = resolveDropTarget(nextState)
        requestHostAutoScroll(nextState.pointerRootY)
    }

    fun updateDrag(pointerLocalY: Float) {
        val current = dragState ?: return
        val nextState = current.copy(
            pointerRootY = (editorOrigin.y + pointerLocalY)
                .coerceIn(editorOrigin.y, editorOrigin.y + editorHeight),
        )
        dragState = nextState
        dragTarget = resolveDropTarget(nextState)
        requestHostAutoScroll(nextState.pointerRootY)
    }

    fun finishDrag() {
        val current = dragState ?: return
        val target = dragTarget ?: resolveDropTarget(current)
        moveEntry(current.uiId, target.section, target.index)
        dragState = null
        dragTarget = null
        expandedIds.clear()
        expandedIds.addAll(expandedBeforeDrag.orEmpty())
        expandedBeforeDrag = null
    }

    fun toggleSelection(uiId: String) {
        if (uiId in selectedIds) {
            selectedIds.remove(uiId)
        } else {
            selectedIds.add(uiId)
        }
        if (selectedIds.isEmpty()) multiSelectMode = false
    }

    fun enterMultiSelect(uiId: String) {
        dragState = null
        dragTarget = null
        expandedIds.clear()
        multiSelectMode = true
        if (uiId !in selectedIds) selectedIds.add(uiId)
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun requestDelete(ids: List<String>) {
        val existingIds = orderedItems().map { it.uiId }.toSet()
        val validIds = ids.distinct().filter { it in existingIds }
        if (validIds.isNotEmpty()) pendingDelete = PendingExerciseDelete(validIds)
    }

    fun deleteExercises(ids: List<String>) {
        val deleteSet = ids.toSet()
        if (deleteSet.isEmpty()) return
        deleteEntriesAction(deleteSet)
        deleteSet.forEach { selectedIds.remove(it) }
        if (selectedIds.isEmpty()) multiSelectMode = false
        dragState = null
        dragTarget = null
    }

    fun visualCount(section: RoutineExerciseSection): Int {
        val base = sectionEntries(section).size
        val currentDrag = dragState ?: return base
        val target = dragTarget ?: return base
        return (base -
            if (currentDrag.sourceSection == section) 1 else 0) +
            if (target.section == section) 1 else 0
    }

    fun displaySlots(section: RoutineExerciseSection): List<RoutineDisplaySlot> {
        val draggedId = dragState?.uiId
        val slots = mutableListOf<RoutineDisplaySlot>()
        sectionEntries(section)
            .filterNot { it.uiId == draggedId }
            .forEach { entry -> slots.add(RoutineDisplaySlot.Exercise(entry)) }
        val target = dragTarget
        if (draggedId != null && target?.section == section) {
            slots.add(target.index.coerceIn(0, slots.size), RoutineDisplaySlot.Placeholder)
        }
        return slots
    }

    fun card(
        entry: RoutineEditorEntry,
        section: RoutineExerciseSection,
    ): @Composable () -> Unit = {
        val item = entry.item
        val isExpanded = entry.uiId in expandedIds
        val selected = entry.uiId in selectedIds
        val accent = if (section == RoutineExerciseSection.WARMUP) LiftAccentViolet else LiftAccentOrange
        key(entry.uiId) {
            RoutineExerciseSwipeContainer(
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    cardBounds[entry.uiId] = boundsFromRoot(entry.uiId, coordinates.boundsInRoot())
                },
                enabled = !multiSelectMode && dragState == null,
                accent = accent,
                onDeleteSwipe = { requestDelete(listOf(entry.uiId)) },
                onSelectSwipe = { enterMultiSelect(entry.uiId) },
            ) { cardModifier ->
                RoutineExerciseTimelineCard(
                    modifier = cardModifier,
                    exercise = exerciseById[item.exerciseId],
                    item = item,
                    accent = accent,
                    expanded = isExpanded && !multiSelectMode,
                    selected = selected,
                    isDragging = false,
                    onToggle = {
                        onClearFocus()
                        if (multiSelectMode) {
                            toggleSelection(entry.uiId)
                        } else {
                            if (isExpanded) expandedIds.remove(entry.uiId) else expandedIds.add(entry.uiId)
                        }
                    },
                    onChange = { changed ->
                        editEntry(entry.uiId, changed)
                    },
                    onRemove = { requestDelete(listOf(entry.uiId)) },
                    onSeriesDragAutoScroll = { delta ->
                        coroutineScope.launch { hostListState.scrollBy(delta) }
                    },
                )
            }
        }
    }

    LaunchedEffect(warmupExercises.size, mainExercises.size) {
        val existingIds = orderedItems().map { it.uiId }.toSet()
        val stale = selectedIds.filterNot { it in existingIds }
        stale.forEach { selectedIds.remove(it) }
        if (selectedIds.isEmpty()) multiSelectMode = false
    }

    fun confirmDeleteLabel(count: Int): String =
        if (count == 1) "¿Quieres eliminar este ejercicio?" else "¿Quieres eliminar estos ejercicios?"

    fun confirmDeleteActionLabel(count: Int): String =
        if (count == 1) "Eliminar" else "Eliminar ${count}"

    fun confirmDelete() {
        val ids = pendingDelete?.ids.orEmpty()
        deleteExercises(ids)
        pendingDelete = null
    }

    fun cancelDelete() {
        pendingDelete = null
    }

    @Composable
    fun SectionBlock(
        section: RoutineExerciseSection,
        title: String,
        accent: Color,
        onAdd: () -> Unit,
        emptyText: String,
    ) {
        Column(
            modifier = Modifier.onGloballyPositioned { coordinates ->
                sectionBounds[section] = boundsFromRoot(bounds = coordinates.boundsInRoot())
            },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RoutineSectionHeader(title = title, count = visualCount(section), accent = accent, onAdd = onAdd)
            val slots = displaySlots(section)
            if (slots.isEmpty()) {
                RoutineSectionEmpty(emptyText)
            } else {
                slots.forEach { slot ->
                    when (slot) {
                        is RoutineDisplaySlot.Exercise -> card(slot.entry, section).invoke()
                        RoutineDisplaySlot.Placeholder -> RoutineExerciseDragPlaceholder(
                            height = with(density) { (dragState?.itemHeight ?: collapsedCardHeightPx).toDp() },
                            accent = accent,
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                editorOrigin = coordinates.positionInRoot()
                editorHeight = coordinates.size.height.toFloat()
            }
            .pointerInput(multiSelectMode) {
                if (multiSelectMode) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cardHit = cardBounds.values.firstOrNull { bounds ->
                        bounds.contains(down.position) && down.position.y <= bounds.top + collapsedCardHeightPx
                    }
                    if (cardHit == null) return@awaitEachGesture

                    val startChange = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                    startDrag(cardHit.uiId, down.position)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == startChange.id } ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) break
                        val delta = change.positionChange()
                        if (delta != Offset.Zero) {
                            change.consume()
                            updateDrag(change.position.y)
                        }
                    }
                    finishDrag()
                }
            },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionBlock(
                section = RoutineExerciseSection.WARMUP,
                title = "Calentamiento",
                accent = LiftAccentViolet,
                onAdd = onAddWarmup,
                emptyText = "Puedes dejarlo vacio o agregar movilidad.",
            )
            Spacer(Modifier.height(10.dp))
            SectionBlock(
                section = RoutineExerciseSection.MAIN,
                title = "Principal",
                accent = LiftAccentOrange,
                onAdd = onAddMain,
                emptyText = "Añade aquí el trabajo central de la rutina.",
            )
        }

        val currentDrag = dragState
        val draggedEntry = currentDrag?.let { state -> orderedItems().firstOrNull { it.uiId == state.uiId } }
        if (currentDrag != null && draggedEntry != null) {
            val dragTop = currentDrag.anchor.overlayTop(currentDrag.pointerRootY, editorOrigin.y)
            RoutineExerciseTimelineCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(0, dragTop.roundToInt()) }
                    .zIndex(4f),
                exercise = exerciseById[draggedEntry.item.exerciseId],
                item = draggedEntry.item,
                accent = if (dragTarget?.section == RoutineExerciseSection.WARMUP) LiftAccentViolet else LiftAccentOrange,
                expanded = false,
                selected = false,
                isDragging = true,
                onToggle = {},
                onChange = {},
                onRemove = {},
            )
        }
    }

    pendingDelete?.let { delete ->
        RoutineDeleteConfirmDialog(
            title = confirmDeleteLabel(delete.ids.size),
            actionLabel = confirmDeleteActionLabel(delete.ids.size),
            onCancel = ::cancelDelete,
            onConfirm = ::confirmDelete,
        )
    }
}

@Composable
private fun RoutineExerciseDragPlaceholder(height: androidx.compose.ui.unit.Dp, accent: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(height),
        shape = MaterialTheme.shapes.extraLarge,
        color = accent.copy(alpha = 0.10f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    ) {
        Box(Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxWidth(0.35f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.55f)),
            )
        }
    }
}

@Composable
private fun RoutineSectionHeader(title: String, count: Int, accent: Color, onAdd: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
        Text(
            title,
            modifier = Modifier.padding(start = 14.dp),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Text(
            count.toString(),
            modifier = Modifier.padding(start = 12.dp).weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
        )
        Surface(modifier = Modifier.size(52.dp).noRippleClickable(onClick = onAdd), shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Add, contentDescription = "Anadir", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun RoutineSectionEmpty(text: String) {
    Surface(modifier = Modifier.fillMaxWidth().height(96.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(18.dp)) {
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RoutineDeleteConfirmDialog(
    title: String,
    actionLabel: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    val danger = MaterialTheme.colorScheme.error
    Dialog(onDismissRequest = onCancel) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.size(58.dp).clip(CircleShape).background(danger.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = danger, modifier = Modifier.size(30.dp))
                }
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f).height(52.dp).noRippleClickable(onClick = onCancel),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).height(52.dp).noRippleClickable(onClick = onConfirm),
                        shape = CircleShape,
                        color = danger,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(actionLabel, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineExerciseTimelineCard(
    modifier: Modifier = Modifier,
    exercise: SavedExercise?,
    item: RoutineExercise,
    accent: Color,
    expanded: Boolean,
    selected: Boolean,
    isDragging: Boolean,
    onToggle: () -> Unit,
    onChange: (RoutineExercise) -> Unit,
    onRemove: () -> Unit,
    onSeriesDragAutoScroll: (Float) -> Unit = {},
) {
    RoutineExerciseEditorCard(
        modifier = modifier.zIndex(if (isDragging) 1f else 0f),
        exercise = exercise,
        item = item,
        accent = accent,
        expanded = expanded,
        selected = selected,
        isDragging = isDragging,
        onToggle = onToggle,
        onChange = onChange,
        onRemove = onRemove,
        onSeriesDragAutoScroll = onSeriesDragAutoScroll,
    )
}

@Composable
private fun CreateRoutineBottomBar(
    reminderEnabled: Boolean,
    time: String,
    canSave: Boolean,
    isSubmitting: Boolean,
    onReminderClick: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(if (reminderEnabled) 1.55f else 1f).height(64.dp).noRippleClickable(enabled = canSave && !isSubmitting, onClick = onSave),
            shape = CircleShape,
            color = if (canSave) LiftAccentGreen else liftTintedSurface(LiftAccentGreen, darkAlpha = 0.08f),
            border = if (canSave) null else androidx.compose.foundation.BorderStroke(1.dp, LiftAccentGreen.copy(alpha = 0.24f)),
            shadowElevation = 0.dp,
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (isSubmitting) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = null, tint = if (canSave) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(26.dp))
                    Text(
                        if (isSubmitting) "Guardando…" else "Crear rutina",
                        modifier = Modifier.padding(start = 9.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (canSave) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
        Surface(
            modifier = Modifier
                .width(if (reminderEnabled) 148.dp else 68.dp)
                .height(64.dp)
                .noRippleClickable(onClick = onReminderClick),
            shape = CircleShape,
            color = if (reminderEnabled) {
                liftTintedSurface(LiftAccentViolet, darkAlpha = 0.78f)
            } else {
                liftTintedSurface(LiftAccentViolet, darkAlpha = 0.22f)
            },
            border = androidx.compose.foundation.BorderStroke(
                width = if (reminderEnabled) 2.dp else 1.dp,
                color = if (reminderEnabled) LiftAccentViolet.copy(alpha = 0.92f) else LiftAccentViolet.copy(alpha = 0.38f),
            ),
            shadowElevation = if (reminderEnabled) 8.dp else 0.dp,
        ) {
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Icon(
                        Icons.Rounded.Notifications,
                        contentDescription = "Recordatorio",
                        tint = if (reminderEnabled) Color.White else LiftAccentViolet.copy(alpha = 0.92f),
                        modifier = Modifier.size(26.dp),
                    )
                    if (reminderEnabled) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-2).dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LiftAccentGreen),
                        )
                    }
                }
                if (reminderEnabled) {
                    Text(
                        time,
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun CreateRoutineAddExerciseScreen(
    model: CreateRoutineViewModel,
    sectionArg: String?,
    onBack: () -> Unit,
    onAdded: () -> Unit,
) {
    val targetSection = sectionArg.toRoutineSectionOrMain()
    val search by model.picker.uiState.collectAsStateWithLifecycle()
    val query = search.query
    val filter = search.filter
    val loadingCatalog = search.loading
    val available = search.exercises
    val hasMoreAvailable = search.hasMore
    var openedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    val filters = listOf("Todos", "Piernas", "Pecho", "Espalda", "Core", "Movilidad", "Sin equipo")
    val draft by model.uiState.collectAsStateWithLifecycle()
    val selectedIds = draft.entries(targetSection).map { it.item.exerciseId }.toSet()

    var renderedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    if (openedExercise != null) BackHandler { openedExercise = null }
    val usesContextDock = registerContextDock(
        AppRoute.CREAR_RUTINA_ADD_EXERCISE,
        DockAction(if (selectedIds.isEmpty()) "Listo" else "Listo · ${selectedIds.size}", LiftAccentGreen,
            MaterialTheme.colorScheme.onPrimary, icon = Icons.Rounded.Check, onClick = onAdded),
        hidden = openedExercise != null,
    )

    Box(Modifier.fillMaxSize()) {
    FlowScaffold(
        title = "Añadir ejercicio",
        subtitle = "Elige uno o varios para ${sectionLabel(targetSection).lowercase(Locale.ROOT)}.",
        onBack = onBack,
        floatingContent = {
            if (!usesContextDock) Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectedIds.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 0.dp,
                    ) {
                        Text(
                            "${selectedIds.size}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Surface(
                    modifier = Modifier.size(62.dp).noRippleClickable(onClick = onAdded),
                    shape = CircleShape,
                    color = LiftAccentGreen,
                    shadowElevation = 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, contentDescription = "Listo", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
                    }
                }
            }
        },
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiftSearchBar(query, model.picker::changeQuery, "Buscar ejercicio o musculo")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        items(filters, key = { it }) { option ->
                            DecisionChip(option, filter == option) { model.picker.chooseFilter(option) }
                        }
                    }
                }
            }
        }
        item {
            Text(
                if (targetSection == RoutineExerciseSection.WARMUP) "Calentamiento" else "Principal",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
        if (loadingCatalog && available.isEmpty()) {
            item {
                Surface(modifier = Modifier.fillMaxWidth().height(120.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(18.dp)) {
                        Text("Preparando ejercicios...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            }
        } else if (available.isEmpty()) {
            item {
                Surface(modifier = Modifier.fillMaxWidth().height(120.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(18.dp)) {
                        Text("No encontramos ejercicios con ese filtro.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(available, key = { it.id }, contentType = { "exercise-picker-row" }) { exercise ->
                ExerciseAddRow(
                    exercise = exercise,
                    selected = exercise.id in selectedIds,
                    targetSection = targetSection,
                    onOpen = { renderedExercise = exercise; openedExercise = exercise },
                    onClick = {
                        model.toggleExercise(exercise, targetSection)
                    },
                )
            }
            if (hasMoreAvailable) {
                item {
                    LiftSecondaryButton(
                        text = "Mostrar más",
                        onClick = { model.picker.showMore() },
                    )
                }
            }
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
private fun ExerciseAddRow(
    exercise: SavedExercise,
    selected: Boolean,
    targetSection: RoutineExerciseSection,
    onOpen: () -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onOpen),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ExerciseThumb(exercise)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(exercise.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${exercise.mainMuscle} · ${exercise.equipment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${exercise.registerMethod} · ${if (targetSection == RoutineExerciseSection.WARMUP) "Calentamiento" else "Principal"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(modifier = Modifier.size(38.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = if (selected) liftTintedSurface(LiftAccentGreen, darkAlpha = 0.14f) else MaterialTheme.colorScheme.primary) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (selected) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = "Anadir", tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun ExerciseThumb(exercise: SavedExercise, accent: Color = LiftAccentViolet) {
    ExerciseVisual(exercise = exercise, size = 58.dp)
}

@Composable
private fun DecisionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(modifier = Modifier.height(38.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

private val weekDays = listOf("L" to "Lun", "M" to "Mar", "X" to "Mie", "J" to "Jue", "V" to "Vie", "S" to "Sab", "D" to "Dom")
private enum class DayColumnState { TRAIN, REST }
private fun defaultDayStates(): List<DayColumnState> = List(7) { DayColumnState.REST }

private fun DayColumnState.next(): DayColumnState = when (this) {
    DayColumnState.TRAIN -> DayColumnState.REST
    DayColumnState.REST -> DayColumnState.TRAIN
}

private fun sectionLabel(section: RoutineExerciseSection): String = when (section) {
    RoutineExerciseSection.WARMUP -> "Calentamiento"
    RoutineExerciseSection.MAIN -> "Principal"
}

private fun String?.toRoutineSectionOrMain(): RoutineExerciseSection =
    runCatching { RoutineExerciseSection.valueOf(orEmpty()) }.getOrDefault(RoutineExerciseSection.MAIN)
