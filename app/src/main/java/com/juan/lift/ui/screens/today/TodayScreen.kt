package com.juan.lift.ui.screens.today

import com.juan.lift.ui.TodayUiState
import com.juan.lift.ui.MainOverviewViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.juan.lift.ui.components.sharedLiftElement
import com.juan.lift.ui.components.sharedLiftText
import com.juan.lift.data.routineForSession
import com.juan.lift.ui.components.ScreenMotionMillis
import com.juan.lift.ui.components.ScreenMotionEasing
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.WeekDayStatus
import com.juan.lift.data.WeekDayTrainingState
import com.juan.lift.data.WorkoutSession
import com.juan.lift.data.actualCompletedExerciseCount
import com.juan.lift.data.actualCompletedSetCount
import com.juan.lift.data.actualMinutes
import com.juan.lift.data.completedSetCount
import com.juan.lift.data.progressCardDate
import com.juan.lift.data.countLabel
import com.juan.lift.data.progressSummary
import com.juan.lift.data.routineForDate
import com.juan.lift.data.weeklyTrainingStatus
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.DoneColor
import com.juan.lift.ui.theme.LiftAccentBlue
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftSoftSurface
import com.juan.lift.ui.theme.liftTintedSurface
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    model: MainOverviewViewModel,
    onOpenTrain: () -> Unit,
    onCreateRoutine: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenProgressSessions: () -> Unit,
    onOpenProgressTime: () -> Unit,
    onOpenProgressStreak: () -> Unit,
    onOpenProgressVolume: () -> Unit,
    onOpenWeek: () -> Unit,
    activeSessionRoutineId: String? = null,
    activeSessionPaused: Boolean = false,
    contentBottomPadding: androidx.compose.ui.unit.Dp = BottomNavClearance,
) {
    val overview by model.uiState.collectAsStateWithLifecycle()
    val state = overview.today
    val routine = state.routine
    val weekStatus = state.week
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = contentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            TodayHeader(name = state.name, today = state.today)
        }
        item {
            TodaySessionCard(
                routine = routine,
                hasSavedRoutines = state.hasSavedRoutines,
                recoveryDay = state.recoveryDay,
                completedToday = state.completedToday,
                running = state.running,
                paused = activeSessionPaused,
                onPrimaryAction = when {
                    routine == null && !state.hasSavedRoutines -> onCreateRoutine
                    routine == null -> onOpenTrain
                    else -> { { onStartRoutine(routine.id) } }
                },
            )
        }
        item {
            ActiveWeekCard(
                weekStatus = weekStatus,
                onClick = when {
                    weekStatus.any { it.planned } -> onOpenWeek
                    !state.hasSavedRoutines -> onCreateRoutine
                    else -> onOpenTrain
                },
            )
        }
        item {
            TodayProgressCards(
                state = state,
                onOpenSessions = onOpenProgressSessions,
                onOpenVolume = onOpenProgressVolume,
            )
        }
    }
}

@Composable
private fun TodayHeader(name: String, today: LocalDate) {
    val greeting = name.trim().takeIf { it.isNotBlank() }?.let { "Hola, $it" } ?: "Hola"
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(14.dp))
            InfoPill(
                text = todayLabel(today),
                icon = Icons.Rounded.CalendarToday,
                accent = LiftAccentBlue,
            )
        }
    }
}

