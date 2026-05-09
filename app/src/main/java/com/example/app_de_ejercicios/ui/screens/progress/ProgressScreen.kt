package com.example.app_de_ejercicios.ui.screens.progress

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.app_de_ejercicios.data.BodyMeasure
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.WorkoutSession
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSettingsRow
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentBlue
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface

@Composable
fun ProgressScreen(
    state: EthosAppState,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
) {
    val totalMinutes = state.sessions.sumOf { it.minutes }
    val streak = state.sessions.size.coerceAtMost(14)
    val hasData = state.hasRealProgress

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { ProgressHeader(hasData = hasData) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricTile("Sesiones", state.sessions.size.toString(), Icons.Rounded.CalendarMonth, ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.1f), Modifier.weight(1f))
                MetricTile("Minutos", totalMinutes.toString(), Icons.Rounded.Timer, ethosBlueSurface(), Modifier.weight(1f))
                MetricTile("Racha", streak.toString(), Icons.Rounded.LocalFireDepartment, ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.12f), Modifier.weight(1f))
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
        item { TrackingList() }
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
private fun ProgressHeader(hasData: Boolean) {
    Column {
        Text(
            if (hasData) "Tu progreso\nya empezó" else "Tu progreso\nse construye aquí",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Text(
            if (hasData) "Tus sesiones guardadas empiezan a dibujar una tendencia." else "Registra tu primer entrenamiento y verás tu evolución.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MetricTile(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Surface(modifier = modifier.height(104.dp), shape = MaterialTheme.shapes.large, color = color, shadowElevation = 0.dp) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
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
            CalendarGrid(activeCount = sessions.size)
            WeeklyTrace(sessions = sessions)
            MuscleBalance(hasData = hasData)
            Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = if (hasData) ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerHigh) {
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
private fun CalendarGrid(activeCount: Int) {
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
                    val active = index < activeCount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .height(22.dp)
                            .clip(CircleShape)
                            .background(if (active) ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyTrace(sessions: List<WorkoutSession>) {
    val points = if (sessions.isEmpty()) {
        listOf(0.75f, 0.62f, 0.7f, 0.56f, 0.42f, 0.34f)
    } else {
        val recent = sessions.takeLast(6)
        val maxMinutes = recent.maxOf { it.minutes }.coerceAtLeast(1)
        recent.map { session -> 0.85f - (session.minutes.toFloat() / maxMinutes.toFloat()) * 0.55f }
    }
    val emptyTraceColor = MaterialTheme.colorScheme.outlineVariant
    val activeTraceColor = EthosAccentGreen.copy(alpha = 0.62f)
    val activeDotColor = EthosAccentGreen.copy(alpha = 0.86f)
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
private fun MuscleBalance(hasData: Boolean) {
    Column {
        Text("Balance muscular", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            EthosIllustration(R.drawable.ethos_avatar_profile, size = 86.dp)
            EthosIllustration(R.drawable.ethos_avatar_profile, size = 86.dp)
            Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (hasData) {
                    Legend("Registrado", EthosAccentGreen)
                    Legend("Por equilibrar", EthosAccentOrange)
                    Legend("Pendiente", MaterialTheme.colorScheme.surfaceContainerHighest)
                } else {
                    Legend("Sin datos", MaterialTheme.colorScheme.surfaceContainerHighest)
                    Legend("Pequeño", EthosAccentBlue)
                    Legend("Moderado", EthosAccentGreen)
                    Legend("Alto", EthosAccentOrange)
                }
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
private fun TrackingList() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Lo que registraremos", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
            Column(Modifier.padding(vertical = 8.dp)) {
                EthosSettingsRow(Icons.Rounded.CalendarMonth, "Constancia", "Entrenamientos por semana")
                EthosSettingsRow(Icons.Rounded.FitnessCenter, "Volumen", "Series, reps y carga total")
                EthosSettingsRow(Icons.AutoMirrored.Rounded.ShowChart, "Balance muscular", "Distribución del trabajo")
                EthosSettingsRow(Icons.AutoMirrored.Rounded.TrendingUp, "Marcas personales", "Tus mejores registros")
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

private fun measureSummary(measure: BodyMeasure): String = listOfNotNull(
    measure.weight.takeIf { it.isNotBlank() }?.let { "$it kg" },
    measure.waist.takeIf { it.isNotBlank() }?.let { "Cintura $it" },
    measure.note.takeIf { it.isNotBlank() },
).joinToString(" · ").ifBlank { "Sin detalle" }
