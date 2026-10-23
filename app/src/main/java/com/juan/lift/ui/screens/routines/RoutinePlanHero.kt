package com.juan.lift.ui.screens.routines

import com.juan.lift.domain.routines.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.toIsoDateOrNull
import com.juan.lift.ui.components.RoutineDaysSelector
import com.juan.lift.ui.components.RoutineName
import com.juan.lift.ui.components.RoutineSummary
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentMint
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Both the list card and the real detail use this header. The date row and
// action rail fold away while the title, summary and seven days keep their place.
@Composable
internal fun RoutinePlanHero(
    routine: SavedRoutine,
    expansion: Float = 0f,
    minutes: Int = routine.durationMinutes,
    sessionRunning: Boolean = false,
    completedToday: Boolean = false,
    sharedSessionName: Boolean = false,
    onToggle: () -> Unit = {},
    onStart: () -> Unit = {},
    onLockedDays: () -> Unit = {},
) {
    val p = expansion.coerceIn(0f, 1f)
    val today = LocalDate.now()
    val status = routine.routineStatus(today)
    val accent = routineStatusAccent(status)
    val date = remember(routine.trainingDays, routine.startDate, today) {
        val firstDay = routine.startDate.toIsoDateOrNull()?.takeIf { it.isAfter(today) } ?: today
        (0..6).map { firstDay.plusDays(it.toLong()) }.firstOrNull { it.dayOfWeek.value in routine.trainingDays } ?: firstDay
    }
    val spanish = Locale.forLanguageTag("es-AR")
    val dateLabel = if (date == today) "HOY" else date.format(DateTimeFormatter.ofPattern("EEE", spanish)).uppercase(spanish)
    val monthLabel = date.format(DateTimeFormatter.ofPattern("d MMM", spanish)).replace(".", "").uppercase(spanish)
    val stateLabel = when {
        sessionRunning -> "En curso"
        completedToday -> "Hoy completado"
        routine.exercises.isEmpty() -> "Añadir ejercicios"
        status != RoutineStatus.ACTIVE -> routineStatusLabel(status)
        else -> ""
    }
    val railWidth = 70.dp * (1f - p)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(20.dp + 84.dp * p))
            Box(Modifier.fillMaxWidth().height(48.dp * (1f - p)).clip(RectangleShape).graphicsLayer { alpha = (1f - p * 2.5f).coerceIn(0f, 1f) }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
                    Text(dateLabel, Modifier.padding(start = 9.dp), style = MaterialTheme.typography.labelMedium, color = LiftAccentMint, fontWeight = FontWeight.Bold)
                    Text(monthLabel, Modifier.padding(start = 10.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    RoutineToggle(routine.isEnabled && routine.hasTrainingDays, LiftAccentMint, routine.name, onToggle)
                }
            }
            RoutineName(routine, expansion = p, sharedSessionName = sharedSessionName)
            Spacer(Modifier.height(4.dp))
            RoutineSummary(routine, minutes)
            // Reserve the status slot, just like the two title lines: content
            // can change without changing the compact card's measured height.
            Box(Modifier.height(20.dp * (1f - p)).clip(RectangleShape).graphicsLayer { alpha = 1f - p }) {
                if (stateLabel.isNotBlank()) {
                    Text(stateLabel, style = MaterialTheme.typography.labelSmall, color = if (sessionRunning || completedToday) LiftAccentMint else accent)
                }
            }
            Spacer(Modifier.height(2.dp + 20.dp * p))
            RoutineDaysSelector(
                trainingDays = routine.trainingDays,
                editable = false,
                onChange = {},
                compact = p < 1f,
                expansion = p,
                onLockedInteraction = onLockedDays,
            )
            Spacer(Modifier.height(20.dp))
        }
        if (p < 1f) {
            Surface(
                Modifier.width(railWidth).fillMaxHeight().clip(RectangleShape)
                    .graphicsLayer { alpha = (1f - p * 2f).coerceIn(0f, 1f) }
                    .noRippleClickable(enabled = p == 0f, motionColor = MaterialTheme.colorScheme.surfaceContainerHigh, onClick = onStart),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("⟶", color = LiftAccentMint, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth().height(92.dp), contentAlignment = Alignment.Center) {
                        Text(if (sessionRunning) "CONTINUAR" else "INICIAR", Modifier.requiredWidth(100.dp).rotate(-90f), style = MaterialTheme.typography.labelMedium, color = LiftAccentMint, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
    }
}
