package com.example.app_de_ejercicios.ui.screens.flows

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosStateCodec
import com.example.app_de_ejercicios.data.EthosValidators
import com.example.app_de_ejercicios.data.RoutineExercise
import com.example.app_de_ejercicios.data.RoutineExerciseSection
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.data.TrackingMode
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSearchBar
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.components.hasEthosIllustration
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface
import java.time.LocalDate

private object RoutineDraft {
    var name = ""
    var objective = "Salud"
    var level = "Principiante"
    var daysPerWeek = "3"
    var duration = "45"
    var trainingDays = setOf(1, 3, 5)
    var dayStates = defaultDayStates()
    var suggestedTime = "07:30"
    var startDate = ""
    var startInWeeks = ""
    var endDate = ""
    var durationWeeks = ""
}

@Composable
private fun FlowScaffold(title: String, subtitle: String, step: Int, onBack: () -> Unit, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 44.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(title, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { VerticalStepTrail(current = step) }
        content()
    }
}

@Composable
fun CreateRoutineStep1Screen(onBack: () -> Unit, onNext: () -> Unit) {
    var name by remember { mutableStateOf(RoutineDraft.name) }
    var objective by remember { mutableStateOf(RoutineDraft.objective) }
    var level by remember { mutableStateOf(RoutineDraft.level) }
    var duration by remember { mutableStateOf(RoutineDraft.duration) }

    FlowScaffold("¿Qué quieres\nmejorar?", "Elige tu enfoque principal.", 1, onBack) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Datos de la rutina", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    SmallTextField("Nombre", name, Modifier.fillMaxWidth()) { name = it.take(34) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallTextField("Nivel", level, Modifier.weight(1f)) { level = it.take(20) }
                        SmallNumberField("Minutos", duration, Modifier.weight(1f)) { duration = it }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoalCard("Salud", "Más energía y bienestar", Icons.Rounded.Spa, ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f), objective == "Salud", Modifier.weight(1f)) { objective = "Salud" }
                GoalCard("Fuerza", "Más fuerza y rendimiento", Icons.Rounded.FitnessCenter, ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.1f), objective == "Fuerza", Modifier.weight(1f)) { objective = "Fuerza" }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoalCard("Músculo", "Ganar masa muscular", Icons.Rounded.FitnessCenter, ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.12f), objective == "Músculo", Modifier.weight(1f)) { objective = "Músculo" }
                GoalCard("Movilidad", "Moverme mejor", Icons.Rounded.SelfImprovement, ethosBlueSurface(), objective == "Movilidad", Modifier.weight(1f)) { objective = "Movilidad" }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoalCard("Estrés", "Reducir tensión", Icons.Rounded.Spa, ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.1f), objective == "Estrés", Modifier.weight(1f)) { objective = "Estrés" }
                GoalCard("Rehabilitación", "Prevenir lesiones", Icons.Rounded.Add, ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f), objective == "Rehabilitación", Modifier.weight(1f)) { objective = "Rehabilitación" }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Text(
                    "Esto ordena sugerencias y métricas, no bloquea nada.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            EthosPrimaryButton("Continuar", {
                RoutineDraft.name = name.ifBlank { "Mi rutina" }
                RoutineDraft.objective = objective
                RoutineDraft.level = level.ifBlank { "Principiante" }
                RoutineDraft.duration = duration.ifBlank { "45" }
                onNext()
            }, icon = Icons.AutoMirrored.Rounded.ArrowForward)
        }
    }
}

