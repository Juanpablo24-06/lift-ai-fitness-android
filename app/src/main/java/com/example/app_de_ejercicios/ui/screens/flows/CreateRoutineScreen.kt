package com.example.app_de_ejercicios.ui.screens.flows

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosValidators
import com.example.app_de_ejercicios.data.EthosStateCodec
import com.example.app_de_ejercicios.data.RoutineExercise
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.data.TrackingMode
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSearchBar
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.EthosStepIndicator
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.theme.EthosPrimarySoft

private object RoutineDraft {
    var name = ""
    var objective = "Mejorar salud"
    var level = "Principiante"
    var daysPerWeek = "3"
    var duration = "45"
    var trainingDays = setOf(1, 3, 5)
    var suggestedTime = "07:30"
}

@Composable
private fun FlowScaffold(title: String, step: Int, onBack: () -> Unit, content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text(title, Modifier.padding(start = 12.dp), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Text("Paso $step de 3", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            EthosStepIndicator(step)
        }
        content()
    }
}

@Composable
fun CreateRoutineStep1Screen(onBack: () -> Unit, onNext: () -> Unit) {
    var name by remember { mutableStateOf(RoutineDraft.name) }
    var objective by remember { mutableStateOf(RoutineDraft.objective) }
    var level by remember { mutableStateOf(RoutineDraft.level) }
    var days by remember { mutableStateOf(RoutineDraft.daysPerWeek) }
    var duration by remember { mutableStateOf(RoutineDraft.duration) }
    var error by remember { mutableStateOf("") }
    FlowScaffold("Crear rutina", 1, onBack) {
        item {
            EthosCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(CircleShape).background(EthosPrimarySoft), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Checklist, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Información básica", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("Define los detalles principales de tu rutina.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    EthosIllustration(R.drawable.ethos_routine_notebook, size = 66.dp)
                }
                Spacer(Modifier.height(16.dp))
                FormField("Nombre de la rutina", name, { name = it }, "Fuerza total suave")
                FormField("Objetivo", objective, { objective = it }, "Selecciona tu objetivo")
                FormField("Nivel", level, { level = it }, "Principiante")
                FormField("Días por semana", days, { days = it.filter(Char::isDigit).take(1) }, "3")
                FormField("Duración estimada", duration, { duration = it.filter(Char::isDigit).take(3) }, "45")
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        }
        item {
            EthosPrimaryButton("Continuar", {
                if (name.isBlank()) error = "Escribe un nombre para la rutina." else {
                    RoutineDraft.name = name.trim()
                    RoutineDraft.objective = objective
                    RoutineDraft.level = level
                    RoutineDraft.daysPerWeek = days.ifBlank { "3" }
                    RoutineDraft.duration = duration.ifBlank { "45" }
                    onNext()
                }
            })
        }
    }
}

