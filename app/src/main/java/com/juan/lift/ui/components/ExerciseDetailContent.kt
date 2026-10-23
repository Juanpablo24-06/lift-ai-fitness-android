package com.juan.lift.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.WorkoutExerciseLog
import com.juan.lift.data.TrackingMode
import com.juan.lift.data.actualCompletedDurationSeconds
import com.juan.lift.data.actualCompletedRepCount
import com.juan.lift.data.completedSetCount
import com.juan.lift.data.countLabel
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface

@Composable
fun LiftExerciseDetailScreen(
    exercise: SavedExercise,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 24.dp,
    state: LiftAppState? = null,
    onOpenRoutine: (String) -> Unit = {},
    sharedMotionKey: String = "exercise:${exercise.id}",
) {
    val history = remember(exercise.id, state?.sessions) {
        state
            ?.sessions
            .orEmpty()
            .asReversed()
            .mapNotNull { session ->
                session.exerciseLogs
                    .filter { it.exerciseId == exercise.id }
                    .takeIf { it.isNotEmpty() }
                    ?.let { logs -> ExerciseHistoryEntry(session.date, session.routineId, logs) }
            }
        }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(44.dp).noRippleClickable(onClick = onBack),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shadowElevation = 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Ejercicio", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Text(exercise.name, modifier = Modifier.sharedLiftText("$sharedMotionKey:name"), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.sharedLiftElement("$sharedMotionKey:visual")) { ExerciseHeroThumb(exercise = exercise) }
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text(
                                text = "${if (exercise.isCustom) "Creado por ti" else exercise.type} · ${exercise.mainMuscle}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(exercise.equipment, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (exercise.secondaryMuscles.isNotBlank()) {
                                Text("También: ${exercise.secondaryMuscles}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Text(
                        exercise.description.ifBlank {
                            "Consulta el tipo de registro y la configuración sugerida antes de añadirlo a una rutina."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ExerciseStat(Icons.Rounded.SportsGymnastics, "Series", exercise.defaultSets.toString(), Modifier.weight(1f))
                ExerciseStat(Icons.Rounded.Timer, "Qué registrar", trackingLabel(exercise.trackingMode), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ExerciseStat(Icons.Rounded.Schedule, "Descanso", formatExerciseDuration(exercise.restSeconds), Modifier.weight(1f))
                ExerciseStat(Icons.Rounded.Info, "Dificultad", exercise.difficulty.ifBlank { "Sin definir" }, Modifier.weight(1f))
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(LiftAccentMint, darkAlpha = 0.08f), shadowElevation = 0.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Uso sugerido", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(
                        exerciseUsageSummary(exercise),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cómo hacerlo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    val instructions = exercise.instructions.map(String::trim).filter(String::isNotBlank)
                    if (instructions.isEmpty()) {
                        Text("No hay claves guardadas para este ejercicio todavía.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        instructions.forEachIndexed { index, instruction ->
                            Text("${index + 1}. $instruction", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Historial",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
        if (history.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Text(
                        "Todavía no hay registros de este ejercicio.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(history.size, key = { index -> "${history[index].date}-${history[index].routineId}-$index" }) { index ->
                val entry = history[index]
                val routine = state?.routines?.firstOrNull { it.id == entry.routineId }
                val isFree = entry.routineId == "free"
                val routineAvailable = routine != null
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .noRippleClickable(
                            enabled = routineAvailable,
                            onClick = { routine?.let { onOpenRoutine(it.id) } },
                        ),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                entry.date,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                when {
                                    routine != null -> routine.name
                                    isFree -> "Sesión libre"
                                    else -> "Rutina eliminada"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (routineAvailable || isFree) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                            )
                            Text(
                                historySummary(entry.logs),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            entry.logs
                                .map { it.note.trim() }
                                .filter { it.isNotBlank() }
                                .distinct()
                                .joinToString("\n")
                                .takeIf { it.isNotBlank() }
                                ?.let { note ->
                                    Text(
                                        note,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                        }
                        if (routineAvailable) {
                            Text(
                                "Abrir",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        } else if (!isFree) {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = "Rutina eliminada e inaccesible",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ExerciseHistoryEntry(
    val date: String,
    val routineId: String,
    val logs: List<WorkoutExerciseLog>,
)

private fun historySummary(logs: List<WorkoutExerciseLog>): String {
    val sets = logs.sumOf { it.completedSetCount() }
    val reps = logs.sumOf { it.actualCompletedRepCount() }
    val duration = logs.sumOf { it.actualCompletedDurationSeconds() }
    return buildList {
        add("$sets ${if (sets == 1) "serie" else "series"}")
        if (reps > 0) add("$reps reps")
        if (duration > 0) add("${duration}s")
        logs.map { it.weightText }.lastOrNull { it.isNotBlank() }?.let(::add)
        logs.map { it.distanceText }.lastOrNull { it.isNotBlank() }?.let(::add)
    }.joinToString(" · ")
}

@Composable
private fun ExerciseHeroThumb(exercise: SavedExercise) {
    ExerciseVisual(exercise = exercise, size = 92.dp)
}

@Composable
private fun ExerciseStat(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier.heightIn(min = 82.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentOrange, darkAlpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = LiftAccentOrange, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f).padding(start = 10.dp, top = 12.dp, bottom = 12.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private fun exerciseUsageSummary(exercise: SavedExercise): String = buildList {
    add(countLabel(exercise.defaultSets, "serie", "series"))
    when (exercise.trackingMode) {
        TrackingMode.DURATION -> add(formatExerciseDuration(exercise.durationSeconds))
        TrackingMode.WEIGHT_REPS -> {
            add("${exercise.defaultReps} reps")
            add("peso")
        }
        TrackingMode.BODYWEIGHT_REPS -> add("${exercise.defaultReps} reps")
        TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> {
            add("${exercise.defaultReps} reps")
            add("peso añadido")
        }
        TrackingMode.BODYWEIGHT_ASSISTED -> {
            add("${exercise.defaultReps} reps")
            add("asistencia")
        }
        TrackingMode.DURATION_WEIGHT -> {
            add(formatExerciseDuration(exercise.durationSeconds))
            add("peso")
        }
        TrackingMode.DISTANCE_DURATION -> {
            add("distancia")
            add(formatExerciseDuration(exercise.durationSeconds))
        }
        TrackingMode.WEIGHT_DISTANCE -> {
            add("peso")
            add("distancia")
        }
    }
    add("descanso ${formatExerciseDuration(exercise.restSeconds)}")
}.joinToString(" · ")

private fun formatExerciseDuration(totalSeconds: Int): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    val minutesPart = seconds / 60
    val secondsPart = seconds % 60
    return when {
        minutesPart == 0 -> "${secondsPart} s"
        secondsPart == 0 -> "$minutesPart min"
        else -> "$minutesPart min $secondsPart s"
    }
}

private fun trackingLabel(mode: TrackingMode): String = when (mode) {
    TrackingMode.WEIGHT_REPS -> "Peso + reps"
    TrackingMode.BODYWEIGHT_REPS -> "Reps"
    TrackingMode.BODYWEIGHT_ADDED_WEIGHT -> "Peso añadido"
    TrackingMode.BODYWEIGHT_ASSISTED -> "Asistencia"
    TrackingMode.DURATION -> "Duración"
    TrackingMode.DURATION_WEIGHT -> "Duración + peso"
    TrackingMode.DISTANCE_DURATION -> "Distancia + duración"
    TrackingMode.WEIGHT_DISTANCE -> "Peso + distancia"
}
