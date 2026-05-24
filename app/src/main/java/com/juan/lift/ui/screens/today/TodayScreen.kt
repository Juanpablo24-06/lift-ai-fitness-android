package com.juan.lift.ui.screens.today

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.WeekDayStatus
import com.juan.lift.data.WeekDayTrainingState
import com.juan.lift.data.progressSummary
import com.juan.lift.data.weeklyTrainingStatus
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.DoneColor
import com.juan.lift.ui.theme.LiftAccentBlue
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.LiftError
import com.juan.lift.ui.theme.StreakGold
import com.juan.lift.ui.theme.liftSoftSurface
import com.juan.lift.ui.theme.liftTintedSurface
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    state: LiftAppState,
    onOpenTrain: () -> Unit,
    onStartWorkout: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenProgressSessions: () -> Unit,
    onOpenProgressTime: () -> Unit,
    onOpenProgressStreak: () -> Unit,
    onOpenProgressVolume: () -> Unit,
    onOpenWeek: () -> Unit,
) {
    val today = LocalDate.now()
    val todayIso = remember(today) { today.toString() }
    val routine = state.activeRoutine
    val completedToday = routine != null && state.sessions.any { session ->
        session.routineId == routine.id && session.date == todayIso
    }
    val weekStatus = remember(state.routines, state.sessions, today) { weeklyTrainingStatus(state, referenceDate = today) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            TodayHeader(name = state.profile.name.ifBlank { "Mateo" })
        }
        item {
            TodaySessionCard(
                routine = routine,
                completedToday = completedToday,
                onPrimaryAction = when {
                    routine == null -> onOpenTrain
                    completedToday -> onStartWorkout
                    else -> onStartWorkout
                },
            )
        }
        item {
            ActiveWeekCard(weekStatus = weekStatus, onClick = onOpenWeek)
        }
        item {
            TodayProgressCards(
                state = state,
                onOpenProgress = onOpenProgress,
                onOpenSessions = onOpenProgressSessions,
                onOpenTime = onOpenProgressTime,
                onOpenStreak = onOpenProgressStreak,
                onOpenVolume = onOpenProgressVolume,
            )
        }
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
                text = "Organiza el entrenamiento sin fricción.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(22.dp))
            InfoPill(
                text = todayLabel(),
                icon = Icons.Rounded.CalendarToday,
                accent = LiftAccentBlue,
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
    val title = routine?.name ?: "Organiza tu próxima sesión"
    val label = if (routine == null) "Sin rutina activa" else if (completedToday) "Sesión completada" else "Sesión de hoy"
    val buttonText = if (routine == null) "Ir a Entrenar" else if (completedToday) "Repetir" else "Empezar"
    val duration = routine?.durationMinutes?.let { "$it min" } ?: "Sin plan"
    val actionColor = if (routine == null) LiftAccentBlue else MaterialTheme.colorScheme.primary
    val actionIcon = if (routine == null) Icons.Rounded.FitnessCenter else Icons.Rounded.PlayArrow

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
            InfoPill(duration, Icons.Rounded.AccessTime, LiftAccentMint)
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .width(156.dp)
                .height(52.dp)
                .noRippleClickable(onClick = onPrimaryAction),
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
}

@Composable
private fun ActiveWeekCard(weekStatus: List<WeekDayStatus>, onClick: () -> Unit) {
    val today = LocalDate.now()
    val targetDays = weekStatus.count { it.planned }
    val completedDays = weekStatus.count { it.trainingState(today) == WeekDayTrainingState.DONE }
    val realMinutes = weekStatus.sumOf { it.actualMinutes }
    val scaleMax = (weekStatus.maxOfOrNull { it.displayMinutes(today) } ?: 0).niceWeekChartCeiling()
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = liftSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tu semana", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (targetDays == 0) {
                        Text("Sin plan", style = MaterialTheme.typography.headlineSmall, color = LiftAccentBlue, fontWeight = FontWeight.Bold)
                    } else {
                        Text(completedDays.toString(), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Text("de $targetDays días", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)),
                    )
                    Spacer(Modifier.width(14.dp))
                    Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("$realMinutes min", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                }
            }
            WeekBarChart(weekStatus = weekStatus, today = today, scaleMax = scaleMax)
            WeekLegend()
        }
    }
}

