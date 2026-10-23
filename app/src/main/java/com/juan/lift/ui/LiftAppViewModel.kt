package com.juan.lift.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.juan.lift.data.BodyMeasure
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftProfile
import com.juan.lift.data.LiftRepository
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.WorkoutSession
import com.juan.lift.data.ActiveSessionRepository
import com.juan.lift.data.ActiveWorkoutSessionSnapshot
import com.juan.lift.domain.session.FinishWorkoutSession
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow

/** Business actions accepted by the shell; storage is never exposed to Compose. */
interface LiftAppActions {
    val sessionSnapshots: StateFlow<ActiveWorkoutSessionSnapshot?>
    val sessionFinishState: StateFlow<SessionFinishState>
    fun currentSession(): ActiveWorkoutSessionSnapshot?
    fun beginSession(routineId: String): ActiveWorkoutSessionSnapshot?
    fun discardSession(expected: ActiveWorkoutSessionSnapshot): Boolean
    fun finishSession(expected: ActiveWorkoutSessionSnapshot, onSaved: () -> Unit)
    fun completeOnboarding(profile: LiftProfile)
    fun saveProfile(profile: LiftProfile)
    fun saveRoutine(routine: SavedRoutine)
    fun deleteRoutine(id: String)
    fun setRoutineEnabled(id: String, enabled: Boolean)
    fun startRoutineNow(id: String)
    fun saveExercise(exercise: SavedExercise)
    fun deleteExercise(id: String)
    fun saveMeasure(measure: BodyMeasure)
    fun deleteMeasure(id: String)
    fun saveSession(session: WorkoutSession)
}

data class SessionFinishState(val saving: Boolean = false, val error: String = "")

class LiftAppViewModel(
    private val repository: LiftRepository,
    private val sessions: ActiveSessionRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel(), LiftAppActions {
    val uiState: StateFlow<LiftAppState> = repository.state
    private val sessionScope = CoroutineScope(viewModelScope.coroutineContext + dispatcher)
    private val finishState = MutableStateFlow(SessionFinishState())
    override val sessionFinishState = finishState.asStateFlow()
    override val sessionSnapshots = combine(sessions.state, flow {
        while (true) { emit(System.currentTimeMillis()); delay(1000) }
    }) { revision, now -> revision.snapshot?.advancedTo(now) }
        .stateIn(sessionScope, SharingStarted.WhileSubscribed(5000), sessions.current().snapshot)

    override fun currentSession() = sessions.current().snapshot

    override fun beginSession(routineId: String): ActiveWorkoutSessionSnapshot? {
        currentSession()?.let { return it }
        val routine = repository.state.value.routines.firstOrNull { it.id == routineId } ?: return null
        if (!routine.hasTrainingDays || routine.exercises.isEmpty()) return null
        val snapshot = sessions.beginIfAbsent(routineId).snapshot
        snapshot?.let { repository.startRoutineNow(it.routineId) }
        return snapshot
    }

    override fun discardSession(expected: ActiveWorkoutSessionSnapshot) = sessions.discard(expected)

    override fun finishSession(expected: ActiveWorkoutSessionSnapshot, onSaved: () -> Unit) {
        if (finishState.value.saving) return
        finishState.value = SessionFinishState(saving = true)
        sessionScope.launch {
            try {
                if (FinishWorkoutSession(sessions, repository)(expected) != null) onSaved()
                finishState.value = SessionFinishState()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                finishState.value = SessionFinishState(error = "No pudimos guardar la sesión. Tus datos siguen disponibles.")
            }
        }
    }

    override fun completeOnboarding(profile: LiftProfile) = repository.completeOnboarding(profile)
    override fun saveProfile(profile: LiftProfile) = repository.saveProfile(profile)
    override fun saveRoutine(routine: SavedRoutine) = repository.saveRoutine(routine)
    override fun deleteRoutine(id: String) = repository.deleteRoutine(id)
    override fun setRoutineEnabled(id: String, enabled: Boolean) = repository.setRoutineEnabled(id, enabled)
    override fun startRoutineNow(id: String) = repository.startRoutineNow(id)
    override fun saveExercise(exercise: SavedExercise) = repository.saveExercise(exercise)
    override fun deleteExercise(id: String) = repository.deleteExercise(id)
    override fun saveMeasure(measure: BodyMeasure) = repository.saveMeasure(measure)
    override fun deleteMeasure(id: String) = repository.deleteMeasure(id)
    override fun saveSession(session: WorkoutSession) = repository.saveSession(session)

    class Factory(private val repository: LiftRepository, private val sessions: ActiveSessionRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LiftAppViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return LiftAppViewModel(repository, sessions) as T
        }
    }
}
