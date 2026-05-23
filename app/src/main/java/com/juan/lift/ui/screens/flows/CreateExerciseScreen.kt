package com.juan.lift.ui.screens.flows

import androidx.compose.foundation.background
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.ImageNotSupported
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.R
import com.juan.lift.data.LiftStateCodec
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.TrackingMode
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.liftIllustrationRes
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface

private data class IllustrationChoice(
    val label: String,
    val asset: String,
)

private val typeOptions = listOf("Fuerza", "Movilidad", "Core", "Cardio", "Estiramiento", "Rehabilitación")
private val muscleOptions = listOf("Piernas", "Pecho", "Espalda", "Glúteos", "Core", "Hombros")
private val equipmentOptions = listOf("Sin equipo", "Mancuernas", "Mat", "Banda", "Tobillera")
private val methodOptions = listOf("Repeticiones", "Tiempo", "Peso + repeticiones", "Resistencia")
private val difficultyOptions = listOf("Principiante", "Intermedio", "Avanzado")
private val illustrationOptions = listOf(
    IllustrationChoice("Sin ilustración", ""),
    IllustrationChoice("Mancuerna", "lift_dumbbell_single"),
    IllustrationChoice("Empuje", "lift_exercise_push_up"),
    IllustrationChoice("Core", "lift_exercise_plank"),
    IllustrationChoice("Movilidad", "lift_exercise_wall_slide"),
    IllustrationChoice("Sentadilla", "lift_exercise_goblet_squat"),
)

