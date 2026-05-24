package com.juan.lift.ui.screens.routines

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftValidators
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineExerciseSection
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.TrackingMode
import com.juan.lift.data.effectiveSetPlans
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.data.toIsoDateOrNull
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun RoutineDetailScreen(
    state: LiftAppState,
    routineId: String?,
    onBack: () -> Unit,
    onSave: (SavedRoutine) -> Unit,
    onDelete: (String) -> Unit,
    onStart: () -> Unit,
) {
    val original = state.routines.firstOrNull { it.id == routineId }
    var routine by remember(original) { mutableStateOf(original) }
    var confirmDelete by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var dateTarget by remember { mutableStateOf<DetailDateTarget?>(null) }
    var calendarMonth by remember { mutableStateOf(YearMonth.now()) }
    val exerciseCatalog = remember(state.customExercises) { exerciseCatalogSnapshot(state.customExercises) }
    val exerciseRows = remember(routine?.exercises, exerciseCatalog) {
        routine?.exercises
            ?.withIndex()
            ?.map { indexed ->
                val item = indexed.value
                val exercise = exerciseCatalog.find(item.exerciseId)
                val plans = item.effectiveSetPlans()
                RoutineDetailExerciseRow(
                    index = indexed.index,
                    item = item,
                    section = item.section,
                    exercise = exercise,
                    setDetails = plans.map { plan -> "Serie ${plan.setNumber}: ${plan.detailFor(exercise?.trackingMode ?: TrackingMode.REPS)}" },
                    setCount = plans.size,
                )
            }
            .orEmpty()
            .groupBy { it.section }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Text("Detalle de rutina", Modifier.padding(start = 12.dp), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
        if (routine == null) {
            item { Text("No encontramos esta rutina.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            val current = routine!!
            item {
                LiftCard {
                    OutlinedTextField(current.name, { routine = current.copy(name = it) }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(12.dp))
                    Text("${current.durationMinutes} min estimados desde ejercicios", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    RoutineDaysEditor(trainingDays = current.trainingDays) { days ->
                        routine = current.copy(trainingDays = days, daysPerWeek = days.size)
                    }
                    Spacer(Modifier.height(12.dp))
                    RoutineScheduleEditor(
                        startDate = current.startDate,
                        endDate = current.endDate,
                        activeTarget = dateTarget,
                        onPickStart = { dateTarget = DetailDateTarget.START },
                        onPickEnd = { dateTarget = DetailDateTarget.END },
                    )
                    AnimatedVisibility(visible = dateTarget != null) {
                        DetailCalendarPicker(
                            month = calendarMonth,
                            startDate = current.startDate.toIsoDateOrNull(),
                            endDate = current.endDate.toIsoDateOrNull(),
                            target = dateTarget ?: DetailDateTarget.START,
                            onMonthChange = { calendarMonth = it },
                            onClearEnd = {
                                routine = current.copy(endDate = "")
                                dateTarget = null
                            },
                            onDateSelected = { date ->
                                when (dateTarget) {
                                    DetailDateTarget.START -> {
                                        if (current.startDate.toIsoDateOrNull() == date) {
                                            routine = current.copy(startDate = "", endDate = "")
                                            dateTarget = null
                                        } else {
                                            val end = current.endDate.toIsoDateOrNull()
                                            routine = current.copy(
                                                startDate = date.toString(),
                                                endDate = current.endDate.takeUnless { end?.isBefore(date) == true }.orEmpty(),
                                            )
                                            dateTarget = DetailDateTarget.END
                                            calendarMonth = YearMonth.from(date)
                                        }
                                    }
                                    DetailDateTarget.END -> {
                                        val start = current.startDate.toIsoDateOrNull()
                                        routine = if (current.endDate.toIsoDateOrNull() == date) {
                                            current.copy(endDate = "")
                                        } else if (start != null && date.isBefore(start)) {
                                            current.copy(startDate = date.toString(), endDate = "")
                                        } else {
                                            current.copy(endDate = date.toString())
                                        }
                                        dateTarget = null
                                    }
                                    null -> Unit
                                }
                            },
                        )
                    }
                    if (error.isNotBlank()) {
                        Text(error, modifier = Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(14.dp))
                    LiftPrimaryButton("Guardar cambios", onClick = {
                        val currentError = routine?.let(LiftValidators::validateRoutine)
                        if (currentError == null) {
                            routine?.let(onSave)
                            error = ""
                        } else {
                            error = currentError
                        }
                    })
                    LiftSecondaryButton("Comenzar entrenamiento", onClick = onStart)
                    LiftSecondaryButton(if (confirmDelete) "Tocar otra vez para eliminar" else "Eliminar rutina", onClick = {
                        if (confirmDelete) {
                            onDelete(current.id)
                            onBack()
                        } else confirmDelete = true
                    })
                }
            }
            item {
                LiftCard {
                    listOf(RoutineExerciseSection.WARMUP to "Calentamiento", RoutineExerciseSection.MAIN to "Principal").forEach { (section, title) ->
                        val sectionItems = exerciseRows[section].orEmpty()
                        if (sectionItems.isNotEmpty()) {
                            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            sectionItems.forEachIndexed { sectionIndex, row ->
                                val index = row.index
                                val item = row.item
                                if (sectionIndex > 0) Spacer(Modifier.height(10.dp))
                                EditableRoutineExerciseRow(
                                    name = row.exercise?.name ?: "Ejercicio",
                                    subtitle = "${row.exercise?.type ?: "Registro"} · ${row.setCount} series · descanso ${formatRest(item.restSeconds)}",
                                    setDetails = row.setDetails,
                                    restSeconds = item.restSeconds,
                                    canMoveUp = sectionIndex > 0,
                                    canMoveDown = sectionIndex < sectionItems.lastIndex,
                                    onMoveUp = {
                                        routine = current.copy(exercises = current.exercises.moveExercise(index, sectionItems[sectionIndex - 1].index))
                                    },
                                    onMoveDown = {
                                        routine = current.copy(exercises = current.exercises.moveExercise(index, sectionItems[sectionIndex + 1].index))
                                    },
                                    onRestChange = { rest ->
                                        routine = current.copy(exercises = current.exercises.mapIndexed { i, existing ->
                                            if (i == index) existing.copy(
                                                restSeconds = rest,
                                                setPlans = existing.effectiveSetPlans().map { it.copy(restSeconds = rest) },
                                            ) else existing
                                        })
                                    },
                                    onRemove = {
                                        routine = current.copy(exercises = current.exercises.filterIndexed { i, _ -> i != index })
                                    },
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }
            }
        }
    }
}

private data class RoutineDetailExerciseRow(
    val index: Int,
    val item: RoutineExercise,
    val section: RoutineExerciseSection,
    val exercise: SavedExercise?,
    val setDetails: List<String>,
    val setCount: Int,
)

@Composable
private fun RoutineDaysEditor(trainingDays: Set<Int>, onChange: (Set<Int>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Días de entreno", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("L", "M", "X", "J", "V", "S", "D").forEachIndexed { index, label ->
                val day = index + 1
                val selected = day in trainingDays
                Surface(
                    modifier = Modifier.weight(1f).height(40.dp).noRippleClickable {
                        onChange(if (selected) trainingDays - day else trainingDays + day)
                    },
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditableRoutineExerciseRow(
    name: String,
    subtitle: String,
    setDetails: List<String>,
    restSeconds: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRestChange: (Int) -> Unit,
    onRemove: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(20.dp))
                }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir", tint = if (canMoveUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar", tint = if (canMoveDown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                }
            }
            setDetails.take(4).forEach { detail ->
                Text(detail, modifier = Modifier.padding(start = 50.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                LiftSecondaryButton("-5s", { onRestChange((restSeconds - 5).coerceAtLeast(0)) }, Modifier.weight(1f))
                LiftSecondaryButton("+5s", { onRestChange((restSeconds + 5).coerceAtMost(600)) }, Modifier.weight(1f))
                LiftSecondaryButton("Quitar", onRemove, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RoutineScheduleEditor(
    startDate: String,
    endDate: String,
    activeTarget: DetailDateTarget?,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Programacion", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailDateBox("Inicio", startDate.ifBlank { "Sin fecha" }, activeTarget == DetailDateTarget.START, Modifier.weight(1f), onPickStart)
            DetailDateBox("Fin", endDate.ifBlank { "Opcional" }, activeTarget == DetailDateTarget.END, Modifier.weight(1f), onPickEnd)
        }
    }
}

@Composable
private fun DetailDateBox(label: String, value: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(70.dp).noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (selected) liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Column(Modifier.padding(start = 8.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DetailCalendarPicker(
    month: YearMonth,
    startDate: LocalDate?,
    endDate: LocalDate?,
    target: DetailDateTarget,
    onMonthChange: (YearMonth) -> Unit,
    onClearEnd: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onMonthChange(month.minusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Mes anterior")
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        month.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es")).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(month.year.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onMonthChange(month.plusMonths(1)) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Mes siguiente")
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("L", "M", "X", "J", "V", "S", "D").forEach {
                    Text(it, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
            val firstGridDate = month.atDay(1).minusDays((month.atDay(1).dayOfWeek.value - 1).toLong())
            repeat(6) { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(7) { dayIndex ->
                        val date = firstGridDate.plusDays((week * 7 + dayIndex).toLong())
                        DetailCalendarDay(
                            date = date,
                            inCurrentMonth = date.month == month.month,
                            selected = date == startDate || date == endDate,
                            inRange = startDate != null && endDate != null && !date.isBefore(startDate) && !date.isAfter(endDate),
                            onClick = { onDateSelected(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (target == DetailDateTarget.START) "Elige el inicio; despues puedes elegir fin." else "Puedes dejar la rutina sin fecha final.",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (target == DetailDateTarget.END) LiftSecondaryButton("Sin fin", onClearEnd)
            }
        }
    }
}

@Composable
private fun DetailCalendarDay(date: LocalDate, inCurrentMonth: Boolean, selected: Boolean, inRange: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val color = when {
        selected -> MaterialTheme.colorScheme.primary
        inRange -> liftTintedSurface(LiftAccentGreen, darkAlpha = 0.16f)
        else -> MaterialTheme.colorScheme.surface
    }
    Surface(modifier = modifier.height(40.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = color, shadowElevation = 0.dp) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                date.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    selected -> MaterialTheme.colorScheme.onPrimary
                    inCurrentMonth -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                },
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}

private enum class DetailDateTarget { START, END }

private fun com.juan.lift.data.RoutineSetPlan.detailFor(mode: TrackingMode): String = when (mode) {
    TrackingMode.TIME -> "${durationSeconds}s${weightText.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}"
    TrackingMode.RESISTANCE -> "${reps.ifBlank { "-" }} reps${weightText.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}"
    TrackingMode.WEIGHT_REPS -> "${reps.ifBlank { "-" }} reps${weightText.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}"
    TrackingMode.REPS -> "${reps.ifBlank { "-" }} reps${weightText.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}"
}

private fun formatRest(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return when {
        safe < 60 -> "${safe}s"
        safe % 60 == 0 -> "${safe / 60} min"
        else -> "${safe / 60}m ${safe % 60}s"
    }
}

private fun <T> List<T>.moveExercise(from: Int, to: Int): List<T> {
    if (from !in indices || to !in indices || from == to) return this
    return toMutableList().apply {
        val item = removeAt(from)
        add(to, item)
    }
}
