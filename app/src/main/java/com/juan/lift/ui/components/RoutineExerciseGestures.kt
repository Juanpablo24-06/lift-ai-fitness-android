package com.juan.lift.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * The direction is intentionally part of the action contract.  A screen can therefore
 * expose only the gesture it owns (for example, deleting a set to the left) without
 * changing the touch-slop and settling behaviour shared by the routine editor.
 */
enum class RoutineExerciseSwipeDirection {
    LEFT,
    RIGHT,
}

enum class RoutineExerciseSwipeAction {
    DELETE,
    SELECT,
}

data class RoutineExerciseSwipeSpec(
    val direction: RoutineExerciseSwipeDirection,
    val action: RoutineExerciseSwipeAction,
    val onTriggered: () -> Unit,
)

@Composable
fun RoutineExerciseSwipeContainer(
    enabled: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onDeleteSwipe: () -> Unit = {},
    onSelectSwipe: () -> Unit = {},
    swipeActions: List<RoutineExerciseSwipeSpec> = emptyList(),
    content: @Composable (Modifier) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val thresholdPx = with(density) { 96.dp.toPx() }
    val maxOffsetPx = with(density) { 132.dp.toPx() }
    val actions = remember(swipeActions, onDeleteSwipe, onSelectSwipe) {
        swipeActions.ifEmpty {
            listOf(
                RoutineExerciseSwipeSpec(
                    direction = RoutineExerciseSwipeDirection.RIGHT,
                    action = RoutineExerciseSwipeAction.DELETE,
                    onTriggered = onDeleteSwipe,
                ),
                RoutineExerciseSwipeSpec(
                    direction = RoutineExerciseSwipeDirection.LEFT,
                    action = RoutineExerciseSwipeAction.SELECT,
                    onTriggered = onSelectSwipe,
                ),
            )
        }
    }
    val latestActions by rememberUpdatedState(actions)
    var cardHeightPx by remember { mutableIntStateOf(0) }
    val cardHeight = with(density) { cardHeightPx.toDp() }
    var swipeOffset by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val animatedOffset by animateFloatAsState(
        targetValue = swipeOffset,
        animationSpec = tween(durationMillis = if (dragging) 0 else 180, easing = FastOutSlowInEasing),
        label = "routine-swipe-offset",
    )
    val visibleOffset = if (dragging) swipeOffset else animatedOffset
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = {
                        val finalOffset = swipeOffset
                        dragging = false
                        swipeOffset = 0f
                        val currentActions = latestActions
                        val triggeredAction = when {
                            finalOffset > thresholdPx -> currentActions.firstOrNull {
                                it.direction == RoutineExerciseSwipeDirection.RIGHT
                            }
                            finalOffset < -thresholdPx -> currentActions.firstOrNull {
                                it.direction == RoutineExerciseSwipeDirection.LEFT
                            }
                            else -> null
                        }
                        if (triggeredAction != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            triggeredAction.onTriggered()
                        }
                    },
                    onDragCancel = {
                        dragging = false
                        swipeOffset = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val currentActions = latestActions
                        val lowerBound = if (currentActions.any {
                                it.direction == RoutineExerciseSwipeDirection.LEFT
                            }) -maxOffsetPx else 0f
                        val upperBound = if (currentActions.any {
                                it.direction == RoutineExerciseSwipeDirection.RIGHT
                            }) maxOffsetPx else 0f
                        swipeOffset = (swipeOffset + dragAmount).coerceIn(lowerBound, upperBound)
                    },
                )
            },
    ) {
        RoutineSwipeActionBackground(
            modifier = Modifier.fillMaxWidth().height(cardHeight),
            actions = actions,
            visibleOffset = visibleOffset,
            thresholdPx = thresholdPx,
            accent = accent,
        )
        content(
            Modifier
                .graphicsLayer { translationX = visibleOffset }
                .onGloballyPositioned { coordinates -> cardHeightPx = coordinates.size.height },
        )
    }
}

@Composable
private fun RoutineSwipeActionBackground(
    actions: List<RoutineExerciseSwipeSpec>,
    visibleOffset: Float,
    thresholdPx: Float,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val danger = MaterialTheme.colorScheme.error
    Box(modifier) {
        actions.distinctBy { it.direction }.forEach { spec ->
            val progress = when (spec.direction) {
                RoutineExerciseSwipeDirection.LEFT -> (-visibleOffset / thresholdPx).coerceIn(0f, 1f)
                RoutineExerciseSwipeDirection.RIGHT -> (visibleOffset / thresholdPx).coerceIn(0f, 1f)
            }
            val actionColor = if (spec.action == RoutineExerciseSwipeAction.DELETE) danger else accent
            val alignment = if (spec.direction == RoutineExerciseSwipeDirection.LEFT) {
                Alignment.CenterEnd
            } else {
                Alignment.CenterStart
            }
            val horizontalPadding = if (spec.direction == RoutineExerciseSwipeDirection.LEFT) {
                Modifier.padding(end = 24.dp)
            } else {
                Modifier.padding(start = 24.dp)
            }
            Box(
                modifier = Modifier
                    .align(alignment)
                    .then(horizontalPadding)
                    .size(46.dp)
                    .graphicsLayer {
                        alpha = progress
                        scaleX = 0.72f + progress * 0.28f
                        scaleY = 0.72f + progress * 0.28f
                        if (spec.action == RoutineExerciseSwipeAction.DELETE) {
                            rotationZ = -12f + progress * 12f
                        }
                    }
                    .clip(CircleShape)
                    .background(actionColor.copy(alpha = 0.14f + progress * 0.32f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (spec.action == RoutineExerciseSwipeAction.DELETE) Icons.Rounded.Delete else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(25.dp),
                )
            }
        }
    }
}

@Composable
fun RoutineExerciseSelectionBar(
    count: Int,
    onDeleteClick: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(64.dp).noRippleClickable(enabled = count > 0, onClick = onDeleteClick),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.error.copy(alpha = if (count > 0) 0.92f else 0.26f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar seleccionados", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
        Surface(
            modifier = Modifier.weight(1f).height(64.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (count == 1) "1 seleccionado" else "$count seleccionados",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Cancelar",
                    modifier = Modifier.noRippleClickable(onClick = onCancel).padding(horizontal = 8.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
