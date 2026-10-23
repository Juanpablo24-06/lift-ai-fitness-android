package com.juan.lift.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalLiftSharedScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalLiftVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }
private val LocalSharedSourceVisible = staticCompositionLocalOf<Boolean?> { null }
private val LocalSharedPageEnabled = staticCompositionLocalOf { true }
private val LocalSharedTextVisibility = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

private data class IsolatedSharedKey(val key: String, val owner: Any)

internal fun sharedMotionParticipantKey(key: String, enabled: Boolean, owner: Any): Any =
    if (enabled) key else IsolatedSharedKey(key, owner)

internal fun motionRetentionReady(opacity: Float, running: Boolean, sharedActive: Boolean): Boolean =
    opacity == 0f && !running && !sharedActive

/** Let the endpoint be presented before removing its owner, rather than coalescing both writes. */
internal suspend fun awaitMotionEndpointFrame() {
    withFrameNanos { }
    withFrameNanos { }
}

/** The navigation surface owns the overlay; the floating dock stays above it. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedMotionRoot(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    SharedTransitionLayout(modifier) {
        CompositionLocalProvider(LocalLiftSharedScope provides this, content = content)
    }
}

/** For local details: retain the real list and hand its matching elements to the overlay. */
@Composable
fun SharedMotionSource(visible: Boolean, content: @Composable () -> Unit) {
    // Public visibility scope, without removing the real source layout. Text bounds and
    // their enter/exit animations now belong to the same transition instead of a size cache.
    val sourceTransition = updateTransition(if (visible) EnterExitState.Visible else EnterExitState.PostExit,
        label = "retainedSharedSource")
    val scope = remember(sourceTransition) { object : AnimatedVisibilityScope {
        override val transition = sourceTransition
    } }
    CompositionLocalProvider(LocalSharedSourceVisible provides visible,
        LocalSharedTextVisibility provides scope, content = content)
}

@Composable
fun SharedMotionDestination(scope: AnimatedVisibilityScope, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalLiftVisibilityScope provides scope,
        LocalSharedTextVisibility provides scope,
        LocalSharedSourceVisible provides null,
        content = content,
    )
}

/** Off-screen pager pages must never compete for the active screen's shared identities. */
@Composable
fun SharedMotionPage(enabled: Boolean, content: @Composable () -> Unit) {
    val parentEnabled = LocalSharedPageEnabled.current
    CompositionLocalProvider(LocalSharedPageEnabled provides (enabled && parentEnabled), content = content)
}

/** One identity at both ends; Compose moves the target drawing rather than fading two screens. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedLiftElement(key: String, enabled: Boolean = true): Modifier {
    val shared = LocalLiftSharedScope.current ?: return this
    val owner = remember { Any() }
    val identity = sharedMotionParticipantKey(key, enabled && LocalSharedPageEnabled.current, owner)
    val visibility = LocalLiftVisibilityScope.current
    val callerVisible = LocalSharedSourceVisible.current
    return with(shared) {
        val state = rememberSharedContentState(identity)
        if (callerVisible != null) {
            sharedElementWithCallerManagedVisibility(
                sharedContentState = state,
                visible = callerVisible,
                boundsTransform = { _, _ -> tween(ScreenMotionMillis, easing = ScreenMotionEasing) },
            )
        } else if (visibility != null) {
            sharedElement(
                state = state,
                animatedVisibilityScope = visibility,
                boundsTransform = { _, _ -> tween(ScreenMotionMillis, easing = ScreenMotionEasing) },
            )
        } else this@sharedLiftElement
    }
}

/** Compose owns measurement, uniform scaling and the final return to the real Text layout. */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalAnimationApi::class)
@Composable
fun Modifier.sharedLiftText(key: String, enabled: Boolean = true): Modifier {
    val shared = LocalLiftSharedScope.current ?: return this
    val scope = LocalSharedTextVisibility.current ?: LocalLiftVisibilityScope.current ?: return this
    val owner = remember { Any() }
    val identity = sharedMotionParticipantKey(key, enabled && LocalSharedPageEnabled.current, owner)
    return with(shared) {
        sharedBounds(
            sharedContentState = rememberSharedContentState(identity),
            animatedVisibilityScope = scope,
            boundsTransform = { _, _ -> tween(ScreenMotionMillis, easing = ScreenMotionEasing) },
            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(ContentScale.Fit, Alignment.TopStart),
            enter = fadeIn(tween(160, easing = ScreenMotionEasing)),
            exit = fadeOut(tween(160, easing = ScreenMotionEasing)),
        )
    }
}

/** Retain a fading source until its actual shared drawing has returned, including interruptions. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun RetainedMotionVisibility(visible: Boolean, modifier: Modifier = Modifier,
                             enterMillis: Int = 140, exitMillis: Int = 110,
                             retainWhile: Boolean = false,
                             content: @Composable () -> Unit) {
    val shared = LocalLiftSharedScope.current
    val opacity = remember { Animatable(if (visible) 1f else 0f) }
    var retained by remember { mutableStateOf(visible || retainWhile) }
    LaunchedEffect(visible, retainWhile) {
        if (visible || retainWhile) retained = true
        opacity.animateTo(if (visible) 1f else 0f,
            tween(if (visible) enterMillis else exitMillis, easing = ScreenMotionEasing))
        if (!visible && !retainWhile) {
            snapshotFlow { motionRetentionReady(opacity.value, opacity.isRunning, shared?.isTransitionActive == true) }
                .first { it }
            awaitMotionEndpointFrame()
            retained = false
        }
    }
    if (visible || retained) Box(modifier.graphicsLayer { alpha = opacity.value }) { content() }
}
