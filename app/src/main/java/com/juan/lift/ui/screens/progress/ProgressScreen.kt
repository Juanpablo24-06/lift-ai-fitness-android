package com.juan.lift.ui.screens.progress

import com.juan.lift.data.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue

import com.juan.lift.ui.components.sharedLiftElement
import com.juan.lift.ui.components.sharedLiftText
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.ProgressSummary
import com.juan.lift.data.RoutineExerciseSection
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.TrackingMode
import com.juan.lift.data.WorkoutSession
import com.juan.lift.data.WeeklyStreakRow
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.completedSetCount
import com.juan.lift.data.progressCardDate
import com.juan.lift.data.countLabel
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.data.actualCompletedExerciseCount
import com.juan.lift.data.actualCompletedRepCount
import com.juan.lift.data.actualCompletedSetCount
import com.juan.lift.data.actualCompletedDurationSeconds
import com.juan.lift.data.actualMinutes
import com.juan.lift.data.progressSummary
import com.juan.lift.data.toIsoDateOrNull
import com.juan.lift.data.weeklyStreakRows
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftSettingsRow
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.DoneColor
import com.juan.lift.ui.theme.LiftAccentBlue
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressScreen(
    state: LiftAppState,
    model: ProgressViewModel,
    onBack: () -> Unit,
    onOpenSessions: () -> Unit,
    onOpenTime: () -> Unit,
    onOpenStreak: () -> Unit,
    onOpenVolume: () -> Unit,
) {
    val projection by model.uiState.collectAsStateWithLifecycle()
    val summary = projection.summary
    val notebookData = projection.notebook
    val recentSessions = projection.sessions.take(4)
    val dataTruthStats = projection.truth
    val exerciseRows = projection.exerciseRows
    val hasData = projection.sessions.isNotEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { ProgressHeader(hasData = hasData, onBack = onBack) }
        item {
            ProgressDestinationCard(
                title = "Historial de entrenamientos",
                value = summary.lastSession?.let { progressCardDate(it.date) } ?: "—",
                body = if (hasData) "${countLabel(summary.totalSessions, "sesión", "sesiones")} en total" else "Completa una sesión para verla aquí",
                icon = Icons.Rounded.CalendarMonth,
                accent = LiftAccentBlue,
                onClick = onOpenSessions,
            )
        }
        item {
            ProgressDestinationCard(
                title = "Progreso por ejercicio",
                value = if (exerciseRows.isNotEmpty()) countLabel(exerciseRows.size, "ejercicio", "ejercicios") else "—",
                body = if (exerciseRows.isNotEmpty()) "Registros reales por ejercicio" else "Se activa al registrar ejercicios",
                icon = Icons.Rounded.FitnessCenter,
                accent = LiftAccentViolet,
                onClick = onOpenVolume,
            )
        }
        item { ProgressNotebook(data = notebookData, onOpenTime = onOpenTime) }
        if (recentSessions.isNotEmpty()) {
            item { SessionHistoryCard(sessions = recentSessions) }
        }
        item { DataTruthCard(stats = dataTruthStats) }
    }
}

