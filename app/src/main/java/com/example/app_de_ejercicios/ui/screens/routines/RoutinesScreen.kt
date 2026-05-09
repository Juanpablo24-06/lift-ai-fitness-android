package com.example.app_de_ejercicios.ui.screens.routines

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentBlue
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface

@Composable
fun RoutinesScreen(
    state: EthosAppState,
    onCreateRoutine: () -> Unit,
    onOpenRoutine: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { RoutinesHeader() }
        if (state.routines.isEmpty()) {
            item { WeeklyOrbit(onCreateRoutine = onCreateRoutine) }
            item { WeekConfigSummary() }
            item { SimpleStartCard(onCreateRoutine) }
            item { TemplateRow(onCreateRoutine) }
        } else {
            item { RoutineReadySummary(count = state.routines.size, onCreateRoutine = onCreateRoutine) }
            items(state.routines, key = { it.id }) { routine ->
                RoutinePlanningCard(routine = routine, onOpenRoutine = onOpenRoutine)
            }
        }
    }
}

@Composable
private fun RoutinesHeader() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Column {
            Text("Rutinas", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Organiza tu semana.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Entrena con propósito.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Todas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun WeeklyOrbit(onCreateRoutine: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Box(Modifier.height(360.dp).padding(10.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension * 0.36f
                drawCircle(
                    color = Color(0xFFD8C79A),
                    radius = radius,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
                )
                dayPositions(radius, center).forEachIndexed { index, offset ->
                    drawCircle(
                        color = if (index % 2 == 0) Color(0xFFF1F3EA) else Color(0xFFE3EDF3),
                        radius = 42f,
                        center = offset,
                    )
                }
            }
            dayPositionsUi().forEach { data ->
                Surface(
                    modifier = Modifier.align(data.alignment).padding(data.padding),
                    shape = CircleShape,
                    color = if (data.cool) ethosBlueSurface() else MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 1.dp,
                ) {
                    Text(
                        data.label,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Surface(modifier = Modifier.size(188.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(20.dp)) {
                    EthosIllustration(R.drawable.ethos_routine_notebook, size = 76.dp)
                    Text("Aún no tienes\nuna rutina", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(46.dp)
                            .clickable(onClick = onCreateRoutine),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "Diseñar rutina",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class OrbitDay(val label: String, val alignment: Alignment, val padding: PaddingValues, val cool: Boolean)

private fun dayPositionsUi() = listOf(
    OrbitDay("LUN", Alignment.TopCenter, PaddingValues(top = 18.dp), false),
    OrbitDay("MAR", Alignment.CenterEnd, PaddingValues(end = 8.dp, bottom = 122.dp), true),
    OrbitDay("MIÉ", Alignment.CenterEnd, PaddingValues(end = 28.dp, top = 120.dp), false),
    OrbitDay("VIE", Alignment.BottomCenter, PaddingValues(bottom = 16.dp), true),
    OrbitDay("SÁB", Alignment.CenterStart, PaddingValues(start = 30.dp, top = 120.dp), true),
    OrbitDay("DOM", Alignment.CenterStart, PaddingValues(start = 8.dp, bottom = 122.dp), false),
)

private fun dayPositions(radius: Float, center: Offset): List<Offset> {
    return listOf(-90f, -30f, 35f, 90f, 145f, 210f).map { degrees ->
        val radians = Math.toRadians(degrees.toDouble())
        Offset(
            x = center.x + kotlin.math.cos(radians).toFloat() * radius,
            y = center.y + kotlin.math.sin(radians).toFloat() * radius,
        )
    }
}

@Composable
private fun WeekConfigSummary() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryLine(Icons.Rounded.CalendarMonth, "Días por semana", "Sin definir")
            SummaryLine(Icons.Rounded.FitnessCenter, "Duración por sesión", "Sin definir")
            SummaryLine(Icons.Rounded.Tune, "Equipo principal", "Sin definir")
        }
    }
}

@Composable
private fun SummaryLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
        Text(label, modifier = Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SimpleStartCard(onCreateRoutine: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f), shadowElevation = 0.dp) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Una buena rutina empieza simple", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Elige tus días, agrega ejercicios y deja que la constancia haga el resto.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            EthosIllustration(R.drawable.ethos_home_equipment, size = 86.dp)
        }
    }
    Spacer(Modifier.height(12.dp))
    EthosPrimaryButton("Crear rutina", onCreateRoutine, icon = Icons.AutoMirrored.Rounded.ArrowForward)
}

@Composable
private fun TemplateRow(onCreateRoutine: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Plantillas para empezar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TemplateTile("Casa\n3 días", R.drawable.ethos_suggestion_home, ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f), Modifier.weight(1f), onCreateRoutine)
            TemplateTile("Movilidad\nsuave", R.drawable.ethos_yoga_mat, ethosBlueSurface(), Modifier.weight(1f), onCreateRoutine)
            TemplateTile("Cuerpo\ncompleto", R.drawable.ethos_kettlebell_dumbbell, ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.1f), Modifier.weight(1f), onCreateRoutine)
        }
    }
}

@Composable
private fun TemplateTile(title: String, @DrawableRes image: Int, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.height(136.dp).clickable(onClick = onClick), shape = MaterialTheme.shapes.large, color = color) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            EthosIllustration(image, size = 58.dp)
        }
    }
}

@Composable
private fun RoutineReadySummary(count: Int, onCreateRoutine: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f), shadowElevation = 0.dp) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("$count rutinas activas", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Tu semana está lista para ajustar entrenamientos y descansos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(modifier = Modifier.size(46.dp).clickable(onClick = onCreateRoutine), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun RoutinePlanningCard(routine: SavedRoutine, onOpenRoutine: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().clickable { onOpenRoutine(routine.id) }, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(routine.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("${routine.objective} · ${routine.level}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(11.dp).size(18.dp))
                }
            }
            WeekStrip(trainingDays = routine.trainingDays)
        }
    }
}

@Composable
private fun WeekStrip(trainingDays: Set<Int>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        weekLabels.forEachIndexed { index, label ->
            val active = index + 1 in trainingDays
            Surface(modifier = Modifier.weight(1f).height(64.dp), shape = MaterialTheme.shapes.large, color = if (active) ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.1f) else MaterialTheme.colorScheme.surfaceContainerHigh) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Box(Modifier.size(9.dp).clip(CircleShape).background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant))
                }
            }
        }
    }
}

private val weekLabels = listOf("L", "M", "X", "J", "V", "S", "D")
