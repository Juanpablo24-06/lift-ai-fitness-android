package com.juan.lift.ui.screens.routines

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.WorkoutSession
import com.juan.lift.data.toIsoDateOrNull
import com.juan.lift.ui.components.routineCardOrigin
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import com.juan.lift.domain.routines.*
import com.juan.lift.ui.MainOverviewViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RoutinesScreen(
    state: LiftAppState,
    model: MainOverviewViewModel,
    activeSessionRoutineId: String? = null,
    onBack: () -> Unit,
    onCreateRoutine: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onStartRoutine: (String) -> Unit,
) {
    val overview by model.uiState.collectAsStateWithLifecycle()
    val routineSectionState = overview.routines

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { RoutinesHeader(onBack = onBack) }
        routinesSectionItems(
            sectionState = routineSectionState,
            state = state,
            onCreateRoutine = onCreateRoutine,
            onOpenRoutine = onOpenRoutine,
            onToggleRoutine = onToggleRoutine,
            onStartRoutine = onStartRoutine,
            activeSessionRoutineId = activeSessionRoutineId,
        )
    }
}

internal fun LazyListScope.routinesSectionItems(
    sectionState: RoutineSectionState,
    state: LiftAppState,
    onCreateRoutine: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onStartRoutine: (String) -> Unit,
    activeSessionRoutineId: String? = null,
    showSectionTitle: Boolean = false,
    showCreateActions: Boolean = true,
    showReadySummary: Boolean = true,
) {
    if (showSectionTitle) item { RoutinesSectionHeader() }

    if (state.routines.isEmpty()) {
        item { RoutinesEmptyState(onCreateRoutine = onCreateRoutine, showCreateAction = showCreateActions) }
    } else {
        if (showReadySummary) {
            item {
                RoutineReadySummary(
                    count = sectionState.activeCount,
                    onCreateRoutine = onCreateRoutine,
                    showCreateAction = showCreateActions,
                )
            }
        }
        items(sectionState.orderedRoutines, key = { it.id }, contentType = { "routine-card" }) { routine ->
            RoutinePlanningCard(
                routine = routine,
                onOpenRoutine = onOpenRoutine,
                onToggleRoutine = onToggleRoutine,
                onStartRoutine = onStartRoutine,
                isToday = routine.routineStatus(sectionState.today) == RoutineStatus.ACTIVE && sectionState.today.dayOfWeek.value in routine.trainingDays,
                status = routine.routineStatus(sectionState.today),
                today = sectionState.today,
                completedSession = state.sessions.lastOrNull { it.routineId == routine.id && it.date == sectionState.today.toString() },
                sessionRunning = activeSessionRoutineId == routine.id,
            )
        }
    }
}

@Composable
private fun RoutinesEmptyState(onCreateRoutine: () -> Unit, showCreateAction: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sin rutinas guardadas", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(
                    if (showCreateAction) {
                        "Crea un plan simple, añade calentamiento si lo necesitas y deja los ejercicios listos para empezar desde Entrenar."
                    } else {
                        "Crea tu primer plan desde el botón + para tenerlo listo aquí."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (showCreateAction) {
                    Spacer(Modifier.height(4.dp))
                    LiftPrimaryButton("Crear rutina", onCreateRoutine, icon = Icons.Rounded.Add)
                }
            }
            LiftIllustration(R.drawable.lift_routine_notebook, size = 92.dp)
        }
    }
}

@Composable
private fun RoutinesSectionHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "Rutinas",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Gestiona tus planes sin salir de Entrenar.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RoutinesHeader(onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(46.dp).noRippleClickable(onClick = onBack),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
            }
        }
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text("Rutinas", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Gestiona tus planes de entrenamiento.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RoutineReadySummary(count: Int, onCreateRoutine: () -> Unit, showCreateAction: Boolean) {
    val label = if (count == 1) "1 rutina activa" else "$count rutinas activas"
    val supportingText = if (count == 0) {
        "No hay una rutina vigente hoy. Tus planes siguen guardados."
    } else {
        "Tu semana tiene un plan listo."
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = liftTintedSurface(LiftAccentMint, darkAlpha = 0.09f),
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.padding(start = 18.dp, top = 18.dp, end = 14.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(supportingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (showCreateAction) {
                Surface(modifier = Modifier.size(54.dp).noRippleClickable(onClick = onCreateRoutine), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Crear rutina", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutinePlanningCard(
    routine: SavedRoutine,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onStartRoutine: (String) -> Unit,
    isToday: Boolean,
    status: RoutineStatus,
    today: LocalDate,
    completedSession: WorkoutSession?,
    sessionRunning: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().routineCardOrigin(routine.id)
            .noRippleClickable {
                onOpenRoutine(routine.id)
            },
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        RoutinePlanHero(
            routine = routine,
            sessionRunning = sessionRunning,
            completedToday = completedSession != null,
            onToggle = { onToggleRoutine(routine.id, !(routine.isEnabled && routine.hasTrainingDays)) },
            onStart = { onStartRoutine(routine.id) },
        )
    }
}

@Composable
internal fun RoutineToggle(checked: Boolean, accent: Color, routineName: String, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(54.dp)
            .height(48.dp)
            .semantics {
                role = Role.Switch
                contentDescription = "Activar o pausar $routineName"
                stateDescription = if (checked) "Activa" else "Pausada"
            }
            .noRippleClickable(onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
    Surface(
        modifier = Modifier.width(54.dp).height(32.dp),
        shape = CircleShape,
        color = if (checked) accent else MaterialTheme.colorScheme.surfaceContainerHighest,
        shadowElevation = 0.dp,
    ) {
        Box(Modifier.padding(3.dp)) {
            Box(
                modifier = Modifier
                    .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary),
            )
        }
    }
    }
}

internal fun routineStatusLabel(status: RoutineStatus): String = when (status) {
    RoutineStatus.ACTIVE -> "Activa"
    RoutineStatus.PAUSED -> "Pausada"
    RoutineStatus.FUTURE -> "Futura"
    RoutineStatus.EXPIRED -> "Vencida"
    RoutineStatus.NO_DAYS -> "Sin días"
}

internal fun routineStartLabel(status: RoutineStatus): String = when (status) {
    RoutineStatus.PAUSED -> "Activar y comenzar"
    RoutineStatus.FUTURE, RoutineStatus.EXPIRED -> "Comenzar ahora"
    RoutineStatus.NO_DAYS -> "Elegir días"
    RoutineStatus.ACTIVE -> "Comenzar"
}

internal fun routineStartLabel(status: RoutineStatus, hasExercises: Boolean): String = when {
    !hasExercises && status == RoutineStatus.NO_DAYS -> "Completar rutina"
    !hasExercises -> "Añadir ejercicios"
    else -> routineStartLabel(status)
}

internal fun routineStatusAccent(status: RoutineStatus): Color = when (status) {
    RoutineStatus.ACTIVE -> LiftAccentMint
    RoutineStatus.PAUSED -> LiftAccentViolet
    RoutineStatus.FUTURE -> LiftAccentOrange
    RoutineStatus.EXPIRED -> LiftAccentViolet
    RoutineStatus.NO_DAYS -> LiftAccentViolet
}

private val routineMonths = listOf("ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC")