@Composable
fun CreateExerciseScreen(
    onBack: () -> Unit,
    onSave: (SavedExercise) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(typeOptions.first()) }
    var mainMuscle by remember { mutableStateOf(muscleOptions.first()) }
    var secondaryMuscles by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf(equipmentOptions.first()) }
    var method by remember { mutableStateOf(methodOptions.first()) }
    var restSeconds by remember { mutableStateOf(60) }
    var selectedIllustration by remember { mutableStateOf("") }
    var defaultSets by remember { mutableStateOf("3") }
    var defaultReps by remember { mutableStateOf("12") }
    var durationSeconds by remember { mutableStateOf("45") }
    var difficulty by remember { mutableStateOf(difficultyOptions.first()) }
    var description by remember { mutableStateOf("") }
    var instructionsText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 44.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                ) {
                    Text(
                        text = "Crear ejercicio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Diseña un movimiento claro para guardarlo en tu biblioteca.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LiftIllustration(
                    resId = R.drawable.lift_checklist_dumbbells,
                    size = 54.dp,
                )
            }
        }

        item {
            SectionCard(
                title = "Información básica",
                subtitle = "Elige el nombre y deja preparado el perfil del ejercicio.",
            ) {
                MinimalTextField(
                    label = "Nombre del ejercicio",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Ej. Sentadilla goblet",
                )
                Spacer(Modifier.height(12.dp))
                MinimalTextField(
                    label = "Músculos secundarios",
                    value = secondaryMuscles,
                    onValueChange = { secondaryMuscles = it },
                    placeholder = "Ej. core, glúteos",
                    supportingText = "Opcional, separado por comas.",
                )
            }
        }

        item {
            ExerciseDraftPreview(
                name = name,
                type = type,
                mainMuscle = mainMuscle,
                equipment = equipment,
                method = method,
                illustration = selectedIllustration,
            )
        }

        item {
            OptionSection(
                title = "Tipo",
                subtitle = "Selecciona la categoría principal.",
                selected = type,
                options = typeOptions,
                onSelect = { type = it },
            )
        }

        item {
            OptionSection(
                title = "Músculo principal",
                subtitle = "Marca el grupo muscular que más trabaja.",
                selected = mainMuscle,
                options = muscleOptions,
                onSelect = { mainMuscle = it },
            )
        }

        item {
            OptionSection(
                title = "Equipo",
                subtitle = "Indica el material que necesita.",
                selected = equipment,
                options = equipmentOptions,
                onSelect = { equipment = it },
            )
        }

        item {
            OptionSection(
                title = "Método de registro",
                subtitle = "Cómo quieres seguir la ejecución.",
                selected = method,
                options = methodOptions,
                onSelect = {
                    method = it
                    if (trackingModeFor(it) == TrackingMode.TIME) {
                        defaultReps = ""
                    } else if (defaultReps.isBlank()) {
                        defaultReps = defaultRepsFor(it)
                    }
                },
            )
        }

        item {
            SectionCard(
                title = "Plan de ejecución",
                subtitle = "Guarda valores base para que crear rutinas sea más rápido.",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MinimalTextField(
                        label = "Series",
                        value = defaultSets,
                        onValueChange = { defaultSets = it.filter(Char::isDigit).take(2) },
                        placeholder = "3",
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number,
                    )
                    if (trackingModeFor(method) == TrackingMode.TIME) {
                        MinimalTextField(
                            label = "Segundos",
                            value = durationSeconds,
                            onValueChange = { durationSeconds = it.filter(Char::isDigit).take(4) },
                            placeholder = "45",
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number,
                        )
                    } else {
                        MinimalTextField(
                            label = "Reps",
                            value = defaultReps,
                            onValueChange = { defaultReps = it.filter(Char::isDigit).take(4) },
                            placeholder = "12",
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number,
                        )
                    }
                }
            }
        }

        item {
            OptionSection(
                title = "Dificultad",
                subtitle = "Ayuda a filtrar y entender el ejercicio.",
                selected = difficulty,
                options = difficultyOptions,
                onSelect = { difficulty = it },
            )
        }

        item {
            RestSelectorCard(restSeconds = restSeconds, onChange = { restSeconds = it })
        }

        item {
            LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Ilustración opcional",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Puedes dejarla vacía o asignar una imagen suave al ejercicio.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IllustrationPreview(selectedIllustration)
                }
                Spacer(Modifier.height(14.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(illustrationOptions.size) { index ->
                        val option = illustrationOptions[index]
                        ChoiceChip(
                            label = option.label,
                            selected = selectedIllustration == option.asset,
                            onClick = { selectedIllustration = option.asset },
                        )
                    }
                }
            }
        }

        item {
            SectionCard(
                title = "Detalles del ejercicio",
                subtitle = "Añade información útil para reconocerlo después.",
            ) {
                MinimalTextField(
                    label = "Descripción",
                    value = description,
                    onValueChange = { description = it },
                    placeholder = "Qué trabaja, cuándo usarlo o qué sensación buscar.",
                    singleLine = false,
                    minLines = 3,
                )
                Spacer(Modifier.height(12.dp))
                MinimalTextField(
                    label = "Claves de ejecución",
                    value = instructionsText,
                    onValueChange = { instructionsText = it },
                    placeholder = "Una clave por línea: postura, respiración, control...",
                    supportingText = "Opcional. Se guardan como pasos visibles en el detalle.",
                    singleLine = false,
                    minLines = 4,
                )
            }
        }

        if (error.isNotBlank()) {
            item {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        item {
            LiftPrimaryButton(
                text = "Guardar ejercicio",
                onClick = {
                    if (name.isBlank()) {
                        error = "Escribe un nombre para guardar el ejercicio."
                    } else {
                        error = ""
                        val mode = trackingModeFor(method)
                        val sets = defaultSets.toIntOrNull()?.coerceIn(1, 12) ?: 3
                        val reps = if (mode == TrackingMode.TIME) "" else defaultReps.ifBlank { defaultRepsFor(method) }
                        val seconds = durationSeconds.toIntOrNull()?.coerceIn(5, 3600) ?: defaultDurationFor(method)
                        onSave(
                            SavedExercise(
                                id = LiftStateCodec.newId("exercise"),
                                name = name.trim(),
                                type = type,
                                mainMuscle = mainMuscle,
                                secondaryMuscles = secondaryMuscles.trim(),
                                equipment = equipment,
                                registerMethod = method,
                                restSeconds = restSeconds,
                                illustration = selectedIllustration,
                                isCustom = true,
                                defaultSets = sets,
                                defaultReps = reps,
                                durationSeconds = seconds,
                                trackingMode = mode,
                                description = description.trim().ifBlank { buildDescription(name, mainMuscle, equipment, method) },
                                difficulty = difficulty,
                                instructions = instructionsText.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList(),
                            ),
                        )
                    }
                },
                icon = Icons.Rounded.Check,
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun ExerciseDraftPreview(
    name: String,
    type: String,
    mainMuscle: String,
    equipment: String,
    method: String,
    illustration: String,
) {
    LiftCard(modifier = Modifier.animateContentSize(), color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.08f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (illustration.isBlank()) {
                Box(Modifier.size(50.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(24.dp))
                }
            } else {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    LiftIllustration(liftIllustrationRes(illustration), size = 50.dp, modifier = Modifier.padding(4.dp))
                }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(
                    name.ifBlank { "Nuevo ejercicio" },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("$type · $mainMuscle · $equipment", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Text("Registro: $method", style = MaterialTheme.typography.labelMedium, color = LiftAccentMint, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OptionSection(
    title: String,
    subtitle: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
) {
    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(options.size) { index ->
                val option = options[index]
                ChoiceChip(
                    label = option,
                    selected = selected == option,
                    onClick = { onSelect(option) },
                )
            }
        }
    }
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .noRippleClickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) liftTintedSurface(LiftAccentViolet, darkAlpha = 0.18f, lightAlpha = 0.12f) else MaterialTheme.colorScheme.surface,
        shadowElevation = if (selected) 0.dp else 1.dp,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RestSelectorCard(restSeconds: Int, onChange: (Int) -> Unit) {
    val steps = remember { (0..600 step 5).toList() }
    val currentIndex = steps.indexOf(restSeconds).takeIf { it >= 0 }
        ?: steps.indexOf(steps.minBy { kotlin.math.abs(it - restSeconds) })
    SectionCard(
        title = "Descanso recomendado",
        subtitle = "Aplica a todas las series del ejercicio. Cambia en pasos de 5 segundos.",
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChange(steps[(currentIndex - 1).coerceAtLeast(0)]) }) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar descanso", tint = MaterialTheme.colorScheme.primary)
            }
            Surface(shape = CircleShape, color = liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.14f), shadowElevation = 0.dp) {
                Text(
                    formatRestLabel(restSeconds),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }
            IconButton(onClick = { onChange(steps[(currentIndex + 1).coerceAtMost(steps.lastIndex)]) }) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir descanso", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun MinimalTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder) },
            singleLine = singleLine,
            minLines = minLines,
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LiftAccentViolet.copy(alpha = 0.62f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                cursorColor = LiftAccentViolet,
            ),
        )
        if (supportingText != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatRestLabel(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return when {
        safe < 60 -> "${safe} s"
        safe % 60 == 0 -> "${safe / 60} min"
        else -> "${safe / 60} min ${safe % 60} s"
    }
}

@Composable
private fun IllustrationPreview(selectedIllustration: String) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        if (selectedIllustration.isBlank()) {
            Box(
                modifier = Modifier
                    .size(width = 116.dp, height = 92.dp)
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.ImageNotSupported,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Sin imagen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        } else {
            LiftIllustration(
                resId = liftIllustrationRes(selectedIllustration),
                size = 92.dp,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

private fun trackingModeFor(method: String): TrackingMode = when {
    "tiempo" in method.lowercase() -> TrackingMode.TIME
    "peso" in method.lowercase() -> TrackingMode.WEIGHT_REPS
    "resistencia" in method.lowercase() -> TrackingMode.RESISTANCE
    else -> TrackingMode.REPS
}

private fun defaultRepsFor(method: String): String = when (trackingModeFor(method)) {
    TrackingMode.TIME -> ""
    TrackingMode.WEIGHT_REPS -> "10"
    TrackingMode.RESISTANCE -> "12"
    TrackingMode.REPS -> "12"
}

private fun defaultDurationFor(method: String): Int = when (trackingModeFor(method)) {
    TrackingMode.TIME -> 45
    else -> 45
}

private fun buildDescription(name: String, muscle: String, equipment: String, method: String): String {
    val cleanName = name.trim()
    val cleanMethod = method.lowercase()
    return "Ejercicio personalizado de $cleanName para trabajar $muscle con $equipment y registro por $cleanMethod."
}
