package com.example.app_de_ejercicios.ui.screens.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentBlue
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentMint
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosSoftSurface
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private var hasPlayedTodayEntrance = false

@Composable
fun TodayScreen(
    state: EthosAppState,
    onCreateRoutine: () -> Unit,
    onOpenLibrary: () -> Unit,
    onProgress: () -> Unit,
    onStartWorkout: () -> Unit,
    onOpenRoutine: (String) -> Unit,
) {
    val shouldAnimateEntrance = remember { !hasPlayedTodayEntrance }
    var contentVisible by remember { mutableStateOf(!shouldAnimateEntrance) }
    LaunchedEffect(Unit) {
        if (shouldAnimateEntrance) {
            contentVisible = true
            hasPlayedTodayEntrance = true
        }
    }

    val routine = state.activeRoutine
    val exercises = BaseExercises.all + state.customExercises
    val completedToday = routine != null && state.sessions.any { session ->
        session.routineId == routine.id && session.date == EthosRepository.todayIso()
    }
    val completedWeekDays = completedWeekDays(state, routine)
    val nextExercise = routine?.exercises
        ?.firstOrNull()
        ?.let { item -> exercises.firstOrNull { it.id == item.exerciseId } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 0 else 0, animate = shouldAnimateEntrance) {
                TodayHeader(name = state.profile.name.ifBlank { "Mateo" })
            }
        }
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 70 else 0, animate = shouldAnimateEntrance) {
                TodaySessionCard(
                    routine = routine,
                    completedToday = completedToday,
                    onCardClick = routine?.let { { onOpenRoutine(it.id) } },
                    onPrimaryAction = when {
                        routine == null -> onCreateRoutine
                        completedToday -> onProgress
                        else -> onStartWorkout
                    },
                )
            }
        }
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 140 else 0, animate = shouldAnimateEntrance) {
                ActiveWeekCard(
                    completedWeekDays = completedWeekDays,
                    trainingDays = routine?.trainingDays ?: setOf(1, 2, 3, 5, 6),
                )
            }
        }
        item {
            EntranceItem(visible = contentVisible, delayMillis = if (shouldAnimateEntrance) 210 else 0, animate = shouldAnimateEntrance) {
                NextStepCard(
                    exercise = nextExercise,
                    onClick = if (routine == null) onOpenLibrary else onStartWorkout,
                )
            }
        }
    }

}

@Composable
private fun EntranceItem(
    visible: Boolean,
    delayMillis: Int,
    animate: Boolean,
    content: @Composable () -> Unit,
) {
    if (!animate) {
        content()
        return
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 320, delayMillis = delayMillis)) +
            scaleIn(
                initialScale = 0.965f,
                animationSpec = tween(durationMillis = 360, delayMillis = delayMillis, easing = FastOutSlowInEasing),
            ) +
            slideInVertically(
                initialOffsetY = { it / 5 },
                animationSpec = tween(durationMillis = 360, delayMillis = delayMillis, easing = FastOutSlowInEasing),
            ),
    ) {
        content()
    }
}

@Composable
private fun TodayHeader(name: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Hola, $name",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tu rutina está lista.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(22.dp))
            InfoPill(
                text = todayLabel(),
                icon = Icons.Rounded.CalendarToday,
                accent = EthosAccentGreen,
            )
        }
    }
}

