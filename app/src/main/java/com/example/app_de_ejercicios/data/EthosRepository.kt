package com.example.app_de_ejercicios.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import java.time.LocalDate

class EthosRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("ethos_store", Context.MODE_PRIVATE)
    val state = mutableStateOf(EthosStateCodec.decode(prefs.getString(KEY_STATE, null)))

    fun update(transform: (EthosAppState) -> EthosAppState) {
        val next = transform(state.value)
        state.value = next
        prefs.edit().putString(KEY_STATE, EthosStateCodec.encode(next)).apply()
    }

    fun completeOnboarding(profile: EthosProfile) = update { it.copy(onboardingCompleted = true, profile = profile) }
    fun saveProfile(profile: EthosProfile) = update { it.copy(profile = profile) }
    fun saveRoutine(routine: SavedRoutine) = update { current ->
        val routines = current.routines.filterNot { it.id == routine.id } + routine
        current.copy(
            routines = routines,
            activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId ?: routine.id),
        )
    }
    fun deleteRoutine(id: String) = update { current ->
        val routines = current.routines.filterNot { it.id == id }
        current.copy(routines = routines, activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId?.takeIf { it != id }))
    }
    fun setActiveRoutine(id: String) = update { current ->
        val routines = current.routines.map { routine ->
            if (routine.id == id) routine.copy(isEnabled = true) else routine
        }
        current.copy(routines = routines, activeRoutineId = id)
    }
    fun startRoutineNow(id: String) = update { current ->
        val today = LocalDate.now()
        val routines = current.routines.map { routine ->
            if (routine.id == id) {
                routine.copy(
                    isEnabled = true,
                    startDate = routine.startDate.takeUnless { routine.toIsoStart()?.isAfter(today) == true }.orEmpty(),
                    endDate = routine.endDate.takeUnless { routine.toIsoEnd()?.isBefore(today) == true }.orEmpty(),
                )
            } else {
                routine
            }
        }
        current.copy(routines = routines, activeRoutineId = id)
    }
    fun setRoutineEnabled(id: String, enabled: Boolean) = update { current ->
        val routines = current.routines.map { routine ->
            if (routine.id == id) routine.copy(isEnabled = enabled) else routine
        }
        current.copy(routines = routines, activeRoutineId = nextActiveRoutineId(routines, current.activeRoutineId))
    }
    fun saveExercise(exercise: SavedExercise) = update { current ->
        current.copy(customExercises = current.customExercises.filterNot { it.id == exercise.id } + exercise)
    }
    fun deleteExercise(id: String) = update { current ->
        current.copy(customExercises = current.customExercises.filterNot { it.id == id })
    }
    fun saveMeasure(measure: BodyMeasure) = update { current -> current.copy(measures = current.measures.filterNot { it.id == measure.id } + measure) }
    fun deleteMeasure(id: String) = update { current -> current.copy(measures = current.measures.filterNot { it.id == id }) }
    fun saveSession(session: WorkoutSession) = update { current -> current.copy(sessions = current.sessions + session) }

    companion object {
        private const val KEY_STATE = "state"
        fun todayIso(): String = LocalDate.now().toString()
    }
}

private fun nextActiveRoutineId(routines: List<SavedRoutine>, preferredId: String?): String? {
    val today = LocalDate.now()
    return preferredId
        ?.takeIf { id -> routines.any { it.id == id && it.isActiveOn(today) } }
        ?: routines.firstOrNull { it.isActiveOn(today) }?.id
}

private fun SavedRoutine.toIsoStart(): LocalDate? = startDate.toIsoDateOrNull()
private fun SavedRoutine.toIsoEnd(): LocalDate? = endDate.toIsoDateOrNull()