@Composable
private fun ProgressHeader(hasData: Boolean, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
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
                if (hasData) "Solo mostramos datos guardados en este dispositivo." else "Aquí aparecerán tus entrenamientos registrados.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProgressDestinationCard(title: String, value: String, body: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 98.dp)
            .noRippleClickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = "$title: $value. $body"
            },
        shape = MaterialTheme.shapes.extraLarge,
        color = liftTintedSurface(accent, darkAlpha = 0.09f, lightAlpha = 0.07f),
        shadowElevation = 0.dp,
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.sharedLiftElement("progress:$title:icon").size(24.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, modifier = Modifier.sharedLiftText("progress:$title:title"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(value, modifier = Modifier.sharedLiftText("progress:$title:value"), style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold, maxLines = 2, textAlign = TextAlign.End)
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ProgressNotebook(data: ProgressNotebookData, onOpenTime: () -> Unit) {
    val hasData = data.hasData
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(data.monthLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(if (hasData) "Tus sesiones empiezan a marcar el ritmo." else "Sin sesiones registradas todavía.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LiftIllustration(R.drawable.lift_progress_chart, size = 70.dp)
            }
            CalendarGrid(activeDates = data.activeDates, gridDates = data.gridDates)
            WeeklyTrace(data = data, onClick = onOpenTime)
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = if (hasData) liftTintedSurface(LiftAccentViolet, darkAlpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerHigh) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        if (hasData) {
                            "${countLabel(data.totalExerciseMarks, "ejercicio registrado", "ejercicios registrados")} esta etapa"
                        } else {
                            "Registra una sesión para activar esto"
                        },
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
        gridDates.chunked(7).forEach { dates ->
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                dates.forEach { date ->
                    val active = date in activeDates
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
private fun WeeklyTrace(data: ProgressNotebookData, onClick: (() -> Unit)? = null, expanded: Boolean = false) {
    if (!data.hasData) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text("Sin sesiones suficientes para dibujar una tendencia.", modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val clickModifier = if (onClick != null) Modifier.semantics { role = Role.Button; contentDescription = "Ver tendencia del tiempo entrenado" }.noRippleClickable(onClick = onClick) else Modifier
    val lineColor = LiftAccentViolet.copy(alpha = .62f)
    val dotColor = LiftAccentMint.copy(alpha = .86f)
    Column(Modifier.fillMaxWidth().then(clickModifier)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Ritmo semanal", modifier = Modifier.sharedLiftText("trace:title"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("${data.totalMinutes} min", modifier = Modifier.sharedLiftText("trace:minutes"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Canvas(Modifier.fillMaxWidth().sharedLiftElement("trace:plot").height(if (expanded) 168.dp else 76.dp)) {
            val inset = 5.dp.toPx()
            val width = (size.width - inset * 2).coerceAtLeast(0f)
            val step = width / data.tracePoints.lastIndex.coerceAtLeast(1)
            fun point(index: Int, y: Float) = Offset(inset + step * index, inset + (size.height - inset * 2) * y)
            data.tracePoints.zipWithNext().forEachIndexed { index, pair ->
                drawLine(lineColor, point(index, pair.first), point(index + 1, pair.second), strokeWidth = 1.5.dp.toPx())
            }
            data.tracePoints.forEachIndexed { index, y ->
                drawCircle(Color.White, 3.5.dp.toPx(), point(index, y))
                drawCircle(dotColor, 2.5.dp.toPx(), point(index, y))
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
                    title = formatSessionDate(session.date),
                    value = "${session.actualMinutes()} min · ${countLabel(session.actualCompletedExerciseCount(), "ejercicio", "ejercicios")}",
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
fun ProgressSessionsScreen(state: LiftAppState, model: ProgressViewModel, onBack: () -> Unit) {
    val projection by model.uiState.collectAsStateWithLifecycle()
    val summary = projection.summary
    val periodStats = projection.period
    val sessions = projection.sessions
    val exerciseCatalog = projection.catalog
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Historial de entrenamientos", "Historial guardado en este dispositivo.", Icons.Rounded.CalendarMonth, LiftAccentBlue, onBack, summary.lastSession?.let { progressCardDate(it.date) } ?: "—") }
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
fun ProgressTimeScreen(state: LiftAppState, model: ProgressViewModel, onBack: () -> Unit) {
    val projection by model.uiState.collectAsStateWithLifecycle()
    val summary = projection.summary
    val monday = projection.today.minusDays((projection.today.dayOfWeek.value - 1).toLong())
    val weekMinutes = projection.weekMinutes
    val maxMinutes = weekMinutes.maxOf { it.second }.coerceAtLeast(1)
    val recentSessions = projection.sessions.take(10)
    val notebookData = projection.notebook
    val exerciseCatalog = projection.catalog
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Tiempo", "Minutos reales por sesión y por semana.", Icons.Rounded.Timer, LiftAccentOrange, onBack) }
        if (notebookData.hasData) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp,
                ) {
                    Box(Modifier.padding(18.dp)) {
                        WeeklyTrace(data = notebookData, expanded = true)
                    }
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(LiftAccentOrange, darkAlpha = 0.09f), shadowElevation = 0.dp) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("${summary.minutesThisWeek} min esta semana", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(weekRangeLabel(monday), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
fun ProgressStreakScreen(state: LiftAppState, model: ProgressViewModel, onBack: () -> Unit) {
    val projection by model.uiState.collectAsStateWithLifecycle()
    val summary = projection.summary
    val weeks = projection.weeks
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
                        Text(countLabel(summary.currentStreak, "semana", "semanas"), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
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
fun ProgressVolumeScreen(state: LiftAppState, model: ProgressViewModel, onBack: () -> Unit) {
    val projection by model.uiState.collectAsStateWithLifecycle()
    val summary = projection.summary
    val rows = projection.exerciseRows
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ProgressDetailHeader(
                "Progreso por ejercicio",
                "Series, repeticiones y tiempo registrados en cada ejercicio.",
                Icons.Rounded.FitnessCenter,
                LiftAccentViolet,
                onBack,
                if (rows.isNotEmpty()) countLabel(rows.size, "ejercicio", "ejercicios") else "—",
            )
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.1f), shadowElevation = 0.dp) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TinyStat("Series", summary.completedSets.toString(), Modifier.weight(1f))
                    TinyStat("Reps", summary.completedReps.toString(), Modifier.weight(1f))
                    TinyStat("Ejercicios", rows.size.toString(), Modifier.weight(1f))
                }
            }
        }
        if (rows.isEmpty()) {
            item { EmptyProgressDetail("Sin ejercicios registrados", "Completa una serie para ver el progreso agrupado por ejercicio.") }
        } else {
            item { SectionText("Detalle por ejercicio") }
            items(rows, key = { it.exerciseId }) { row -> ExerciseVolumeCard(row = row) }
        }
    }
}

@Composable
private fun ProgressDetailHeader(title: String, subtitle: String, icon: ImageVector, accent: Color, onBack: () -> Unit, sharedValue: String? = null) {
    Row(verticalAlignment = Alignment.Top) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, modifier = Modifier.sharedLiftText("progress:$title:title"), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            sharedValue?.let { Text(it, modifier = Modifier.sharedLiftText("progress:$title:value"), style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold) }
        }
        Box(Modifier.size(42.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.sharedLiftElement("progress:$title:icon").size(22.dp))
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
                Text(if (row.completed) "${countLabel(row.sessionCount, "sesión", "sesiones")} · ${row.minutes} min" else "Sin entrenamiento registrado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    val completedExercises = remember(session) { session.actualCompletedExerciseCount() }
    val completedSets = remember(session) { session.actualCompletedSetCount() }
    val completedReps = remember(session) { session.actualCompletedRepCount() }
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
                Text("${session.actualMinutes()} min", style = MaterialTheme.typography.titleSmall, color = LiftAccentOrange, fontWeight = FontWeight.Bold)
            }
            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TinyStat("Ejercicios", completedExercises.toString(), Modifier.weight(1f))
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
    val duration = log.actualCompletedDurationSeconds()
    val detail = buildString {
        append(countLabel(log.completedSetCount(), "serie", "series"))
        val reps = log.actualCompletedRepCount()
        if (reps > 0) append(" · $reps reps")
        if (duration > 0) append(" · ${duration}s")
        if (log.distanceText.isNotBlank()) append(" · ${log.distanceText} m")
        if (log.weightText.isNotBlank()) {
            val weight = log.weightText.trim()
            append(
                when (exercise?.trackingMode) {
                    TrackingMode.WEIGHT_REPS -> " · ${weight.removeSuffix(" kg").trim()} kg"
                    TrackingMode.BODYWEIGHT_ASSISTED -> " · $weight kg de asistencia"
                    else -> " · $weight"
                },
            )
        }
    }
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(exercise?.name ?: "Ejercicio eliminado", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                if (log.note.isNotBlank()) {
                    Text(
                        log.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                    )
                }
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
                .height(86.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (minutes > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(((minutes.toFloat() / maxMinutes.toFloat()) * 86f).coerceAtLeast(8f).dp)
                        .clip(CircleShape)
                        .background(LiftAccentOrange),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ExerciseVolumeCard(row: ExerciseVolumeRow) {
    val name = row.exercise?.name ?: "Ejercicio eliminado"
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

private fun weekRangeLabel(monday: LocalDate): String =
    "${formatDate(monday)} – ${formatDate(monday.plusDays(6))}"

private fun monthLabel(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-ES")))
        .replaceFirstChar { it.uppercase() }

private fun formatDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE d MMM", Locale.forLanguageTag("es-ES"))
    return date.format(formatter).replaceFirstChar { it.uppercase() }
}

private fun formatSessionDate(value: String): String {
    val date = value.toIsoDateOrNull() ?: return value
    return formatDate(date)
}
