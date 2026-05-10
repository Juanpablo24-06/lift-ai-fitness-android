package com.example.app_de_ejercicios.ui.screens.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.data.toIsoDateOrNull
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentBlue
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentMint
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosSoftSurface
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private var hasPlayedTodayEntrance = false

@Composable
fun TodayScreen(
    state: EthosAppState,
    onCreateRoutine: () -> Unit,
    onOpenLibrary: () -> Unit,
    onAddMeasure: () -> Unit,
    onStartWorkout: () -> Unit,
) {
    val shouldAnimateEntrance = remember { !hasPlayedTodayEntrance }
    var contentVisible by remember { mutableStateOf(!shouldAnimateEntrance) }
    LaunchedEffect(Unit) {
        if (shouldAnimateEntrance) {
            contentVisible = true
            hasPlayedTodayEntrance = true
        }
    }

    val routine = state.activeRoutine
    val exercises = remember(state.customExercises) { BaseExercises.all + state.customExercises }
    val completedToday = routine != null && state.sessions.any { session ->
        session.routineId == routine.id && session.date == EthosRepository.todayIso()
    }
    val weekStatus = remember(state.routines, state.sessions) { activeWeekStatus(state) }
    val nextExercise = routine?.exercises
        ?.firstOrNull()
        ?.let { item -> exercises.firstOrNull { it.id == item.exerciseId } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ethosBlueSurface()),
        contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 0 else 0, animate = shouldAnimateEntrance) {
                TodayHeader(name = state.profile.name.ifBlank { "Mateo" })
            }
        }
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 70 else 0, animate = shouldAnimateEntrance) {
                TodaySessionCard(
                    routine = routine,
                    completedToday = completedToday,
                    onPrimaryAction = when {
                        routine == null -> onCreateRoutine
                        completedToday -> onStartWorkout
                        else -> onStartWorkout
                    },
                )
            }
        }
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 140 else 0, animate = shouldAnimateEntrance) {
                ActiveWeekCard(
                    weekStatus = weekStatus,
                )
            }
        }
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 210 else 0, animate = shouldAnimateEntrance) {
                NextStepCard(
                    exercise = nextExercise,
                    onClick = if (routine == null) onOpenLibrary else onStartWorkout,
                )
            }
        }
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 280 else 0, animate = shouldAnimateEntrance) {
                TodayProgressCards(
                    state = state,
                    onAddMeasure = onAddMeasure,
                )
            }
        }
    }

}

@Composable
private fun EntranceItem(
    visible: Boolean,
    delayMillis: Int,
    animate: Boolean,
    content: @Composable () -> Unit,
) {
    if (!animate) {
        content()
        return
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 320, delayMillis = delayMillis)) +
            scaleIn(
                initialScale = 0.965f,
                animationSpec = tween(durationMillis = 360, delayMillis = delayMillis, easing = FastOutSlowInEasing),
            ) +
            slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = tween(durationMillis = 360, delayMillis = delayMillis, easing = FastOutSlowInEasing),
            ),
    ) {
        content()
    }
}

@Composable
private fun TodayHeader(name: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Hola, $name",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tu rutina está lista.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(22.dp))
            InfoPill(
                text = todayLabel(),
                icon = Icons.Rounded.CalendarToday,
                accent = EthosAccentGreen,
            )
        }
    }
}

