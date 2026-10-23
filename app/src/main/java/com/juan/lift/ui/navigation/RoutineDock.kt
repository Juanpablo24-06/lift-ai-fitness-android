package com.juan.lift.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentMint
import kotlinx.coroutines.launch
import com.juan.lift.data.SavedExercise
import com.juan.lift.ui.components.RoutineDockSeparation

// Presentation only: callbacks still act on the real screen's editor/session.
// The dock surface belongs to LiftApp, so navigation never replaces it.
internal data class MainDockPresentation(
    val route: String,
    val indicator: DockIndicatorState,
    val visible: Boolean,
    val activeExercise: SavedExercise?,
)

internal data class RoutineDockPresentation(
    val owner: Any,
    val routineId: String,
    val editing: Boolean,
    val canStart: Boolean,
    val startLabel: String,
    val editCueSignal: Int,
    val hidden: Boolean,
    val onStart: () -> Unit,
    val onEdit: () -> Unit,
    val onCancel: () -> Unit,
    val onSave: () -> Unit,
)

internal class RoutineDockState {
    val contexts = ContextDockRegistry()
    var main by mutableStateOf<MainDockPresentation?>(null)
    var routine by mutableStateOf<RoutineDockPresentation?>(null)
    var quickCreate by mutableStateOf<QuickCreatePresentation?>(null)
    var navigationBounds by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
}

internal val LocalRoutineDockState = staticCompositionLocalOf<RoutineDockState?> { null }

@Composable
internal fun RegisterRoutineDock(
    routineId: String,
    editing: Boolean,
    canStart: Boolean,
    startLabel: String,
    editCueSignal: Int,
    hidden: Boolean,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    val dock = LocalRoutineDockState.current ?: return
    val owner = remember(routineId) { Any() }
    val latestStart = rememberUpdatedState(onStart)
    val latestEdit = rememberUpdatedState(onEdit)
    val latestCancel = rememberUpdatedState(onCancel)
    val latestSave = rememberUpdatedState(onSave)
    val callbacks = remember(owner) {
        listOf<() -> Unit>({ latestStart.value() }, { latestEdit.value() }, { latestCancel.value() }, { latestSave.value() })
    }
    val presentation = remember(owner, routineId, editing, canStart, startLabel, editCueSignal, hidden) {
        RoutineDockPresentation(owner, routineId, editing, canStart, startLabel, editCueSignal, hidden, callbacks[0], callbacks[1], callbacks[2], callbacks[3])
    }
    SideEffect { dock.routine = presentation }
    DisposableEffect(dock, owner) {
        onDispose { if (dock.routine?.owner === owner) dock.routine = null }
    }
}

