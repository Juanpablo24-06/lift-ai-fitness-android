package com.juan.lift.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.juan.lift.ui.theme.LiftAccentMint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.liftTintedSurface

private val routineDayLabels = listOf("L", "M", "X", "J", "V", "S", "D")

val RoutineHeaderContentTop = 104.dp
val RoutineHeaderOverlayHeight = 142.dp

// Shared rhythm for the compact series table used by routine and session surfaces.
val RoutineSeriesRowHeight = 62.dp
val RoutineSeriesCellHeight = 50.dp
val RoutineSeriesHorizontalPadding = 12.dp

@Composable
fun RoutineScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    titleContent: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (compact) 108.dp else RoutineHeaderOverlayHeight)
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to MaterialTheme.colorScheme.background,
                        0.45f to MaterialTheme.colorScheme.background.copy(alpha = 0.82f),
                        0.78f to MaterialTheme.colorScheme.background.copy(alpha = 0.30f),
                        1f to Color.Transparent,
                    ),
                ),
            ),
    ) {
        RoutineHeaderRow(
                title = title,
                onBack = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (compact) 12.dp else 20.dp,
                        top = if (compact) 8.dp else 16.dp,
                        end = if (compact) 12.dp else 20.dp,
                    ),
                compact = compact,
                trailing = trailing,
                titleContent = titleContent,
        )
    }
}

@Composable
fun RoutineHeaderRow(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    titleContent: (@Composable () -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(if (compact) 48.dp else 58.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = if (compact) 12.dp else 18.dp, end = 12.dp),
        ) {
            if (titleContent != null) {
                titleContent()
            } else {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun RoutineDaysSelector(
    trainingDays: Set<Int>,
    editable: Boolean,
    onChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    onLockedInteraction: () -> Unit = {},
    compact: Boolean = false,
    expansion: Float = if (compact) 0f else 1f,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp * expansion)) {
        if (expansion > 0f) Row(Modifier.height(32.dp * expansion).clip(androidx.compose.ui.graphics.RectangleShape).graphicsLayer { alpha = expansion }, verticalAlignment = Alignment.CenterVertically) {
            Text("Días", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Surface(
                modifier = Modifier.padding(start = 12.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp,
            ) {
                Text(
                    trainingDays.size.toString(),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            routineDayLabels.forEachIndexed { index, label ->
                val day = index + 1
                val selected = day in trainingDays
                val p = expansion.coerceIn(0f, 1f)
                val compactFill = if (selected) LiftAccentMint else MaterialTheme.colorScheme.outlineVariant
                val expandedFill = if (selected) liftTintedSurface(LiftAccentGreen, darkAlpha = 0.22f) else MaterialTheme.colorScheme.surface
                Surface(
                    modifier = Modifier.weight(1f).height(28.dp + 20.dp * p)
                        .noRippleClickable(enabled = !compact) {
                            if (editable) onChange(if (selected) trainingDays - day else trainingDays + day)
                            else onLockedInteraction()
                        },
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                ) {
                    Box(
                        Modifier.drawBehind {
                            // The compact bar itself becomes the circle. The
                            // label and its day identity remain composed once.
                            val diameter = minOf(size.width, size.height)
                            val width = size.width + (diameter - size.width) * p
                            val height = 5.dp.toPx() + (diameter - 5.dp.toPx()) * p
                            val x = (size.width - width) / 2f
                            val y = (size.height - 5.dp.toPx()) * (1f - p) + (size.height - diameter) / 2f * p
                            val radius = CornerRadius(height / 2f)
                            drawRoundRect(lerp(compactFill, expandedFill, p), Offset(x, y), Size(width, height), radius)
                            if (selected && p > 0f) {
                                val stroke = 2.dp.toPx() * p
                                drawRoundRect(LiftAccentGreen.copy(alpha = p), Offset(x + stroke / 2f, y + stroke / 2f), Size(width - stroke, height - stroke), CornerRadius((height - stroke) / 2f), style = Stroke(stroke))
                            }
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            modifier = Modifier.offset(y = (-4).dp * (1f - expansion)),
                            style = androidx.compose.ui.text.lerp(MaterialTheme.typography.labelSmall, MaterialTheme.typography.titleSmall, expansion),
                            color = if (selected) androidx.compose.ui.graphics.lerp(com.juan.lift.ui.theme.LiftAccentMint, MaterialTheme.colorScheme.onSurface, expansion) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