@Composable
private fun TodaySessionCard(
    routine: SavedRoutine?,
    completedToday: Boolean,
    onPrimaryAction: () -> Unit,
) {
    val title = routine?.name ?: "Cuerpo completo"
    val label = if (routine == null) "Sesión sugerida" else if (completedToday) "Sesión completada" else "Sesión de hoy"
    val buttonText = if (routine == null) "Crear rutina" else if (completedToday) "Repetir" else "Empezar"
    val duration = routine?.durationMinutes?.let { "$it min" } ?: "38 min"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(318.dp)
            .padding(top = 4.dp, bottom = 4.dp),
    ) {
        TrainingIllustrationSlot(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 38.dp, y = 12.dp)
                .width(230.dp)
                .height(276.dp),
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .width(232.dp)
                .padding(top = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(46.dp))
            Text(
                text = title,
                style = if (title.length > 16) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(y = (-70).dp),
        ) {
            InfoPill(duration, Icons.Rounded.AccessTime, EthosAccentBlue)
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .width(156.dp)
                .height(52.dp)
                .noRippleClickable(onClick = onPrimaryAction),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(6.dp))
                Text(buttonText, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ActiveWeekCard(weekStatus: List<WeekDayStatus>) {
    val target = weekStatus.count { it.planned }
    val completed = weekStatus.count { it.completed }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = ethosSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column {
                Text("Semana", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                if (target == 0) {
                    Text("Sin plan", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(completed.toString(), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Text("de $target días", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                weekStatus.forEach { day ->
                    val color = when {
                        day.completed -> EthosAccentGreen
                        day.missed -> EthosAccentOrange
                        day.planned -> MaterialTheme.colorScheme.surfaceContainerHighest
                        else -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                weekStatus.forEach { day ->
                    Text(day.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private data class WeekDayStatus(
    val label: String,
    val planned: Boolean,
    val completed: Boolean,
    val missed: Boolean,
)

private fun activeWeekStatus(state: EthosAppState): List<WeekDayStatus> {
    val today = LocalDate.now()
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val labels = listOf("L", "M", "M", "J", "V", "S", "D")
    return labels.mapIndexed { index, label ->
        val date = monday.plusDays(index.toLong())
        val plannedRoutineIds = state.routines
            .filter { routine -> routine.isActiveOn(date) && date.dayOfWeek.value in routine.trainingDays }
            .map { it.id }
            .toSet()
        val completed = state.sessions.any { session ->
            session.routineId in plannedRoutineIds && session.date.toIsoDateOrNull() == date
        }
        WeekDayStatus(
            label = label,
            planned = plannedRoutineIds.isNotEmpty(),
            completed = completed,
            missed = plannedRoutineIds.isNotEmpty() && date.isBefore(today) && !completed,
        )
    }
}

@Composable
private fun NextStepCard(exercise: SavedExercise?, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = ethosSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(exercise?.illustration?.let(::ethosIllustrationRes) ?: R.drawable.ethos_dumbbell_single),
                    contentDescription = null,
                    modifier = Modifier.size(68.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Próximo paso",
                    style = MaterialTheme.typography.titleSmall,
                    color = EthosAccentViolet,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    exercise?.name ?: "Elegir rutina",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
private fun TodayProgressCards(state: EthosAppState, onAddMeasure: () -> Unit) {
    val totalMinutes = state.sessions.sumOf { it.minutes }
    val streak = state.sessions.size.coerceAtMost(14)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Progreso",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProgressMiniCard("Sesiones", state.sessions.size.toString(), Icons.Rounded.CalendarToday, EthosAccentGreen, Modifier.weight(1f))
            ProgressMiniCard("Minutos", totalMinutes.toString(), Icons.Rounded.AccessTime, EthosAccentBlue, Modifier.weight(1f))
            ProgressMiniCard("Racha", streak.toString(), Icons.Rounded.LocalFireDepartment, EthosAccentOrange, Modifier.weight(1f))
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .noRippleClickable(onClick = onAddMeasure),
            shape = MaterialTheme.shapes.large,
            color = ethosSoftSurface(),
            shadowElevation = 0.dp,
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text("Medidas", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(
                        if (state.measures.isEmpty()) "Añade tu primera medida." else "Último registro: ${state.measures.last().date}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressMiniCard(title: String, value: String, icon: ImageVector, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(104.dp), shape = MaterialTheme.shapes.large, color = ethosSoftSurface(), shadowElevation = 0.dp) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun InfoPill(text: String, icon: ImageVector, accent: Color) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest, shadowElevation = 0.dp) {
        Row(Modifier.widthIn(min = 88.dp).padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TrainingIllustrationSlot(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val blob = Path().apply {
                moveTo(w * 0.48f, h * 0.1f)
                cubicTo(w * 0.82f, h * 0.02f, w * 1.05f, h * 0.36f, w * 0.9f, h * 0.68f)
                cubicTo(w * 0.72f, h * 0.96f, w * 0.32f, h * 0.9f, w * 0.18f, h * 0.62f)
                cubicTo(w * 0.04f, h * 0.34f, w * 0.2f, h * 0.16f, w * 0.48f, h * 0.1f)
                close()
            }
            drawPath(blob, EthosAccentMint.copy(alpha = 0.16f))
            drawSparkle(EthosAccentOrange, center = Offset(w * 0.9f, h * 0.22f), radius = 8f)
            drawSparkle(EthosAccentGreen, center = Offset(w * 0.22f, h * 0.28f), radius = 7f)
        }
        Image(
            painter = painterResource(R.drawable.ethos_session_character_mat_card),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

private fun DrawScope.drawSparkle(color: Color, center: Offset, radius: Float) {
    val sparkle = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.34f, center.y - radius * 0.34f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.34f, center.y + radius * 0.34f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.34f, center.y + radius * 0.34f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.34f, center.y - radius * 0.34f)
        close()
    }
    drawPath(sparkle, color)
}

private fun todayLabel(): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("es-ES"))
    return LocalDate.now().format(formatter).replaceFirstChar { it.uppercase() }
}
