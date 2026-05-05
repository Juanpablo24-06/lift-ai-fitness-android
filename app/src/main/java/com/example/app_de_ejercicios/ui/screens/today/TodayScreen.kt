package com.example.app_de_ejercicios.ui.screens.today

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosQuickActionCard
import com.example.app_de_ejercicios.ui.components.avatarRes
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.theme.EthosPrimarySoft
import kotlin.math.min

@Composable
fun TodayScreen(
    state: EthosAppState,
    onCreateRoutine: () -> Unit,
    onCreateExercise: () -> Unit,
    onAddMeasure: () -> Unit,
    onProgress: () -> Unit,
    onProfile: () -> Unit,
    onStartWorkout: () -> Unit,
) {
    val routine = state.activeRoutine
    val exercises = BaseExercises.all + state.customExercises

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            TodayHeader(
                name = state.profile.name,
                avatar = avatarRes(state.profile.avatar),
                onAvatarClick = onProfile,
            )
        }
        item { WeeklyStreak(streak = min(state.sessions.size, 7)) }
        if (routine != null) {
            item { TodayPlanCard(routine = routine, exercises = exercises, onStartWorkout = onStartWorkout) }
        } else {
            item { TodayEmptyState(onCreateRoutine) }
            item { QuickActions(onCreateRoutine, onCreateExercise, onProgress) }
        }
    }
}

@Composable
private fun TodayHeader(name: String, avatar: Int, onAvatarClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "¡Hola${name.takeIf { it.isNotBlank() }?.let { ", $it" }.orEmpty()}!",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tu plan del día empieza aquí.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(EthosPrimarySoft)
                .clickable(onClick = onAvatarClick),
            contentAlignment = Alignment.Center,
        ) {
            EthosIllustration(avatar, size = 48.dp)
        }
    }
}

@Composable
private fun WeeklyStreak(streak: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(EthosPrimarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(
                        text = "Racha semanal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (streak > 0) "$streak días" else "0 días",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (streak > 0) "Sigues en marcha" else "Empieza hoy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(7) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(if (index < min(streak, 7)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh),
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayEmptyState(onCreateRoutine: () -> Unit) {
    EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            EthosIllustration(R.drawable.ethos_home_equipment, size = 182.dp)
            Text(
                text = "Aún no tienes un plan para hoy",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Crea una rutina y verás aquí tu sesión del día, el tiempo estimado y tus ejercicios.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            EthosPrimaryButton("Crear rutina", onCreateRoutine)
        }
    }
}

@Composable
private fun TodayPlanCard(
    routine: SavedRoutine,
    exercises: List<SavedExercise>,
    onStartWorkout: () -> Unit,
) {
    val routineExercises = routine.exercises
        .mapNotNull { item ->
            exercises.firstOrNull { it.id == item.exerciseId }?.let { exercise -> exercise to item }
        }
        .take(4)
    val estimatedCalories = (routine.durationMinutes * 6 + routine.exercises.size * 15).coerceAtLeast(180)

    EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Plan de hoy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${routine.objective} · ${routine.level}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            EthosIllustration(R.drawable.ethos_home_equipment, size = 108.dp)
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            PlanPill("Duración", "${routine.durationMinutes} min", Modifier.weight(1f))
            PlanPill("Calorías", "~$estimatedCalories kcal", Modifier.weight(1f))
            PlanPill("Horario", routine.suggestedTime, Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            routineExercises.forEach { (exercise, item) ->
                EthosExerciseRow(
                    illustration = ethosIllustrationRes(exercise.illustration),
                    title = exercise.name,
                    subtitle = "${exercise.type} · ${item.sets} x ${item.reps.ifBlank { "${item.durationSeconds} s" }}",
                    trailing = "${item.restSeconds}s",
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        EthosPrimaryButton("Empezar entrenamiento", onStartWorkout)
    }
}

@Composable
private fun PlanPill(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(64.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun QuickActions(
    onCreateRoutine: () -> Unit,
    onCreateExercise: () -> Unit,
    onProgress: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Acciones rápidas",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.weight(1f).clickable(onClick = onCreateRoutine),
            ) {
                EthosQuickActionCard(Icons.Rounded.Add, "Nueva rutina", modifier = Modifier.fillMaxWidth())
            }
            Box(
                modifier = Modifier.weight(1f).clickable(onClick = onCreateExercise),
            ) {
                EthosQuickActionCard(Icons.Rounded.FitnessCenter, "Nuevo ejercicio", modifier = Modifier.fillMaxWidth())
            }
            Box(
                modifier = Modifier.weight(1f).clickable(onClick = onProgress),
            ) {
                EthosQuickActionCard(Icons.Rounded.BarChart, "Ver progreso", modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