@Composable
fun CreateRoutineStep2Screen(onBack: () -> Unit, onNext: () -> Unit) {
    val states = remember { mutableStateListOf<DayColumnState>().apply { addAll(RoutineDraft.dayStates) } }
    var time by remember { mutableStateOf(RoutineDraft.suggestedTime) }
    var startDate by remember { mutableStateOf(RoutineDraft.startDate) }
    var startInWeeks by remember { mutableStateOf(RoutineDraft.startInWeeks) }
    var endDate by remember { mutableStateOf(RoutineDraft.endDate) }
    var durationWeeks by remember { mutableStateOf(RoutineDraft.durationWeeks) }
    var error by remember { mutableStateOf("") }

    FlowScaffold("Construir semana", "Elige entreno y recuperación.", 2, onBack) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                LegendPill("Entreno", MaterialTheme.colorScheme.primary)
                LegendPill("Recuperación", EthosAccentViolet)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                weekDays.forEachIndexed { index, day ->
                    WeekColumn(
                        label = day.first,
                        subtitle = day.second,
                        state = states[index],
                        modifier = Modifier.weight(1f),
                    ) {
                        states[index] = states[index].next()
                        error = ""
                    }
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f), shadowElevation = 0.dp) {
                Text("La recuperación es parte del plan: no cuenta como fallo ni como sesión pendiente.", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Programación opcional", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Déjalo vacío para usarla desde ahora y sin fecha de fin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallNumberField("Empieza en semanas", startInWeeks, Modifier.weight(1f)) {
                            startInWeeks = it
                            if (it.isNotBlank()) startDate = ""
                        }
                        SmallTextField("Inicio AAAA-MM-DD", startDate, Modifier.weight(1f)) {
                            startDate = it.take(10)
                            if (it.isNotBlank()) startInWeeks = ""
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallNumberField("Dura semanas", durationWeeks, Modifier.weight(1f)) {
                            durationWeeks = it
                            if (it.isNotBlank()) endDate = ""
                        }
                        SmallTextField("Fin AAAA-MM-DD", endDate, Modifier.weight(1f)) {
                            endDate = it.take(10)
                            if (it.isNotBlank()) durationWeeks = ""
                        }
                    }
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Hora sugerida", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(time, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(value = time, onValueChange = { time = it.take(5) }, modifier = Modifier.weight(0.55f), singleLine = true)
                }
            }
        }
        item {
            FlowButtons("Atrás", onBack, "Elegir ejercicios") {
                val trainingDays = states.mapIndexedNotNull { index, state ->
                    if (state == DayColumnState.TRAIN) index + 1 else null
                }.toSet()

                if (trainingDays.isEmpty()) {
                    error = "Elige al menos un día de entrenamiento."
                } else {
                    RoutineDraft.dayStates = states.toList()
                    RoutineDraft.trainingDays = trainingDays
                    RoutineDraft.daysPerWeek = trainingDays.size.toString()
                    RoutineDraft.suggestedTime = time.ifBlank { "07:30" }
                    RoutineDraft.startDate = startDate
                    RoutineDraft.startInWeeks = startInWeeks
                    RoutineDraft.endDate = endDate
                    RoutineDraft.durationWeeks = durationWeeks
                    onNext()
                }
            }
        }
        if (error.isNotBlank()) item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
