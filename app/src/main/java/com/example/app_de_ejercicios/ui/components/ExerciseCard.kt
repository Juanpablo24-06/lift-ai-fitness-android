package com.example.app_de_ejercicios.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.types.ExerciseStatus
import com.example.app_de_ejercicios.types.SessionExercise
import com.example.app_de_ejercicios.ui.theme.CardShape
import com.example.app_de_ejercicios.ui.theme.ChipShape
import com.example.app_de_ejercicios.ui.theme.DoneColor
import com.example.app_de_ejercicios.ui.theme.PainColor
import com.example.app_de_ejercicios.ui.theme.SkippedColor

@Composable
fun ExerciseCard(
    sessionExercise: SessionExercise,
    onStatusChange: (ExerciseStatus) -> Unit,
    isCurrent: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val exercise = sessionExercise.planned.exercise
    val planned = sessionExercise.planned
    val status = sessionExercise.status

    val containerColor by animateColorAsState(
        targetValue = when (status) {
            ExerciseStatus.HECHO -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            ExerciseStatus.DOLOR -> MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
            ExerciseStatus.SALTADO -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
            else -> if (isCurrent) MaterialTheme.colorScheme.surfaceContainerHighest
            else MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "cardColor",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = containerColor,
        shadowElevation = 2.dp,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (isCurrent) {
                        Surface(
                            shape = ChipShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = "EN CURSO",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${planned.sets} series · ${planned.reps} · descanso ${planned.restSeconds}s",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = ChipShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Rounded.FlashOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = exercise.type.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Muscle tags
            if (exercise.muscleGroups.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    exercise.muscleGroups.take(3).forEach { muscle ->
                        Surface(
                            shape = ChipShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ) {
                            Text(
                                text = muscle.displayName.uppercase(),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Action buttons
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionChip(
                    label = "HECHO",
                    icon = Icons.Rounded.CheckCircle,
                    isActive = status == ExerciseStatus.HECHO,
                    activeColor = DoneColor,
                    onClick = {
                        onStatusChange(
                            if (status == ExerciseStatus.HECHO) ExerciseStatus.PENDIENTE
                            else ExerciseStatus.HECHO,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                ActionChip(
                    label = "SALTADO",
                    icon = Icons.Rounded.SkipNext,
                    isActive = status == ExerciseStatus.SALTADO,
                    activeColor = SkippedColor,
                    onClick = {
                        onStatusChange(
                            if (status == ExerciseStatus.SALTADO) ExerciseStatus.PENDIENTE
                            else ExerciseStatus.SALTADO,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                ActionChip(
                    label = "ME DOLIÓ",
                    icon = Icons.Rounded.HeartBroken,
                    isActive = status == ExerciseStatus.DOLOR,
                    activeColor = PainColor,
                    onClick = {
                        onStatusChange(
                            if (status == ExerciseStatus.DOLOR) ExerciseStatus.PENDIENTE
                            else ExerciseStatus.DOLOR,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (isActive) activeColor.copy(alpha = 0.15f)
        else MaterialTheme.colorScheme.surfaceContainer,
        label = "chipBg",
    )
    val tint by animateColorAsState(
        targetValue = if (isActive) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "chipTint",
    )

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ChipShape,
        color = bg,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