@Composable
private fun WeekBarChart(
    weekStatus: List<WeekDayStatus>,
    today: LocalDate,
    scaleMax: Int,
) {
    val midValue = weekChartMidValue(scaleMax)
    Column {
        Row(Modifier.fillMaxWidth().height(132.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(end = 20.dp),
            ) {
                WeekChartGuideLines(visible = scaleMax > 0)
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    weekStatus.forEach { day ->
                        WeekDayBar(day = day, today = today, scaleMax = scaleMax, modifier = Modifier.weight(1f))
                    }
                }
            }
            WeekTimeAxis(maxValue = scaleMax, midValue = midValue, modifier = Modifier.width(58.dp).fillMaxHeight())
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                weekStatus.forEach { day ->
                    Text(
                        day.label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (day.date == today) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (day.date == today) FontWeight.Bold else FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.width(58.dp))
        }
    }
}

@Composable
private fun WeekChartGuideLines(visible: Boolean) {
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f)
    Canvas(Modifier.fillMaxSize()) {
        if (!visible) return@Canvas
        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 9f), 0f)
        val top = 2.dp.toPx()
        val middle = size.height * 0.28f
        drawLine(
            color = lineColor,
            start = Offset(0f, top),
            end = Offset(size.width, top),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = dash,
        )
        drawLine(
            color = lineColor,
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
    modifier: Modifier = Modifier,
) {
    val minutes = day.displayMinutes(today)
    val state = day.trainingState(today)
    val barHeight = if (scaleMax > 0 && state != WeekDayTrainingState.EMPTY && minutes > 0) {
        (118f * (minutes.toFloat() / scaleMax.toFloat()).coerceIn(0.08f, 1f)).coerceAtLeast(22f).dp
    } else {
        0.dp
    }
    Box(modifier = modifier.fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
        if (barHeight > 0.dp) {
            Box(
                Modifier
                    .width(24.dp)
                    .heightIn(min = 22.dp)
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(weekStatusColor(day, today)),
            )
        }
    }
}

