package com.example.app_de_ejercicios.ui.screens.flows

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosFilterChip
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.EthosSearchBar
import com.example.app_de_ejercicios.ui.components.SectionTitle
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes

@Composable
fun ExerciseLibraryScreen(state: EthosAppState, onBack: () -> Unit, onCreateExercise: () -> Unit, onDeleteExercise: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todos") }
    val filters = listOf("Todos", "Fuerza", "Movilidad", "Core", "Cardio", "Estiramiento", "Resistencia")
    val exercises = (BaseExercises.all + state.customExercises)
        .filter { filter == "Todos" || it.type == filter }
        .filter { it.name.contains(query, ignoreCase = true) || query.isBlank() }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Atrás")
            }
        }
        item {
            Text("Ejercicios", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Crea y gestiona tus ejercicios personalizados.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { EthosSearchBar(query, { query = it }, "Buscar ejercicio") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.take(4).forEach { EthosFilterChip(it, filter == it, onClick = { filter = it }) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.drop(4).forEach { EthosFilterChip(it, filter == it, Modifier.weight(1f), onClick = { filter = it }) }
            }
        }
        item {
            EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    EthosIllustration(R.drawable.ethos_checklist_dumbbells, size = 142.dp)
                    Text("${state.customExercises.size} ejercicios personalizados", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("También puedes usar la biblioteca base para crear rutinas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    EthosPrimaryButton("Crear ejercicio", onCreateExercise)
                }
            }
        }
        item {
            SectionTitle("Ejercicios")
            Spacer(Modifier.height(10.dp))
            EthosCard {
                exercises.forEachIndexed { index, exercise ->
                    if (index > 0) Spacer(Modifier.height(12.dp))
                    EthosExerciseRow(ethosIllustrationRes(exercise.illustration), exercise.name, "${exercise.type} · ${exercise.mainMuscle}")
                }
            }
        }
        if (state.customExercises.isNotEmpty()) {
            item {
                SectionTitle("Personalizados")
                Spacer(Modifier.height(10.dp))
                EthosCard {
                    state.customExercises.forEach { exercise ->
                        Text(exercise.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        EthosSecondaryButton("Eliminar ejercicio", onClick = { onDeleteExercise(exercise.id) })
                    }
                }
            }
        }
    }
}
