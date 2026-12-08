package com.vatra.ui

import androidx.lifecycle.ViewModel
import com.vatra.data.CaseEnum
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CaseMasterUiState(
    val sentenceStart: String = "Aceasta este o ",
    val sentenceEnd: String = ".",
    val noun: NounVariations = NounVariations(
        baseWord = "fată",
        variations = mapOf(
            CaseEnum.NOMINATIVE to "fată",
//            CaseEnum.ACCUSATIVE to "fată",
//            CaseEnum.GENITIVE to "fetei",
//            CaseEnum.DATIVE to "fetei",
//            CaseEnum.VOCATIVE to "o, fată!"
        )
    ),
    val currentCase: CaseEnum = CaseEnum.NOMINATIVE
)

data class NounVariations(
    val baseWord: String,
    val variations: Map<CaseEnum, String>
)

class CaseMasterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CaseMasterUiState())
    val uiState: StateFlow<CaseMasterUiState> = _uiState.asStateFlow()

    private val caseOrder = listOf(CaseEnum.NOMINATIVE, CaseEnum.GENITIVE, CaseEnum.VOCATIVE)

    fun onCaseSliderChanged(sliderValue: Float) {
        val caseIndex = sliderValue.toInt().coerceIn(0, caseOrder.size - 1)
        val newCase = caseOrder[caseIndex]
        _uiState.update { it.copy(currentCase = newCase) }
    }

    fun getSliderPositionForCase(case: CaseEnum): Float {
        return caseOrder.indexOf(case).toFloat()
    }
}
