package com.vatra.ui

import com.vatra.data.CaseEnum
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CaseMasterViewModelTest {

    private lateinit var viewModel: CaseMasterViewModel

    @Before
    fun setUp() {
        viewModel = CaseMasterViewModel()
    }

    @Test
    fun `initial ui state has NOMINATIVE as current case`() {
        val state = viewModel.uiState.value
        assertEquals(CaseEnum.NOMINATIVE, state.currentCase)
        assertEquals("fată", state.noun.baseWord)
    }

    @Test
    fun `onCaseSliderChanged updates case correctly`() {
        viewModel.onCaseSliderChanged(0.0f)
        assertEquals(CaseEnum.NOMINATIVE, viewModel.uiState.value.currentCase)

        viewModel.onCaseSliderChanged(1.0f)
        assertEquals(CaseEnum.GENITIVE, viewModel.uiState.value.currentCase)

        viewModel.onCaseSliderChanged(2.0f)
        assertEquals(CaseEnum.VOCATIVE, viewModel.uiState.value.currentCase)
    }

    @Test
    fun `onCaseSliderChanged coerces out of bounds values`() {
        viewModel.onCaseSliderChanged(-5.0f)
        assertEquals(CaseEnum.NOMINATIVE, viewModel.uiState.value.currentCase)

        viewModel.onCaseSliderChanged(10.0f)
        assertEquals(CaseEnum.VOCATIVE, viewModel.uiState.value.currentCase)
    }

    @Test
    fun `getSliderPositionForCase returns correct index`() {
        assertEquals(0.0f, viewModel.getSliderPositionForCase(CaseEnum.NOMINATIVE), 0.001f)
        assertEquals(1.0f, viewModel.getSliderPositionForCase(CaseEnum.GENITIVE), 0.001f)
        assertEquals(2.0f, viewModel.getSliderPositionForCase(CaseEnum.VOCATIVE), 0.001f)
    }
}
