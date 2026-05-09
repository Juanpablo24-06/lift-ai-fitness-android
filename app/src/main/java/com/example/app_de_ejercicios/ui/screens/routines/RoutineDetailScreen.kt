package com.example.app_de_ejercicios.ui.screens.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.SavedRoutine
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes

@Composable
fun RoutineDetailScreen(
    state: EthosAppState,
    routineId: String?,
    onBack: () -> Unit,
    onSave: (SavedRoutine) -> Unit,
    onDelete: (String) -> Unit,
    onStart: () -> Unit,
) {
    val original = state.routines.firstOrNull { it.id == routineId }
    var routine by remember(original) { mutableStateOf(original) }
    var confirmDelete by remember { mutableStateOf(false) }
    val exercises = BaseExercises.all + state.customExercises

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Text("Detalle de rutina", Modifier.padding(start = 12.dp), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
        if (routine == null) {
            item { Text("No encontramos esta rutina.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            val current = routine!!
            item {
                EthosCard {
                    OutlinedTextField(current.name, { routine = current.copy(name = it) }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(current.objective, { routine = current.copy(objective = it) }, label = { Text("Objetivo") }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), singleLine = true)
                    OutlinedTextField(current.durationMinutes.toString(), { value -> routine = current.copy(durationMinutes = value.filter(Char::isDigit).toIntOrNull() ?: current.durationMinutes) }, label = { Text("Duración estimada") }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), singleLine = true)
                    Spacer(Modifier.height(14.dp))
                    EthosPrimaryButton("Guardar cambios", onClick = { routine?.let(onSave) })
                    EthosSecondaryButton("Comenzar entrenamiento", onClick = onStart)
                    EthosSecondaryButton(if (confirmDelete) "Tocar otra vez para eliminar" else "Eliminar rutina", onClick = {
                        if (confirmDelete) {
                            onDelete(current.id)
                            onBack()
                        } else confirmDelete = true
                    })
                }
            }
            item {
                EthosCard {
                    current.exercises.forEachIndexed { index, item ->
                        val exercise = exercises.firstOrNull { it.id == item.exerciseId }
                        if (index > 0) Spacer(Modifier.height(12.dp))
                        if (exercise != null) {
                            EthosExerciseRow(
                                ethosIllustrationRes(exercise.illustration),
                                exercise.name,
                                "${exercise.type} · ${exercise.mainMuscle} · ${item.sets} series · ${item.restSeconds}s",
                            )
                        }
                    }
                }
            }
        }
    }
}
