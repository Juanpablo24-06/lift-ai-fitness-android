package com.juan.lift.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import java.time.LocalTime
import kotlinx.coroutines.delay

@Composable
fun RoutineReminderBottomSheet(
    time: String,
    onConfirm: (String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val initialTime = remember(time) { time.toRoutineLocalTime().formatRoutineTime() }
    var pendingTime by remember(initialTime) { mutableStateOf(initialTime) }
    val exitOffset = with(LocalDensity.current) { 420.dp.toPx() }
    var sheetOffset by remember { mutableStateOf(exitOffset) }
    var closeAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val animatedOffset by animateFloatAsState(
        targetValue = sheetOffset,
        animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
        label = "routine-reminder-sheet-offset",
    )
    val scrimAlpha by animateFloatAsState(
        targetValue = if (sheetOffset >= exitOffset * 0.8f) 0f else 0.62f,
        animationSpec = tween(durationMillis = 140),
        label = "routine-reminder-sheet-scrim",
    )
    val dismissThreshold = with(LocalDensity.current) { 118.dp.toPx() }
    val displayOffset = if (animatedOffset < 0f) animatedOffset * 0.18f else animatedOffset

    fun closeWith(action: () -> Unit) {
        if (closeAction == null) closeAction = action
    }

    LaunchedEffect(Unit) { sheetOffset = 0f }
    LaunchedEffect(closeAction) {
        val action = closeAction ?: return@LaunchedEffect
        sheetOffset = exitOffset
        delay(180)
        action()
        closeAction = null
    }

    BackHandler { closeWith(onDismiss) }

    Column(Modifier.fillMaxSize().background(Color.Black.copy(alpha = scrimAlpha))) {
        Box(Modifier.weight(1f).fillMaxWidth().noRippleClickable { closeWith(onDismiss) })
        Surface(
            modifier = Modifier.fillMaxWidth().graphicsLayer { translationY = displayOffset },
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            shadowElevation = 0.dp,
        ) {
            Column(
                Modifier.navigationBarsPadding().padding(start = 26.dp, top = 18.dp, end = 26.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.width(88.dp).height(24.dp).pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (sheetOffset > dismissThreshold) closeWith(onDismiss) else sheetOffset = 0f
                            },
                            onDragCancel = { sheetOffset = 0f },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                sheetOffset = (sheetOffset + dragAmount).coerceAtLeast(-70f)
                            },
                        )
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.width(72.dp).height(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(24.dp))
                    Text(
                        "Recordatorio",
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
                RoutineReminderTimePicker(value = pendingTime, onChange = { pendingTime = it })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Quitar",
                        modifier = Modifier.weight(1f).noRippleClickable { closeWith(onRemove) }.padding(vertical = 16.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Surface(
                        modifier = Modifier.weight(1.8f).height(58.dp).noRippleClickable { closeWith { onConfirm(pendingTime) } },
                        shape = CircleShape,
                        color = LiftAccentGreen,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Listo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineReminderTimePicker(value: String, onChange: (String) -> Unit) {
    val time = value.toRoutineLocalTime()
    val hour12 = time.hour.to12Hour()
    val minute = time.minute
    val isPm = time.hour >= 12

    fun commit(nextHour12: Int = hour12, nextMinute: Int = minute, nextIsPm: Boolean = isPm) {
        val normalizedHour = when {
            nextIsPm && nextHour12 < 12 -> nextHour12 + 12
            !nextIsPm && nextHour12 == 12 -> 0
            else -> nextHour12
        }
        onChange(LocalTime.of(normalizedHour, nextMinute).formatRoutineTime())
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        RoutineNumberWheel(hour12, 1..12, { "%02d".format(it) }, Modifier.weight(1f)) { commit(nextHour12 = it) }
        Text(":", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Black)
        RoutineNumberWheel(minute, 0..59, { "%02d".format(it) }, Modifier.weight(1f)) { commit(nextMinute = it) }
        RoutineAmPmSelector(isPm = isPm, modifier = Modifier.width(78.dp)) { commit(nextIsPm = it) }
    }
}

@Composable
private fun RoutineAmPmSelector(isPm: Boolean, modifier: Modifier, onValueChange: (Boolean) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(false to "AM", true to "PM").forEach { (value, label) ->
            val selected = value == isPm
            Surface(
                modifier = Modifier.fillMaxWidth().height(46.dp).noRippleClickable { onValueChange(value) },
                shape = CircleShape,
                color = if (selected) liftTintedSurface(LiftAccentViolet, darkAlpha = 0.72f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selected) LiftAccentViolet.copy(alpha = 0.9f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RoutineNumberWheel(
    value: Int,
    range: IntRange,
    formatter: (Int) -> String,
    modifier: Modifier,
    onValueChange: (Int) -> Unit,
) {
    VerticalWheelPicker(
        values = range.toList(),
        selectedValue = value,
        onValueChange = onValueChange,
        formatter = formatter,
        modifier = modifier,
        cyclic = true,
        visibleItemCount = 3,
        itemHeight = 38.dp,
    )
}

private fun String.toRoutineLocalTime(): LocalTime =
    runCatching { LocalTime.parse(this) }.getOrDefault(LocalTime.of(7, 30))

private fun LocalTime.formatRoutineTime(): String = "%02d:%02d".format(hour, minute)

private fun Int.to12Hour(): Int = (this % 12).takeIf { it != 0 } ?: 12
