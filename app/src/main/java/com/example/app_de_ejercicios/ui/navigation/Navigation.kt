package com.example.app_de_ejercicios.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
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

// ── Destinations ─────────────────────────────────────────────────────────

enum class AppTab(
    val route: String,
    val label: String,
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    HOY("today", "Hoy", Icons.Outlined.Home, Icons.Rounded.Home),
    RUTINAS("routines", "Rutinas", Icons.Outlined.CalendarMonth, Icons.Rounded.CalendarMonth),
    ENTRENAR("train", "Entrenar", Icons.Outlined.FitnessCenter, Icons.Rounded.FitnessCenter),
    PROGRESO("progress", "Progreso", Icons.AutoMirrored.Outlined.TrendingUp, Icons.AutoMirrored.Rounded.TrendingUp),
    PERFIL("profile", "Perfil", Icons.Outlined.Person, Icons.Rounded.Person),
}

object AppRoute {
    const val ONBOARDING = "onboarding"
    const val CREAR_RUTINA_1 = "create_routine_step_1"
    const val CREAR_RUTINA_2 = "create_routine_step_2"
    const val CREAR_RUTINA_3 = "create_routine_step_3"
    const val BIBLIOTECA_EJERCICIOS = "exercise_library"
    const val CREAR_EJERCICIO = "create_exercise"
    const val ADD_MEASURE = "add_measure"
    const val ACTIVE_SESSION = "active_session"
    const val ROUTINE_DETAIL = "routine_detail"
}

// ── Bottom Navigation Bar ────────────────────────────────────────────────

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val navBottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = navBottom + 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTab.entries.forEach { tab ->
                NavItem(
                    tab = tab,
                    isSelected = currentRoute == tab.route,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(tab.route) },
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    tab: AppTab,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = tween(durationMillis = 140),
        label = "navScale",
    )
    val tintColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
        label = "navTint",
    )
    val isTrain = tab == AppTab.ENTRENAR
    val iconContainer = when {
        isTrain -> MaterialTheme.colorScheme.primary.copy(alpha = if (isSelected) 0.32f else 0.18f)
        isSelected -> MaterialTheme.colorScheme.surfaceContainerHighest
        else -> MaterialTheme.colorScheme.background.copy(alpha = 0f)
    }

    Column(
        modifier = modifier
            .height(70.dp)
            .scale(scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(if (isTrain) 44.dp else 42.dp)
                .clip(CircleShape)
                .background(iconContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isSelected || isTrain) tab.filledIcon else tab.outlinedIcon,
                contentDescription = tab.label,
                tint = if (isTrain) MaterialTheme.colorScheme.primary else tintColor,
                modifier = Modifier.size(if (isTrain) 23.dp else 24.dp),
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
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .size(if (isSelected) 5.dp else 0.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}
