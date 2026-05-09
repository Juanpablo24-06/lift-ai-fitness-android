package com.example.app_de_ejercicios.ui.screens.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.config.ExerciseDatabase
import com.example.app_de_ejercicios.types.Difficulty
import com.example.app_de_ejercicios.types.Equipment
import com.example.app_de_ejercicios.types.Exercise
import com.example.app_de_ejercicios.types.ExerciseType
import com.example.app_de_ejercicios.types.MuscleGroup
import com.example.app_de_ejercicios.types.Restriction
import com.example.app_de_ejercicios.ui.components.FilterChipItem
import com.example.app_de_ejercicios.ui.components.GradientButton
import com.example.app_de_ejercicios.ui.theme.CardShape
import com.example.app_de_ejercicios.ui.theme.ChipShape

@Composable
fun ExercisesScreen() {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val activeRestrictions = remember { mutableStateListOf<Restriction>() }
    val customExercises = remember { mutableStateListOf<Exercise>() }
    var selectedMuscle by rememberSaveable { mutableStateOf<MuscleGroup?>(null) }
    var selectedEquipment by rememberSaveable { mutableStateOf<Equipment?>(null) }
    var selectedType by rememberSaveable { mutableStateOf<ExerciseType?>(null) }
    var selectedDifficulty by rememberSaveable { mutableStateOf<Difficulty?>(null) }
    var customName by rememberSaveable { mutableStateOf("") }
    var customDescription by rememberSaveable { mutableStateOf("") }
    var customMuscle by rememberSaveable { mutableStateOf(MuscleGroup.CORE) }
    var customEquipment by rememberSaveable { mutableStateOf(Equipment.NINGUNO) }
    var customType by rememberSaveable { mutableStateOf(ExerciseType.FUERZA) }
    var customDifficulty by rememberSaveable { mutableStateOf(Difficulty.PRINCIPIANTE) }

    val filteredExercises by remember {
        derivedStateOf {
            val base = ExerciseDatabase.filter(
                query = searchQuery,
                restrictions = activeRestrictions.toList(),
                muscleGroup = selectedMuscle,
                equipment = selectedEquipment,
                type = selectedType,
            )
            val customMatches = customExercises.filter { exercise ->
                matchesFilters(
                    exercise = exercise,
                    query = searchQuery,
                    restrictions = activeRestrictions,
                    muscleGroup = selectedMuscle,
                    equipment = selectedEquipment,
                    type = selectedType,
                    difficulty = selectedDifficulty,
                )
            }
            (customMatches + base)
                .filter { selectedDifficulty == null || it.difficulty == selectedDifficulty }
                .distinctBy { it.id }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, top = 0.dp, end = 20.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Spacer(Modifier.statusBarsPadding()) }
        item {
            Text(
                text = "Biblioteca de ejercicios",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            Text(
                text = "${ExerciseDatabase.all.size + customExercises.size} movimientos listos para buscar, adaptar y llevar a tu contexto.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Busca por nombre, patrón o equipo...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                shape = CardShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                singleLine = true,
            )
        }
        item {
            FilterSectionTitle("Filtros rápidos")
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChipItem(
                        label = "Todas",
                        isSelected = activeRestrictions.isEmpty(),
                        onClick = { activeRestrictions.clear() },
                    )
                }
                items(Restriction.entries) { restriction ->
                    val selected = restriction in activeRestrictions
                    FilterChipItem(
                        label = restriction.displayName,
                        isSelected = selected,
                        onClick = {
                            if (selected) activeRestrictions.remove(restriction)
                            else activeRestrictions.add(restriction)
                        },
                    )
                }
            }
        }
        item {
            SingleChoiceFilterRow(
                title = "Músculo",
                selected = selectedMuscle,
                options = listOf("Todos" to null) + MuscleGroup.entries.map { it.displayName to it },
                onSelected = { selectedMuscle = it },
            )
        }
        item {
            SingleChoiceFilterRow(
                title = "Equipo",
                selected = selectedEquipment,
                options = listOf("Todo" to null) + Equipment.entries.map { it.displayName to it },
                onSelected = { selectedEquipment = it },
            )
        }
        item {
            FilterSectionTitle("Ajuste fino")
        }
        item {
            SingleChoiceFilterRow(
                title = "Tipo",
                selected = selectedType,
                options = listOf("Todo" to null) + ExerciseType.entries.map { it.displayName to it },
                onSelected = { selectedType = it },
            )
        }
        item {
            SingleChoiceFilterRow(
                title = "Nivel",
                selected = selectedDifficulty,
                options = listOf("Todos" to null) + Difficulty.entries.map { it.displayName to it },
                onSelected = { selectedDifficulty = it },
            )
        }
        item {
            Text(
                text = "${filteredExercises.size} resultados",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = ChipShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp).size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Crear ejercicio propio",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Añade una variante adaptada sin esconder el formulario detrás de más pasos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    TextField(
                        value = customName,
                        onValueChange = { customName = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Nombre") },
                        shape = CardShape,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            focusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                        singleLine = true,
                    )
                    TextField(
                        value = customDescription,
                        onValueChange = { customDescription = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Qué adaptaste o por qué te sirve") },
                        shape = CardShape,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            focusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                    )
                    SingleChoiceFilterRow(
                        title = "Grupo principal",
                        selected = customMuscle,
                        options = MuscleGroup.entries.map { it.displayName to it },
                        onSelected = { customMuscle = it ?: MuscleGroup.CORE },
                    )
                    SingleChoiceFilterRow(
                        title = "Tipo",
                        selected = customType,
                        options = ExerciseType.entries.map { it.displayName to it },
                        onSelected = { customType = it ?: ExerciseType.FUERZA },
                    )
                    Text(
                        text = "${customEquipment.displayName} · ${customDifficulty.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    GradientButton(
                        text = "Guardar ejercicio",
                        onClick = {
                            if (customName.isBlank()) return@GradientButton
                            customExercises.add(
                                0,
                                Exercise(
                                    id = "custom-${customExercises.size + 1}",
                                    name = customName.trim(),
                                    muscleGroups = listOf(customMuscle),
                                    equipment = customEquipment,
                                    type = customType,
                                    difficulty = customDifficulty,
                                    safeFor = activeRestrictions.toList(),
                                    description = customDescription.trim(),
                                    instructions = listOf("Versión personalizada creada en la app."),
                                    defaultSets = 3,
                                    defaultReps = "10",
                                    isCustom = true,
                                ),
                            )
                            customName = ""
                            customDescription = ""
                            customMuscle = MuscleGroup.CORE
                            customEquipment = Equipment.NINGUNO
                            customType = ExerciseType.FUERZA
                            customDifficulty = Difficulty.PRINCIPIANTE
                        },
                    )
                }
            }
        }
        items(filteredExercises, key = { it.id }) { exercise ->
            ExerciseListItem(exercise)
        }
    }
}

