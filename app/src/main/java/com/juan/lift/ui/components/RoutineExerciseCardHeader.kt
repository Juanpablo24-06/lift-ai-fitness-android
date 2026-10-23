package com.juan.lift.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.formatRoutineRestCompact

/** Shared exercise identity and rest presentation; each screen owns its actions. */
@Composable
fun RoutineExerciseCardHeader(
    exercise: SavedExercise?,
    restSeconds: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    showRest: Boolean = true,
    summary: String? = null,
    onRestClick: () -> Unit = {},
) {
    Row(modifier.heightIn(min = 84.dp).padding(horizontal = 14.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (exercise != null) ExerciseVisual(exercise, 42.dp)
        Column(Modifier.weight(1f).padding(start = if (exercise != null) 10.dp else 4.dp)) {
            Text(exercise?.name ?: "Ejercicio eliminado",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (summary != null) {
                Text(summary, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            } else if (showRest) {
                Row(Modifier.heightIn(min = 22.dp).noRippleClickable(onClick = onRestClick),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, contentDescription = "Descanso", tint = accent,
                        modifier = Modifier.size(17.dp))
                    Text("Descanso · ${formatRoutineRestCompact(restSeconds)}",
                        modifier = Modifier.padding(start = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
