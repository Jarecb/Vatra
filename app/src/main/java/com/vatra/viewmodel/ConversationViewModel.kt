package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vatra.net.GrammarSentinelService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Message(val text: String, val isFromUser: Boolean)

class ConversationViewModel(private val grammarService: GrammarSentinelService) : ViewModel() {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    fun sendMessage(text: String) {
        // Add user message to the list
        _messages.value = _messages.value + Message(text, true)

        viewModelScope.launch {
            // Get AI response
            val aiResponse = grammarService.checkSentence(text)
            _messages.value = _messages.value + Message(aiResponse ?: "", false)
        }
    }

    companion object {
        fun getFactory(grammarService: GrammarSentinelService): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ConversationViewModel(grammarService) as T
                }
            }
        }
    }
}
