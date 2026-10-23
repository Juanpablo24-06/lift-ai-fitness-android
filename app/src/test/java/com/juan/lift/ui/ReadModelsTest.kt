package com.juan.lift.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.juan.lift.data.*
import com.juan.lift.data.local.LiftStateStore
import com.juan.lift.domain.routines.*
import com.juan.lift.ui.screens.flows.*
import com.juan.lift.ui.screens.progress.progressUiState
import com.juan.lift.ui.screens.today.WeekViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class ReadModelsTest {
    private val owners = mutableListOf<ViewModelStore>()
    @After fun releaseModels() { owners.forEach(ViewModelStore::clear) }
    private fun <T : androidx.lifecycle.ViewModel> own(model: T) = model.also { owners += ViewModelStore().also { it.put("model", model) } }
    private val today = LocalDate.of(2026, 10, 3)
    private fun exercise(id: String, name: String = id) = SavedExercise(id = id, name = name, type = "Personalizado", equipment = "Sin equipo",
        mainMuscle = "Core", registerMethod = "Repeticiones", restSeconds = 60)
    private fun routine(id: String, enabled: Boolean = true, days: Set<Int> = setOf(today.dayOfWeek.value)) = SavedRoutine(
        id = id, name = id, objective = "", level = "", daysPerWeek = days.size, durationMinutes = 5,
        trainingDays = days, suggestedTime = "", exercises = listOf(buildRoutineExercise(exercise("exercise"), RoutineExerciseSection.MAIN)),
        restSeconds = 60, isEnabled = enabled, startDate = "", endDate = "")
    private fun repository(initial: LiftAppState): LiftRepository = LiftRepository(object : LiftStateStore {
        private var value = initial
        override fun load() = value
        override fun save(state: LiftAppState) { value = state }
    }, Dispatchers.Unconfined)

    @Test fun runningRoutineRemainsTheHomeDestinationEvenIfItsTemplateIsPaused() {
        val state = LiftAppState(routines = listOf(routine("paused", false), routine("today")))
        val running = todayUiState(state, today, "paused")
        assertEquals("paused", running.routine?.id)
        assertTrue(running.running)
        assertEquals("today", todayUiState(state, today, null).routine?.id)
    }

    @Test fun recommendationsExcludePausedFutureExpiredAndEmptyPlans() {
        val state = LiftAppState(routines = listOf(routine("paused", false), routine("future").copy(startDate = today.plusDays(1).toString()),
            routine("expired").copy(endDate = today.minusDays(1).toString()), routine("empty").copy(exercises = emptyList()), routine("active")),
            activeRoutineId = "paused")
        val section = routineSectionState(state, today)
        assertEquals("active", section.recommendedRoutineId)
        assertEquals(1, section.activeCount)
        assertEquals("active", section.orderedRoutines.first().id)
        assertEquals(RoutineStatus.FUTURE, state.routines[1].routineStatus(today))
    }

    @Test fun calendarChangeUpdatesHomePlanAndWeekWithoutMutatingPersistedData() {
        val state = LiftAppState(routines = listOf(routine("saturday")))
        val saturday = todayUiState(state, today, null)
        val sunday = todayUiState(state, today.plusDays(1), null)
        assertNotNull(saturday.routine)
        assertNull(sunday.routine)
        assertTrue(sunday.recoveryDay)
        assertEquals(state.routines, listOf(routine("saturday")))
    }

    @Test fun weekSelectionAndOffsetRestoreAndHistoryChangesDoNotResetTheSelectedDay() = runBlocking {
        val repo = repository(LiftAppState(routines = listOf(routine("plan"))))
        val dates = MutableStateFlow(today)
        val handle = SavedStateHandle()
        val model = own(WeekViewModel(repo, dates, handle, Dispatchers.Unconfined))
        val subscription = launch(Dispatchers.Unconfined) { model.uiState.collect() }
        model.moveWeek(-1)
        model.selectDay(today.minusWeeks(1))
        assertEquals(today.minusWeeks(1), model.uiState.value.selectedDay.date)
        repo.saveProfile(repo.state.value.profile.copy(name = "Changed"))
        assertEquals(today.minusWeeks(1), model.uiState.value.selectedDay.date)
        val restored = own(WeekViewModel(repo, dates, handle, Dispatchers.Unconfined))
        assertEquals(model.uiState.value, restored.uiState.value)
        repeat(300) { model.moveWeek(-1) }
        assertEquals(-260, model.uiState.value.offset)
        subscription.cancel()
    }

    @Test fun libraryPagesRestoreAndChangingQueryResetsPagingAgainstCurrentCatalog() {
        val custom = (0..90).map { exercise("custom-$it", "Prueba $it") }
        val repo = repository(LiftAppState(customExercises = custom))
        val handle = SavedStateHandle()
        val model = own(ExerciseSearchViewModel(repo, handle, ExerciseSearchMode.LIBRARY, Dispatchers.Unconfined, Dispatchers.Unconfined, 0))
        assertEquals(40, model.uiState.value.custom.size)
        assertTrue(model.uiState.value.hasMoreCustom)
        model.showMoreCustom()
        assertEquals(80, model.uiState.value.custom.size)
        val restored = own(ExerciseSearchViewModel(repo, handle, ExerciseSearchMode.LIBRARY, Dispatchers.Unconfined, Dispatchers.Unconfined, 0))
        assertEquals(80, restored.uiState.value.custom.size)
        restored.changeQuery("Prueba 90")
        assertEquals(listOf("custom-90"), restored.uiState.value.custom.map { it.id })
        repo.deleteExercise("custom-90")
        assertTrue(restored.uiState.value.custom.isEmpty())
        assertFalse(restored.uiState.value.loading)
    }

    @Test fun quickSearchLoadsOnlyWhenOpenedAndKeepsQueryWhenReopened() {
        val repo = repository(LiftAppState(customExercises = listOf(exercise("custom", "Especial único"))))
        val model = own(ExerciseSearchViewModel(repo, SavedStateHandle(), ExerciseSearchMode.QUICK, Dispatchers.Unconfined, Dispatchers.Unconfined, 0))
        assertNull(model.uiState.value.catalog)
        model.changeQuery("Especial único")
        model.setEnabled(true)
        assertEquals(listOf("custom"), model.uiState.value.results.map { it.id })
        val oldCount = model.uiState.value.catalog!!.totalCount
        model.setEnabled(false)
        repo.deleteExercise("custom")
        assertEquals(oldCount - 1, model.uiState.value.catalog!!.totalCount)
        model.setEnabled(true)
        assertTrue(model.uiState.value.results.isEmpty())
        assertEquals("Especial único", model.uiState.value.query)
    }

    @Test fun progressProjectionsUseTheSameSessionTotalsAcrossDestinations() {
        val empty = progressUiState(LiftAppState(), today)
        assertFalse(empty.notebook.hasData)
        assertEquals(7, empty.weekMinutes.size)
        assertEquals(28, empty.notebook.gridDates.size)
        assertEquals(0, empty.truth.completedSets)
        assertTrue(empty.exerciseRows.isEmpty())
        assertEquals(today.minusDays(5), empty.weekMinutes.first().first)
    }
}