@Composable
private fun TodaySessionCard(
    routine: SavedRoutine?,
    completedToday: Boolean,
    onCardClick: (() -> Unit)?,
    onPrimaryAction: () -> Unit,
) {
    val title = routine?.name ?: "Cuerpo completo"
    val label = if (routine == null) "Sesión sugerida" else if (completedToday) "Sesión completada" else "Sesión de hoy"
    val buttonText = if (routine == null) "Crear rutina" else if (completedToday) "Revisar" else "Empezar"
    val duration = routine?.durationMinutes?.let { "$it min" } ?: "38 min"

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onCardClick != null) Modifier.noRippleClickable(onClick = onCardClick) else Modifier),
            shape = MaterialTheme.shapes.extraLarge,
            color = ethosBlueSurface(),
            shadowElevation = 0.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(318.dp)
                    .padding(20.dp),
            ) {
                TrainingIllustrationSlot(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 38.dp, y = 12.dp)
                        .width(230.dp)
                        .height(276.dp),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .width(232.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(46.dp))
                    Text(
                        text = title,
                        style = if (title.length > 16) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(y = (-70).dp),
                ) {
                    InfoPill(duration, Icons.Rounded.AccessTime, EthosAccentBlue)
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .width(156.dp)
                        .height(52.dp)
                        .noRippleClickable(onClick = onPrimaryAction),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(buttonText, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        AnimatedSessionBorder(modifier = Modifier.matchParentSize())
    }
}

@Composable
private fun AnimatedSessionBorder(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "sessionBorderLight")
    val degrees by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sessionBorderDegrees",
    )
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val inset = stroke * 0.8f
        val radius = 34.dp.toPx() - inset
        val progress = degrees / 360f
        val trail = 34
        val step = 0.0032f

        listOf(progress, progress + 0.5f).forEach { lightProgress ->
            repeat(trail) { index ->
                val start = lightProgress - index * step
                val end = start - step * 1.35f
                val p1 = pointOnRoundedRect(start, size.width, size.height, radius, inset)
                val p2 = pointOnRoundedRect(end, size.width, size.height, radius, inset)
                val alpha = (1f - index / trail.toFloat()).coerceIn(0f, 1f)
                drawLine(
                    color = EthosAccentGreen.copy(alpha = 0.22f * alpha),
                    start = p1,
                    end = p2,
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun pointOnRoundedRect(progress: Float, width: Float, height: Float, radius: Float, inset: Float): Offset {
    val left = inset
    val top = inset
    val right = width - inset
    val bottom = height - inset
    val r = radius.coerceAtMost((right - left) / 2f).coerceAtMost((bottom - top) / 2f)
    val straightX = (right - left) - 2f * r
    val straightY = (bottom - top) - 2f * r
    val arc = (PI.toFloat() * r) / 2f
    val perimeter = 2f * (straightX + straightY) + 4f * arc
    var d = ((progress % 1f + 1f) % 1f) * perimeter

    fun arcPoint(cx: Float, cy: Float, startDegrees: Float, sweepDegrees: Float, distance: Float): Offset {
        val angle = Math.toRadians((startDegrees + sweepDegrees * (distance / arc)).toDouble()).toFloat()
        return Offset(cx + cos(angle) * r, cy + sin(angle) * r)
    }

    if (d <= straightX) return Offset(left + r + d, top)
    d -= straightX
    if (d <= arc) return arcPoint(right - r, top + r, -90f, 90f, d)
    d -= arc
    if (d <= straightY) return Offset(right, top + r + d)
    d -= straightY
    if (d <= arc) return arcPoint(right - r, bottom - r, 0f, 90f, d)
    d -= arc
    if (d <= straightX) return Offset(right - r - d, bottom)
    d -= straightX
    if (d <= arc) return arcPoint(left + r, bottom - r, 90f, 90f, d)
    d -= arc
    if (d <= straightY) return Offset(left, bottom - r - d)
    d -= straightY
    return arcPoint(left + r, top + r, 180f, 90f, d)
}

@Composable
private fun ActiveWeekCard(completedWeekDays: Set<Int>, trainingDays: Set<Int>) {
    val target = trainingDays.size.coerceIn(1, 7)
    val completed = completedWeekDays.count { it in trainingDays }.coerceAtMost(target)
    val rhythm = when {
        completed >= target -> "Completa"
        completed >= 3 -> "Buen ritmo"
        completed > 0 -> "En marcha"
        else -> "Lista"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = ethosSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text("Semana activa", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(completed.toString(), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Text("de $target días", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                        Spacer(Modifier.width(9.dp))
                        Text(rhythm, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(7) { index ->
                    val dayNumber = index + 1
                    val color = when {
                        dayNumber in completedWeekDays -> EthosAccentGreen
                        dayNumber in trainingDays -> EthosAccentGreen.copy(alpha = 0.42f)
                        else -> EthosAccentViolet.copy(alpha = 0.5f)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEachIndexed { index, label ->
                    val dayNumber = index + 1
                    val done = dayNumber in completedWeekDays
                    val planned = dayNumber in trainingDays
                    val recovery = !planned
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        DayDot(
                            done = done,
                            planned = planned,
                            recovery = recovery,
                            accent = if (planned) EthosAccentGreen else EthosAccentViolet,
                        )
                    }
                }
            }
        }
    }
}

private fun completedWeekDays(state: EthosAppState, routine: SavedRoutine?): Set<Int> {
    if (routine == null) return emptySet()
    val today = LocalDate.now()
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val sunday = monday.plusDays(6)
    return state.sessions
        .asSequence()
        .filter { it.routineId == routine.id }
        .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
        .filter { !it.isBefore(monday) && !it.isAfter(sunday) }
        .map { it.dayOfWeek.value }
        .toSet()
}

@Composable
private fun NextStepCard(exercise: SavedExercise?, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = ethosSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(exercise?.illustration?.let(::ethosIllustrationRes) ?: R.drawable.ethos_dumbbell_single),
                    contentDescription = null,
                    modifier = Modifier.size(68.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Próximo paso",
                    style = MaterialTheme.typography.titleSmall,
                    color = EthosAccentViolet,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    exercise?.name ?: "Elegir rutina",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoPill(text: String, icon: ImageVector, accent: Color) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest, shadowElevation = 0.dp) {
        Row(Modifier.widthIn(min = 88.dp).padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DayDot(done: Boolean, planned: Boolean, recovery: Boolean, accent: Color) {
    val color = when {
        done -> accent
        recovery -> accent.copy(alpha = 0.55f)
        planned -> Color.Transparent
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val borderColor = if (planned && !done) accent else color
    Box(modifier = Modifier.size(30.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = color, radius = size.minDimension / 2.4f)
            if (planned && !done) {
                drawCircle(color = borderColor, radius = size.minDimension / 2.7f, style = Stroke(width = 4f))
            }
        }
        if (done) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun TrainingIllustrationSlot(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val blob = Path().apply {
                moveTo(w * 0.48f, h * 0.1f)
                cubicTo(w * 0.82f, h * 0.02f, w * 1.05f, h * 0.36f, w * 0.9f, h * 0.68f)
                cubicTo(w * 0.72f, h * 0.96f, w * 0.32f, h * 0.9f, w * 0.18f, h * 0.62f)
                cubicTo(w * 0.04f, h * 0.34f, w * 0.2f, h * 0.16f, w * 0.48f, h * 0.1f)
                close()
            }
            drawPath(blob, EthosAccentMint.copy(alpha = 0.16f))
            drawSparkle(EthosAccentOrange, center = Offset(w * 0.9f, h * 0.22f), radius = 8f)
            drawSparkle(EthosAccentGreen, center = Offset(w * 0.22f, h * 0.28f), radius = 7f)
        }
        Image(
            painter = painterResource(R.drawable.ethos_session_character_mat_card),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

private fun DrawScope.drawSparkle(color: Color, center: Offset, radius: Float) {
    val sparkle = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.34f, center.y - radius * 0.34f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.34f, center.y + radius * 0.34f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.34f, center.y + radius * 0.34f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.34f, center.y - radius * 0.34f)
        close()
    }
    drawPath(sparkle, color)
}

private fun todayLabel(): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("es-ES"))
    return LocalDate.now().format(formatter).replaceFirstChar { it.uppercase() }
}
