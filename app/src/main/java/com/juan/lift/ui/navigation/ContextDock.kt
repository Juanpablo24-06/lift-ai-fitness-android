package com.juan.lift.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.ui.components.RoutineDockSeparation
import com.juan.lift.ui.components.noRippleClickable

/** Presentation only. Screen callbacks retain ownership of validation, timers and persistence. */
internal data class DockAction(
    val label: String,
    val color: Color,
    val contentColor: Color,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val description: String = label,
    val onClick: () -> Unit,
)

internal data class ContextDockPresentation(
    val owner: Any,
    val entryId: String?,
    val route: String,
    val primary: DockAction,
    val secondary: DockAction?,
    val rowHeight: Float,
    val secondaryWidth: Float,
    val hidden: Boolean,
)

/** An exiting entry may neither overwrite nor dispose the incoming entry's controls. */
internal class ContextDockRegistry {
    var entries by mutableStateOf<Map<String, ContextDockPresentation>>(emptyMap())
        private set

    fun register(presentation: ContextDockPresentation, activeEntryId: String?) {
        if (presentation.entryId != activeEntryId) return
        if (entries[presentation.route] != presentation) entries = entries + (presentation.route to presentation)
    }

    fun forEntry(route: String?, entryId: String?): ContextDockPresentation? =
        entries[route]?.takeIf { it.entryId == entryId }

    fun release(route: String, owner: Any) {
        if (entries[route]?.owner === owner) entries = entries - route
    }
}

internal val LocalDockEntryId = staticCompositionLocalOf<String?> { null }

internal fun routeHasContextDock(route: String?): Boolean = route in setOf(
    AppRoute.ACTIVE_SESSION, AppRoute.CREAR_RUTINA_1, AppRoute.CREAR_EJERCICIO,
    AppRoute.CREAR_RUTINA_ADD_EXERCISE, AppRoute.CREAR_EJERCICIO_SECONDARY_MUSCLES,
)

/** Returns false only in isolated previews, where the original local footer is still usable. */
@Composable
internal fun registerContextDock(
    route: String,
    primary: DockAction,
    secondary: DockAction? = null,
    rowHeight: Float = 56f,
    secondaryWidth: Float = 112f,
    hidden: Boolean = false,
): Boolean {
    val dock = LocalRoutineDockState.current ?: return false
    val entryId = LocalDockEntryId.current
    val activeEntry = LocalNavigationMotionState.current?.journey?.to
    val owner = remember(entryId, route) { Any() }
    val latestPrimary = rememberUpdatedState(primary.onClick)
    val latestSecondary = rememberUpdatedState(secondary?.onClick)
    val primaryClick = remember(owner) { { latestPrimary.value() } }
    val secondaryClick = remember(owner) { { latestSecondary.value?.invoke(); Unit } }
    val stablePrimary = primary.copy(onClick = primaryClick)
    val stableSecondary = secondary?.copy(onClick = secondaryClick)
    val presentation = remember(owner, stablePrimary, stableSecondary, rowHeight, secondaryWidth, hidden) {
        ContextDockPresentation(owner, entryId, route, stablePrimary, stableSecondary, rowHeight, secondaryWidth, hidden)
    }
    SideEffect { dock.contexts.register(presentation, activeEntry) }
    DisposableEffect(dock, owner) { onDispose { dock.contexts.release(route, owner) } }
    return true
}

internal data class DockGeometry(
    val rowHeight: Float,
    val playerHeight: Float,
    val secondaryWidth: Float,
    val split: Float,
    val routineMix: Float,
    val contextMix: Float,
) {
    val height: Float get() = rowHeight + playerHeight
}

internal fun dockGeometry(width: Float, routineProgress: Float, editing: Boolean, hasPlayer: Boolean,
                          context: ContextDockPresentation?): DockGeometry {
    if (context != null) return DockGeometry(
        context.rowHeight, 0f,
        if (context.secondary == null) 0f else context.secondaryWidth.coerceIn(0f, width * .5f),
        if (context.secondary == null) 0f else 1f, 0f, 1f,
    )
    val p = routineProgress.coerceIn(0f, 1f)
    val secondary = if (editing) (width - RoutineDockSeparation.value).coerceAtLeast(0f) * (1.35f / 2.35f) else 64f
    return DockGeometry(68f - 4f * p, if (hasPlayer) 70f * (1f - p) else 0f, secondary, p, p, 0f)
}

@Composable
internal fun ContextDockActions(presentation: ContextDockPresentation, secondaryWidth: Float,
                                gap: Float, enabled: Boolean, modifier: Modifier = Modifier) {
    // Only glyphs/text change here. Their shared parent paints and transforms the one surface.
    var retainedSecondary by remember { mutableStateOf(presentation.secondary) }
    SideEffect { presentation.secondary?.let { retainedSecondary = it } }
    Row(modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        DockActionContent(presentation.primary, enabled, Modifier.weight(1f).fillMaxHeight())
        Spacer(Modifier.width(gap.dp))
        Box(Modifier.width(secondaryWidth.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            SecondaryDockContent(presentation.secondary ?: retainedSecondary, presentation.secondary != null, enabled)
        }
    }
}

@Composable
private fun SecondaryDockContent(action: DockAction?, visible: Boolean, enabled: Boolean) {
    AnimatedVisibility(visible, enter = fadeIn(tween(150)), exit = fadeOut(tween(100))) {
        action?.let { DockActionContent(it, enabled && visible, Modifier.fillMaxSize()) }
    }
}

@Composable
private fun DockActionContent(action: DockAction, enabled: Boolean, modifier: Modifier) {
    BoxWithConstraints(
        modifier.semantics(mergeDescendants = true) { role = Role.Button; contentDescription = action.description }
            .noRippleClickable(enabled = enabled && action.enabled, motionColor = action.color, onClick = action.onClick),
        contentAlignment = Alignment.Center,
    ) {
        val compact = maxWidth < 160.dp
        AnimatedContent(targetState = action.label to action.icon,
            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
            contentAlignment = Alignment.Center, label = "dock-action-glyph") { (label, icon) ->
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {
                icon?.let { Icon(it, null, Modifier.size(22.dp), tint = action.contentColor) }
                if (label.isNotBlank()) Text(label,
                    Modifier.padding(start = if (icon == null) 0.dp else 7.dp),
                    style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                    color = action.contentColor, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

internal data class DockVisualTarget(val geometry: DockGeometry, val primaryColor: Color, val secondaryColor: Color,
                                   val topRadius: Float, val bottomRadius: Float)

/** Navigation inset disappears under the keyboard instead of being counted twice. */
internal fun dockNavigationInset(navigationBottom: Int, keyboardBottom: Int): Int =
    (navigationBottom - keyboardBottom).coerceAtLeast(0)
