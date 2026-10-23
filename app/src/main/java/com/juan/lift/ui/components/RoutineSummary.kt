package com.juan.lift.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.data.SavedRoutine

@Composable
internal fun RoutineSummary(routine: SavedRoutine, minutes: Int = routine.durationMinutes) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("${routine.exercises.size} ${if (routine.exercises.size == 1) "ejercicio" else "ejercicios"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("$minutes min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun RoutineName(routine: SavedRoutine, modifier: Modifier = Modifier, expansion: Float = 0f,
                         sharedSessionName: Boolean = false) {
    val style = androidx.compose.ui.text.lerp(MaterialTheme.typography.headlineMedium, MaterialTheme.typography.displaySmall, expansion)
    val titleHeight = with(LocalDensity.current) { style.lineHeight.toDp() * 2 }
    Box(modifier.fillMaxWidth().height(titleHeight), contentAlignment = Alignment.BottomStart) {
    Text(
        routine.name,
        modifier = Modifier.fillMaxWidth().sharedLiftText("session:${routine.id}:name", enabled = sharedSessionName),
        style = style,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        minLines = 1,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    }
}
