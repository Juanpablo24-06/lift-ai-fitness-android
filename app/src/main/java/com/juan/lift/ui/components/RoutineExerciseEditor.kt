package com.juan.lift.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineRestValues
import com.juan.lift.data.RoutineSetPlan
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.TrackingMode
import com.juan.lift.data.editorSummary
import com.juan.lift.data.effectiveSetPlans
import com.juan.lift.data.fieldsForTrackingMode
import com.juan.lift.data.formatRoutineRest
import com.juan.lift.data.normalizeRoutineRestSeconds
import com.juan.lift.data.withRoutineRestSeconds
import com.juan.lift.data.withRoutineSetPlans
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.liftTintedSurface
import kotlin.math.roundToInt

@Composable
fun RoutineExerciseEditorCard(
    exercise: SavedExercise?,
    item: RoutineExercise,
    accent: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    onChange: (RoutineExercise) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    isDragging: Boolean = false,
    editable: Boolean = true,
    onLockedInteraction: () -> Unit = {},
    headerModifier: Modifier = Modifier,
    onSeriesDragAutoScroll: (Float) -> Unit = {},
) {
    val displayExercise = exercise ?: fallbackRoutineExercise(item)
    var restPickerOpen by remember(item.exerciseId) { mutableStateOf(false) }
    val dragScale by animateFloatAsState(
        targetValue = if (isDragging) 1.025f else 1f,
        label = "routine-editor-drag-scale",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = dragScale
                scaleY = dragScale
            },
        shape = RoundedCornerShape(34.dp),
        color = if (selected) {
            liftTintedSurface(accent, darkAlpha = 0.22f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = null,
        shadowElevation = if (isDragging) 12.dp else 0.dp,
    ) {
        Column {
            RoutineExerciseCardHeader(
                exercise = displayExercise,
                restSeconds = item.restSeconds,
                accent = accent,
                modifier = headerModifier.fillMaxWidth().noRippleClickable(onClick = onToggle),
                summary = if (expanded) null else item.editorSummary(exercise),
                onRestClick = { if (editable) restPickerOpen = true else onLockedInteraction() },
            )

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(110)) + expandVertically(
                    animationSpec = tween(180, easing = FastOutSlowInEasing),
                    expandFrom = Alignment.Top,
                ),
                exit = fadeOut(tween(90)) + shrinkVertically(
                    animationSpec = tween(150, easing = FastOutSlowInEasing),
                    shrinkTowards = Alignment.Top,
                ),
            ) {
                RoutineExerciseExpandedContent(
                    exercise = exercise,
                    item = item,
                    accent = accent,
                    onChange = onChange,
                    onRemove = onRemove,
                    editable = editable,
                    onLockedInteraction = onLockedInteraction,
                    onSeriesDragAutoScroll = onSeriesDragAutoScroll,
                )
            }
        }
    }

    if (restPickerOpen && editable) {
        RoutineRestPickerDialog(
            currentRestSeconds = item.restSeconds,
            onDismiss = { restPickerOpen = false },
            onConfirm = { seconds ->
                onChange(item.withRoutineRestSeconds(seconds))
                restPickerOpen = false
            },
        )
    }
}

