package com.juan.lift.ui

import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.juan.lift.app.LiftContainer
import com.juan.lift.ui.screens.flows.*
import com.juan.lift.ui.screens.progress.ProgressViewModel
import com.juan.lift.ui.screens.today.WeekViewModel

/** Manual composition root: no framework dependency or one factory per small component. */
class FeatureViewModelFactories(container: LiftContainer) {
    val overview = viewModelFactory { initializer { MainOverviewViewModel(container.repository, container.activeSessions, container.calendar.dates) } }
    val quickSearch = viewModelFactory { initializer { ExerciseSearchViewModel(container.repository, createSavedStateHandle(), ExerciseSearchMode.QUICK) } }
    val library = viewModelFactory { initializer { ExerciseSearchViewModel(container.repository, createSavedStateHandle(), ExerciseSearchMode.LIBRARY) } }
    val progress = viewModelFactory { initializer { ProgressViewModel(container.repository, container.calendar.dates) } }
    val week = viewModelFactory { initializer { WeekViewModel(container.repository, container.calendar.dates, createSavedStateHandle()) } }
}
