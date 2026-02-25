package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vatra.data.CaseEnum
import com.vatra.data.Gender
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NeuterNavigatorViewModel : ViewModel() {

    private val _noun = MutableStateFlow(
        Noun(
            id = 1,
            forms = mapOf(
                CaseEnum.NOMINATIVE to mapOf(
                    NumberEnum.SINGULAR to "carte",
                    NumberEnum.PLURAL to "cărți"
                )
            ),
            gender = Gender.FEMININE,
            exampleSentences = emptyList()
        )
    )
    val noun: StateFlow<Noun> = _noun.asStateFlow()

    fun changeGender() {
        viewModelScope.launch {
            val currentGender = _noun.value.gender
            val nextGender = when (currentGender) {
                Gender.FEMININE -> Gender.MASCULINE
                Gender.MASCULINE -> Gender.NEUTER
                Gender.NEUTER -> Gender.FEMININE
            }
            _noun.value = _noun.value.copy(gender = nextGender)
        }
    }
}
