package com.example.app_de_ejercicios.ui.screens.train

import android.app.Activity
import android.view.WindowManager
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.data.EthosStateCodec
import com.example.app_de_ejercicios.data.RoutineExercise
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.TrackingMode
import com.example.app_de_ejercicios.data.WorkoutSession
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosEmptyStateCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.EthosSettingsRow
import com.example.app_de_ejercicios.ui.components.SectionTitle
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import kotlinx.coroutines.delay

@Composable
fun TrainScreen(state: EthosAppState, onChooseRoutine: () -> Unit, onCreateRoutine: () -> Unit, onStartWorkout: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Text("Entrenar", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) }
        if (state.routines.isEmpty()) {
            item {
                EthosEmptyStateCard(
                    illustration = R.drawable.ethos_train_start,
                    title = "Nada por iniciar",
                    description = "Selecciona una rutina o crea una para comenzar tu sesión.",
                    buttonText = "Elegir rutina",
                    onButtonClick = onChooseRoutine,
                    illustrationSize = 182.dp,
                    secondaryAction = { EthosSecondaryButton("Crear rutina", onCreateRoutine) },
                )
            }
        } else {
            item {
                EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        EthosIllustration(R.drawable.ethos_train_start, size = 118.dp)
                        Column(Modifier.weight(1f)) {
                            Text(state.activeRoutine?.name ?: "Rutina lista", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            Text("Sesión preparada con ejercicios, descansos y registro de series.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    EthosPrimaryButton("Comenzar entrenamiento", onClick = onStartWorkout)
                    EthosSecondaryButton("Elegir otra rutina", onClick = onChooseRoutine)
                }
            }
        }
        item {
            SectionTitle("Últimas sesiones")
            Spacer(Modifier.height(10.dp))
            EthosCard(color = MaterialTheme.colorScheme.surface) {
                if (state.sessions.isEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        EthosIllustration(R.drawable.ethos_checklist, size = 72.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Todavía no hay sesiones registradas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Text(
                        "${state.sessions.size} sesiones completadas",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    state.sessions.takeLast(3).reversed().forEach { session ->
                        EthosSettingsRow(
                            icon = Icons.Rounded.Timer,
                            title = session.date,
                            value = "${session.minutes} min · ${session.completedExercises} ejercicios",
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveSessionScreen(state: EthosAppState, onBack: () -> Unit, onFinish: (WorkoutSession) -> Unit) {
    KeepScreenOn()
    val routine = state.activeRoutine
    val exercises = BaseExercises.all + state.customExercises
    val items = routine?.exercises.orEmpty()
    var exerciseIndex by remember { mutableIntStateOf(0) }
    var setIndex by remember { mutableIntStateOf(1) }
    var restRemaining by remember { mutableIntStateOf(0) }
    var timerSeconds by remember { mutableIntStateOf(0) }
    var timerRunning by remember { mutableStateOf(false) }
    var repsInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var resistanceInput by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }

    val item = items.getOrNull(exerciseIndex)
    val exercise = item?.let { configured -> exercises.firstOrNull { it.id == configured.exerciseId } }

    LaunchedEffect(exerciseIndex, item?.durationSeconds) {
        timerSeconds = item?.durationSeconds ?: exercise?.durationSeconds ?: 45
        repsInput = item?.reps.orEmpty()
        weightInput = ""
        resistanceInput = ""
        setIndex = 1
        timerRunning = false
    }
    LaunchedEffect(timerRunning, timerSeconds) {
        if (timerRunning && timerSeconds > 0) {
            delay(1000)
            timerSeconds -= 1
        } else if (timerSeconds == 0) {
            timerRunning = false
        }
    }
    LaunchedEffect(restRemaining) {
        if (restRemaining > 0) {
            delay(1000)
            restRemaining -= 1
        }
    }
    LaunchedEffect(restRemaining, finished) {
        if (restRemaining == 0 && !finished && item != null && exerciseIndex < items.size) {
            timerRunning = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Text("Sesión activa", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
        if (routine == null || item == null || exercise == null) {
            item { EthosEmptyStateCard(R.drawable.ethos_train_start, "Nada por iniciar", "Crea una rutina para comenzar.", "Volver", onBack) }
        } else if (finished) {
            item {
                EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    EthosIllustration(R.drawable.ethos_checklist, size = 112.dp)
                    Text("Entrenamiento completado", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("${routine.name} · ${items.size} ejercicios", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    EthosPrimaryButton("Guardar sesión", onClick = {
                        onFinish(WorkoutSession(EthosStateCodec.newId("session"), routine.id, EthosRepository.todayIso(), routine.durationMinutes, items.size))
                    })
                }
            }
        } else {
            item {
                EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    CurrentExerciseBlock(
                        exercise = exercise,
                        item = item,
                        exerciseNumber = exerciseIndex + 1,
                        totalExercises = items.size,
                        setIndex = setIndex,
                    )
                }
            }
            item {
                NextExerciseBlock(
                    nextItem = items.getOrNull(exerciseIndex + 1),
                    exercises = exercises,
                )
            }
            if (restRemaining > 0) {
                item {
                    EthosCard {
                        Text("Descanso", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("${restRemaining}s", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Respira y prepara la siguiente serie.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        EthosSecondaryButton("Saltar descanso", onClick = { restRemaining = 0 })
                    }
                }
            } else {
                item {
                    ExerciseTrackingCard(
                        exercise = exercise,
                        item = item,
                        timerSeconds = timerSeconds,
                        timerRunning = timerRunning,
                        repsInput = repsInput,
                        weightInput = weightInput,
                        resistanceInput = resistanceInput,
                        onTimerToggle = { timerRunning = !timerRunning },
                        onTimerReset = { timerSeconds = item.durationSeconds },
                        onRepsChange = { repsInput = it },
                        onWeightChange = { weightInput = it },
                        onResistanceChange = { resistanceInput = it },
                    )
                }
                item {
                    EthosPrimaryButton("Completar serie", onClick = {
                        val isLastSet = setIndex >= item.sets
                        val isLastExercise = exerciseIndex >= items.lastIndex
                        when {
                            isLastSet && isLastExercise -> finished = true
                            isLastSet -> {
                                exerciseIndex += 1
                                restRemaining = item.restSeconds
                            }
                            else -> {
                                setIndex += 1
                                restRemaining = item.restSeconds
                            }
                        }
                    })
                    EthosSecondaryButton("Saltar ejercicio", onClick = {
                        if (exerciseIndex >= items.lastIndex) {
                            finished = true
                        } else {
                            exerciseIndex += 1
                            restRemaining = item.restSeconds
                        }
                    })
                    EthosSecondaryButton("Terminar entrenamiento", onClick = { finished = true })
                }
            }
        }
    }
}

@Composable
private fun CurrentExerciseBlock(
    exercise: SavedExercise,
    item: RoutineExercise,
    exerciseNumber: Int,
    totalExercises: Int,
    setIndex: Int,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(128.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Box(contentAlignment = Alignment.Center) {
                EthosIllustration(ethosIllustrationRes(exercise.illustration), size = 122.dp)
            }
        }
        Column(Modifier.weight(1f)) {
            Text("Ejercicio $exerciseNumber de $totalExercises", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(exercise.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(exercise.description.ifBlank { "Movimiento de ${exercise.type.lowercase()} para trabajar ${exercise.mainMuscle.lowercase()}." }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SessionDataPill(Icons.Rounded.SportsGymnastics, "Serie", "$setIndex/${item.sets}", Modifier.weight(1f))
        SessionDataPill(Icons.Rounded.Timer, "Registro", trackingLabel(exercise.trackingMode), Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SessionDataPill(Icons.Rounded.Info, "Músculo", exercise.mainMuscle, Modifier.weight(1f))
        SessionDataPill(Icons.Rounded.Schedule, "Descanso", "${item.restSeconds}s", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Text("Equipo: ${exercise.equipment} · Método: ${exercise.registerMethod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun NextExerciseBlock(nextItem: RoutineExercise?, exercises: List<SavedExercise>) {
    EthosCard(color = MaterialTheme.colorScheme.surface) {
        Text("Después viene", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        val next = nextItem?.let { item -> exercises.firstOrNull { it.id == item.exerciseId } }
        if (next == null) {
            Text("Último ejercicio de la rutina", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Al completar la última serie podrás guardar la sesión.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            EthosExerciseRow(
                ethosIllustrationRes(next.illustration),
                next.name,
                "${next.type} · ${next.mainMuscle} · ${nextItem?.sets ?: 3} series",
                trailing = "${nextItem?.restSeconds ?: next.restSeconds}s",
            )
        }
    }
}

@Composable
private fun SessionDataPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier.height(58.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
            Column(Modifier.padding(start = 8.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExerciseTrackingCard(
    exercise: SavedExercise,
    item: RoutineExercise,
    timerSeconds: Int,
    timerRunning: Boolean,
    repsInput: String,
    weightInput: String,
    resistanceInput: String,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onRepsChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onResistanceChange: (String) -> Unit,
) {
    EthosCard {
        when (exercise.trackingMode) {
            TrackingMode.TIME -> {
                Text("Temporizador", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(formatSeconds(timerSeconds), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Objetivo: ${item.durationSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EthosPrimaryButton(if (timerRunning) "Pausar" else "Iniciar", onTimerToggle, Modifier.weight(1f))
                    EthosSecondaryButton("Reiniciar", onTimerReset, Modifier.weight(1f))
                }
            }
            TrackingMode.WEIGHT_REPS -> {
                Text("Peso + repeticiones", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                InputRow(repsInput, weightInput, onRepsChange, onWeightChange)
            }
            TrackingMode.RESISTANCE -> {
                Text("Resistencia", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                OutlinedTextField(resistanceInput, onResistanceChange, label = { Text("Banda / resistencia") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(repsInput, onRepsChange, label = { Text("Repeticiones") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), singleLine = true)
            }
            TrackingMode.REPS -> {
                Text("Repeticiones", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                OutlinedTextField(repsInput, onRepsChange, label = { Text("Repeticiones") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        }
    }
}

@Composable
private fun InputRow(repsInput: String, weightInput: String, onRepsChange: (String) -> Unit, onWeightChange: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(repsInput, onRepsChange, label = { Text("Reps") }, modifier = Modifier.weight(1f), singleLine = true)
        OutlinedTextField(weightInput, onWeightChange, label = { Text("Peso") }, modifier = Modifier.weight(1f), singleLine = true)
    }
}

@Composable
private fun KeepScreenOn() {
    val activity = LocalContext.current as? Activity
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

private fun formatSeconds(total: Int): String {
    val minutes = total.coerceAtLeast(0) / 60
    val seconds = total.coerceAtLeast(0) % 60
    return "%02d:%02d".format(minutes, seconds)
}

private fun trackingLabel(mode: TrackingMode): String = when (mode) {
    TrackingMode.REPS -> "Reps"
    TrackingMode.TIME -> "Tiempo"
    TrackingMode.WEIGHT_REPS -> "Peso"
    TrackingMode.RESISTANCE -> "Resistencia"
}