fun CreateRoutineStep3Screen(exercises: List<SavedExercise>, onBack: () -> Unit, onCreateExercise: () -> Unit, onSave: (SavedRoutine) -> Unit) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todos") }
    var targetSection by remember { mutableStateOf(RoutineExerciseSection.MAIN) }
    var error by remember { mutableStateOf("") }
    val warmupAdded = remember { mutableStateListOf<RoutineExercise>() }
    val mainAdded = remember { mutableStateListOf<RoutineExercise>() }
    val allExercises = remember(exercises) { (BaseExercises.all + exercises).distinctBy { it.id } }
    val filters = listOf("Todos", "Piernas", "Pecho", "Espalda", "Core", "Movilidad")
    val available = allExercises.filter {
        (query.isBlank() || it.name.contains(query, ignoreCase = true) || it.mainMuscle.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)) &&
            (filter == "Todos" || it.mainMuscle.contains(filter, ignoreCase = true) || it.type == filter)
    }.take(12)

    FlowScaffold("Elegir ejercicios", "Añade movimientos a tu rutina.", 3, onBack) {
        item { EthosSearchBar(query, { query = it }, "Buscar ejercicio o músculo") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DecisionChip("Calentamiento", targetSection == RoutineExerciseSection.WARMUP, Modifier.weight(1f)) { targetSection = RoutineExerciseSection.WARMUP }
                DecisionChip("Principal", targetSection == RoutineExerciseSection.MAIN, Modifier.weight(1f)) { targetSection = RoutineExerciseSection.MAIN }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                filters.forEach { option -> DecisionChip(option, filter == option, Modifier.weight(1f)) { filter = option } }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tu rutina", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    if (warmupAdded.isEmpty() && mainAdded.isEmpty()) {
                        Surface(modifier = Modifier.fillMaxWidth().height(150.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(18.dp).size(28.dp))
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Añade tu primer ejercicio", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                Text("Toca + en la biblioteca.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        if (warmupAdded.isNotEmpty()) {
                            Text("Calentamiento", style = MaterialTheme.typography.labelSmall, color = EthosAccentOrange, fontWeight = FontWeight.Bold)
                            warmupAdded.forEachIndexed { index, item ->
                                val exercise = allExercises.firstOrNull { it.id == item.exerciseId }
                                RoutineExerciseEditor(exercise, item, { warmupAdded[index] = it.copy(section = RoutineExerciseSection.WARMUP) }, { warmupAdded.removeAt(index) })
                            }
                        }
                        Text("Principal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        if (mainAdded.isEmpty()) {
                            Text("Añade al menos un ejercicio principal.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            mainAdded.forEachIndexed { index, item ->
                                val exercise = allExercises.firstOrNull { it.id == item.exerciseId }
                                RoutineExerciseEditor(exercise, item, { mainAdded[index] = it.copy(section = RoutineExerciseSection.MAIN) }, { mainAdded.removeAt(index) })
                            }
                        }
                    }
                }
            }
        }
        item {
            Text("Base", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                available.forEach { exercise ->
                    val selected = (warmupAdded + mainAdded).any { it.exerciseId == exercise.id && it.section == targetSection }
                    ExerciseAddRow(exercise = exercise, selected = selected, targetSection = targetSection) {
                        val item = RoutineExercise(exercise.id, exercise.restSeconds, exercise.defaultSets, exercise.defaultReps, exercise.durationSeconds, targetSection)
                        if (targetSection == RoutineExerciseSection.WARMUP) {
                            if (warmupAdded.none { it.exerciseId == exercise.id }) warmupAdded.add(item)
                        } else {
                            if (mainAdded.none { it.exerciseId == exercise.id }) mainAdded.add(item)
                            error = ""
                        }
                    }
                }
            }
            if (available.isEmpty()) {
                Text("No encontramos ejercicios con ese filtro.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onCreateExercise), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Crear ejercicio personalizado", modifier = Modifier.padding(start = 10.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (error.isNotBlank()) item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        item {
            FlowButtons("Atrás", onBack, "Guardar rutina") {
                val startDate = resolveRoutineStartDate(RoutineDraft.startDate, RoutineDraft.startInWeeks)
                val endDate = resolveRoutineEndDate(startDate, RoutineDraft.endDate, RoutineDraft.durationWeeks)
                val routine = SavedRoutine(
                    id = EthosStateCodec.newId("routine"),
                    name = RoutineDraft.name.ifBlank { "Mi primera rutina" },
                    objective = RoutineDraft.objective,
                    level = RoutineDraft.level,
                    daysPerWeek = RoutineDraft.daysPerWeek.toIntOrNull() ?: RoutineDraft.trainingDays.size,
                    durationMinutes = RoutineDraft.duration.toIntOrNull() ?: 45,
                    trainingDays = RoutineDraft.trainingDays,
                    suggestedTime = RoutineDraft.suggestedTime,
                    exercises = (warmupAdded + mainAdded).toList(),
                    restSeconds = mainAdded.firstOrNull()?.restSeconds ?: warmupAdded.firstOrNull()?.restSeconds ?: 60,
                    startDate = startDate,
                    endDate = endDate,
                )
                val validation = EthosValidators.validateRoutine(routine)
                if (validation == null) {
                    onSave(routine)
                    RoutineDraft.name = ""
                    RoutineDraft.trainingDays = setOf(1, 3, 5)
                    RoutineDraft.dayStates = defaultDayStates()
                    RoutineDraft.startDate = ""
                    RoutineDraft.startInWeeks = ""
                    RoutineDraft.endDate = ""
                    RoutineDraft.durationWeeks = ""
                } else {
                    error = validation
                }
            }
        }
    }
}

@Composable
private fun VerticalStepTrail(current: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Objetivo", "Semana", "Ejercicios").forEachIndexed { index, label ->
            val step = index + 1
            Surface(modifier = Modifier.weight(1f).height(44.dp), shape = CircleShape, color = if (step == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("$step", style = MaterialTheme.typography.labelSmall, color = if (step == current) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(" $label", style = MaterialTheme.typography.labelSmall, color = if (step == current) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun GoalCard(title: String, subtitle: String, icon: ImageVector, color: Color, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(156.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.extraLarge, color = color, shadowElevation = if (selected) 3.dp else 0.dp) {
        Box(Modifier.padding(14.dp)) {
            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(13.dp).size(26.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (selected) {
                Surface(modifier = Modifier.align(Alignment.TopEnd), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(4.dp).size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun LegendPill(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
        Text(label, modifier = Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

private val weekDays = listOf("L" to "Lun", "M" to "Mar", "X" to "Mié", "J" to "Jue", "V" to "Vie", "S" to "Sáb", "D" to "Dom")
private enum class DayColumnState { TRAIN, REST }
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

@Composable
private fun WeekColumn(label: String, subtitle: String, state: DayColumnState, modifier: Modifier, onClick: () -> Unit) {
    val color = when (state) {
        DayColumnState.TRAIN -> MaterialTheme.colorScheme.primary
        DayColumnState.REST -> ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.12f)
    }
    val text = when (state) {
        DayColumnState.TRAIN -> "Entreno"
        DayColumnState.REST -> "Recupera"
    }
    Surface(modifier = modifier.height(236.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize().padding(vertical = 10.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(modifier = Modifier.fillMaxWidth().height(if (state == DayColumnState.TRAIN) 108.dp else 82.dp), shape = MaterialTheme.shapes.large, color = color) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(horizontal = 1.dp)) {
                    Icon(if (state == DayColumnState.TRAIN) Icons.Rounded.FitnessCenter else Icons.Rounded.Spa, contentDescription = null, tint = if (state == DayColumnState.TRAIN) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state == DayColumnState.TRAIN) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DecisionChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(40.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ExerciseAddRow(exercise: SavedExercise, selected: Boolean, targetSection: RoutineExerciseSection, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(64.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Box(contentAlignment = Alignment.Center) {
                    if (hasEthosIllustration(exercise.illustration)) {
                        EthosIllustration(ethosIllustrationRes(exercise.illustration), size = 60.dp)
                    } else {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size(26.dp))
                    }
                }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(exercise.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("${exercise.mainMuscle} · ${exercise.equipment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${exercise.registerMethod} · Descanso ${exercise.restSeconds}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(modifier = Modifier.size(38.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = if (selected) ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.12f) else MaterialTheme.colorScheme.primary) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (selected) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = if (targetSection == RoutineExerciseSection.WARMUP) "Añadir al calentamiento" else "Añadir a principal", tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun RoutineExerciseEditor(exercise: SavedExercise?, item: RoutineExercise, onChange: (RoutineExercise) -> Unit, onRemove: () -> Unit) {
    val mode = exercise?.trackingMode ?: TrackingMode.REPS
    Column {
        if (exercise != null && hasEthosIllustration(exercise.illustration)) {
            EthosExerciseRow(
                illustration = ethosIllustrationRes(exercise.illustration),
                title = exercise.name,
                subtitle = "${exercise.type} · Descanso ${item.restSeconds}s",
                trailing = "Quitar",
                modifier = Modifier.noRippleClickable(onClick = onRemove),
            )
        } else {
            Row(Modifier.fillMaxWidth().noRippleClickable(onClick = onRemove), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(exercise?.name ?: "Ejercicio", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("${exercise?.type ?: "Rutina"} · Descanso ${item.restSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Quitar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallNumberField("Series", item.sets.toString(), Modifier.weight(1f)) { onChange(item.copy(sets = it.toIntOrNull()?.coerceAtLeast(1) ?: item.sets)) }
            if (mode == TrackingMode.TIME) {
                SmallNumberField("Tiempo", item.durationSeconds.toString(), Modifier.weight(1f)) { onChange(item.copy(durationSeconds = it.toIntOrNull()?.coerceAtLeast(5) ?: item.durationSeconds)) }
            } else {
                SmallTextField("Reps", item.reps, Modifier.weight(1f)) { onChange(item.copy(reps = it.take(8))) }
            }
            SmallNumberField("Descanso", item.restSeconds.toString(), Modifier.weight(1f)) { onChange(item.copy(restSeconds = it.toIntOrNull()?.coerceAtLeast(0) ?: item.restSeconds)) }
        }
    }
}

@Composable
private fun SmallNumberField(label: String, value: String, modifier: Modifier, onValueChange: (String) -> Unit) {
    SmallTextField(label, value, modifier) { onValueChange(it.filter(Char::isDigit).take(3)) }
}

@Composable
private fun SmallTextField(label: String, value: String, modifier: Modifier, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun FlowButtons(backText: String, onBack: () -> Unit, nextText: String, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        EthosSecondaryButton(backText, onBack, Modifier.weight(0.45f))
        EthosPrimaryButton(nextText, onNext, Modifier.weight(1f), icon = Icons.AutoMirrored.Rounded.ArrowForward)
    }
}

private fun resolveRoutineStartDate(startDate: String, startInWeeks: String): String {
    val explicit = startDate.trim()
    if (explicit.isNotBlank()) return explicit
    val weeks = startInWeeks.toIntOrNull()?.coerceAtLeast(0) ?: return ""
    return LocalDate.now().plusWeeks(weeks.toLong()).toString()
}

private fun resolveRoutineEndDate(startDate: String, endDate: String, durationWeeks: String): String {
    val explicit = endDate.trim()
    if (explicit.isNotBlank()) return explicit
    val weeks = durationWeeks.toIntOrNull()?.coerceAtLeast(1) ?: return ""
    val base = startDate.ifBlank { LocalDate.now().toString() }
    val start = runCatching { LocalDate.parse(base) }.getOrNull() ?: return ""
    return start.plusWeeks(weeks.toLong()).minusDays(1).toString()
}