@Composable
private fun FilterSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun <T> SingleChoiceFilterRow(
    title: String,
    selected: T?,
    options: List<Pair<String, T?>>,
    onSelected: (T?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterSectionTitle(title)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { (label, value) ->
                FilterChipItem(
                    label = label,
                    isSelected = selected == value,
                    onClick = { onSelected(value) },
                )
            }
        }
    }
}

@Composable
private fun ExerciseListItem(exercise: Exercise) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(58.dp),
                shape = CardShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Icon(
                    imageVector = exerciseTypeIcon(exercise.type),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (exercise.isCustom) {
                        Surface(
                            shape = ChipShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        ) {
                            Text(
                                text = "PERSONAL",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${exercise.type.displayName} · ${exercise.equipment.displayName} · ${exercise.difficulty.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (exercise.description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = exercise.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = buildString {
                        append(exercise.muscleGroups.take(3).joinToString(" · ") { it.displayName })
                        if (exercise.safeFor.isNotEmpty()) {
                            append("  |  ")
                            append(exercise.safeFor.take(2).joinToString(" · ") { it.displayName })
                        }
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun matchesFilters(
    exercise: Exercise,
    query: String,
    restrictions: List<Restriction>,
    muscleGroup: MuscleGroup?,
    equipment: Equipment?,
    type: ExerciseType?,
    difficulty: Difficulty?,
): Boolean {
    return (query.isBlank() || exercise.name.contains(query, ignoreCase = true) || exercise.description.contains(query, ignoreCase = true)) &&
        (restrictions.isEmpty() || restrictions.all { it in exercise.safeFor }) &&
        (muscleGroup == null || muscleGroup in exercise.muscleGroups) &&
        (equipment == null || exercise.equipment == equipment) &&
        (type == null || exercise.type == type) &&
        (difficulty == null || exercise.difficulty == difficulty)
}

private fun exerciseTypeIcon(type: ExerciseType): ImageVector {
    return when (type) {
        ExerciseType.FUERZA -> Icons.Rounded.FitnessCenter
        ExerciseType.MOVILIDAD -> Icons.Rounded.SelfImprovement
        ExerciseType.CARDIO -> Icons.AutoMirrored.Rounded.DirectionsRun
        ExerciseType.POSTURA -> Icons.Rounded.AccessibilityNew
        ExerciseType.CORE -> Icons.Rounded.CenterFocusStrong
        ExerciseType.ESTIRAMIENTO -> Icons.Rounded.OpenWith
    }
}