@Composable
private fun TodaySessionCard(
    routine: SavedRoutine?,
    hasSavedRoutines: Boolean,
    recoveryDay: Boolean,
    completedToday: Boolean,
    running: Boolean,
    paused: Boolean,
    onPrimaryAction: () -> Unit,
) {
    val title = routine?.name ?: when {
        recoveryDay -> "Día de recuperación"
        hasSavedRoutines -> "Elige una rutina para hoy"
        else -> "Crea tu primera rutina"
    }
    val label = when {
        running -> if (paused) "Sesión pausada" else "Sesión en curso"
        routine != null && completedToday -> "Sesión completada"
        routine != null -> "Sesión de hoy"
        recoveryDay -> "Sin entrenamiento planificado"
        else -> "Sin rutina activa"
    }
    val buttonText = if (routine == null) {
        if (hasSavedRoutines) "Ver rutinas" else "Crear rutina"
    } else if (running) {
        "Continuar"
    } else if (completedToday) {
        "Repetir"
    } else {
        "Empezar"
    }
    val emptyDescription = when {
        recoveryDay -> "Tu plan no tiene entrenamiento hoy. Descansa o elige otra rutina desde Entrenar."
        hasSavedRoutines -> "Activa una rutina para que Lift te indique qué toca hoy."
        else -> "Define tus días y ejercicios para empezar con un plan claro."
    }
    val duration = routine?.durationMinutes?.let { "$it min" }
    val actionColor = MaterialTheme.colorScheme.primary
    val actionIcon = if (routine == null) Icons.Rounded.FitnessCenter else Icons.Rounded.PlayArrow

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Start)
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = actionColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = actionColor,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = title,
                modifier = Modifier.sharedLiftText("session:${routine?.id}:name", enabled = routine != null),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            if (routine == null) {
                Text(
                    text = emptyDescription,
                    modifier = Modifier.padding(top = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (duration != null) InfoPill(duration, Icons.Rounded.AccessTime, LiftAccentMint)
                Surface(
                    modifier = Modifier
                        .widthIn(min = 148.dp)
                        .heightIn(min = 52.dp)
                        .noRippleClickable(motionColor = actionColor, onClick = onPrimaryAction)
                        .semantics {
                            role = Role.Button
                            contentDescription = "$buttonText: $title"
                        },
                    shape = CircleShape,
                    color = actionColor,
                    shadowElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(actionIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(buttonText, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            TrainingIllustrationSlot(
                modifier = Modifier
                    .weight(0.7f)
                    .height(174.dp),
            )
        }
    }
}

@Composable
private fun ActiveWeekCard(weekStatus: List<WeekDayStatus>, onClick: () -> Unit) {
    val today = LocalDate.now()
    val targetDays = weekStatus.count { it.planned }
    val completedDays = weekStatus.count { it.trainingState(today) == WeekDayTrainingState.DONE }
    val realMinutes = weekStatus.sumOf { it.actualMinutes }
    val hasPlan = targetDays > 0
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = if (hasPlan) {
                    "Tu semana: $completedDays de ${countLabel(targetDays, "día", "días")} ${if (targetDays == 1) "completado" else "completados"}, ${countLabel(realMinutes, "minuto", "minutos")}. Abrir detalle."
                } else {
                    "Tu semana no tiene un plan activo. Abrir Entrenar para crear o activar una rutina."
                }
            },
        shape = MaterialTheme.shapes.extraLarge,
        color = liftSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tu semana", modifier = Modifier.sharedLiftText("week:title"), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (targetDays == 0) {
                        Text(
                            if (realMinutes > 0) "Sin plan activo" else "Tu semana empieza aquí",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LiftAccentBlue,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Text(completedDays.toString(), modifier = Modifier.sharedLiftText("week:${weekStatus.first().date}:completed"), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Text("de ${countLabel(targetDays, "día", "días")}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    }
                    if (hasPlan) {
                        Spacer(Modifier.width(14.dp))
                        Box(
                            Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)),
                        )
                        Spacer(Modifier.width(14.dp))
                    }
                    Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("$realMinutes min", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            }
            if (!hasPlan) {
                Text(
                    if (realMinutes > 0) {
                        "Registraste actividad, pero todavía no tienes una rutina activa."
                    } else {
                        "Crea o activa una rutina para ver tus días y tu progreso aquí."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            WeekDotStrip(weekStatus = weekStatus, today = today)
            if (hasPlan) WeekLegend()
        }
    }
}

@Composable
private fun WeekDotStrip(weekStatus: List<WeekDayStatus>, today: LocalDate) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        weekStatus.forEach { day ->
            val active = day.trainingState(today) != WeekDayTrainingState.EMPTY
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .sharedLiftElement("week:day:${day.date}:mark")
                        .size(if (day.date == today) 16.dp else 13.dp)
                        .clip(CircleShape)
                        .background(if (active) weekStatusColor(day, today) else MaterialTheme.colorScheme.surfaceContainerHighest),
                )
                Text(
                    day.label,
                    modifier = Modifier.sharedLiftText("week:day:${day.date}:label"),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (day.date == today) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (day.date == today) FontWeight.Bold else FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun WeekBarChart(
    weekStatus: List<WeekDayStatus>,
    today: LocalDate,
    scaleMax: Int,
    selectedDate: LocalDate? = null,
    onDaySelected: (WeekDayStatus) -> Unit = {},
) {
    val midValue = weekChartMidValue(scaleMax)
    val chartAlpha = 1f
    Column {
        Row(Modifier.fillMaxWidth().height(132.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 4.dp, end = 8.dp),
            ) {
                WeekChartGuideLines(maxValue = scaleMax, midValue = midValue, alpha = chartAlpha)
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    weekStatus.forEachIndexed { index, day ->
                        WeekDayBar(
                            day = day,
                            today = today,
                            scaleMax = scaleMax,
                            selected = day.date == selectedDate,
                            onClick = { onDaySelected(day) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            WeekTimeAxis(maxValue = scaleMax, midValue = midValue, modifier = Modifier.width(46.dp).fillMaxHeight().alpha(chartAlpha))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                weekStatus.forEach { day ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val selected = day.date == selectedDate
                        val selectionAccent = weekDetailAccent(day, today)
                        Text(
                            day.label,
                            modifier = Modifier
                                .sharedLiftText("week:day:${day.date}:label")
                                .clip(CircleShape)
                                .background(
                                    if (selected) selectionAccent.copy(alpha = 0.16f) else Color.Transparent,
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected || day.date == today) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected || day.date == today) FontWeight.Bold else FontWeight.SemiBold,
                        )
                    }
                }
            }
            Spacer(Modifier.width(46.dp))
        }
    }
}

@Composable
private fun WeekChartGuideLines(maxValue: Int, midValue: Int, alpha: Float) {
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f)
    Canvas(Modifier.fillMaxSize()) {
        if (maxValue <= 0) return@Canvas
        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 9f), 0f)
        val barMaxHeight = weekChartBarMaxHeight.toPx()
        val top = size.height - barMaxHeight
        val middle = size.height - barMaxHeight * (midValue.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
        drawLine(
            color = lineColor.copy(alpha = lineColor.alpha * alpha),
            start = Offset(0f, top),
            end = Offset(size.width, top),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = dash,
        )
        drawLine(
            color = lineColor.copy(alpha = lineColor.alpha * alpha),
            start = Offset(0f, middle),
            end = Offset(size.width, middle),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = dash,
        )
    }
}

@Composable
private fun WeekDayBar(
    day: WeekDayStatus,
    today: LocalDate,
    scaleMax: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val minutes = day.displayMinutes(today)
    val state = day.trainingState(today)
    val hasValue = scaleMax > 0 && state != WeekDayTrainingState.EMPTY && minutes > 0
    val targetBarColor = if (hasValue) weekStatusColor(day, today) else MaterialTheme.colorScheme.surfaceContainerHighest
    val barColor by animateColorAsState(
        targetValue = targetBarColor,
        animationSpec = tween(260),
        label = "weekBarColor",
    )
    val targetHeight = if (hasValue) {
        weekChartBarMaxHeight * (minutes.toFloat() / scaleMax.toFloat()).coerceIn(0.08f, 1f)
    } else {
        weekChartDotSize
    }
    val animatedHeight by animateDpAsState(
        targetValue = targetHeight.coerceAtLeast(weekChartDotSize),
        animationSpec = tween(ScreenMotionMillis, easing = ScreenMotionEasing),
        label = "weekBarHeight",
    )
    val animatedWidth by animateDpAsState(
        targetValue = if (hasValue) weekChartBarWidth else weekChartDotSize,
        animationSpec = tween(ScreenMotionMillis, easing = ScreenMotionEasing),
        label = "weekBarWidth",
    )
    val accessibilityLabel = weekDayAccessibilityLabel(day, today)
    Box(
        modifier = modifier
            .fillMaxHeight()
            .semantics {
                this.selected = selected
                role = Role.Button
                contentDescription = accessibilityLabel
            }
            .noRippleClickable(onClick = onClick),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            Modifier
                .sharedLiftElement("week:day:${day.date}:mark")
                .width(animatedWidth)
                .height(animatedHeight)
                .clip(CircleShape)
                .background(barColor)
                .then(
                    if (selected) Modifier.graphicsLayer {
                        shadowElevation = 4.dp.toPx()
                        ambientShadowColor = barColor
                        spotShadowColor = barColor
                    } else {
                        Modifier
                    },
                ),
        )
    }
}

@Composable
private fun WeekNavigationButton(
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.size(46.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(
            modifier = Modifier.semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

internal fun weekRangeLabel(week: List<WeekDayStatus>, today: LocalDate): String {
    val start = week.firstOrNull()?.date ?: today
    val end = week.lastOrNull()?.date ?: today
    if (!today.isBefore(start) && !today.isAfter(end)) return "Esta semana · ${start.dayOfMonth}–${end.dayOfMonth} ${end.month.spanishShortName()}"
    return if (start.month == end.month) {
        "${start.dayOfMonth}–${end.dayOfMonth} ${end.month.spanishShortName()}"
    } else {
        "${start.dayOfMonth} ${start.month.spanishShortName()} – ${end.dayOfMonth} ${end.month.spanishShortName()}"
    }
}

private fun java.time.Month.spanishShortName(): String =
    getDisplayName(java.time.format.TextStyle.SHORT, Locale.forLanguageTag("es-ES"))
        .removeSuffix(".")
        .replaceFirstChar { it.uppercase() }

@Composable
private fun WeekTimeAxis(maxValue: Int, midValue: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        if (maxValue > 0) {
            Text(
                "$maxValue min",
                modifier = Modifier.align(Alignment.TopStart).padding(top = 10.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                "$midValue min",
                modifier = Modifier.align(Alignment.TopStart).padding(top = 66.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TodayProgressCards(
    state: TodayUiState,
    onOpenSessions: () -> Unit,
    onOpenVolume: () -> Unit,
) {
    val summary = state.progress
    val hasSessions = summary.totalSessions > 0
    val trackedExerciseCount = state.trackedExerciseCount
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Progreso", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        if (!hasSessions) {
            Text(
                "Dos formas sencillas de volver a lo que ya entrenaste.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ProgressDestinationCard(
                title = "Historial de entrenamientos",
                value = summary.lastSession?.let { progressCardDate(it.date) } ?: "—",
                subtitle = if (hasSessions) "${countLabel(summary.totalSessions, "sesión", "sesiones")} en total" else "Completa una sesión para verla aquí",
                Icons.Rounded.CalendarToday,
                LiftAccentBlue,
                onOpenSessions,
            )
            ProgressDestinationCard(
                title = "Progreso por ejercicio",
                value = if (trackedExerciseCount > 0) countLabel(trackedExerciseCount, "ejercicio", "ejercicios") else "—",
                subtitle = if (trackedExerciseCount > 0) "Registros reales por ejercicio" else "Se activa al registrar ejercicios",
                Icons.Rounded.FitnessCenter,
                LiftAccentViolet,
                onOpenVolume,
            )
        }
    }
}

@Composable
private fun WeekLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        WeekLegendItem("Hecho", DoneColor, Modifier.weight(1f))
        WeekLegendItem("Pendiente", LiftAccentOrange, Modifier.weight(1.2f))
        WeekLegendItem("Extra", LiftAccentViolet, Modifier.weight(1f))
    }
}

@Composable
private fun WeekLegendItem(label: String, color: Color, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun ProgressDestinationCard(title: String, value: String, subtitle: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 92.dp)
            .noRippleClickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = "$title: $value. $subtitle"
            },
        shape = MaterialTheme.shapes.extraLarge,
        color = liftSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.13f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.sharedLiftElement("progress:$title:icon").size(21.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, modifier = Modifier.sharedLiftText("progress:$title:title"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(value, modifier = Modifier.sharedLiftText("progress:$title:value"), style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.End)
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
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
        Image(
            painter = painterResource(R.drawable.lift_session_character_mat_card),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

private fun todayLabel(today: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("es-ES"))
    return today.format(formatter).replaceFirstChar { it.uppercase() }
}

@Composable
fun WeekDetailScreen(model: WeekViewModel, onBack: () -> Unit) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val today = state.today
    val weekOffset = state.offset
    val week = state.week
    val routinesById = state.routinesById
    val planned = state.planned
    val completed = state.completed
    val extra = state.extra
    val targetScaleMax = (week.maxOfOrNull { it.displayMinutes(today) } ?: 0).niceWeekChartCeiling()
    val scaleMax by animateIntAsState(
        targetValue = targetScaleMax,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "weekChartScale",
    )
    val selectedDay = state.selectedDay
    val selectedSessions = state.selectedSessions
    val selectedRoutines = state.selectedRoutines

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Tu semana", modifier = Modifier.sharedLiftText("week:title"), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(weekRangeLabel(week, today), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shadowElevation = 0.dp,
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        WeekNavigationButton(
                            contentDescription = "Semana anterior",
                            onClick = { model.moveWeek(-1) },
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                        }
                        Text(
                            if (weekOffset == 0) "Esta semana" else weekRangeLabel(week, today),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        WeekNavigationButton(
                            contentDescription = "Semana siguiente",
                            onClick = { model.moveWeek(1) },
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        WeekStat("Plan", planned.toString(), LiftAccentBlue, Modifier.weight(1f))
                        WeekStat("Hecho", completed.toString(), DoneColor, Modifier.weight(1f), sharedKey = "week:${week.first().date}:completed")
                        WeekStat("Extra", extra.toString(), LiftAccentViolet, Modifier.weight(1f))
                    }
                    WeekBarChart(
                        weekStatus = week,
                        today = today,
                        scaleMax = scaleMax,
                        selectedDate = selectedDay.date,
                        onDaySelected = { model.selectDay(it.date) },
                    )
                    WeekLegend()
                }
            }
        }
        item {
            AnimatedContent(
                targetState = selectedDay.date,
                modifier = Modifier,
                transitionSpec = {
                    val direction = if (targetState.isAfter(initialState)) 1 else -1
                    (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 12 * direction }) togetherWith
                        (fadeOut(tween(110)) + slideOutHorizontally(tween(160)) { -it / 16 * direction })
                },
                label = "selectedWeekDayDetail",
            ) { date ->
                val day = week.firstOrNull { it.date == date } ?: selectedDay
                val sessions = if (day.date == selectedDay.date) selectedSessions else {
                    state.sessionsByDate[day.date.toString()].orEmpty()
                }
                val routines = if (day.date == selectedDay.date) selectedRoutines else {
                    day.plannedRoutineIds.mapNotNull(routinesById::get)
                }
                SelectedWeekDayDetail(
                    day = day,
                    today = today,
                    routines = routines,
                    sessions = sessions,
                    routinesById = routinesById,
                )
            }
        }
    }
}

@Composable
private fun SelectedWeekDayDetail(
    day: WeekDayStatus,
    today: LocalDate,
    routines: List<SavedRoutine>,
    sessions: List<WorkoutSession>,
    routinesById: Map<String, SavedRoutine>,
) {
    val accent = weekDetailAccent(day, today)
    val status = weekDetailStatus(day, today)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = liftTintedSurface(accent, darkAlpha = 0.08f, lightAlpha = 0.07f),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        day.date.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.forLanguageTag("es-ES"))).replaceFirstChar { it.uppercase() },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    if (day.date == today) {
                        Text(
                            "Hoy",
                            modifier = Modifier.padding(start = 9.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)).padding(horizontal = 9.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Text(status.title, modifier = Modifier.padding(top = 5.dp), style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
                Text(status.description, modifier = Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            WeekDayNumbers(day = day, sessionCount = sessions.size, accent = accent)

            if (routines.isNotEmpty()) {
                WeekDetailSectionTitle("Plan del día")
                routines.forEach { routine ->
                    WeekDetailRow(
                        title = routine.name,
                        subtitle = countLabel(routine.exercises.size, "ejercicio", "ejercicios"),
                        value = "${routine.durationMinutes} min",
                        accent = LiftAccentBlue,
                    )
                }
            }

            if (sessions.isNotEmpty()) {
                WeekDetailSectionTitle("Sesiones registradas")
                sessions.forEach { session ->
                    val routineName = routinesById[session.routineId]?.name ?: "Entrenamiento libre"
                    val detail = buildList {
                        if (session.actualCompletedExerciseCount() > 0) add(countLabel(session.actualCompletedExerciseCount(), "ejercicio", "ejercicios"))
                        if (session.actualCompletedSetCount() > 0) add(countLabel(session.actualCompletedSetCount(), "serie", "series"))
                    }.joinToString(" · ").ifBlank { "Sesión guardada" }
                    WeekDetailRow(
                        title = routineName,
                        subtitle = detail,
                        value = "${session.actualMinutes()} min",
                        accent = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekDayNumbers(day: WeekDayStatus, sessionCount: Int, accent: Color) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        WeekDayNumber("Registrado", if (day.actualMinutes > 0) "${day.actualMinutes} min" else "—", accent, Modifier.weight(1f))
        WeekDetailDivider()
        WeekDayNumber("Plan", if (day.plannedMinutes > 0) "${day.plannedMinutes} min" else "—", LiftAccentBlue, Modifier.weight(1f))
        WeekDetailDivider()
        WeekDayNumber("Sesiones", sessionCount.toString(), LiftAccentViolet, Modifier.weight(1f))
    }
}

@Composable
private fun WeekDayNumber(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WeekDetailDivider() {
    Box(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))
}

@Composable
private fun WeekDetailSectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
}

@Composable
private fun WeekDetailRow(title: String, subtitle: String, value: String, accent: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(value, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
    }
}

internal data class WeekDetailStatus(val title: String, val description: String)

internal fun weekDetailStatus(day: WeekDayStatus, today: LocalDate): WeekDetailStatus = when {
    day.trainingState(today) == WeekDayTrainingState.DONE -> WeekDetailStatus(
        title = "Entrenamiento registrado",
        description = if (day.plannedMinutes > 0) {
            "Registraste ${day.actualMinutes} de ${day.plannedMinutes} min planificados."
        } else {
            "Sumaste actividad a tu semana."
        },
    )
    day.trainingState(today) == WeekDayTrainingState.EXTRA -> WeekDetailStatus(
        title = "Movimiento extra",
        description = "No estaba en el plan, pero sumaste ${day.actualMinutes} min.",
    )
    day.trainingState(today) == WeekDayTrainingState.PENDING -> WeekDetailStatus(
        title = "Plan por completar",
        description = "Tienes ${day.plannedMinutes} min previstos para este día.",
    )
    day.planned && day.date.isBefore(today) -> WeekDetailStatus(
        title = "Sin sesión registrada",
        description = "Había ${day.plannedMinutes} min planificados y no quedó una sesión guardada.",
    )
    else -> WeekDetailStatus(
        title = if (day.date.isAfter(today)) "Día sin plan" else "Recuperación",
        description = if (day.date.isAfter(today)) "No hay una rutina prevista para este día." else "Un día libre también forma parte de una semana sostenible.",
    )
}

private fun weekDayAccessibilityLabel(day: WeekDayStatus, today: LocalDate): String {
    val date = day.date.format(DateTimeFormatter.ofPattern("EEEE d", Locale.forLanguageTag("es-ES")))
        .replaceFirstChar { it.uppercase() }
    val minutes = day.displayMinutes(today)
    val time = if (minutes > 0) ", $minutes minutos" else ""
    return "$date, ${weekDetailStatus(day, today).title}$time. Toca para ver el detalle."
}

@Composable
private fun weekDetailAccent(day: WeekDayStatus, today: LocalDate): Color = when {
    day.trainingState(today) == WeekDayTrainingState.DONE -> DoneColor
    day.trainingState(today) == WeekDayTrainingState.PENDING -> LiftAccentOrange
    day.trainingState(today) == WeekDayTrainingState.EXTRA -> LiftAccentViolet
    day.planned && day.date.isBefore(today) -> LiftAccentOrange
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun WeekStat(label: String, value: String, accent: Color, modifier: Modifier, sharedKey: String? = null) {
    Surface(modifier = modifier.height(72.dp), shape = MaterialTheme.shapes.large, color = liftTintedSurface(accent, darkAlpha = 0.1f, lightAlpha = 0.08f), shadowElevation = 0.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(value, modifier = Modifier.sharedLiftElement(sharedKey ?: "", enabled = sharedKey != null), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun weekStatusColor(day: WeekDayStatus, today: LocalDate): Color = when {
    day.trainingState(today) == WeekDayTrainingState.DONE -> DoneColor
    day.trainingState(today) == WeekDayTrainingState.PENDING -> LiftAccentOrange
    day.trainingState(today) == WeekDayTrainingState.EXTRA -> LiftAccentViolet
    else -> MaterialTheme.colorScheme.surfaceContainerHigh
}

private fun Int.niceWeekChartCeiling(): Int {
    if (this <= 0) return 0
    val step = when {
        this <= 30 -> 5
        this <= 90 -> 10
        this <= 180 -> 15
        else -> 30
    }
    return ((this + step - 1) / step) * step
}

private fun weekChartMidValue(scaleMax: Int): Int =
    if (scaleMax <= 0) 0 else (scaleMax / 2).coerceAtLeast(1)

private val weekChartBarMaxHeight = 112.dp
private val weekChartBarWidth = 24.dp
private val weekChartDotSize = 13.dp
