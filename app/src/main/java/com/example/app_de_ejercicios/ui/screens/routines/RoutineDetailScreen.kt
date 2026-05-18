package com.example.app_de_ejercicios.ui.screens.routines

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
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosValidators
import com.example.app_de_ejercicios.data.RoutineExerciseSection
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.data.TrackingMode
import com.example.app_de_ejercicios.data.effectiveSetPlans
import com.example.app_de_ejercicios.data.toIsoDateOrNull
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun RoutineDetailScreen(
    state: EthosAppState,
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
    val exercises = BaseExercises.all + state.customExercises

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
                EthosCard {
                    OutlinedTextField(current.name, { routine = current.copy(name = it) }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(12.dp))
                    Text("${current.durationMinutes} min estimados desde ejercicios", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    EthosPrimaryButton("Guardar cambios", onClick = {
                        val currentError = routine?.let(EthosValidators::validateRoutine)
                        if (currentError == null) {
                            routine?.let(onSave)
                            error = ""
                        } else {
                            error = currentError
                        }
                    })
                    EthosSecondaryButton("Comenzar entrenamiento", onClick = onStart)
                    EthosSecondaryButton(if (confirmDelete) "Tocar otra vez para eliminar" else "Eliminar rutina", onClick = {
                        if (confirmDelete) {
                            onDelete(current.id)
                            onBack()
                        } else confirmDelete = true
                    })
                }
            }
            item {
                EthosCard {
                    listOf(RoutineExerciseSection.WARMUP to "Calentamiento", RoutineExerciseSection.MAIN to "Principal").forEach { (section, title) ->
                        val sectionItems = current.exercises.filter { it.section == section }
                        if (sectionItems.isNotEmpty()) {
                            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            sectionItems.forEachIndexed { index, item ->
                                val exercise = exercises.firstOrNull { it.id == item.exerciseId }
                                if (index > 0) Spacer(Modifier.height(12.dp))
                                if (exercise != null) {
                                    EthosExerciseRow(
                                        ethosIllustrationRes(exercise.illustration),
                                        exercise.name,
                                        "${exercise.type} · ${exercise.mainMuscle} · ${item.effectiveSetPlans().size} series · descanso ${formatRest(item.restSeconds)}",
                                    )
                                    item.effectiveSetPlans().forEach { plan ->
                                        Text(
                                            "Serie ${plan.setNumber}: ${plan.detailFor(exercise.trackingMode)}",
                                            modifier = Modifier.padding(start = 62.dp, top = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }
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
        color = if (selected) ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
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
                if (target == DetailDateTarget.END) EthosSecondaryButton("Sin fin", onClearEnd)
            }
        }
    }
}

@Composable
private fun DetailCalendarDay(date: LocalDate, inCurrentMonth: Boolean, selected: Boolean, inRange: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val color = when {
        selected -> MaterialTheme.colorScheme.primary
        inRange -> ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.16f)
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

private fun com.example.app_de_ejercicios.data.RoutineSetPlan.detailFor(mode: TrackingMode): String = when (mode) {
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
