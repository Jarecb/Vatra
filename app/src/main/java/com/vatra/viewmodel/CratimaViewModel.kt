package com.vatra.viewmodel

import android.app.Application
import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vatra.data.cratima.Sentence
import com.vatra.data.cratima.Token
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CratimaViewModel(private val application: Application) : ViewModel() {

    private val _sentence = MutableStateFlow<Sentence?>(null)
    val sentence: StateFlow<Sentence?> = _sentence.asStateFlow()

    private val vibratorManager by lazy {
        application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
    }

    init {
        // Load a sample sentence for demonstration
        setSentence(
            Sentence(
                tokens = listOf(
                    Token.Word("n"),
                    Token.Hyphen(),
                    Token.Word("am"),
                    Token.Word(" "),
                    Token.Word("văzut")
                )
            )
        )
    }

    fun setSentence(sentence: Sentence) {
        viewModelScope.launch {
            _sentence.value = sentence
        }
    }

    fun onHyphenClicked(hyphenIndex: Int) {
        val currentSentence = _sentence.value ?: return
        val clickedToken = currentSentence.tokens.getOrNull(hyphenIndex) as? Token.Hyphen ?: return

        // For this example, we'll assume the first hyphen is the correct one.
        val isCorrect = hyphenIndex == 1

        val newTokens = currentSentence.tokens.toMutableList()
        newTokens[hyphenIndex] = clickedToken.copy(isCorrect = isCorrect)
        _sentence.value = currentSentence.copy(tokens = newTokens)

        triggerHapticFeedback(isCorrect)
    }

    private fun triggerHapticFeedback(isCorrect: Boolean) {
        val effect = if (isCorrect) {
            VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
        } else {
            VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        vibratorManager.defaultVibrator.vibrate(effect)
    }

    companion object {
        fun getFactory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CratimaViewModel(application) as T
                }
            }
        }
    }
}