@Composable
private fun WeekTimeAxis(maxValue: Int, midValue: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        if (maxValue > 0) {
            Text(
                "$maxValue min",
                modifier = Modifier.align(Alignment.TopStart),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                "$midValue min",
                modifier = Modifier.align(Alignment.TopStart).padding(top = 31.dp),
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
    state: LiftAppState,
    onOpenProgress: () -> Unit,
    onOpenSessions: () -> Unit,
    onOpenTime: () -> Unit,
    onOpenStreak: () -> Unit,
    onOpenVolume: () -> Unit,
) {
    val today = LocalDate.now()
    val summary = remember(state.sessions, today) { progressSummary(state, referenceDate = today) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Progreso",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Ver todo",
                modifier = Modifier.noRippleClickable(onClick = onOpenProgress),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ProgressMiniWideCard("Sesiones", summary.totalSessions.toString(), "Historial guardado", Icons.Rounded.CalendarToday, LiftAccentBlue, onOpenSessions)
            ProgressMiniWideCard("Minutos", summary.totalMinutes.toString(), "Tiempo total registrado", Icons.Rounded.Timer, LiftAccentOrange, onOpenTime)
            WeeklyStreakBadge(weeks = summary.currentStreak, onClick = onOpenStreak)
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
private fun ProgressMiniWideCard(title: String, value: String, subtitle: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().height(78.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.extraLarge, color = liftSoftSurface(), shadowElevation = 0.dp) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.13f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun WeeklyStreakBadge(weeks: Int, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().height(88.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(StreakGold, darkAlpha = 0.1f), shadowElevation = 0.dp) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.14f)), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.lift_logo_mark),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Racha semanal", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("Semanas con entrenamiento registrado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text("$weeks", style = MaterialTheme.typography.headlineSmall, color = StreakGold, fontWeight = FontWeight.Bold, maxLines = 1)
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
            drawPath(blob, LiftAccentMint.copy(alpha = 0.16f))
            drawSparkle(LiftAccentOrange, center = Offset(w * 0.9f, h * 0.22f), radius = 8f)
            drawSparkle(LiftAccentGreen, center = Offset(w * 0.22f, h * 0.28f), radius = 7f)
        }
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

@Composable
fun WeekDetailScreen(state: LiftAppState, onBack: () -> Unit) {
    val today = LocalDate.now()
    val week = remember(state.routines, state.sessions, today) { weeklyTrainingStatus(state, referenceDate = today) }
    val routinesById = remember(state.routines) { state.routines.associateBy { it.id } }
    val planned = week.count { it.planned }
    val completed = week.count { it.trainingState(today) == WeekDayTrainingState.DONE }
    val extra = week.count { it.trainingState(today) == WeekDayTrainingState.EXTRA }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Tu semana", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Plan y sesiones registradas con datos locales.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        WeekStat("Plan", planned.toString(), LiftAccentBlue, Modifier.weight(1f))
                        WeekStat("Hecho", completed.toString(), DoneColor, Modifier.weight(1f))
                        WeekStat("Extra", extra.toString(), LiftAccentViolet, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val accent = weekStatusColor(day, today)
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(if (day.date == today) 48.dp else 40.dp)
                                        .clip(CircleShape)
                                        .background(liftTintedSurface(accent, darkAlpha = if (day.date == today) 0.28f else 0.14f, lightAlpha = 0.12f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(day.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(6.dp))
                                Box(Modifier.size(if (day.completed) 8.dp else 6.dp).clip(CircleShape).background(accent))
                            }
                        }
                    }
                }
            }
        }
        items(week, key = { it.date }) { day ->
            val accent = weekStatusColor(day, today)
            val routines = day.plannedRoutineIds.mapNotNull { routinesById[it] }
            val stateForDay = day.trainingState(today)
            val minutesText = when {
                day.actualMinutes > 0 -> "${day.actualMinutes} min"
                day.plannedMinutes > 0 -> "${day.plannedMinutes} min"
                else -> ""
            }
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(accent, darkAlpha = 0.08f, lightAlpha = 0.07f), shadowElevation = 0.dp) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = when {
                        stateForDay == WeekDayTrainingState.DONE -> DoneColor.copy(alpha = 0.18f)
                        stateForDay == WeekDayTrainingState.EXTRA -> LiftAccentViolet.copy(alpha = 0.16f)
                        stateForDay == WeekDayTrainingState.PENDING -> LiftAccentOrange.copy(alpha = 0.16f)
                        stateForDay == WeekDayTrainingState.MISSED -> LiftError.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    }) {
                        Text(day.label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(day.date.format(DateTimeFormatter.ofPattern("EEEE d", Locale.forLanguageTag("es-ES"))).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(
                            when (stateForDay) {
                                WeekDayTrainingState.DONE -> "Sesión registrada"
                                WeekDayTrainingState.EXTRA -> "Sesión extra registrada"
                                WeekDayTrainingState.PENDING -> "Rutina pendiente"
                                WeekDayTrainingState.MISSED -> "Sin sesión registrada"
                                WeekDayTrainingState.EMPTY -> "Recuperación o sin plan"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (routines.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                routines.joinToString(" · ") { it.name },
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (minutesText.isNotBlank()) {
                        Text(minutesText, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekStat(label: String, value: String, accent: Color, modifier: Modifier) {
    Surface(modifier = modifier.height(72.dp), shape = MaterialTheme.shapes.large, color = liftTintedSurface(accent, darkAlpha = 0.1f, lightAlpha = 0.08f), shadowElevation = 0.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun weekStatusColor(day: WeekDayStatus, today: LocalDate): Color = when {
    day.trainingState(today) == WeekDayTrainingState.DONE -> DoneColor
    day.trainingState(today) == WeekDayTrainingState.PENDING -> LiftAccentOrange
    day.trainingState(today) == WeekDayTrainingState.EXTRA -> LiftAccentViolet
    day.trainingState(today) == WeekDayTrainingState.MISSED -> LiftError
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
    if (scaleMax <= 0) 0 else ((scaleMax * 3 + 3) / 4).coerceAtLeast(1)
