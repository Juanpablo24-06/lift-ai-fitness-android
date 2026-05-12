package com.example.app_de_ejercicios.ui.screens.routines

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentMint
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosSoftSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface
import java.time.LocalDate

@Composable
fun RoutinesScreen(
    state: EthosAppState,
    onBack: () -> Unit,
    onCreateRoutine: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onStartRoutine: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { RoutinesHeader(onBack = onBack) }
        routinesSectionItems(
            state = state,
            onCreateRoutine = onCreateRoutine,
            onOpenRoutine = onOpenRoutine,
            onToggleRoutine = onToggleRoutine,
            onStartRoutine = onStartRoutine,
        )
    }
}

fun LazyListScope.routinesSectionItems(
    state: EthosAppState,
    onCreateRoutine: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onStartRoutine: (String) -> Unit,
    showSectionTitle: Boolean = false,
    showCreateActions: Boolean = true,
    showReadySummary: Boolean = true,
) {
    val today = LocalDate.now()
    val orderedRoutines = state.routines.sortedWith(
        compareBy<SavedRoutine> { routineSortRank(it, today) }
            .thenBy { it.name.lowercase() },
    )

    if (showSectionTitle) item { RoutinesSectionHeader() }

    if (state.routines.isEmpty()) {
        item { RoutinesEmptyState(onCreateRoutine = onCreateRoutine, showCreateAction = showCreateActions) }
    } else {
        if (showReadySummary) {
            item {
                RoutineReadySummary(
                    count = state.routines.count { it.isActiveOn(today) },
                    onCreateRoutine = onCreateRoutine,
                    showCreateAction = showCreateActions,
                )
            }
        }
        items(orderedRoutines) { routine ->
            RoutinePlanningCard(
                routine = routine,
                onOpenRoutine = onOpenRoutine,
                onToggleRoutine = onToggleRoutine,
                onStartRoutine = onStartRoutine,
                isToday = routine.isActiveOn(today) && today.dayOfWeek.value in routine.trainingDays,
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
                Text("Crea un plan simple, añade calentamiento si lo necesitas y deja los ejercicios listos para empezar desde Entrenar.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (showCreateAction) {
                    Spacer(Modifier.height(4.dp))
                    EthosPrimaryButton("Crear rutina", onCreateRoutine, icon = Icons.Rounded.Add)
                }
            }
            EthosIllustration(R.drawable.ethos_routine_notebook, size = 92.dp)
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
                            .noRippleClickable(onClick = onCreateRoutine),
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
            SummaryLine(Icons.Rounded.EventAvailable, "Equipo principal", "Sin definir")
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
    Surface(modifier = modifier.height(136.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.large, color = color) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            EthosIllustration(image, size = 58.dp)
        }
    }
}

@Composable
private fun RoutineReadySummary(count: Int, onCreateRoutine: () -> Unit, showCreateAction: Boolean) {
    val label = if (count == 1) "1 rutina activa" else "$count rutinas activas"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = ethosTintedSurface(EthosAccentMint, darkAlpha = 0.09f),
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.padding(start = 18.dp, top = 18.dp, end = 14.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Tu semana tiene un plan listo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    modifier: Modifier = Modifier,
) {
    val enabled = routine.isEnabled
    val accent = if (enabled) EthosAccentMint else EthosAccentViolet
    val contentAlpha = if (enabled) 1f else 0.78f
    val schedule = routineScheduleLabel(routine)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .noRippleClickable { onOpenRoutine(routine.id) },
        shape = MaterialTheme.shapes.extraLarge,
        color = if (enabled) ethosBlueSurface() else ethosSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Box(Modifier.height(244.dp)) {
            RoutineWatermark(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 22.dp, top = 34.dp)
                    .size(width = 156.dp, height = 108.dp),
                accent = accent,
                enabled = enabled,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .padding(top = 10.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(accent),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            routine.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (isToday) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Toca hoy",
                                style = MaterialTheme.typography.labelMedium,
                                color = EthosAccentOrange,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            routineDescriptor(routine),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (schedule.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                schedule,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent.copy(alpha = if (enabled) 0.9f else 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    RoutineToggle(
                        checked = enabled,
                        accent = accent,
                        onToggle = { onToggleRoutine(routine.id, !enabled) },
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InlineMetric(Icons.Rounded.Schedule, "${routine.durationMinutes} min", EthosAccentOrange, enabled)
                    }
                    WeekDots(trainingDays = routine.trainingDays, accent = accent, enabled = enabled)
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(44.dp).noRippleClickable(onClick = { onStartRoutine(routine.id) }),
                        shape = CircleShape,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceContainerHighest,
                        shadowElevation = 0.dp,
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = if (enabled) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Comenzar", style = MaterialTheme.typography.titleSmall, color = if (enabled) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineToggle(checked: Boolean, accent: Color, onToggle: () -> Unit) {
    Surface(
        modifier = Modifier
            .width(54.dp)
            .height(32.dp)
            .noRippleClickable(onClick = onToggle),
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

@Composable
private fun InlineMetric(icon: ImageVector, text: String, accent: Color, enabled: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = accent.copy(alpha = if (enabled) 1f else 0.82f), modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.82f),
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun WeekDots(trainingDays: Set<Int>, accent: Color, enabled: Boolean) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        weekLabels.forEachIndexed { index, label ->
            val active = index + 1 in trainingDays
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.92f), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .size(if (active) 10.dp else 9.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active -> accent.copy(alpha = if (enabled) 1f else 0.86f)
                                else -> MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun RoutineWatermark(modifier: Modifier, accent: Color, enabled: Boolean) {
    val background = MaterialTheme.colorScheme.background
    val markColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.15f else 0.1f)
    Canvas(modifier = modifier) {
        val alpha = if (enabled) 0.2f else 0.13f
        rotate(-8f, pivot = Offset(size.width * 0.45f, size.height * 0.42f)) {
            drawRoundRect(
                color = accent.copy(alpha = alpha * 0.8f),
                topLeft = Offset(size.width * 0.08f, size.height * 0.24f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.62f, size.height * 0.26f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height * 0.13f, size.height * 0.13f),
            )
            drawRoundRect(
                color = accent.copy(alpha = alpha * 0.42f),
                topLeft = Offset(size.width * 0.22f, size.height * 0.48f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.68f, size.height * 0.18f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height * 0.08f, size.height * 0.08f),
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = background.copy(alpha = 0.2f),
                radius = size.height * 0.12f,
                center = Offset(size.width * 0.18f, size.height * 0.37f),
                style = Stroke(width = 4.dp.toPx()),
            )
        }
        drawDumbbell(
            center = Offset(size.width * 0.67f, size.height * 0.58f),
            color = markColor,
        )
    }
}

private fun DrawScope.drawDumbbell(center: Offset, color: Color) {
    val handle = 42.dp.toPx()
    val plate = 18.dp.toPx()
    drawLine(
        color = color,
        start = Offset(center.x - handle / 2f, center.y),
        end = Offset(center.x + handle / 2f, center.y),
        strokeWidth = 8.dp.toPx(),
        cap = StrokeCap.Round,
    )
    listOf(center.x - handle / 2f, center.x + handle / 2f).forEach { x ->
        drawRoundRect(
            color = color,
            topLeft = Offset(x - plate / 2f, center.y - plate),
            size = androidx.compose.ui.geometry.Size(plate, plate * 2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx(), 5.dp.toPx()),
        )
    }
}

private fun routineDescriptor(routine: SavedRoutine): String {
    return listOf(routine.objective, routine.level, "Casa")
        .filter { it.isNotBlank() }
        .joinToString(" · ")
}

private fun routineSortRank(routine: SavedRoutine, today: LocalDate): Int = when {
    routine.isActiveOn(today) -> 0
    routine.isEnabled -> 1
    else -> 2
}

private fun routineScheduleLabel(routine: SavedRoutine): String = when {
    routine.startDate.isBlank() && routine.endDate.isBlank() -> ""
    routine.startDate.isNotBlank() && routine.endDate.isNotBlank() -> "${routine.startDate} a ${routine.endDate}"
    routine.startDate.isNotBlank() -> "Desde ${routine.startDate}"
    else -> "Hasta ${routine.endDate}"
}

private val weekLabels = listOf("L", "M", "X", "J", "V", "S", "D")
