package com.juan.lift.ui.navigation

import com.juan.lift.ui.components.SharedMotionSource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import com.juan.lift.ui.components.RoutineTransformEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import com.juan.lift.ui.components.RoutineTransformMillis
import com.juan.lift.ui.components.RoutineTransitionState
import com.juan.lift.ui.components.LocalScreenMotionState
import com.juan.lift.ui.components.MotionSurface
import com.juan.lift.ui.components.LocalLiftSharedScope
import com.juan.lift.ui.components.awaitMotionEndpointFrame
import kotlinx.coroutines.flow.first
import kotlin.math.abs
import kotlin.math.roundToInt

// The real detail lives here for its entire lifetime. Its source remains
// mounted below it; the persistent dock is a separate, higher root layer.
@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun RoutineSceneHost(
    state: RoutineTransitionState,
    onClosed: () -> Unit,
    visible: Boolean = true,
    interactive: Boolean = visible,
    content: @Composable () -> Unit,
) {
    val owner = remember { Any() }
    val screenMotion = LocalScreenMotionState.current
    val shared = LocalLiftSharedScope.current
    val fallbackOrigin = remember(state.activeRoutineId) {
        if (state.origin == null) screenMotion?.takeOrigin() else null
    }
    val clock = remember { Animatable(state.restoredProgress) }
    SideEffect { state.bindAnimation(owner, clock.asState()) }
    LaunchedEffect(state.animationTarget) {
        val target = state.animationTarget ?: return@LaunchedEffect
        if (clock.value == target) {
            if (!state.expanded) { state.releaseAnimation(owner); onClosed() }
            return@LaunchedEffect
        }
        val duration = RoutineTransformMillis
        clock.animateTo(target, tween((duration * abs(target - clock.value)).roundToInt().coerceAtLeast(80), easing = RoutineTransformEasing))
        if (!state.expanded) {
            snapshotFlow { shared?.isTransitionActive == true }.first { !it }
            awaitMotionEndpointFrame()
            state.releaseAnimation(owner)
            onClosed()
        }
    }
    DisposableEffect(state, owner) {
        onDispose { state.releaseAnimation(owner) }
    }
    BackHandler(enabled = interactive) { state.requestClose() }
    Box(
        Modifier.fillMaxSize().statusBarsPadding().zIndex(if (visible) 1f else -1f)
            .graphicsLayer { alpha = if (!visible) 0f else 1f }
            .then(if (interactive) Modifier.pointerInput(Unit) { detectTapGestures(onTap = {}) } else Modifier),
    ) {
        SharedMotionSource(visible = interactive) {
        if (state.origin == null) MotionSurface(clock.value, fallbackOrigin, content = content)
        else content()
        }
    }
}
