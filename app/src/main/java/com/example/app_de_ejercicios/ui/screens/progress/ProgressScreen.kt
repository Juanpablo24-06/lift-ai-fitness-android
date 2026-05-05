package com.example.app_de_ejercicios.ui.screens.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BodyMeasure
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosMetricCard
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSettingsRow
import com.example.app_de_ejercicios.ui.components.SectionTitle

@Composable
fun ProgressScreen(
    state: EthosAppState,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
) {
    val totalMinutes = state.sessions.sumOf { it.minutes }
    val streak = state.sessions.size.coerceAtMost(14)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Progreso",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Tu evolución se verá aquí cuando empieces a entrenar y registrar tu constancia.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                EthosMetricCard("Sesiones", state.sessions.size.toString(), Icons.Rounded.CalendarMonth, Modifier.weight(1f))
                EthosMetricCard("Minutos", totalMinutes.toString(), Icons.Rounded.Timer, Modifier.weight(1f))
                EthosMetricCard("Racha", streak.toString(), Icons.Rounded.LocalFireDepartment, Modifier.weight(1f))
            }
        }
        item {
            ProgressHeroCard(hasData = state.hasRealProgress, onAddMeasure = onAddMeasure)
        }
        if (state.measures.isNotEmpty()) {
            item {
                SectionTitle("Medidas recientes")
                Spacer(Modifier.height(10.dp))
                EthosCard {
                    state.measures.takeLast(3).reversed().forEach { measure ->
                        MeasureRow(measure = measure, onDeleteMeasure = onDeleteMeasure)
                    }
                }
            }
        }
        item {
            SectionTitle("Lo que verás")
            Spacer(Modifier.height(10.dp))
            EthosCard {
                EthosSettingsRow(Icons.Rounded.CalendarMonth, "Constancia", "Días y semanas entrenadas")
                EthosSettingsRow(Icons.Rounded.Timer, "Tiempo", "Minutos acumulados")
                EthosSettingsRow(Icons.Rounded.FitnessCenter, "Volumen", "Series, repeticiones y carga")
                EthosSettingsRow(Icons.Rounded.TrendingUp, "Evolución", "Cambios a lo largo del tiempo")
            }
        }
    }
}

@Composable
private fun ProgressHeroCard(hasData: Boolean, onAddMeasure: () -> Unit) {
    EthosCard(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            EthosIllustration(R.drawable.ethos_progress_chart, size = 124.dp)
            Text(
                text = if (hasData) "Tu progreso ya está tomando forma" else "Tu progreso aparecerá aquí",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (hasData) {
                    "Sigue entrenando y registrando tus medidas para ver tu constancia, volumen y evolución."
                } else {
                    "Cuando completes sesiones y guardes medidas, verás estadísticas sencillas y útiles sobre tu evolución."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (!hasData) {
                Spacer(Modifier.height(18.dp))
                EthosPrimaryButton("Registrar medida", onClick = onAddMeasure)
            }
        }
    }
}

@Composable
private fun MeasureRow(measure: BodyMeasure, onDeleteMeasure: (String) -> Unit) {
    EthosSettingsRow(
        icon = Icons.Rounded.ShowChart,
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