@Composable
internal fun RoutineDockActions(presentation: RoutineDockPresentation, expansion: Float, modifier: Modifier = Modifier,
                                secondaryWidth: Float? = null, gap: Float = RoutineDockSeparation.value) {
    val transition = com.juan.lift.ui.components.LocalRoutineTransitionState.current
    val interactive = com.juan.lift.ui.components.routineControlsReady(expansion, transition)
    val editing = presentation.editing
    val canStart = presentation.canStart
    val startLabel = presentation.startLabel
    val onStart = presentation.onStart
    val onCancel = presentation.onCancel

    Row(modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(gap.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .noRippleClickable(
                    enabled = interactive && (editing || canStart),
                    motionColor = if (canStart && !editing) com.juan.lift.ui.theme.LiftAccentGreen else null,
                    onClick = if (editing) onCancel else onStart,
                ),
            shape = CircleShape,
            color = Color.Transparent,
            border = if (!editing && !canStart) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            } else {
                null
            },
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                if (editing) {
                    Text(
                        "Cancelar",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (canStart) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(25.dp),
                        )
                        Text(
                            startLabel,
                            modifier = Modifier.padding(start = 9.dp),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (canStart) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Box(
            Modifier.then(if (secondaryWidth != null) Modifier.width(secondaryWidth.dp)
                else if (editing) Modifier.weight(1.35f) else Modifier.width(64.dp))
                .fillMaxHeight()
                .onGloballyPositioned {
                    if (transition != null && transition.activeRoutineId == presentation.routineId) {
                        transition.editControlBounds = androidx.compose.ui.geometry.Rect(
                            it.positionInRoot(), androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat()),
                        )
                    }
                },
        ) {
            if (transition?.carriesQuickCreate != true) {
                RoutineSecondaryControl(presentation, expansion, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
internal fun RoutineSecondaryControl(
    presentation: RoutineDockPresentation?,
    expansion: Float,
    modifier: Modifier = Modifier,
    background: Color = Color.Transparent,
    morphFromCreate: Boolean = false,
    createExpanded: Boolean = false,
    onCreateToggle: () -> Unit = {},
) {
    val transition = com.juan.lift.ui.components.LocalRoutineTransitionState.current
    val interactive = if (presentation == null) transition?.activeRoutineId == null else com.juan.lift.ui.components.routineControlsReady(expansion, transition)
    val editing = presentation?.editing == true
    val morphProgress = if (presentation == null) 0f else if (morphFromCreate) com.juan.lift.ui.components.routineMotionPhase(expansion, 0.24f, 0.88f) else 1f
    val createRotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (createExpanded && presentation == null) 45f else 0f,
        animationSpec = tween(180), label = "quickCreateRotation",
    )
    val editCueSignal = presentation?.editCueSignal ?: 0
    val onEdit = presentation?.onEdit ?: {}
    val onSave = presentation?.onSave ?: {}
    val pencilRotation = remember { Animatable(0f) }
    val editActivationPulse = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(editCueSignal) {
        if (editCueSignal == 0 || editing) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        launch {
            editActivationPulse.snapTo(0f)
            editActivationPulse.animateTo(1f, tween(85))
            editActivationPulse.animateTo(0.35f, tween(80))
            editActivationPulse.animateTo(0.85f, tween(80))
            editActivationPulse.animateTo(0f, tween(130))
        }
        pencilRotation.snapTo(0f)
        pencilRotation.animateTo(-11f, tween(55))
        pencilRotation.animateTo(10f, tween(70))
        pencilRotation.animateTo(-6f, tween(65))
        pencilRotation.animateTo(0f, tween(70))
    }


    Surface(
        modifier = modifier
            .noRippleClickable(
                enabled = interactive,
                onClick = if (editing) {
                    onSave
                } else if (presentation == null) {
                    onCreateToggle
                } else {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            editActivationPulse.snapTo(0f)
                            editActivationPulse.animateTo(1f, tween(85))
                            editActivationPulse.animateTo(0.35f, tween(80))
                            editActivationPulse.animateTo(0.85f, tween(80))
                            editActivationPulse.animateTo(0f, tween(130))
                        }
                        onEdit()
                    }
                },
            ),
        shape = CircleShape,
        color = if (editing) LiftAccentGreen else background,
        shadowElevation = 8.dp * (1f - morphProgress),
        border = if (editing) {
            BorderStroke(
                1.dp,
                LiftAccentMint.copy(alpha = 0.16f + editActivationPulse.value * 0.72f),
            )
        } else if (presentation != null) {
            BorderStroke(
                1.dp,
                lerp(
                    Color.Transparent,
                    LiftAccentGreen.copy(alpha = 0.46f),
                    editActivationPulse.value,
                ),
            )
        } else null,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (editing) {
                Text(
                    "Guardar cambios",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            } else {
                if (morphFromCreate || presentation == null) {
                    CreateEditGlyph(
                        progress = morphProgress,
                        tint = androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.onPrimary, MaterialTheme.colorScheme.onSurface, morphProgress),
                        description = if (presentation == null) { if (createExpanded) "Cerrar opciones" else "Crear" } else "Editar rutina",
                        modifier = Modifier.size(28.dp - 4.dp * morphProgress).graphicsLayer {
                            rotationZ = pencilRotation.value + createRotation * (1f - morphProgress)
                        },
                    )
                } else {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar rutina", tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = pencilRotation.value })
                }
            }
        }
    }
}