@Composable
fun CreateRoutineStep2Screen(onBack: () -> Unit, onNext: () -> Unit) {
    val days = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
    val selected = remember { mutableStateListOf<Int>().apply { addAll(RoutineDraft.trainingDays) } }
    var time by remember { mutableStateOf(RoutineDraft.suggestedTime) }
    var error by remember { mutableStateOf("") }
    FlowScaffold("Crear rutina", 2, onBack) {
        item {
            EthosCard {
                Text("Organiza tus días", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Selecciona qué días entrenas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                days.forEachIndexed { index, day ->
                    DayRow(day, index + 1 in selected) {
                        if (index + 1 in selected) selected.remove(index + 1) else selected.add(index + 1)
                    }
                }
            }
        }
        item {
            EthosCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Hora sugerida", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("Te sugerimos un horario para mantener constancia.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedTextField(value = time, onValueChange = { time = it.take(5) }, modifier = Modifier.weight(0.45f), singleLine = true)
                }
            }
        }
        item {
            FlowButtons("Atrás", onBack, "Continuar", {
                if (selected.isEmpty()) {
                    error = "Elige al menos un día de entrenamiento."
                } else {
                    RoutineDraft.trainingDays = selected.toSet()
                    RoutineDraft.suggestedTime = time.ifBlank { "07:30" }
                    onNext()
                }
            })
        }
        if (error.isNotBlank()) {
            item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
fun CreateRoutineStep3Screen(exercises: List<SavedExercise>, onBack: () -> Unit, onCreateExercise: () -> Unit, onSave: (SavedRoutine) -> Unit) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todos") }
    var error by remember { mutableStateOf("") }
    val added = remember { mutableStateListOf<RoutineExercise>() }
    val allExercises = remember(exercises) { (BaseExercises.all + exercises).distinctBy { it.id } }
    val filters = listOf("Todos", "Fuerza", "Movilidad", "Core", "Cardio", "Estiramiento", "Resistencia")
    val available = allExercises.filter {
        (query.isBlank() || it.name.contains(query, ignoreCase = true) || it.mainMuscle.contains(query, ignoreCase = true)) &&
            (filter == "Todos" || it.type == filter)
    }
    FlowScaffold("Crear rutina", 3, onBack) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Checklist, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Añadir ejercicios", Modifier.padding(start = 10.dp), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
        item { EthosSearchBar(query, { query = it }, "Buscar ejercicio") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.take(3).forEach { option ->
                    FilterPill(option, filter == option, Modifier.weight(1f)) { filter = option }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.drop(3).forEach { option ->
                    FilterPill(option, filter == option, Modifier.weight(1f)) { filter = option }
                }
            }
        }
        item {
            EthosCard(color = MaterialTheme.colorScheme.surface) {
                Text("Ejercicios añadidos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (added.isEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        EthosIllustration(R.drawable.ethos_checklist, size = 92.dp)
                        Text("Aún no has añadido ejercicios", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text("Elige ejercicios de la biblioteca y ajusta descanso, series o tiempo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                } else {
                    added.forEachIndexed { index, item ->
                        val exercise = allExercises.firstOrNull { it.id == item.exerciseId }
                        if (index > 0) Spacer(Modifier.height(14.dp))
                        RoutineExerciseEditor(
                            exercise = exercise,
                            item = item,
                            onChange = { added[index] = it },
                            onRemove = { added.removeAt(index) },
                        )
                    }
                }
            }
        }
        item {
            Text("Biblioteca de ejercicios", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            EthosCard(color = MaterialTheme.colorScheme.surface) {
                available.forEachIndexed { index, exercise ->
                    if (index > 0) Spacer(Modifier.height(12.dp))
                    EthosExerciseRow(
                        illustration = ethosIllustrationRes(exercise.illustration),
                        title = exercise.name,
                        subtitle = "${exercise.type} · ${exercise.mainMuscle} · ${exercise.registerMethod}",
                        trailing = if (added.any { it.exerciseId == exercise.id }) "Añadido" else "Añadir",
                        modifier = Modifier.clickable {
                            if (added.none { it.exerciseId == exercise.id }) {
                                added.add(
                                    RoutineExercise(
                                        exerciseId = exercise.id,
                                        restSeconds = exercise.restSeconds,
                                        sets = exercise.defaultSets,
                                        reps = exercise.defaultReps,
                                        durationSeconds = exercise.durationSeconds,
                                    )
                                )
                                error = ""
                            }
                        },
                    )
                }
                if (available.isEmpty()) {
                    Text("No encontramos ejercicios con ese filtro.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(12.dp))
                Text("¿No aparece? Crea un ejercicio personalizado", modifier = Modifier.clickable(onClick = onCreateExercise), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
            }
        }
        if (error.isNotBlank()) {
            item {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            FlowButtons("Atrás", onBack, "Guardar rutina") {
                val routine = SavedRoutine(
                    id = EthosStateCodec.newId("routine"),
                    name = RoutineDraft.name,
                    objective = RoutineDraft.objective,
                    level = RoutineDraft.level,
                    daysPerWeek = RoutineDraft.daysPerWeek.toIntOrNull() ?: RoutineDraft.trainingDays.size,
                    durationMinutes = RoutineDraft.duration.toIntOrNull() ?: 45,
                    trainingDays = RoutineDraft.trainingDays,
                    suggestedTime = RoutineDraft.suggestedTime,
                    exercises = added.toList(),
                    restSeconds = added.firstOrNull()?.restSeconds ?: 60,
                )
                val validation = EthosValidators.validateRoutine(routine)
                if (validation == null) {
                    onSave(routine)
                    RoutineDraft.name = ""
                    RoutineDraft.trainingDays = setOf(1, 3, 5)
                } else {
                    error = validation
                }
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
) {
    val mode = exercise?.trackingMode ?: TrackingMode.REPS
    Column {
        EthosExerciseRow(
            illustration = ethosIllustrationRes(exercise?.illustration ?: "ethos_dumbbell_single"),
            title = exercise?.name ?: "Ejercicio",
            subtitle = "${exercise?.type ?: "Rutina"} · Descanso ${item.restSeconds}s",
            trailing = "Quitar",
            modifier = Modifier.clickable(onClick = onRemove),
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallNumberField("Series", item.sets.toString(), Modifier.weight(1f)) {
                onChange(item.copy(sets = it.toIntOrNull()?.coerceAtLeast(1) ?: item.sets))
            }
            if (mode == TrackingMode.TIME) {
                SmallNumberField("Tiempo", item.durationSeconds.toString(), Modifier.weight(1f)) {
                    onChange(item.copy(durationSeconds = it.toIntOrNull()?.coerceAtLeast(5) ?: item.durationSeconds))
                }
            } else {
                SmallTextField("Reps", item.reps, Modifier.weight(1f)) {
                    onChange(item.copy(reps = it.take(8)))
                }
            }
            SmallNumberField("Descanso", item.restSeconds.toString(), Modifier.weight(1f)) {
                onChange(item.copy(restSeconds = it.toIntOrNull()?.coerceAtLeast(0) ?: item.restSeconds))
            }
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
private fun FilterPill(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(42.dp).clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) EthosPrimarySoft else MaterialTheme.colorScheme.surface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun FormField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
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
private fun DayRow(day: String, training: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(48.dp).clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        EthosIllustration(if (training) R.drawable.ethos_dumbbell_single else R.drawable.ethos_plant, size = 34.dp)
        Text(day, Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        Surface(shape = CircleShape, color = if (training) EthosPrimarySoft else MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text(
                if (training) "Entrenar" else "Desc.",
                Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MiniExercise(image: Int, title: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(92.dp).clickable(onClick = onClick), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            EthosIllustration(image, size = 46.dp)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun FlowButtons(backText: String, onBack: () -> Unit, nextText: String, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        EthosSecondaryButton(backText, onBack, Modifier.weight(0.45f))
        EthosPrimaryButton(nextText, onNext, Modifier.weight(1f))
    }
}
