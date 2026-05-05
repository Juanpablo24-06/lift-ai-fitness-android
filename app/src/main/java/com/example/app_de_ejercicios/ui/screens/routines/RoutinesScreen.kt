package com.example.app_de_ejercicios.ui.screens.routines

import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosEmptyStateCard
import com.example.app_de_ejercicios.ui.components.EthosFilterChip
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.SectionTitle
import com.example.app_de_ejercicios.ui.theme.EthosPrimarySoft
import com.example.app_de_ejercicios.ui.theme.EthosSurfaceSoft

@Composable
fun RoutinesScreen(
    state: EthosAppState,
    onCreateRoutine: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onDeleteRoutine: (String) -> Unit,
) {
    onDeleteRoutine
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Rutinas",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Planifica tus semanas con rutinas claras, días de descanso y sesiones fáciles de seguir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                EthosFilterChip("Todas", selected = true)
            }
        }
        if (state.routines.isEmpty()) {
            item {
                EthosEmptyStateCard(
                    illustration = R.drawable.ethos_routine_calendar,
                    title = "Organiza tu semana",
                    description = "Crea tu primera rutina y reparte los entrenamientos por días para que todo quede claro desde el inicio.",
                    buttonText = "Crear rutina",
                    onButtonClick = onCreateRoutine,
                    illustrationSize = 168.dp,
                )
            }
            item {
                SectionTitle("Ideas para empezar")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    RoutineSuggestionCard(
                        image = R.drawable.ethos_suggestion_home,
                        title = "Fuerza en casa",
                        subtitle = "Sesiones cortas y completas.",
                        modifier = Modifier.weight(1f),
                    )
                    RoutineSuggestionCard(
                        image = R.drawable.ethos_yoga_mat,
                        title = "Movilidad",
                        subtitle = "Más soltura y mejor postura.",
                        modifier = Modifier.weight(1f),
                    )
                    RoutineSuggestionCard(
                        image = R.drawable.ethos_kettlebell_dumbbell,
                        title = "Cuerpo completo",
                        subtitle = "Equilibrio entre fuerza y core.",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            item {
                EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.routines.size} rutinas activas",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tu semana está lista para ajustar entrenamientos y descansos.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BoxIcon(Icons.Rounded.CalendarMonth)
                    }
                }
            }
            item {
                EthosPrimaryButton("Crear rutina", onCreateRoutine)
            }
            item { SectionTitle("Plan semanal") }
            items(state.routines, key = { it.id }) { routine ->
                RoutinePlanningCard(
                    routine = routine,
                    onOpenRoutine = onOpenRoutine,
                )
            }
        }
    }
}

@Composable
private fun RoutinePlanningCard(
    routine: SavedRoutine,
    onOpenRoutine: (String) -> Unit,
) {
    EthosCard(
        modifier = Modifier.clickable { onOpenRoutine(routine.id) },
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${routine.objective} · ${routine.level}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BoxIcon(Icons.Rounded.FitnessCenter)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RoutineBadge("Días", "${routine.daysPerWeek}/semana", Modifier.weight(1f))
                RoutineBadge("Duración", "${routine.durationMinutes} min", Modifier.weight(1f))
                RoutineBadge("Hora", routine.suggestedTime, Modifier.weight(1f))
            }
            WeekStrip(trainingDays = routine.trainingDays)
        }
    }
}

@Composable
private fun WeekStrip(trainingDays: Set<Int>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        weekLabels.forEachIndexed { index, label ->
            val dayNumber = index + 1
            val isTraining = dayNumber in trainingDays
            Surface(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                color = if (isTraining) EthosPrimarySoft else EthosSurfaceSoft,
                shadowElevation = 0.dp,
            ) {
                Column(
                    modifier = Modifier.height(56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    if (isTraining) {
                        BoxIcon(Icons.Rounded.Check, compact = true)
                    } else {
                        Text(
                            text = "Desc.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineBadge(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(64.dp),
        shape = MaterialTheme.shapes.large,
        color = EthosSurfaceSoft,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun BoxIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, compact: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(EthosPrimarySoft)
            .padding(if (compact) 5.dp else 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(if (compact) 14.dp else 18.dp),
        )
    }
}

@Composable
private fun RoutineSuggestionCard(
    @DrawableRes image: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    EthosCard(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            EthosIllustration(image, size = 58.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private val weekLabels = listOf("L", "M", "X", "J", "V", "S", "D")
