package com.juan.lift.ui.screens.flows

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.data.BaseExercises
import com.juan.lift.data.LiftStateCodec
import com.juan.lift.data.LiftValidators
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineExerciseSection
import com.juan.lift.data.RoutineSetPlan
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.TrackingMode
import com.juan.lift.data.buildRoutineExercise
import com.juan.lift.data.effectiveSetPlans
import com.juan.lift.data.estimateRoutineDurationMinutes
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.LiftSearchBar
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.liftIllustrationRes
import com.juan.lift.ui.components.hasLiftIllustration
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftBlueSurface
import com.juan.lift.ui.theme.liftTintedSurface
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private object RoutineDraft {
    var name = ""
    var dayStates = defaultDayStates()
    var trainingDays = setOf(1, 3, 5)
    var suggestedTime = "07:30"
    var startDate = ""
    var endDate = ""
    var warmupExercises: List<RoutineExercise> = emptyList()
    var mainExercises: List<RoutineExercise> = emptyList()

    fun addExercise(exercise: SavedExercise, section: RoutineExerciseSection) {
        val item = buildRoutineExercise(exercise, section)
        if (section == RoutineExerciseSection.WARMUP) {
            if (warmupExercises.none { it.exerciseId == item.exerciseId }) warmupExercises = warmupExercises + item
        } else {
            if (mainExercises.none { it.exerciseId == item.exerciseId }) mainExercises = mainExercises + item
        }
    }

    fun toggleExercise(exercise: SavedExercise, section: RoutineExerciseSection): Boolean {
        val current = if (section == RoutineExerciseSection.WARMUP) warmupExercises else mainExercises
        val exists = current.any { it.exerciseId == exercise.id }
        val next = if (exists) current.filterNot { it.exerciseId == exercise.id } else current + buildRoutineExercise(exercise, section)
        if (section == RoutineExerciseSection.WARMUP) {
            warmupExercises = next
        } else {
            mainExercises = next
        }
        return !exists
    }

    fun reset() {
        name = ""
        dayStates = defaultDayStates()
        trainingDays = setOf(1, 3, 5)
        suggestedTime = "07:30"
        startDate = ""
        endDate = ""
        warmupExercises = emptyList()
        mainExercises = emptyList()
    }
}

