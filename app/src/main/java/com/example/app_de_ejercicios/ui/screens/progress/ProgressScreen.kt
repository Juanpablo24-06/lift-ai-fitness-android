package com.example.app_de_ejercicios.ui.screens.progress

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ShowChart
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
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.BodyMeasure
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.ProgressSummary
import com.example.app_de_ejercicios.data.RoutineExerciseSection
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.WeekDayStatus
import com.example.app_de_ejercicios.data.WorkoutSession
import com.example.app_de_ejercicios.data.progressSummary
import com.example.app_de_ejercicios.data.toIsoDateOrNull
import com.example.app_de_ejercicios.data.weeklyTrainingStatus
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSettingsRow
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentMint
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressScreen(
    state: EthosAppState,
    onBack: () -> Unit,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
    onOpenSessions: () -> Unit,
    onOpenWeek: () -> Unit,
    onOpenTime: () -> Unit,
    onOpenStreak: () -> Unit,
    onOpenVolume: () -> Unit,
    onOpenMeasures: () -> Unit,
) {
    val summary = progressSummary(state)
    val hasData = state.hasRealProgress

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { ProgressHeader(hasData = hasData, onBack = onBack) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricTile("Sesiones", summary.totalSessions.toString(), Icons.Rounded.CalendarMonth, EthosAccentViolet, ethosBlueSurface(), Modifier.weight(1f), onOpenSessions)
                MetricTile("Semana", summary.sessionsThisWeek.toString(), Icons.AutoMirrored.Rounded.ShowChart, EthosAccentMint, MaterialTheme.colorScheme.surfaceContainerLow, Modifier.weight(1f), onOpenWeek)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricTile("Minutos", summary.totalMinutes.toString(), Icons.Rounded.Timer, EthosAccentOrange, ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.1f), Modifier.weight(1f), onOpenTime)
                MetricTile("Racha", summary.currentStreak.toString(), Icons.Rounded.LocalFireDepartment, EthosAccentOrange, ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.1f), Modifier.weight(1f), onOpenStreak)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricTile("Series", summary.completedSets.toString(), Icons.Rounded.FitnessCenter, EthosAccentViolet, ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.1f), Modifier.weight(1f), onOpenVolume)
                MetricTile("Medidas", state.measures.size.toString(), Icons.Rounded.Scale, EthosAccentMint, MaterialTheme.colorScheme.surfaceContainerLow, Modifier.weight(1f), onOpenMeasures)
            }
        }
        item { ProgressNotebook(sessions = state.sessions) }
        if (state.sessions.isNotEmpty()) {
            item { SessionHistoryCard(sessions = state.sessions) }
        }
        if (state.measures.isNotEmpty()) {
            item {
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                    Column(Modifier.padding(12.dp)) {
                        state.measures.takeLast(3).reversed().forEach { measure ->
                            MeasureRow(measure = measure, onDeleteMeasure = onDeleteMeasure)
                        }
                    }
                }
            }
        }
        item { DataTruthCard(state = state) }
        item {
            EthosPrimaryButton(
                text = if (state.measures.isEmpty()) "Añadir primera medida" else "Añadir medida",
                onClick = onAddMeasure,
                icon = Icons.Rounded.Add,
            )
        }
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
private fun MetricTile(title: String, value: String, icon: ImageVector, accent: Color, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(104.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.large, color = color, shadowElevation = 0.dp) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ProgressNotebook(sessions: List<WorkoutSession>) {
    val hasData = sessions.isNotEmpty()
    val totalExerciseMarks = sessions.sumOf { it.completedExercises }
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (hasData) "Calendario activo" else "Mayo 2026", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(if (hasData) "Tus sesiones empiezan a marcar el ritmo." else "Sin sesiones registradas todavía.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EthosIllustration(R.drawable.ethos_progress_chart, size = 70.dp)
            }
            CalendarGrid(sessions = sessions)
            WeeklyTrace(sessions = sessions)
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = if (hasData) ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerHigh) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        if (hasData) "$totalExerciseMarks ejercicios registrados esta etapa" else "Registra una sesión para activar esto",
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
private fun CalendarGrid(sessions: List<WorkoutSession>) {
    val activeDates = sessions.map { it.date }.toSet()
    val today = LocalDate.now()
    val gridDates = (27 downTo 0).map { today.minusDays(it.toLong()).toString() }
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
                            .background(if (active) ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyTrace(sessions: List<WorkoutSession>) {
    if (sessions.isEmpty()) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text("Sin sesiones suficientes para dibujar una tendencia.", modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val recent = sessions.takeLast(6)
    val maxMinutes = recent.maxOf { it.minutes }.coerceAtLeast(1)
    val points = recent.map { session -> 0.85f - (session.minutes.toFloat() / maxMinutes.toFloat()) * 0.55f }
    val emptyTraceColor = MaterialTheme.colorScheme.outlineVariant
    val activeTraceColor = EthosAccentViolet.copy(alpha = 0.62f)
    val activeDotColor = EthosAccentMint.copy(alpha = 0.86f)
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Ritmo semanal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(
                if (sessions.isEmpty()) "Sin datos" else "${sessions.sumOf { it.minutes }} min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Canvas(Modifier.fillMaxWidth().height(76.dp)) {
            val step = size.width / (points.lastIndex.coerceAtLeast(1))
            points.zipWithNext().forEachIndexed { index, pair ->
                drawLine(
                    color = if (sessions.isEmpty()) emptyTraceColor else activeTraceColor,
                    start = Offset(step * index, size.height * pair.first),
                    end = Offset(step * (index + 1), size.height * pair.second),
                    strokeWidth = 3f,
                )
            }
            points.forEachIndexed { index, y ->
                drawCircle(Color.White, 7f, Offset(step * index, size.height * y))
                drawCircle(if (sessions.isEmpty()) emptyTraceColor else activeDotColor, 5f, Offset(step * index, size.height * y))
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(sessions: List<WorkoutSession>) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Últimas sesiones", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            sessions.takeLast(4).reversed().forEach { session ->
                EthosSettingsRow(
                    icon = Icons.Rounded.Timer,
                    title = session.date,
                    value = "${session.minutes} min · ${session.completedExercises} ejercicios",
                )
            }
        }
    }
}

@Composable
private fun Legend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(label, modifier = Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DataTruthCard(state: EthosAppState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Datos conectados", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
            Column(Modifier.padding(vertical = 8.dp)) {
                EthosSettingsRow(Icons.Rounded.CalendarMonth, "Sesiones", "${state.sessions.size} guardadas")
                EthosSettingsRow(Icons.Rounded.FitnessCenter, "Ejercicios", "${state.sessions.sumOf { it.completedExercises }} completados")
                EthosSettingsRow(Icons.AutoMirrored.Rounded.ShowChart, "Medidas", "${state.measures.size} registros")
                EthosSettingsRow(Icons.AutoMirrored.Rounded.TrendingUp, "Detalle", if (state.sessions.any { it.exerciseLogs.isNotEmpty() }) "Series y repeticiones disponibles" else "Se activará con próximas sesiones")
            }
        }
    }
}

@Composable
private fun MeasureRow(measure: BodyMeasure, onDeleteMeasure: (String) -> Unit) {
    EthosSettingsRow(
        icon = Icons.AutoMirrored.Rounded.ShowChart,
        title = measure.date,
        value = measureSummary(measure),
        onClick = { onDeleteMeasure(measure.id) },
    )
}

@Composable
fun ProgressSessionsScreen(state: EthosAppState, onBack: () -> Unit) {
    val summary = progressSummary(state)
    val sessions = remember(state.sessions) {
        state.sessions.sortedWith(compareByDescending<WorkoutSession> { it.date.toIsoDateOrNull() ?: LocalDate.MIN }.thenByDescending { it.id })
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Sesiones", "Historial guardado en este dispositivo.", Icons.Rounded.CalendarMonth, EthosAccentViolet, onBack) }
        item { ProgressSummaryBand(summary = summary, accent = EthosAccentViolet) }
        if (sessions.isEmpty()) {
            item { EmptyProgressDetail("Aún no hay sesiones", "Completa un entrenamiento desde Inicio o Entrenar y aquí aparecerá el historial real.") }
        } else {
            items(sessions) { session ->
                SessionDetailCard(state = state, session = session)
            }
        }
    }
}

@Composable
fun ProgressWeekScreen(state: EthosAppState, onBack: () -> Unit) {
    val week = remember(state.routines, state.sessions) { weeklyTrainingStatus(state) }
    val today = LocalDate.now()
    val routinesById = remember(state.routines) { state.routines.associateBy { it.id } }
    val planned = week.count { it.planned }
    val completed = week.count { it.completed }
    val missed = week.count { it.missed(today) }
    val recovery = week.count { !it.planned && !it.completed }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Semana", "Cumplimiento de la semana actual con datos guardados.", Icons.AutoMirrored.Rounded.ShowChart, EthosAccentMint, onBack) }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shadowElevation = 0.dp,
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        if (planned == 0) "Sin rutina activa para esta semana" else "$completed de $planned entrenos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TinyStat("Hecho", completed.toString(), Modifier.weight(1f))
                        TinyStat("Pendiente", missed.toString(), Modifier.weight(1f))
                        TinyStat("Recup.", recovery.toString(), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val accent = progressWeekAccent(day, today)
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(if (day.date == today) 54.dp else 46.dp)
                                        .clip(CircleShape)
                                        .background(ethosTintedSurface(accent, darkAlpha = if (day.date == today) 0.26f else 0.14f, lightAlpha = 0.1f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        day.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(Modifier.height(7.dp))
                                Box(Modifier.size(if (day.completed) 9.dp else 6.dp).clip(CircleShape).background(accent))
                            }
                        }
                    }
                }
            }
        }
        items(week) { day ->
            val accent = progressWeekAccent(day, today)
            val routineNames = day.plannedRoutineIds
                .mapNotNull { routinesById[it]?.name }
                .ifEmpty { day.completedRoutineIds.mapNotNull { routinesById[it]?.name } }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = ethosTintedSurface(accent, darkAlpha = 0.08f, lightAlpha = 0.07f),
                shadowElevation = 0.dp,
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = accent.copy(alpha = 0.18f)) {
                        Text(
                            day.label,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(formatDate(day.date), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(
                            progressWeekStatus(day, today),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (routineNames.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                routineNames.joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Text(
                        "${day.completedRoutineIds.size}/${day.plannedRoutineIds.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressTimeScreen(state: EthosAppState, onBack: () -> Unit) {
    val summary = progressSummary(state)
    val today = LocalDate.now()
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val weekMinutes = (0..6).map { offset ->
        val date = monday.plusDays(offset.toLong())
        date to state.sessions.filter { it.date == date.toString() }.sumOf { it.minutes }
    }
    val maxMinutes = weekMinutes.maxOf { it.second }.coerceAtLeast(1)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Tiempo", "Minutos reales por sesión y por semana.", Icons.Rounded.Timer, EthosAccentOrange, onBack) }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.09f), shadowElevation = 0.dp) {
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
            items(state.sessions.takeLast(10).reversed()) { session ->
                SessionDetailCard(state = state, session = session, compact = true)
            }
        }
    }
}

@Composable
fun ProgressStreakScreen(state: EthosAppState, onBack: () -> Unit) {
    val summary = progressSummary(state)
    val week = weeklyTrainingStatus(state)
    val today = LocalDate.now()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Racha", "Constancia conectada a rutinas activas y sesiones guardadas.", Icons.Rounded.LocalFireDepartment, EthosAccentOrange, onBack) }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.16f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = EthosAccentOrange, modifier = Modifier.size(30.dp))
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("${summary.currentStreak} días", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("Racha actual según fechas con sesión registrada.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { SectionText("Semana activa") }
        items(week) { day ->
            val accent = when {
                day.completed -> EthosAccentGreen
                day.missed(today) -> EthosAccentOrange
                day.planned -> EthosAccentMint
                else -> EthosAccentViolet
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = ethosTintedSurface(accent, darkAlpha = 0.09f, lightAlpha = 0.08f),
                shadowElevation = 0.dp,
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = accent.copy(alpha = 0.18f)) {
                        Text(day.label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(formatDate(day.date), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(
                            when {
                                day.completed -> "Completado"
                                day.missed(today) -> "Pendiente sin registrar"
                                day.planned -> "Planificado"
                                else -> "Recuperación"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text("${day.completedRoutineIds.size}/${day.plannedRoutineIds.size}", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProgressVolumeScreen(state: EthosAppState, onBack: () -> Unit) {
    val summary = progressSummary(state)
    val exercises = remember(state.customExercises) { (BaseExercises.all + state.customExercises).distinctBy { it.id }.associateBy { it.id } }
    val rows = remember(state.sessions, exercises) { exerciseVolumeRows(state, exercises) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Volumen", "Series, repeticiones y tiempo registrados durante sesiones.", Icons.Rounded.FitnessCenter, EthosAccentViolet, onBack) }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.1f), shadowElevation = 0.dp) {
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
            items(rows) { row -> ExerciseVolumeCard(row = row) }
        }
    }
}

@Composable
fun ProgressMeasuresScreen(
    state: EthosAppState,
    onBack: () -> Unit,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ProgressDetailHeader("Medidas", "Registros corporales guardados manualmente.", Icons.Rounded.Scale, EthosAccentMint, onBack) }
        if (state.measures.isEmpty()) {
            item { EmptyProgressDetail("Sin medidas todavía", "Guarda peso, cintura u otra nota cuando quieras comparar cambios reales.") }
        } else {
            items(state.measures.reversed()) { measure ->
                Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
                    MeasureRow(measure = measure, onDeleteMeasure = onDeleteMeasure)
                }
            }
        }
        item {
            EthosPrimaryButton(
                text = if (state.measures.isEmpty()) "Añadir primera medida" else "Añadir medida",
                onClick = onAddMeasure,
                icon = Icons.Rounded.Add,
            )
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
        Box(Modifier.size(42.dp).clip(CircleShape).background(ethosTintedSurface(accent, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun ProgressSummaryBand(summary: ProgressSummary, accent: Color) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(accent, darkAlpha = 0.1f), shadowElevation = 0.dp) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TinyStat("Sesiones", summary.totalSessions.toString(), Modifier.weight(1f))
            TinyStat("Min", summary.totalMinutes.toString(), Modifier.weight(1f))
            TinyStat("Racha", summary.currentStreak.toString(), Modifier.weight(1f))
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
private fun SessionDetailCard(state: EthosAppState, session: WorkoutSession, compact: Boolean = false) {
    val routineName = state.routines.firstOrNull { it.id == session.routineId }?.name ?: if (session.routineId == "free") "Entrenamiento libre" else "Rutina eliminada"
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(routineName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(formatSessionDate(session.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${session.minutes} min", style = MaterialTheme.typography.titleSmall, color = EthosAccentOrange, fontWeight = FontWeight.Bold)
            }
            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TinyStat("Ejercicios", session.completedExercises.toString(), Modifier.weight(1f))
                    TinyStat("Series", (session.completedSets.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.setsCompleted }).toString(), Modifier.weight(1f))
                    TinyStat("Reps", (session.completedReps.takeIf { it > 0 } ?: session.exerciseLogs.sumOf { it.repsCompleted }).toString(), Modifier.weight(1f))
                }
            }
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
                .background(if (minutes > 0) EthosAccentOrange else MaterialTheme.colorScheme.surfaceContainerHighest),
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

private fun exerciseVolumeRows(state: EthosAppState, exercises: Map<String, SavedExercise>): List<ExerciseVolumeRow> {
    return state.sessions
        .flatMap { it.exerciseLogs }
        .groupBy { it.exerciseId }
        .map { (exerciseId, logs) ->
            ExerciseVolumeRow(
                exercise = exercises[exerciseId],
                exerciseId = exerciseId,
                sets = logs.sumOf { it.setsCompleted },
                reps = logs.sumOf { it.repsCompleted },
                durationSeconds = logs.sumOf { it.durationSeconds },
                warmupSets = logs.filter { it.section == RoutineExerciseSection.WARMUP }.sumOf { it.setsCompleted },
                mainSets = logs.filter { it.section == RoutineExerciseSection.MAIN }.sumOf { it.setsCompleted },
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
                Box(Modifier.size(42.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size(22.dp))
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

private fun measureSummary(measure: BodyMeasure): String = listOfNotNull(
    measure.weight.takeIf { it.isNotBlank() }?.let { "$it kg" },
    measure.waist.takeIf { it.isNotBlank() }?.let { "Cintura $it" },
    measure.note.takeIf { it.isNotBlank() },
).joinToString(" · ").ifBlank { "Sin detalle" }

private fun progressWeekAccent(day: WeekDayStatus, today: LocalDate): Color = when {
    day.completed -> EthosAccentGreen
    day.missed(today) -> EthosAccentOrange
    day.date == today -> EthosAccentOrange
    day.planned -> EthosAccentMint
    else -> EthosAccentViolet
}

private fun progressWeekStatus(day: WeekDayStatus, today: LocalDate): String = when {
    day.completed -> "Entrenamiento registrado"
    day.missed(today) -> "Pendiente sin registrar"
    day.planned -> "Plan activo para este día"
    else -> "Recuperación o sin plan"
}

private fun formatDate(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE d MMM", Locale.forLanguageTag("es-ES"))
    return date.format(formatter).replaceFirstChar { it.uppercase() }
}

private fun formatSessionDate(value: String): String {
    val date = value.toIsoDateOrNull() ?: return value
    return formatDate(date)
}
