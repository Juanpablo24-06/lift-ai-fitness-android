package com.juan.lift.ui.screens.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.ProgressSummary
import com.juan.lift.data.RoutineExerciseSection
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.WorkoutSession
import com.juan.lift.data.WeeklyStreakRow
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.completedDurationSeconds
import com.juan.lift.data.completedRepCount
import com.juan.lift.data.completedSetCount
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.data.progressSummary
import com.juan.lift.data.toIsoDateOrNull
import com.juan.lift.data.weeklyStreakRows
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftSettingsRow
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.DoneColor
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftBlueSurface
import com.juan.lift.ui.theme.liftTintedSurface
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressScreen(
    state: LiftAppState,
    onBack: () -> Unit,
    onOpenSessions: () -> Unit,
    onOpenTime: () -> Unit,
    onOpenStreak: () -> Unit,
    onOpenVolume: () -> Unit,
) {
    val today = LocalDate.now()
    val summary = remember(state.sessions, today) { progressSummary(state, referenceDate = today) }
    val notebookData = remember(state.sessions, today) { progressNotebookData(state.sessions, today) }
    val recentSessions = remember(state.sessions) { state.sessions.takeLast(4).reversed() }
    val dataTruthStats = remember(state.sessions) { dataTruthStats(state.sessions) }
    val hasData = state.hasRealProgress

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { ProgressHeader(hasData = hasData, onBack = onBack) }
        item { MetricWideCard("Sesiones", "${summary.totalSessions}", "Historial con ejercicios y registros reales.", Icons.Rounded.CalendarMonth, LiftAccentViolet, liftBlueSurface(), onOpenSessions) }
        item { MetricWideCard("Tiempo", "${summary.totalMinutes} min", "Minutos guardados por día y por semana.", Icons.Rounded.Timer, LiftAccentOrange, liftTintedSurface(LiftAccentOrange, darkAlpha = 0.1f), onOpenTime) }
        item { MetricWideCard("Ejercicios", "${summary.completedExercises}", "Detalle de series, reps, peso y tiempo.", Icons.Rounded.FitnessCenter, LiftAccentViolet, liftTintedSurface(LiftAccentViolet, darkAlpha = 0.1f), onOpenVolume) }
        item { ProgressNotebook(data = notebookData) }
        if (recentSessions.isNotEmpty()) {
            item { SessionHistoryCard(sessions = recentSessions) }
        }
        item { DataTruthCard(stats = dataTruthStats) }
    }
}

