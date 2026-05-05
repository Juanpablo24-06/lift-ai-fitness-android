package com.example.app_de_ejercicios.ui.screens.flows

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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.EthosStateCodec
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.TrackingMode
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton

@Composable
fun CreateExerciseScreen(onBack: () -> Unit, onSave: (SavedExercise) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Fuerza") }
    var mainMuscle by remember { mutableStateOf("") }
    var secondary by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf("Sin equipo") }
    var method by remember { mutableStateOf("Repeticiones") }
    var rest by remember { mutableStateOf("60") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("12") }
    var duration by remember { mutableStateOf("45") }
    var description by remember { mutableStateOf("") }
    var illustration by remember { mutableStateOf("ethos_dumbbell_single") }
    var error by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text("Crear ejercicio", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Añade un nuevo ejercicio a tu biblioteca.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EthosIllustration(R.drawable.ethos_kettlebell_dumbbell, size = 56.dp)
            }
        }
        item {
            EthosCard {
                FormInput("Nombre del ejercicio", name, { name = it })
                FormInput("Tipo", type, { type = it })
                FormInput("Músculo principal", mainMuscle, { mainMuscle = it })
                FormInput("Músculos secundarios", secondary, { secondary = it })
                FormInput("Equipo", equipment, { equipment = it })
                FormInput("Método de registro", method, { method = it })
                FormInput("Descanso recomendado", rest, { rest = it.filter(Char::isDigit).take(3) })
                FormInput("Series por defecto", sets, { sets = it.filter(Char::isDigit).take(2) })
                FormInput("Repeticiones por defecto", reps, { reps = it.take(8) })
                FormInput("Duración si es por tiempo", duration, { duration = it.filter(Char::isDigit).take(3) })
                FormInput("Descripción", description, { description = it })
                FormInput("Añadir ilustración opcional", illustration, { illustration = it })
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        }
        item {
            EthosPrimaryButton("Guardar ejercicio", onClick = {
                if (name.isBlank()) error = "Escribe un nombre para guardar." else {
                    onSave(
                        SavedExercise(
                            id = EthosStateCodec.newId("exercise"),
                            name = name.trim(),
                            type = type,
                            mainMuscle = mainMuscle.ifBlank { "General" },
                            secondaryMuscles = secondary,
                            equipment = equipment,
                            registerMethod = method,
                            restSeconds = rest.toIntOrNull() ?: 60,
                            illustration = illustration.ifBlank { "ethos_dumbbell_single" },
                            defaultSets = sets.toIntOrNull() ?: 3,
                            defaultReps = reps.ifBlank { "12" },
                            durationSeconds = duration.toIntOrNull() ?: 45,
                            trackingMode = trackingModeFor(method),
                            description = description.ifBlank { "Ejercicio personalizado para trabajar ${mainMuscle.ifBlank { "el cuerpo" }} con método de ${method.lowercase()}." },
                        )
                    )
                }
            })
        }
    }
}

private fun trackingModeFor(method: String): TrackingMode {
    val normalized = method.lowercase()
    return when {
        "tiempo" in normalized -> TrackingMode.TIME
        "peso" in normalized -> TrackingMode.WEIGHT_REPS
        "resistencia" in normalized -> TrackingMode.RESISTANCE
        else -> TrackingMode.REPS
    }
}

@Composable
private fun FormInput(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        label = { Text(label) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}
