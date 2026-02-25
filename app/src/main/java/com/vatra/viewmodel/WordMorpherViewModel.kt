package com.vatra.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vatra.data.CaseEnum
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.repository.NounRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WordMorpherViewModel(private val repository: NounRepository) : ViewModel() {

    private val _noun = MutableStateFlow<Noun?>(null)
    val noun: StateFlow<Noun?> = _noun.asStateFlow()

    private val _case = MutableStateFlow(CaseEnum.NOMINATIVE)
    val case: StateFlow<CaseEnum> = _case.asStateFlow()

    private val _number = MutableStateFlow(NumberEnum.SINGULAR)
    val number: StateFlow<NumberEnum> = _number.asStateFlow()

    val transformedText: StateFlow<AnnotatedString> = combine(noun, case, number) { noun, case, number ->
        buildAnnotatedString {
            if (noun != null) {
                val initialForm = noun.forms[CaseEnum.NOMINATIVE]?.get(NumberEnum.SINGULAR) ?: ""
                val transformedForm = noun.forms[case]?.get(number) ?: ""

                append(initialForm)

                if (initialForm != transformedForm) {
                    append(" → ")
                    withStyle(style = SpanStyle(color = Color(0xFFFFD700))) {
                        append(transformedForm)
                    }
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = buildAnnotatedString { }
    )

    init {
        // Load the first noun from the database
        setNoun(1)
    }

    fun setNoun(id: Long) {
        viewModelScope.launch {
            _noun.value = repository.getNoun(id).first()
        }
    }

    fun setCase(case: CaseEnum) {
        viewModelScope.launch {
            _case.value = case
        }
    }

    fun setNumber(number: NumberEnum) {
        viewModelScope.launch {
            _number.value = number
        }
    }

    companion object {
        fun getFactory(repository: NounRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WordMorpherViewModel(repository) as T
                }
            }
        }
    }
}
