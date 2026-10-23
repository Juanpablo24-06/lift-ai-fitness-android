package com.juan.lift.ui.screens.flows

import androidx.lifecycle.SavedStateHandle
import com.juan.lift.data.BodyMeasure
import com.juan.lift.data.UnitPreference
import org.junit.Assert.*
import org.junit.Test

class AddMeasureViewModelTest {
    @Test fun invalidDateAndEmptyFormNeverSave() {
        val model = AddMeasureViewModel(SavedStateHandle())
        var saves = 0
        model.change(MeasureInputField.DATE, "invalid")
        model.submit(UnitPreference.KG) { saves++ }
        assertTrue(model.uiState.value.error.isNotBlank())
        model.change(MeasureInputField.DATE, "2026-10-03")
        model.submit(UnitPreference.KG) { saves++ }
        assertEquals(0, saves)
        assertTrue(model.uiState.value.error.isNotBlank())
    }

    @Test fun draftIsRestoredAndSuccessfulSubmitIsNotRepeated() {
        val saved = SavedStateHandle()
        val first = AddMeasureViewModel(saved)
        first.change(MeasureInputField.NOTE, "progress")
        first.change(MeasureInputField.DATE, "2026-10-03")
        val restored = AddMeasureViewModel(saved)
        assertEquals("progress", restored.uiState.value[MeasureInputField.NOTE])
        val records = mutableListOf<BodyMeasure>()
        restored.submit(UnitPreference.LB, records::add)
        restored.submit(UnitPreference.LB, records::add)
        assertEquals(1, records.size)
        assertEquals(UnitPreference.LB, records.single().weightUnit)
        assertEquals("2026-10-03", records.single().date)
    }

    @Test fun failedSubmitKeepsDraftAndReusesItsIdOnRetry() {
        val model = AddMeasureViewModel(SavedStateHandle())
        model.change(MeasureInputField.WEIGHT, "70")
        var failedId = ""
        model.submit(UnitPreference.KG) { failedId = it.id; error("failure") }
        assertFalse(model.uiState.value.submitting)
        assertEquals("70", model.uiState.value[MeasureInputField.WEIGHT])
        var savedId = ""
        model.submit(UnitPreference.KG) { savedId = it.id }
        assertEquals(failedId, savedId)
    }
}
