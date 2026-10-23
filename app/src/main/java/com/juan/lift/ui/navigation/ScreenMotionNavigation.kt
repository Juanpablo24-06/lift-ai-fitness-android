package com.juan.lift.ui.navigation

import com.juan.lift.ui.components.SharedMotionDestination
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.juan.lift.ui.components.MotionOrigin
import com.juan.lift.ui.components.MotionSurface
import com.juan.lift.ui.components.screenMotionProgress
import com.juan.lift.ui.components.routineSourceDeparture
import com.juan.lift.ui.components.screenMotionInputShield
import com.juan.lift.ui.components.screenMotionSourceAlpha

data class ScreenJourney(val from: String?, val to: String, val returning: Boolean)

/** Entry identities, rather than routes, distinguish back navigation and repeated screens. */
class NavigationMotionState {
    private val entries = mutableListOf<String>()
    private val origins = mutableMapOf<String, MotionOrigin?>()
    private val surfaceFrames = mutableMapOf<String, Float>()
    var journey by mutableStateOf<ScreenJourney?>(null)
        private set
    private var sessionOwner: String? = null
    var sessionLayerVisible by mutableStateOf(false)
        private set
    var sessionJourney by mutableStateOf(false)
        private set
    private var previousRoute by mutableStateOf<String?>(null)
    var destinationProgress by mutableFloatStateOf(1f)
        private set
    var surfaceProgress by mutableFloatStateOf(0f)
        private set

    private val surfaceEntryId: String? get() = journey?.let {
        if (it.from == null) null else if (it.returning) it.from else it.to
    }

    fun updateSurfaceProgress(entryId: String, progress: Float) {
        if (surfaceEntryId != entryId) return
        surfaceProgress = progress.coerceIn(0f, 1f)
        surfaceFrames[entryId] = surfaceProgress
    }

    fun sourceAlphaFor(entryId: String, behindRoutineScene: Boolean = false): Float {
        // Hide the retained list before the session's first frame. On return the outgoing
        // clock restores it, even if another Back closes the routine before this layer exits.
        if (behindRoutineScene && sessionJourney && previousRoute == AppRoute.ACTIVE_SESSION) return 0f
        return if (journey?.to == entryId || journey?.from == entryId) {
            screenMotionSourceAlpha(surfaceProgress)
        } else 0f
    }

    fun updateDestinationProgress(entryId: String, progress: Float) {
        if (journey?.to == entryId) destinationProgress = progress
    }

    fun moveTo(entryId: String, origin: MotionOrigin?, route: String? = null) {
        if (entries.lastOrNull() == entryId) {
            previousRoute = route
            return
        }
        val previous = entries.lastOrNull()
        val previousSurfaceEntryId = surfaceEntryId
        val previousSurfaceProgress = surfaceProgress
        destinationProgress = if (previous == null) 1f else 0f
        sessionJourney = route == AppRoute.ACTIVE_SESSION || previousRoute == AppRoute.ACTIVE_SESSION
        previousRoute = route
        val existing = entries.indexOf(entryId)
        val returning = existing >= 0
        if (returning) {
            entries.drop(existing + 1).forEach { origins.remove(it) }
            while (entries.size > existing + 1) entries.removeAt(entries.lastIndex)
        } else {
            origins[entryId] = origin
            entries += entryId
        }
        journey = ScreenJourney(previous, entryId, returning)
        // On rapid Back, start from the last drawn expansion rather than a fictitious
        // full-screen frame. Only the entry owning this journey may advance the source.
        surfaceProgress = when {
            previous == null || !returning -> 0f
            previousSurfaceEntryId == previous -> previousSurfaceProgress
            else -> surfaceFrames[previous] ?: 1f
        }
        surfaceFrames.keys.retainAll(entries.toSet() + listOfNotNull(previous))
    }

    fun updateSessionLayer(entryId: String, visible: Boolean) {
        if (journey?.to != entryId && sessionOwner != entryId) return
        sessionOwner = entryId
        sessionLayerVisible = visible
    }

    fun releaseSessionLayer(entryId: String) {
        if (sessionOwner == entryId) {
            sessionOwner = null
            sessionLayerVisible = false
        }
    }

    fun originFor(entryId: String) = origins[entryId]

    companion object {
        val Saver = listSaver<NavigationMotionState, String>(
            save = { state ->
                state.entries.map { id ->
                    val origin = state.origins[id]
                    if (origin == null) id else {
                        val b = origin.bounds
                        "$id|${b.left}|${b.top}|${b.right}|${b.bottom}|${origin.color?.value ?: "_"}"
                    }
                }
            },
            restore = { rows ->
                NavigationMotionState().also { state ->
                    rows.forEach { row ->
                        val parts = row.split('|')
                        val id = parts.first()
                        state.entries += id
                        state.origins[id] = if (parts.size == 6) {
                            MotionOrigin(
                                Rect(parts[1].toFloat(), parts[2].toFloat(), parts[3].toFloat(), parts[4].toFloat()),
                                parts[5].toULongOrNull()?.let { Color(it) },
                            )
                        } else null
                    }
                    state.entries.lastOrNull()?.let { state.journey = ScreenJourney(null, it, false) }
                }
            },
        )
    }
}

val LocalNavigationMotionState = staticCompositionLocalOf<NavigationMotionState?> { null }

fun NavGraphBuilder.motionComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) {
    composable(
        route = route,
        arguments = arguments,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) { entry ->
        CompositionLocalProvider(LocalDockEntryId provides entry.id) {
            SharedMotionDestination(this) {
                val motion = LocalNavigationMotionState.current
                val origin = remember(entry.id) { motion?.originFor(entry.id) }
                val progress = screenMotionProgress("navigationContainer")
                SideEffect { motion?.updateDestinationProgress(entry.id, progress) }
                val journey = motion?.journey
                val firstScreen = journey?.from == null
                val expanding = !firstScreen && when {
                    journey?.returning == true -> entry.id == journey.from
                    else -> entry.id == journey?.to
                }
                if (route == AppRoute.ACTIVE_SESSION) {
                    SideEffect { motion?.updateSessionLayer(entry.id, progress > 0f) }
                    DisposableEffect(motion, entry.id) {
                        onDispose { motion?.releaseSessionLayer(entry.id) }
                    }
                }
                if (expanding) {
                    SideEffect { motion?.updateSurfaceProgress(entry.id, progress) }
                    MotionSurface(progress, origin) { content(entry) }
                } else {
                    val routineOpen = com.juan.lift.ui.components.LocalRoutineTransitionState.current?.activeRoutineId != null
                    val behindRoutineScene = routineOpen && AppTab.entries.any { it.route == route }
                    Box(Modifier.fillMaxSize().routineSourceDeparture(route).screenMotionInputShield(progress).graphicsLayer {
                        // The source stays underneath the expanding surface. Returning restores it.
                        scaleX = 1f
                        scaleY = scaleX
                        alpha = motion?.sourceAlphaFor(entry.id, behindRoutineScene) ?: 1f
                    }) { content(entry) }
                }
            }
        }
    }
}
