package com.juan.lift.ui.screens.onboarding

import androidx.lifecycle.SavedStateHandle
import com.juan.lift.data.UnitPreference
import org.junit.Assert.*
import org.junit.Test

class OnboardingViewModelTest {
    @Test fun draftSurvivesOwnerRecreationAndCannotLoseItsLastEquipment() {
        val handle = SavedStateHandle()
        val model = OnboardingViewModel(handle)
        model.continueOrFinish { fail("Not ready") }
        model.changeName(" Ana ")
        model.chooseUnits(UnitPreference.LB)
        model.toggleEquipment("Mancuernas")
        model.toggleEquipment("Sin equipo")
        model.toggleEquipment("Mancuernas")
        val restored = OnboardingViewModel(handle)
        assertEquals(1, restored.uiState.value.step)
        assertEquals(" Ana ", restored.uiState.value.name)
        assertEquals(UnitPreference.LB, restored.uiState.value.units)
        assertEquals(setOf("Mancuernas"), restored.uiState.value.equipment)
    }

    @Test fun blankNameBlocksProgressAndSuccessfulCompletionIsSubmittedOnce() {
        val model = OnboardingViewModel(SavedStateHandle())
        var saves = 0
        model.continueOrFinish { saves++ }
        model.continueOrFinish { saves++ }
        assertEquals(1, model.uiState.value.step)
        assertTrue(model.uiState.value.error.isNotBlank())
        model.changeName(" Ana ")
        repeat(2) { model.continueOrFinish { saves++ } }
        repeat(2) { model.continueOrFinish { saves++; assertEquals("Ana", it.name) } }
        assertEquals(1, saves)
    }

    @Test fun failedSubmissionPreservesTheDraftForRetry() {
        val model = OnboardingViewModel(SavedStateHandle())
        model.changeName("Ana")
        repeat(3) { model.continueOrFinish { fail("Not ready") } }
        model.continueOrFinish { error("storage failed") }
        assertFalse(model.uiState.value.submitting)
        assertTrue(model.uiState.value.error.isNotBlank())
        var saved = false
        model.continueOrFinish { saved = it.name == "Ana" }
        assertTrue(saved)
    }
}