@Composable
private fun RoutineExerciseExpandedContent(
    exercise: SavedExercise?,
    item: RoutineExercise,
    accent: Color,
    onChange: (RoutineExercise) -> Unit,
    onRemove: () -> Unit,
    editable: Boolean,
    onLockedInteraction: () -> Unit,
    onSeriesDragAutoScroll: (Float) -> Unit,
) {
    val plans = item.effectiveSetPlans()
    Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        RoutineSetPlans(
            exercise = exercise,
            item = item,
            editable = editable,
            onChange = onChange,
            onLockedInteraction = onLockedInteraction,
            onSeriesDragAutoScroll = onSeriesDragAutoScroll,
        )

        AnimatedVisibility(visible = editable, enter = fadeIn(tween(110)), exit = fadeOut(tween(90))) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Surface(
                    modifier = Modifier.height(40.dp).noRippleClickable {
                        val last = plans.lastOrNull() ?: RoutineSetPlan(restSeconds = item.restSeconds)
                        onChange(item.withRoutineSetPlans(plans + last.copy(setNumber = plans.size + 1)))
                    },
                    shape = CircleShape,
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                ) {
                    Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                        Text("Añadir serie", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth().height(46.dp).noRippleClickable(onClick = onRemove),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    shadowElevation = 0.dp,
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Text("Quitar ejercicio", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineSetPlans(
    exercise: SavedExercise?,
    item: RoutineExercise,
    editable: Boolean,
    onChange: (RoutineExercise) -> Unit,
    onLockedInteraction: () -> Unit,
    onSeriesDragAutoScroll: (Float) -> Unit,
) {
    val externalPlans = item.effectiveSetPlans()
    val entries = remember(item.exerciseId) {
        mutableStateListOf<RoutineSetEditorEntry>().apply {
            addAll(externalPlans.map { RoutineSetEditorEntry(newRoutineSetUiId(), it) })
        }
    }
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val view = LocalView.current
    val autoScrollEdgePx = with(density) { 96.dp.toPx() }
    val autoScrollStepPx = with(density) { 22.dp.toPx() }
    var rowStepPx by remember { mutableStateOf(with(density) { 50.dp.toPx() }) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var sourceIndex by remember { mutableStateOf(-1) }
    var targetIndex by remember { mutableStateOf(-1) }
    var dragOffset by remember { mutableStateOf(0f) }

    LaunchedEffect(externalPlans, draggingId) {
        if (draggingId != null) return@LaunchedEffect
        while (entries.size > externalPlans.size) entries.removeAt(entries.lastIndex)
        externalPlans.forEachIndexed { index, plan ->
            if (index < entries.size) entries[index] = entries[index].copy(plan = plan)
            else entries.add(RoutineSetEditorEntry(newRoutineSetUiId(), plan))
        }
    }

    fun commitEntries() {
        val normalized = item.withRoutineSetPlans(entries.map { it.plan })
        normalized.setPlans.forEachIndexed { index, plan ->
            entries[index] = entries[index].copy(plan = plan)
        }
        onChange(normalized)
    }

    fun finishDrag(commit: Boolean) {
        val from = sourceIndex
        val to = targetIndex
        if (commit && from in entries.indices && to in entries.indices && from != to) {
            Snapshot.withMutableSnapshot {
                val moved = entries.removeAt(from)
                entries.add(to, moved)
                draggingId = null
                sourceIndex = -1
                targetIndex = -1
                dragOffset = 0f
                commitEntries()
            }
        }
        draggingId = null
        sourceIndex = -1
        targetIndex = -1
        dragOffset = 0f
    }

    val columns = routineSeriesColumns(exercise?.trackingMode ?: TrackingMode.BODYWEIGHT_REPS)

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        RoutineSeriesTableHeader(columns = columns, editable = editable)
        entries.forEachIndexed { index, entry ->
            key(entry.uiId) {
                val isDragging = entry.uiId == draggingId
                val targetShift = when {
                    sourceIndex < targetIndex && index in (sourceIndex + 1)..targetIndex -> -rowStepPx
                    targetIndex < sourceIndex && index in targetIndex until sourceIndex -> rowStepPx
                    else -> 0f
                }
                val animatedShift by animateFloatAsState(
                    targetValue = targetShift,
                    animationSpec = if (draggingId == null) androidx.compose.animation.core.snap() else tween(120, easing = FastOutSlowInEasing),
                    label = "routine-set-reorder-shift",
                )
                val boundedDrag = if (sourceIndex in entries.indices) {
                    dragOffset.coerceIn(-sourceIndex * rowStepPx, (entries.lastIndex - sourceIndex) * rowStepPx)
                } else {
                    0f
                }
                RoutineSetPlanRow(
                    plan = entry.plan,
                    columns = columns,
                    displayNumber = when {
                        isDragging -> targetIndex + 1
                        sourceIndex < targetIndex && index in (sourceIndex + 1)..targetIndex -> index
                        targetIndex < sourceIndex && index in targetIndex until sourceIndex -> index + 2
                        else -> index + 1
                    },
                    editable = editable,
                    canRemove = entries.size > 1,
                    isDragging = isDragging,
                    dragKey = entry.uiId,
                    modifier = Modifier
                        .offset { IntOffset(0, (if (draggingId == null) 0f else if (isDragging) boundedDrag else animatedShift).roundToInt()) }
                        .zIndex(if (isDragging) 3f else 0f)
                        .onGloballyPositioned { coordinates ->
                            rowStepPx = coordinates.size.height.toFloat() + with(density) { 2.dp.toPx() }
                        },
                    onChange = { changed ->
                        val currentIndex = entries.indexOfFirst { it.uiId == entry.uiId }
                        if (currentIndex != -1) {
                            entries[currentIndex] = entries[currentIndex].copy(plan = changed)
                            commitEntries()
                        }
                    },
                    onRemove = {
                        val currentIndex = entries.indexOfFirst { it.uiId == entry.uiId }
                        if (currentIndex != -1 && entries.size > 1) {
                            entries.removeAt(currentIndex)
                            commitEntries()
                        }
                    },
                    onLockedInteraction = onLockedInteraction,
                    onDragStart = {
                        focusManager.clearFocus()
                        sourceIndex = entries.indexOfFirst { it.uiId == entry.uiId }
                        targetIndex = sourceIndex
                        draggingId = entry.uiId
                        dragOffset = 0f
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDragCancel = { finishDrag(commit = false) },
                    onDragEnd = { finishDrag(commit = true) },
                    onDrag = { deltaY, pointerY ->
                        dragOffset += deltaY
                        if (sourceIndex in entries.indices) {
                            targetIndex = (sourceIndex + (dragOffset / rowStepPx).roundToInt())
                                .coerceIn(0, entries.lastIndex)
                        }
                        val scrollDelta = when {
                            pointerY < autoScrollEdgePx -> -autoScrollStepPx
                            pointerY > view.height - autoScrollEdgePx -> autoScrollStepPx
                            else -> 0f
                        }
                        if (scrollDelta != 0f) onSeriesDragAutoScroll(scrollDelta)
                    },
                )
            }
        }
    }
}

private data class RoutineSetEditorEntry(
    val uiId: String,
    val plan: RoutineSetPlan,
)

private var routineSetUiSequence = 0L

private fun newRoutineSetUiId(): String = "routine_set_${routineSetUiSequence++}"

@Composable
private fun RoutineSeriesTableHeader(
    columns: List<RoutineSeriesColumn>,
    editable: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .padding(start = RoutineSeriesHorizontalPadding, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        RoutineSeriesHeaderCell("SERIE", Modifier.width(36.dp), TextAlign.Center)
        columns.forEach { column ->
            RoutineSeriesHeaderCell(column.label, Modifier.weight(1f), TextAlign.Center)
        }
        if (editable) Spacer(Modifier.width(70.dp))
    }
}

private enum class RoutineSeriesField {
    WEIGHT,
    ASSISTANCE,
    REPS,
    TIME,
    DISTANCE,
}

private data class RoutineSeriesColumn(
    val field: RoutineSeriesField,
    val label: String,
)

private fun routineSeriesColumns(mode: TrackingMode): List<RoutineSeriesColumn> {
    val fields = fieldsForTrackingMode(mode)
    return buildList {
        if (fields.weight) add(
            RoutineSeriesColumn(
                field = RoutineSeriesField.WEIGHT,
                label = if (mode == TrackingMode.BODYWEIGHT_ADDED_WEIGHT) "PESO AÑAD." else "PESO",
            ),
        )
        if (fields.assistance) add(RoutineSeriesColumn(RoutineSeriesField.ASSISTANCE, "ASIST."))
        if (fields.repetitions) add(RoutineSeriesColumn(RoutineSeriesField.REPS, "REPS"))
        if (fields.duration) add(RoutineSeriesColumn(RoutineSeriesField.TIME, "TIEMPO"))
        if (fields.distance) add(RoutineSeriesColumn(RoutineSeriesField.DISTANCE, "DIST. (m)"))
    }
}

@Composable
private fun RoutineSeriesHeaderCell(label: String, modifier: Modifier, align: TextAlign) {
    Text(
        text = label,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
        textAlign = align,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun RoutineSetPlanRow(
    plan: RoutineSetPlan,
    columns: List<RoutineSeriesColumn>,
    displayNumber: Int,
    editable: Boolean,
    canRemove: Boolean,
    isDragging: Boolean,
    dragKey: String,
    modifier: Modifier,
    onChange: (RoutineSetPlan) -> Unit,
    onRemove: () -> Unit,
    onLockedInteraction: () -> Unit,
    onDragStart: () -> Unit,
    onDragCancel: () -> Unit,
    onDragEnd: () -> Unit,
    onDrag: (deltaY: Float, pointerYInWindow: Float) -> Unit,
) {
    var handleTopInWindow by remember(dragKey) { mutableStateOf(0f) }
    val latestDragStart by rememberUpdatedState(onDragStart)
    val latestDragEnd by rememberUpdatedState(onDragEnd)
    val latestDragCancel by rememberUpdatedState(onDragCancel)
    val latestDrag by rememberUpdatedState(onDrag)
    Surface(
        modifier = modifier.fillMaxWidth().graphicsLayer {
            scaleX = if (isDragging) 1.015f else 1f
            scaleY = if (isDragging) 1.015f else 1f
        },
        shape = RoundedCornerShape(17.dp),
        color = if (isDragging) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
        border = null,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(start = RoutineSeriesHorizontalPadding, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = displayNumber.toString(),
                modifier = Modifier.width(36.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            columns.forEach { column ->
                val cellModifier = Modifier.weight(1f)
                val value = routineSeriesValue(plan, column.field)
                if (editable) {
                    RoutineSeriesInput(
                        label = "${column.label} de la serie $displayNumber",
                        value = value,
                        duration = column.field == RoutineSeriesField.TIME,
                        keyboardType = if (column.field == RoutineSeriesField.TIME) KeyboardType.Number else {
                            if (column.field == RoutineSeriesField.REPS) KeyboardType.Number else KeyboardType.Decimal
                        },
                        modifier = cellModifier,
                        onValueChange = { raw ->
                            onChange(plan.withSeriesFieldValue(column.field, raw))
                        },
                    )
                } else {
                    RoutineReadOnlyCell(
                        label = "${column.label} de la serie $displayNumber",
                        value = if (column.field == RoutineSeriesField.TIME) formatRoutineDuration(plan.durationSeconds) else value,
                        modifier = cellModifier,
                        onClick = onLockedInteraction,
                    )
                }
            }
            if (editable) {
                Row(
                    modifier = Modifier.width(70.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (canRemove) RoutineSetIconButton(Icons.Rounded.Delete, "Quitar serie $displayNumber", onRemove)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .onGloballyPositioned { handleTopInWindow = it.positionInWindow().y }
                            .pointerInput(dragKey) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { latestDragStart() },
                                    onDragCancel = { latestDragCancel() },
                                    onDragEnd = { latestDragEnd() },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        latestDrag(amount.y, handleTopInWindow + change.position.y)
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.DragHandle,
                            contentDescription = "Mantén presionado para reordenar la serie $displayNumber",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun routineSeriesValue(plan: RoutineSetPlan, field: RoutineSeriesField): String = when (field) {
    RoutineSeriesField.WEIGHT,
    RoutineSeriesField.ASSISTANCE,
    -> plan.weightText.filterDecimal()
    RoutineSeriesField.REPS -> plan.reps.ifBlank { "12" }
    RoutineSeriesField.TIME -> plan.durationSeconds.toString()
    RoutineSeriesField.DISTANCE -> plan.distanceText.filterDecimal()
}

private fun RoutineSetPlan.withSeriesFieldValue(field: RoutineSeriesField, rawValue: String): RoutineSetPlan = when (field) {
    RoutineSeriesField.WEIGHT,
    RoutineSeriesField.ASSISTANCE,
    -> copy(weightText = rawValue.filterDecimal().take(8))
    RoutineSeriesField.REPS -> copy(reps = rawValue.filter(Char::isDigit).take(4))
    RoutineSeriesField.TIME -> copy(
        durationSeconds = rawValue.filter(Char::isDigit).take(5).toIntOrNull()?.coerceAtLeast(5) ?: durationSeconds,
    )
    RoutineSeriesField.DISTANCE -> copy(distanceText = rawValue.filterDecimal().take(8))
}

private fun formatRoutineDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}

@Composable
private fun RoutineSeriesInput(
    label: String,
    value: String,
    duration: Boolean,
    keyboardType: KeyboardType,
    modifier: Modifier,
    onValueChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val requester = remember { FocusRequester() }
    var editing by remember { mutableStateOf(false) }
    var acquiredFocus by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(TextFieldValue()) }
    LaunchedEffect(editing) { if (editing) requester.requestFocus() }
    Box(modifier.height(44.dp).semantics { contentDescription = label }
        .noRippleClickable {
            if (!editing) {
                draft = TextFieldValue(value, TextRange(0, value.length))
                editing = true
            }
        }, contentAlignment = Alignment.Center) {
        if (editing) {
            BasicTextField(
                value = draft,
                onValueChange = {
                    draft = normalizeNumberInput(
                        it, decimal = keyboardType == KeyboardType.Decimal,
                        maxLength = if (duration) 5 else if (keyboardType == KeyboardType.Number) 4 else 8)
                    onValueChange(draft.text)
                },
                modifier = Modifier.fillMaxWidth().focusRequester(requester).onFocusChanged {
                    if (!it.isFocused && acquiredFocus) editing = false
                    acquiredFocus = it.isFocused
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            )
        } else {
            Text(if (duration) formatRoutineDuration(value.toIntOrNull() ?: 0) else value.ifBlank { "—" },
                style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun RoutineReadOnlyCell(
    label: String,
    value: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .semantics { contentDescription = label }
            .noRippleClickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = null,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)) {
            Text(
                text = value.ifBlank { "—" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RoutineSetIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.size(38.dp).clip(CircleShape).noRippleClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

/**
 * Shared rest selector used by routine editing and active sessions.
 *
 * The values intentionally come from [RoutineRestValues] so the established 5-second
 * step and 5..300 second range remain identical wherever the selector is opened.
 */
@Composable
fun RoutineRestPickerDialog(
    currentRestSeconds: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var pending by remember(currentRestSeconds) { mutableStateOf(normalizeRoutineRestSeconds(currentRestSeconds)) }
    val wheelState = rememberVerticalWheelPickerState(pending)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Descanso entre series", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Desliza y confirma el tiempo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                VerticalWheelPicker(
                    values = RoutineRestValues,
                    selectedValue = pending,
                    onValueChange = { pending = it },
                    formatter = ::formatRoutineRest,
                    cyclic = false,
                    state = wheelState,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f).height(52.dp).noRippleClickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Cancelar", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1.35f).height(52.dp).noRippleClickable { onConfirm(wheelState.currentValue()) },
                        shape = CircleShape,
                        color = LiftAccentGreen,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Listo", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun fallbackRoutineExercise(item: RoutineExercise): SavedExercise = SavedExercise(
    id = item.exerciseId,
    name = "Ejercicio",
    type = "Fuerza",
    mainMuscle = "General",
    equipment = "Sin equipo",
    registerMethod = "Registro",
    restSeconds = item.restSeconds,
)

private fun String.filterDecimal(): String {
    var dotSeen = false
    return buildString {
        this@filterDecimal.forEach { char ->
            when {
                char.isDigit() -> append(char)
                (char == '.' || char == ',') && !dotSeen -> {
                    append('.')
                    dotSeen = true
                }
            }
        }
    }
}
