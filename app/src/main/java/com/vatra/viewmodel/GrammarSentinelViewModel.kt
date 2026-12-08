package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vatra.net.GrammarSentinelService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GrammarSentinelViewModel(private val grammarService: GrammarSentinelService) : ViewModel() {

    private val _correction = MutableStateFlow("")
    val correction: StateFlow<String> = _correction.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun checkGrammar(sentence: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _correction.value = ""
            try {
                val result = grammarService.checkSentence(sentence)
                _correction.value = result ?: ""
            } catch (e: Exception) {
                _correction.value = "Error: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun checkCratima(text: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _correction.value = ""
            try {
                val result = grammarService.checkCratima(text)
                _correction.value = result ?: ""
            } catch (e: Exception) {
                _correction.value = "Error: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    companion object {
        fun getFactory(grammarService: GrammarSentinelService): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GrammarSentinelViewModel(grammarService) as T
                }
            }
        }
    }
}
