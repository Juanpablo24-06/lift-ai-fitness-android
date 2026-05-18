package com.example.app_de_ejercicios.ui.navigation

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app_de_ejercicios.ui.theme.BottomNavShape

// ── Destinations ─────────────────────────────────────────────────────────

enum class AppTab(
    val route: String,
    val label: String,
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    HOY("today", "Inicio", Icons.Outlined.Home, Icons.Rounded.Home),
    ENTRENAR("train", "Entrenar", Icons.Outlined.FitnessCenter, Icons.Rounded.FitnessCenter),
    PERFIL("profile", "Perfil", Icons.Outlined.Person, Icons.Rounded.Person),
}

object AppRoute {
    const val ONBOARDING = "onboarding"
    const val RUTINAS = "routines"
    const val PROGRESO = "progress"
    const val PROGRESS_SESSIONS = "progress_sessions"
    const val PROGRESS_TIME = "progress_time"
    const val PROGRESS_STREAK = "progress_streak"
    const val PROGRESS_VOLUME = "progress_volume"
    const val WEEK_DETAIL = "week_detail"
    const val CREAR_RUTINA_1 = "create_routine_step_1"
    const val CREAR_RUTINA_2 = "create_routine_step_2"
    const val CREAR_RUTINA_3 = "create_routine_step_3"
    const val CREAR_RUTINA_ADD_EXERCISE = "create_routine_add_exercise/{section}"
    const val BIBLIOTECA_EJERCICIOS = "exercise_library"
    const val CREAR_EJERCICIO = "create_exercise"
    const val ADD_MEASURE = "add_measure"
    const val ACTIVE_SESSION = "active_session"
    const val ROUTINE_DETAIL = "routine_detail/{routineId}"
    fun createRoutineAddExercise(section: String): String = "create_routine_add_exercise/${Uri.encode(section)}"
    fun routineDetail(routineId: String): String = "routine_detail/${Uri.encode(routineId)}"
}

// ── Bottom Navigation Bar ────────────────────────────────────────────────

@Composable
fun BottomNavBar(
    currentRoute: String,
    indicatorPosition: Float,
    indicatorTracksPager: Boolean,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val navBottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val tabs = AppTab.entries
    val horizontalPadding = 18.dp
    val animatedIndicatorPosition by animateFloatAsState(
        targetValue = indicatorPosition.coerceIn(0f, (tabs.size - 1).toFloat()),
        animationSpec = tween(durationMillis = if (indicatorTracksPager) 0 else 160),
        label = "bottomNavIndicatorPosition",
    )
    val resolvedIndicatorPosition = if (indicatorTracksPager) {
        indicatorPosition.coerceIn(0f, (tabs.size - 1).toFloat())
    } else {
        animatedIndicatorPosition
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(navBottom + 76.dp)
            .clip(BottomNavShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        BottomNavTouchBlocker(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .height(10.dp),
        )
        BottomNavTouchBlocker(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(navBottom + 2.dp),
        )
        BottomNavTouchBlocker(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(horizontalPadding)
                .fillMaxHeight(),
        )
        BottomNavTouchBlocker(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(horizontalPadding)
                .fillMaxHeight(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = horizontalPadding, end = horizontalPadding, top = 4.dp, bottom = navBottom + 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                NavItem(
                    tab = tab,
                    isSelected = currentRoute == tab.route,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(tab.route) },
                )
            }
        }
        val indicatorWidth = 40.dp
        val contentWidth = maxWidth - horizontalPadding * 2
        val itemWidth = contentWidth / tabs.size
        val indicatorOffset = horizontalPadding + itemWidth * resolvedIndicatorPosition + (itemWidth - indicatorWidth) / 2
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = navBottom + 6.dp)
                .offset(x = indicatorOffset)
                .width(indicatorWidth)
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)),
        )
    }
}

@Composable
private fun BottomNavTouchBlocker(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
        ),
    )
}

@Composable
private fun NavItem(
    tab: AppTab,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isSelected -> 1.02f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 140),
        label = "navScale",
    )
    val tintColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
        label = "navTint",
    )
    val iconContainer = when {
        isSelected -> MaterialTheme.colorScheme.surfaceContainerHighest
        else -> MaterialTheme.colorScheme.background.copy(alpha = 0f)
    }

    Box(
        modifier = modifier
            .height(70.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.scale(scale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isSelected) tab.filledIcon else tab.outlinedIcon,
                    contentDescription = tab.label,
                    tint = tintColor,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = tintColor,
            )
            Spacer(Modifier.height(7.dp))
        }
    }
}