@Composable
private fun FlowScaffold(
    title: String,
    subtitle: String,
    section: CreateRoutineSection,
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
            item { SectionTrail(current = section) }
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
fun CreateRoutineStep1Screen(onBack: () -> Unit, onNext: () -> Unit) {
    var name by remember { mutableStateOf(RoutineDraft.name) }
    val states = remember { mutableStateListOf<DayColumnState>().apply { addAll(RoutineDraft.dayStates) } }
    var time by remember { mutableStateOf(RoutineDraft.suggestedTime) }
    var startDate by remember { mutableStateOf(RoutineDraft.startDate) }
    var endDate by remember { mutableStateOf(RoutineDraft.endDate) }
    var pickerTarget by remember { mutableStateOf<DateTarget?>(null) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var error by remember { mutableStateOf("") }

    fun saveDraft() {
        val trainingDays = states.mapIndexedNotNull { index, state ->
            if (state == DayColumnState.TRAIN) index + 1 else null
        }.toSet()
        RoutineDraft.name = name.trim()
        RoutineDraft.dayStates = states.toList()
        RoutineDraft.trainingDays = trainingDays
        RoutineDraft.suggestedTime = time
        RoutineDraft.startDate = startDate
        RoutineDraft.endDate = endDate
    }

    FlowScaffold("Semana", "Nombre, dias, fechas y hora preferida.", CreateRoutineSection.WEEK, {
        saveDraft()
        onBack()
    }) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Rutina", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    SmallTextField("Nombre", name, Modifier.fillMaxWidth()) {
                        name = it.take(34)
                        error = ""
                    }
                }
            }
        }
        item {
            WeekSelector(states = states, onChange = { index ->
                states[index] = states[index].next()
                error = ""
            })
        }
        item {
            ScheduleRangeCard(
                startDate = startDate,
                endDate = endDate,
                activeTarget = pickerTarget,
                onPickStart = { pickerTarget = DateTarget.START },
                onPickEnd = { pickerTarget = DateTarget.END },
            )
        }
        item {
            AnimatedVisibility(visible = pickerTarget != null) {
                CalendarRangePicker(
                    month = month,
                    startDate = startDate.toIsoDateOrNull(),
                    endDate = endDate.toIsoDateOrNull(),
                    target = pickerTarget ?: DateTarget.START,
                    onMonthChange = { month = it },
                    onClearEnd = {
                        endDate = ""
                        pickerTarget = null
                    },
                    onDateSelected = { date ->
                        when (pickerTarget) {
                            DateTarget.START -> {
                                if (startDate.toIsoDateOrNull() == date) {
                                    startDate = ""
                                    endDate = ""
                                    pickerTarget = null
                                } else {
                                    startDate = date.toString()
                                    if (endDate.toIsoDateOrNull()?.isBefore(date) == true) endDate = ""
                                    pickerTarget = DateTarget.END
                                    month = YearMonth.from(date)
                                }
                            }
                            DateTarget.END -> {
                                val start = startDate.toIsoDateOrNull()
                                if (endDate.toIsoDateOrNull() == date) {
                                    endDate = ""
                                    pickerTarget = null
                                } else if (start != null && date.isBefore(start)) {
                                    startDate = date.toString()
                                    endDate = ""
                                    pickerTarget = DateTarget.END
                                } else {
                                    endDate = date.toString()
                                    pickerTarget = null
                                }
                            }
                            null -> Unit
                        }
                    },
                )
            }
        }
        item {
            TimeWheelCard(value = time, onChange = { time = it })
        }
        if (error.isNotBlank()) {
            item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        item {
            LiftPrimaryButton("Continuar", {
                val trainingDays = states.mapIndexedNotNull { index, state ->
                    if (state == DayColumnState.TRAIN) index + 1 else null
                }.toSet()
                when {
                    name.isBlank() -> error = "Escribe un nombre para la rutina."
                    trainingDays.isEmpty() -> error = "Elige al menos un dia de entrenamiento."
                    else -> {
                        saveDraft()
                        onNext()
                    }
                }
            }, icon = Icons.AutoMirrored.Rounded.ArrowForward)
        }
    }
}