@Composable
private fun ProgressHeader(hasData: Boolean, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(
                if (hasData) "Progreso real" else "Progreso",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (hasData) "Solo mostramos datos guardados en este dispositivo." else "Cuando registres sesiones, aquí se activan las métricas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MetricWideCard(title: String, value: String, body: String, icon: ImageVector, accent: Color, color: Color, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().height(98.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.extraLarge, color = color, shadowElevation = 0.dp) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ProgressNotebook(data: ProgressNotebookData) {
    val hasData = data.hasData
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (hasData) "Calendario activo" else "Mayo 2026", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(if (hasData) "Tus sesiones empiezan a marcar el ritmo." else "Sin sesiones registradas todavía.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LiftIllustration(R.drawable.lift_progress_chart, size = 70.dp)
            }
            CalendarGrid(activeDates = data.activeDates, gridDates = data.gridDates)
            WeeklyTrace(data = data)
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = if (hasData) liftTintedSurface(LiftAccentViolet, darkAlpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerHigh) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        if (hasData) "${data.totalExerciseMarks} ejercicios registrados esta etapa" else "Registra una sesión para activar esto",
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarGrid(activeDates: Set<String>, gridDates: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            listOf("L", "M", "X", "J", "V", "S", "D").forEach {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        repeat(4) { row ->
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val index = row * 7 + col
                    val active = gridDates[index] in activeDates
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .height(22.dp)
                            .clip(CircleShape)
                            .background(if (active) liftTintedSurface(DoneColor, darkAlpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyTrace(data: ProgressNotebookData) {
    if (!data.hasData) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text("Sin sesiones suficientes para dibujar una tendencia.", modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val emptyTraceColor = MaterialTheme.colorScheme.outlineVariant
    val activeTraceColor = LiftAccentViolet.copy(alpha = 0.62f)
    val activeDotColor = LiftAccentMint.copy(alpha = 0.86f)
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Ritmo semanal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(
                "${data.totalMinutes} min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Canvas(Modifier.fillMaxWidth().height(76.dp)) {
            val step = size.width / (data.tracePoints.lastIndex.coerceAtLeast(1))
            data.tracePoints.zipWithNext().forEachIndexed { index, pair ->
                drawLine(
                    color = activeTraceColor,
                    start = Offset(step * index, size.height * pair.first),
                    end = Offset(step * (index + 1), size.height * pair.second),
                    strokeWidth = 3f,
                )
            }
            data.tracePoints.forEachIndexed { index, y ->
                drawCircle(Color.White, 7f, Offset(step * index, size.height * y))
                drawCircle(activeDotColor, 5f, Offset(step * index, size.height * y))
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(sessions: List<WorkoutSession>) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Últimas sesiones", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            sessions.forEach { session ->
                LiftSettingsRow(
                    icon = Icons.Rounded.Timer,
                    title = session.date,
                    value = "${session.minutes} min · ${session.completedExercises} ejercicios",
                )
            }
        }
    }
}

@Composable
private fun DataTruthCard(stats: DataTruthStats) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Datos conectados", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
            Column(Modifier.padding(vertical = 8.dp)) {
                LiftSettingsRow(Icons.Rounded.CalendarMonth, "Sesiones", "${stats.sessions} guardadas")
                LiftSettingsRow(Icons.Rounded.FitnessCenter, "Ejercicios", "${stats.completedExercises} completados")
                LiftSettingsRow(Icons.AutoMirrored.Rounded.TrendingUp, "Series", "${stats.completedSets} registradas")
                LiftSettingsRow(Icons.Rounded.Timer, "Detalle", if (stats.hasSetDetail) "Series y repeticiones disponibles" else "Se activará con próximas sesiones")
            }
        }
    }
}

@Composable
fun ProgressSessionsScreen(state: LiftAppState, onBack: () -> Unit) {
    val today = LocalDate.now()
    val summary = remember(state.sessions, today) { progressSummary(state, referenceDate = today) }
    val periodStats = remember(state.sessions, today) { sessionPeriodStats(state.sessions, today) }
    val sessions = remember(state.sessions) {
        state.sessions.sortedWith(compareByDescending<WorkoutSession> { it.date.toIsoDateOrNull() ?: LocalDate.MIN }.thenByDescending { it.id })
    }
    val exerciseCatalog = remember(state.customExercises) { exerciseCatalogSnapshot(state.customExercises) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Sesiones", "Historial guardado en este dispositivo.", Icons.Rounded.CalendarMonth, LiftAccentViolet, onBack) }
        item { ProgressSummaryBand(summary = summary, accent = LiftAccentViolet) }
        item { SessionPeriodSummary(stats = periodStats) }
        if (sessions.isEmpty()) {
            item { EmptyProgressDetail("Aún no hay sesiones", "Completa un entrenamiento desde Inicio o Entrenar y aquí aparecerá el historial real.") }
        } else {
            items(sessions, key = { it.id }) { session ->
                SessionDetailCard(state = state, session = session, exerciseLookup = exerciseCatalog::find)
            }
        }
    }
}

@Composable
fun ProgressTimeScreen(state: LiftAppState, onBack: () -> Unit) {
    val today = LocalDate.now()
    val summary = remember(state.sessions, today) { progressSummary(state, referenceDate = today) }
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val weekMinutes = remember(state.sessions, today) {
        val minutesByDate = state.sessions.groupBy { it.date }
            .mapValues { (_, sessions) -> sessions.sumOf { it.minutes } }
        (0..6).map { offset ->
            val date = monday.plusDays(offset.toLong())
            date to (minutesByDate[date.toString()] ?: 0)
        }
    }
    val maxMinutes = weekMinutes.maxOf { it.second }.coerceAtLeast(1)
    val recentSessions = remember(state.sessions) { state.sessions.takeLast(10).reversed() }
    val exerciseCatalog = remember(state.customExercises) { exerciseCatalogSnapshot(state.customExercises) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Tiempo", "Minutos reales por sesión y por semana.", Icons.Rounded.Timer, LiftAccentOrange, onBack) }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(LiftAccentOrange, darkAlpha = 0.09f), shadowElevation = 0.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("${summary.minutesThisWeek} min esta semana", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                        weekMinutes.forEach { (date, minutes) ->
                            TimeDayBar(
                                label = date.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, Locale.forLanguageTag("es-ES")).uppercase(Locale.ROOT),
                                minutes = minutes,
                                maxMinutes = maxMinutes,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
        if (state.sessions.isEmpty()) {
            item { EmptyProgressDetail("Sin tiempo registrado", "El cronómetro de sesión se guarda al terminar un entrenamiento.") }
        } else {
            item { SectionText("Últimos registros") }
            items(recentSessions, key = { it.id }) { session ->
                SessionDetailCard(state = state, session = session, exerciseLookup = exerciseCatalog::find, compact = true)
            }
        }
    }
}

@Composable
fun ProgressStreakScreen(state: LiftAppState, onBack: () -> Unit) {
    val today = LocalDate.now()
    val summary = remember(state.sessions, today) { progressSummary(state, referenceDate = today) }
    val weeks = remember(state.sessions, today) { weeklyStreakRows(state, referenceDate = today, weeks = 10) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Semanas", "Constancia semanal registrada en este dispositivo.", Icons.Rounded.LocalFireDepartment, LiftAccentOrange, onBack) }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).clip(CircleShape).background(liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.16f)), contentAlignment = Alignment.Center) {
                        LiftIllustration(R.drawable.lift_logo_mark, size = 44.dp)
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("${summary.currentStreak} semanas", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("Cuenta semanas consecutivas con al menos una sesión.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (weeks.none { it.completed }) {
            item { EmptyProgressDetail("Sin racha todavía", "Guarda una sesión para iniciar tu registro de constancia.") }
        } else {
            item { SectionText("Últimas semanas") }
            items(weeks, key = { it.weekStart }) { row ->
                WeeklyStreakCard(row)
            }
        }
    }
}

@Composable
fun ProgressVolumeScreen(state: LiftAppState, onBack: () -> Unit) {
    val today = LocalDate.now()
    val summary = remember(state.sessions, today) { progressSummary(state, referenceDate = today) }
    val exerciseCatalog = remember(state.customExercises) { exerciseCatalogSnapshot(state.customExercises) }
    val rows = remember(state.sessions, exerciseCatalog) { exerciseVolumeRows(state, exerciseCatalog) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Volumen", "Series, repeticiones y tiempo registrados durante sesiones.", Icons.Rounded.FitnessCenter, LiftAccentViolet, onBack) }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.1f), shadowElevation = 0.dp) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TinyStat("Series", summary.completedSets.toString(), Modifier.weight(1f))
                    TinyStat("Reps", summary.completedReps.toString(), Modifier.weight(1f))
                    TinyStat("Ejercicios", summary.completedExercises.toString(), Modifier.weight(1f))
                }
            }
        }
        if (rows.isEmpty()) {
            item { EmptyProgressDetail("Sin detalle de volumen", "Las próximas sesiones con series completadas activarán este detalle por ejercicio.") }
        } else {
            items(rows, key = { it.exerciseId }) { row -> ExerciseVolumeCard(row = row) }
        }
    }
}

@Composable
private fun ProgressDetailHeader(title: String, subtitle: String, icon: ImageVector, accent: Color, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.size(42.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun ProgressSummaryBand(summary: ProgressSummary, accent: Color) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(accent, darkAlpha = 0.1f), shadowElevation = 0.dp) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TinyStat("Sesiones", summary.totalSessions.toString(), Modifier.weight(1f))
            TinyStat("Min", summary.totalMinutes.toString(), Modifier.weight(1f))
            TinyStat("Ejerc.", summary.completedExercises.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun WeeklyStreakCard(row: WeeklyStreakRow) {
    val accent = if (row.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(accent, darkAlpha = if (row.completed) 0.11f else 0.05f), shadowElevation = 0.dp) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(if (row.completed) Icons.Rounded.FitnessCenter else Icons.Rounded.CalendarMonth, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("${formatDate(row.weekStart)} - ${formatDate(row.weekEnd)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(if (row.completed) "${row.sessionCount} sesiones · ${row.minutes} min" else "Sin entrenamiento registrado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(if (row.completed) "Hecha" else "Sin hacer", style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TinyStat(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier.height(70.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f), shadowElevation = 0.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EmptyProgressDetail(title: String, body: String) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionText(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
}

@Composable
private fun SessionDetailCard(
    state: LiftAppState,
    session: WorkoutSession,
    exerciseLookup: (String) -> SavedExercise?,
    compact: Boolean = false,
) {
    val routineName = remember(state.routines, session.routineId) {
        state.routines.firstOrNull { it.id == session.routineId }?.name
            ?: if (session.routineId == "free") "Entrenamiento libre" else "Rutina eliminada"
    }
    val completedSets = remember(session) {
        session.completedSets.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.completedSetCount() }
    }
    val completedReps = remember(session) {
        session.completedReps.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.completedRepCount() }
    }
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(routineName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(formatSessionDate(session.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${session.minutes} min", style = MaterialTheme.typography.titleSmall, color = LiftAccentOrange, fontWeight = FontWeight.Bold)
            }
            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TinyStat("Ejercicios", session.completedExercises.toString(), Modifier.weight(1f))
                    TinyStat("Series", completedSets.toString(), Modifier.weight(1f))
                    TinyStat("Reps", completedReps.toString(), Modifier.weight(1f))
                }
                if (session.exerciseLogs.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        session.exerciseLogs.forEach { log ->
                            SessionExerciseLogRow(log = log, exercise = exerciseLookup(log.exerciseId))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionPeriodSummary(stats: SessionPeriodStats) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.08f), shadowElevation = 0.dp) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TinyStat("Semana", "${stats.weekMinutes} min", Modifier.weight(1f))
            TinyStat("Mes", "${stats.monthMinutes} min", Modifier.weight(1f))
            TinyStat("Ejerc.", stats.monthExercises.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun SessionExerciseLogRow(log: com.juan.lift.data.WorkoutExerciseLog, exercise: SavedExercise?) {
    val duration = log.completedDurationSeconds()
    val detail = buildString {
        append("${log.completedSetCount()} series")
        val reps = log.completedRepCount()
        if (reps > 0) append(" · $reps reps")
        if (duration > 0) append(" · ${duration}s")
        if (log.weightText.isNotBlank()) append(" · ${log.weightText}")
    }
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(exercise?.name ?: "Ejercicio no encontrado", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(if (log.section == RoutineExerciseSection.WARMUP) "Cal." else "Prin.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TimeDayBar(label: String, minutes: Int, maxMinutes: Int, modifier: Modifier) {
    Column(modifier = modifier.height(150.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
        Text(if (minutes == 0) "" else "${minutes}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(((minutes.toFloat() / maxMinutes.toFloat()) * 86f).coerceAtLeast(12f).dp)
                .clip(CircleShape)
                .background(if (minutes > 0) LiftAccentOrange else MaterialTheme.colorScheme.surfaceContainerHighest),
        )
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
    }
}

private data class ExerciseVolumeRow(
    val exercise: SavedExercise?,
    val exerciseId: String,
    val sets: Int,
    val reps: Int,
    val durationSeconds: Int,
    val warmupSets: Int,
    val mainSets: Int,
)

private data class MutableExerciseVolume(
    var sets: Int = 0,
    var reps: Int = 0,
    var durationSeconds: Int = 0,
    var warmupSets: Int = 0,
    var mainSets: Int = 0,
)

private data class ProgressNotebookData(
    val hasData: Boolean,
    val totalExerciseMarks: Int,
    val totalMinutes: Int,
    val activeDates: Set<String>,
    val gridDates: List<String>,
    val tracePoints: List<Float>,
)

private data class DataTruthStats(
    val sessions: Int,
    val completedExercises: Int,
    val completedSets: Int,
    val hasSetDetail: Boolean,
)

private data class SessionPeriodStats(
    val weekMinutes: Int,
    val monthMinutes: Int,
    val monthExercises: Int,
)

private fun progressNotebookData(sessions: List<WorkoutSession>, today: LocalDate): ProgressNotebookData {
    val recent = sessions.takeLast(6)
    val maxMinutes = recent.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
    return ProgressNotebookData(
        hasData = sessions.isNotEmpty(),
        totalExerciseMarks = sessions.sumOf { it.completedExercises },
        totalMinutes = sessions.sumOf { it.minutes },
        activeDates = sessions.map { it.date }.toSet(),
        gridDates = (27 downTo 0).map { today.minusDays(it.toLong()).toString() },
        tracePoints = recent.map { session -> 0.85f - (session.minutes.toFloat() / maxMinutes.toFloat()) * 0.55f },
    )
}

private fun dataTruthStats(sessions: List<WorkoutSession>): DataTruthStats =
    DataTruthStats(
        sessions = sessions.size,
        completedExercises = sessions.sumOf { it.completedExercises },
        completedSets = sessions.sumOf { session ->
            session.completedSets.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.completedSetCount() }
        },
        hasSetDetail = sessions.any { it.exerciseLogs.isNotEmpty() },
    )

private fun sessionPeriodStats(sessions: List<WorkoutSession>, today: LocalDate): SessionPeriodStats {
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val monthStart = today.withDayOfMonth(1)
    var weekMinutes = 0
    var monthMinutes = 0
    var monthExercises = 0
    sessions.forEach { session ->
        val date = session.date.toIsoDateOrNull() ?: return@forEach
        if (!date.isBefore(monthStart) && !date.isAfter(today)) {
            monthMinutes += session.minutes
            monthExercises += session.completedExercises
        }
        if (!date.isBefore(monday) && !date.isAfter(today)) {
            weekMinutes += session.minutes
        }
    }
    return SessionPeriodStats(
        weekMinutes = weekMinutes,
        monthMinutes = monthMinutes,
        monthExercises = monthExercises,
    )
}

private fun exerciseVolumeRows(state: LiftAppState, exerciseCatalog: ExerciseCatalogSnapshot): List<ExerciseVolumeRow> {
    val volumeByExercise = LinkedHashMap<String, MutableExerciseVolume>()
    state.sessions.forEach { session ->
        session.exerciseLogs.forEach { log ->
            val volume = volumeByExercise.getOrPut(log.exerciseId) { MutableExerciseVolume() }
            volume.sets += log.setsCompleted
            volume.reps += log.repsCompleted
            volume.durationSeconds += log.durationSeconds
            when (log.section) {
                RoutineExerciseSection.WARMUP -> volume.warmupSets += log.setsCompleted
                RoutineExerciseSection.MAIN -> volume.mainSets += log.setsCompleted
            }
        }
    }

    return volumeByExercise
        .map { (exerciseId, volume) ->
            ExerciseVolumeRow(
                exercise = exerciseCatalog.find(exerciseId),
                exerciseId = exerciseId,
                sets = volume.sets,
                reps = volume.reps,
                durationSeconds = volume.durationSeconds,
                warmupSets = volume.warmupSets,
                mainSets = volume.mainSets,
            )
        }
        .sortedWith(compareByDescending<ExerciseVolumeRow> { it.sets }.thenBy { it.exercise?.name ?: it.exerciseId })
}

@Composable
private fun ExerciseVolumeCard(row: ExerciseVolumeRow) {
    val name = row.exercise?.name ?: "Ejercicio no encontrado"
    val subtitle = row.exercise?.let { "${it.type} · ${it.mainMuscle} · ${it.equipment}" } ?: row.exerciseId
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TinyStat("Series", row.sets.toString(), Modifier.weight(1f))
                TinyStat("Reps", row.reps.toString(), Modifier.weight(1f))
                TinyStat("Tiempo", if (row.durationSeconds > 0) "${row.durationSeconds}s" else "-", Modifier.weight(1f))
            }
            Text("Calentamiento ${row.warmupSets} · Principal ${row.mainSets}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE d MMM", Locale.forLanguageTag("es-ES"))
    return date.format(formatter).replaceFirstChar { it.uppercase() }
}

private fun formatSessionDate(value: String): String {
    val date = value.toIsoDateOrNull() ?: return value
    return formatDate(date)
}