@Composable
fun CreateRoutineStep2Screen(
    exercises: List<SavedExercise>,
    onBack: () -> Unit,
    onAddExercise: (RoutineExerciseSection) -> Unit,
    onSave: (SavedRoutine) -> Unit,
) {
    val warmupAdded = remember { mutableStateListOf<RoutineExercise>().apply { addAll(RoutineDraft.warmupExercises) } }
    val mainAdded = remember { mutableStateListOf<RoutineExercise>().apply { addAll(RoutineDraft.mainExercises) } }
    var error by remember { mutableStateOf("") }
    val allExercises = remember(exercises) { (BaseExercises.all + exercises).distinctBy { it.id } }

    fun saveDraft() {
        RoutineDraft.warmupExercises = warmupAdded.toList()
        RoutineDraft.mainExercises = mainAdded.toList()
    }

    FlowScaffold("Ejercicios", "Arma la plantilla que vas a entrenar.", CreateRoutineSection.EXERCISES, {
        saveDraft()
        onBack()
    }) {
        item {
            RoutineExerciseSectionCard(
                title = "Calentamiento",
                emptyText = "Sin calentamiento. Puedes dejarlo asi.",
                accent = LiftAccentOrange,
                exercises = warmupAdded,
                allExercises = allExercises,
                onAdd = {
                    saveDraft()
                    onAddExercise(RoutineExerciseSection.WARMUP)
                },
                onUpdate = { index, item -> warmupAdded[index] = item.copy(section = RoutineExerciseSection.WARMUP) },
                onRemove = { index -> warmupAdded.removeAt(index) },
                onMoveUp = { index -> warmupAdded.moveItem(index, index - 1) },
                onMoveDown = { index -> warmupAdded.moveItem(index, index + 1) },
            )
        }
        item {
            RoutineExerciseSectionCard(
                title = "Principal",
                emptyText = "Aun no hay ejercicios principales.",
                accent = MaterialTheme.colorScheme.primary,
                exercises = mainAdded,
                allExercises = allExercises,
                onAdd = {
                    saveDraft()
                    onAddExercise(RoutineExerciseSection.MAIN)
                },
                onUpdate = { index, item ->
                    mainAdded[index] = item.copy(section = RoutineExerciseSection.MAIN)
                    error = ""
                },
                onRemove = { index -> mainAdded.removeAt(index) },
                onMoveUp = { index -> mainAdded.moveItem(index, index - 1) },
                onMoveDown = { index -> mainAdded.moveItem(index, index + 1) },
            )
        }
        if (error.isNotBlank()) {
            item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        item {
            FlowButtons(
                backText = "Atras",
                onBack = {
                    saveDraft()
                    onBack()
                },
                nextText = "Guardar rutina",
                nextVisible = mainAdded.isNotEmpty(),
            ) {
                saveDraft()
                val draftRoutine = SavedRoutine(
                    id = LiftStateCodec.newId("routine"),
                    name = RoutineDraft.name.ifBlank { "Mi rutina" },
                    objective = "",
                    level = "",
                    daysPerWeek = RoutineDraft.trainingDays.size,
                    durationMinutes = 0,
                    trainingDays = RoutineDraft.trainingDays,
                    suggestedTime = RoutineDraft.suggestedTime,
                    exercises = warmupAdded.toList() + mainAdded.toList(),
                    restSeconds = mainAdded.firstOrNull()?.restSeconds ?: warmupAdded.firstOrNull()?.restSeconds ?: 60,
                    startDate = RoutineDraft.startDate,
                    endDate = RoutineDraft.endDate,
                )
                val routine = draftRoutine.copy(durationMinutes = estimateRoutineDurationMinutes(draftRoutine, allExercises))
                val validation = LiftValidators.validateRoutine(routine)
                if (validation == null) {
                    onSave(routine)
                    RoutineDraft.reset()
                } else {
                    error = validation
                }
            }
        }
    }
}

@Composable
fun CreateRoutineAddExerciseScreen(
    exercises: List<SavedExercise>,
    sectionArg: String?,
    onBack: () -> Unit,
    onAdded: () -> Unit,
) {
    val targetSection = sectionArg.toRoutineSectionOrMain()
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todos") }
    val allExercises = remember(exercises) { (BaseExercises.all + exercises).distinctBy { it.id } }
    val filters = listOf("Todos", "Piernas", "Pecho", "Espalda", "Core", "Movilidad", "Sin equipo")
    val selectedIds = remember(targetSection) {
        mutableStateListOf<String>().apply {
            addAll((if (targetSection == RoutineExerciseSection.WARMUP) RoutineDraft.warmupExercises else RoutineDraft.mainExercises)
            .map { it.exerciseId }
            .distinct())
        }
    }
    val available = remember(query, filter, allExercises) {
        allExercises
            .filter { exercise ->
                val matchesQuery = query.isBlank() ||
                    exercise.name.contains(query, ignoreCase = true) ||
                    exercise.mainMuscle.contains(query, ignoreCase = true) ||
                    exercise.secondaryMuscles.contains(query, ignoreCase = true) ||
                    exercise.description.contains(query, ignoreCase = true)
                val matchesFilter = when (filter) {
                    "Todos" -> true
                    "Sin equipo" -> exercise.equipment.equals("Sin equipo", ignoreCase = true)
                    else -> exercise.mainMuscle.contains(filter, ignoreCase = true) || exercise.type.equals(filter, ignoreCase = true)
                }
                matchesQuery && matchesFilter
            }
            .take(40)
    }

    FlowScaffold(
        title = "Añadir ejercicio",
        subtitle = "Elige uno o varios para ${sectionLabel(targetSection).lowercase(Locale.ROOT)}.",
        section = CreateRoutineSection.EXERCISES,
        onBack = onBack,
        floatingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                    LiftSearchBar(query, { query = it }, "Buscar ejercicio o musculo")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        items(filters) { option ->
                            DecisionChip(option, filter == option) { filter = option }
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
        if (available.isEmpty()) {
            item {
                Surface(modifier = Modifier.fillMaxWidth().height(120.dp), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(18.dp)) {
                        Text("No encontramos ejercicios con ese filtro.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(available.size) { index ->
                val exercise = available[index]
                ExerciseAddRow(
                    exercise = exercise,
                    selected = exercise.id in selectedIds,
                    targetSection = targetSection,
                    onClick = {
                        val added = RoutineDraft.toggleExercise(exercise, targetSection)
                        if (added && exercise.id !in selectedIds) selectedIds.add(exercise.id)
                        if (!added) selectedIds.remove(exercise.id)
                    },
                )
            }
        }
    }
}

@Composable
private fun SectionTrail(current: CreateRoutineSection) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CreateRoutineSection.entries.forEach { section ->
            val selected = current == section
            Surface(
                modifier = Modifier.weight(1f).height(44.dp),
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        section.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekSelector(states: MutableList<DayColumnState>, onChange: (Int) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Dias de la semana", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Toca para alternar entreno y recuperacion.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LegendPill("Entreno", MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                LegendPill("Recuperación", LiftAccentViolet)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                weekDays.forEachIndexed { index, day ->
                    DayToggle(
                        label = day.first,
                        subtitle = day.second,
                        state = states[index],
                        modifier = Modifier.weight(1f),
                        onClick = { onChange(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DayToggle(label: String, subtitle: String, state: DayColumnState, modifier: Modifier, onClick: () -> Unit) {
    val targetColor = when (state) {
        DayColumnState.TRAIN -> MaterialTheme.colorScheme.primary
        DayColumnState.REST -> liftTintedSurface(LiftAccentViolet, darkAlpha = 0.16f)
    }
    val color by animateColorAsState(targetValue = targetColor, label = "day-toggle-color")
    Surface(
        modifier = modifier.height(76.dp).noRippleClickable(onClick = onClick).animateContentSize(),
        shape = MaterialTheme.shapes.large,
        color = color,
        shadowElevation = 0.dp,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = if (state == DayColumnState.TRAIN) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = if (state == DayColumnState.TRAIN) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(if (state == DayColumnState.TRAIN) "Entr." else "Recup.", style = MaterialTheme.typography.labelSmall, color = if (state == DayColumnState.TRAIN) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary, maxLines = 1)
        }
    }
}

@Composable
private fun LegendPill(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, modifier = Modifier.padding(start = 5.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ScheduleRangeCard(
    startDate: String,
    endDate: String,
    activeTarget: DateTarget?,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Programacion", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DateBox("Inicio", startDate.ifBlank { "Sin fecha" }, activeTarget == DateTarget.START, Modifier.weight(1f), onPickStart)
                DateBox("Fin", endDate.ifBlank { "Opcional" }, activeTarget == DateTarget.END, Modifier.weight(1f), onPickEnd)
            }
        }
    }
}

@Composable
private fun DateBox(label: String, value: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(72.dp).noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (selected) liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Column(Modifier.padding(start = 8.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CalendarRangePicker(
    month: YearMonth,
    startDate: LocalDate?,
    endDate: LocalDate?,
    target: DateTarget,
    onMonthChange: (YearMonth) -> Unit,
    onClearEnd: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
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
                weekDays.forEach { day ->
                    Text(day.first, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
            val firstGridDate = month.atDay(1).minusDays((month.atDay(1).dayOfWeek.value - 1).toLong())
            repeat(6) { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(7) { dayIndex ->
                        val date = firstGridDate.plusDays((week * 7 + dayIndex).toLong())
                        CalendarDay(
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
                    if (target == DateTarget.START) "Elige el inicio. Despues pasas al fin." else "El fin es opcional.",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (target == DateTarget.END) LiftSecondaryButton("Sin fin", onClearEnd)
            }
        }
    }
}

@Composable
private fun CalendarDay(date: LocalDate, inCurrentMonth: Boolean, selected: Boolean, inRange: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val color = when {
        selected -> MaterialTheme.colorScheme.primary
        inRange -> liftTintedSurface(LiftAccentGreen, darkAlpha = 0.18f)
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

@Composable
private fun TimeWheelCard(value: String, onChange: (String) -> Unit) {
    val time = value.toLocalTimeOrDefault()
    val hour12 = time.hour.to12Hour()
    val minute = time.minute
    val isPm = time.hour >= 12

    fun commit(nextHour12: Int = hour12, nextMinute: Int = minute, nextIsPm: Boolean = isPm) {
        val normalizedHour = when {
            nextIsPm && nextHour12 < 12 -> nextHour12 + 12
            !nextIsPm && nextHour12 == 12 -> 0
            else -> nextHour12
        }
        onChange("%02d:%02d".format(normalizedHour, nextMinute))
    }

    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Hora preferida", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Solo orienta el recordatorio; no cambia los dias.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TimeWheelColumn("%02d".format(hour12), { commit(nextHour12 = if (hour12 == 12) 1 else hour12 + 1) }, { commit(nextHour12 = if (hour12 == 1) 12 else hour12 - 1) })
            Text(":", modifier = Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            TimeWheelColumn("%02d".format(minute), { commit(nextMinute = (minute + 5) % 60) }, { commit(nextMinute = (minute + 55) % 60) })
            Surface(
                modifier = Modifier.padding(start = 8.dp).height(76.dp).width(52.dp).noRippleClickable { commit(nextIsPm = !isPm) },
                shape = MaterialTheme.shapes.large,
                color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.14f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (isPm) "PM" else "AM", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TimeWheelColumn(value: String, onUp: () -> Unit, onDown: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onUp, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir", tint = MaterialTheme.colorScheme.primary)
        }
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        IconButton(onClick = onDown, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun RoutineExerciseSectionCard(
    title: String,
    emptyText: String,
    accent: Color,
    exercises: List<RoutineExercise>,
    allExercises: List<SavedExercise>,
    onAdd: () -> Unit,
    onUpdate: (Int, RoutineExercise) -> Unit,
    onRemove: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
) {
    var expanded by remember(title) { mutableStateOf(true) }
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().noRippleClickable { if (exercises.isNotEmpty()) expanded = !expanded }, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(
                        if (exercises.isEmpty()) "Vacio" else "${exercises.size} ejercicios · ${if (expanded) "toca para compactar" else "toca para editar"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (exercises.isNotEmpty()) {
                    IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(38.dp)) {
                        Icon(
                            if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (expanded) "Compactar" else "Expandir",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Surface(modifier = Modifier.height(38.dp).noRippleClickable(onClick = onAdd), shape = CircleShape, color = accent) {
                    Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                        Text("Anadir", modifier = Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (exercises.isEmpty()) {
                Surface(modifier = Modifier.fillMaxWidth().height(112.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(18.dp)) {
                        Text(emptyText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
            } else if (!expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exercises.forEachIndexed { index, item ->
                        CompactRoutineExerciseRow(
                            index = index,
                            exercise = allExercises.firstOrNull { it.id == item.exerciseId },
                            canMoveUp = index > 0,
                            canMoveDown = index < exercises.lastIndex,
                            onMoveUp = { onMoveUp(index) },
                            onMoveDown = { onMoveDown(index) },
                        )
                    }
                }
            } else {
                exercises.forEachIndexed { index, item ->
                    RoutineExerciseEditor(
                        exercise = allExercises.firstOrNull { it.id == item.exerciseId },
                        item = item,
                        onChange = { onUpdate(index, it) },
                        onRemove = { onRemove(index) },
                        onMoveUp = if (index > 0) ({ onMoveUp(index) }) else null,
                        onMoveDown = if (index < exercises.lastIndex) ({ onMoveDown(index) }) else null,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExercisePickerPanel(
    targetSection: RoutineExerciseSection,
    query: String,
    onQueryChange: (String) -> Unit,
    filter: String,
    filters: List<String>,
    onFilterChange: (String) -> Unit,
    available: List<SavedExercise>,
    selectedIds: Set<String>,
    onClose: () -> Unit,
    onSelect: (SavedExercise) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (targetSection == RoutineExerciseSection.WARMUP) "Anadir calentamiento" else "Anadir principal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("El ejercicio queda marcado en su lugar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = MaterialTheme.colorScheme.primary)
                }
            }
            LiftSearchBar(query, onQueryChange, "Buscar ejercicio o musculo")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                items(filters) { option ->
                    DecisionChip(option, filter == option) { onFilterChange(option) }
                }
            }
            if (available.isEmpty()) {
                Text("No encontramos ejercicios con ese filtro.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    available.forEach { exercise ->
                        ExerciseAddRow(
                            exercise = exercise,
                            selected = exercise.id in selectedIds,
                            targetSection = targetSection,
                            onClick = { onSelect(exercise) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseAddRow(exercise: SavedExercise, selected: Boolean, targetSection: RoutineExerciseSection, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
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
private fun CompactRoutineExerciseRow(
    index: Int,
    exercise: SavedExercise?,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${index + 1}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(
                exercise?.name ?: "Ejercicio",
                modifier = Modifier.weight(1f).padding(start = 10.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir", tint = if (canMoveUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            }
            IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar", tint = if (canMoveDown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            }
        }
    }
}

@Composable
private fun RoutineExerciseEditor(
    exercise: SavedExercise?,
    item: RoutineExercise,
    onChange: (RoutineExercise) -> Unit,
    onRemove: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
) {
    var restPickerOpen by remember(item.exerciseId) { mutableStateOf(false) }
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ExerciseThumb(exercise ?: fallbackExercise(item))
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(exercise?.name ?: "Ejercicio", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${sectionLabel(item.section)} · ${exercise?.registerMethod ?: "Registro"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                IconButton(onClick = { onMoveUp?.invoke() }, enabled = onMoveUp != null, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir", tint = if (onMoveUp != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                }
                IconButton(onClick = { onMoveDown?.invoke() }, enabled = onMoveDown != null, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar", tint = if (onMoveDown != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                }
                Text("Quitar", modifier = Modifier.padding(start = 4.dp).noRippleClickable(onClick = onRemove), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            ExerciseRestControl(
                restSeconds = item.restSeconds,
                expanded = restPickerOpen,
                onToggle = { restPickerOpen = !restPickerOpen },
                onChange = { onChange(item.withRestSeconds(it)) },
            )
            item.effectiveSetPlans().forEachIndexed { index, plan ->
                SetPlanEditor(
                    exercise = exercise,
                    plan = plan,
                    onChange = { changed -> onChange(item.withUpdatedPlan(index, changed)) },
                    onRemove = {
                        val next = item.effectiveSetPlans().toMutableList().also { if (it.size > 1) it.removeAt(index) }
                        onChange(item.withPlans(next))
                    },
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SessionMiniButton("Agregar serie", Icons.Rounded.Add, Modifier.weight(1f)) {
                    val plans = item.effectiveSetPlans()
                    val last = plans.lastOrNull() ?: RoutineSetPlan(restSeconds = item.restSeconds)
                    onChange(item.withPlans(plans + last.copy(setNumber = plans.size + 1)))
                }
                SessionMiniButton("Quitar ultima", Icons.Rounded.Remove, Modifier.weight(1f)) {
                    val plans = item.effectiveSetPlans()
                    if (plans.size > 1) onChange(item.withPlans(plans.dropLast(1)))
                }
            }
        }
    }
}

@Composable
private fun ExerciseRestControl(restSeconds: Int, expanded: Boolean, onToggle: () -> Unit, onChange: (Int) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onToggle),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Descanso", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Aplica a todas las series del ejercicio.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(formatRest(restSeconds), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            AnimatedVisibility(visible = expanded) {
                RestWheel(
                    value = restSeconds,
                    onChange = onChange,
                )
            }
        }
    }
}

@Composable
private fun RestWheel(value: Int, onChange: (Int) -> Unit) {
    val steps = remember { (0..600 step 5).toList() }
    val currentIndex = steps.indexOf(value).takeIf { it >= 0 } ?: steps.indexOf(steps.minBy { kotlin.math.abs(it - value) })
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onChange(steps[(currentIndex - 1).coerceAtLeast(0)]) }) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar descanso", tint = MaterialTheme.colorScheme.primary)
        }
        Surface(shape = CircleShape, color = liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.14f), shadowElevation = 0.dp) {
            Text(
                formatRest(value),
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
        IconButton(onClick = { onChange(steps[(currentIndex + 1).coerceAtMost(steps.lastIndex)]) }) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir descanso", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SetPlanEditor(exercise: SavedExercise?, plan: RoutineSetPlan, onChange: (RoutineSetPlan) -> Unit, onRemove: () -> Unit) {
    val mode = exercise?.trackingMode ?: TrackingMode.REPS
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Serie ${plan.setNumber}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Quitar", modifier = Modifier.noRippleClickable(onClick = onRemove), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (mode == TrackingMode.TIME) {
                SmallNumberField("Tiempo", plan.durationSeconds.toString(), Modifier.weight(1f)) {
                    onChange(plan.copy(durationSeconds = it.toIntOrNull()?.coerceAtLeast(5) ?: plan.durationSeconds))
                }
            } else {
                SmallNumberField("Reps", plan.reps, Modifier.weight(1f)) { onChange(plan.copy(reps = it)) }
            }
            if (mode == TrackingMode.RESISTANCE) {
                SmallTextField("Resistencia", plan.weightText, Modifier.weight(1f)) {
                    onChange(plan.copy(weightText = it.take(12)))
                }
            } else {
                SmallDecimalField("Peso (kg)", plan.weightText, Modifier.weight(1f)) {
                    onChange(plan.copy(weightText = it))
                }
            }
        }
    }
}

@Composable
private fun SessionMiniButton(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(42.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh, shadowElevation = 0.dp) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Text(text, modifier = Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun ExerciseThumb(exercise: SavedExercise) {
    Surface(modifier = Modifier.size(58.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Box(contentAlignment = Alignment.Center) {
            if (hasLiftIllustration(exercise.illustration)) {
                LiftIllustration(liftIllustrationRes(exercise.illustration), size = 54.dp)
            } else {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun DecisionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(modifier = Modifier.height(38.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun SmallNumberField(label: String, value: String, modifier: Modifier, onValueChange: (String) -> Unit) {
    SmallTextField(
        label = label,
        value = value.filter(Char::isDigit).take(4),
        modifier = modifier,
        keyboardType = KeyboardType.Number,
    ) { onValueChange(it.filter(Char::isDigit).take(4)) }
}

@Composable
private fun SmallDecimalField(label: String, value: String, modifier: Modifier, onValueChange: (String) -> Unit) {
    SmallTextField(
        label = label,
        value = value.filterDecimal().take(6),
        modifier = modifier,
        keyboardType = KeyboardType.Decimal,
    ) { onValueChange(it.filterDecimal().take(6)) }
}

@Composable
private fun SmallTextField(
    label: String,
    value: String,
    modifier: Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun FlowButtons(backText: String, onBack: () -> Unit, nextText: String, nextVisible: Boolean = true, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LiftSecondaryButton(backText, onBack, Modifier.weight(0.45f))
        if (nextVisible) {
            LiftPrimaryButton(nextText, onNext, Modifier.weight(1f), icon = Icons.AutoMirrored.Rounded.ArrowForward)
        } else {
            Surface(modifier = Modifier.weight(1f).height(52.dp), shape = CircleShape, color = liftBlueSurface(), shadowElevation = 0.dp) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text("Elige un ejercicio principal para guardar", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

private val weekDays = listOf("L" to "Lun", "M" to "Mar", "X" to "Mie", "J" to "Jue", "V" to "Vie", "S" to "Sab", "D" to "Dom")
private enum class DayColumnState { TRAIN, REST }
private enum class DateTarget { START, END }
private enum class CreateRoutineSection(val label: String) { WEEK("Semana"), EXERCISES("Ejercicios") }

private fun defaultDayStates(): List<DayColumnState> = listOf(
    DayColumnState.TRAIN,
    DayColumnState.REST,
    DayColumnState.TRAIN,
    DayColumnState.REST,
    DayColumnState.TRAIN,
    DayColumnState.REST,
    DayColumnState.REST,
)

private fun DayColumnState.next(): DayColumnState = when (this) {
    DayColumnState.TRAIN -> DayColumnState.REST
    DayColumnState.REST -> DayColumnState.TRAIN
}

private fun RoutineExercise.withUpdatedPlan(index: Int, plan: RoutineSetPlan): RoutineExercise {
    val plans = effectiveSetPlans().toMutableList().also { it[index] = plan.copy(setNumber = index + 1) }
    return withPlans(plans)
}

private fun RoutineExercise.withRestSeconds(seconds: Int): RoutineExercise {
    val normalizedRest = seconds.coerceIn(0, 600)
    return copy(
        restSeconds = normalizedRest,
        setPlans = effectiveSetPlans().map { it.copy(restSeconds = normalizedRest) },
    )
}

private fun RoutineExercise.withPlans(plans: List<RoutineSetPlan>): RoutineExercise {
    val normalized = plans.mapIndexed { index, plan -> plan.copy(setNumber = index + 1, restSeconds = restSeconds) }
    return copy(
        sets = normalized.size,
        reps = normalized.firstOrNull()?.reps.orEmpty(),
        durationSeconds = normalized.firstOrNull()?.durationSeconds ?: durationSeconds,
        restSeconds = restSeconds,
        setPlans = normalized,
    )
}

private fun formatRest(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return when {
        safe < 60 -> "${safe}s"
        safe % 60 == 0 -> "${safe / 60} min"
        else -> "${safe / 60}m ${safe % 60}s"
    }
}

private fun sectionLabel(section: RoutineExerciseSection): String = when (section) {
    RoutineExerciseSection.WARMUP -> "Calentamiento"
    RoutineExerciseSection.MAIN -> "Principal"
}

private fun fallbackExercise(item: RoutineExercise): SavedExercise =
    SavedExercise(
        id = item.exerciseId,
        name = "Ejercicio",
        type = "Fuerza",
        mainMuscle = "General",
        equipment = "Sin equipo",
        registerMethod = "Registro",
        restSeconds = item.restSeconds,
    )

private fun <T> MutableList<T>.moveItem(from: Int, to: Int) {
    if (from !in indices || to !in indices || from == to) return
    val item = removeAt(from)
    add(to, item)
}

private fun String?.toRoutineSectionOrMain(): RoutineExerciseSection =
    runCatching { RoutineExerciseSection.valueOf(orEmpty()) }.getOrDefault(RoutineExerciseSection.MAIN)

private fun String.toIsoDateOrNull(): LocalDate? = runCatching {
    if (isBlank()) null else LocalDate.parse(this)
}.getOrNull()

private fun String.toLocalTimeOrDefault(): LocalTime =
    runCatching { LocalTime.parse(this) }.getOrDefault(LocalTime.of(7, 30))

private fun String.filterDecimal(): String {
    var dotSeen = false
    return buildString {
        this@filterDecimal.forEach { char ->
            when {
                char.isDigit() -> append(char)
                char == '.' && !dotSeen -> {
                    append(char)
                    dotSeen = true
                }
                char == ',' && !dotSeen -> {
                    append('.')
                    dotSeen = true
                }
            }
        }
    }
}

private fun Int.to12Hour(): Int {
    val value = this % 12
    return if (value == 0) 12 else value
}
