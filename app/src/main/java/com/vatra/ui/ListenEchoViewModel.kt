package com.vatra.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PronunciationChallenge(val phrase: String)

class ListenEchoViewModel : ViewModel() {

    private val challenges = listOf(
        PronunciationChallenge("Buna ziua"),
        PronunciationChallenge("Ce mai faci?"),
        PronunciationChallenge("Mulțumesc"),
        PronunciationChallenge("La revedere"),
        PronunciationChallenge("Noroc")
    )

    private val _currentChallenge = MutableStateFlow(challenges.first())
    val currentChallenge: StateFlow<PronunciationChallenge> = _currentChallenge.asStateFlow()

    private var challengeIndex = 0

    fun nextChallenge() {
        challengeIndex = (challengeIndex + 1) % challenges.size
        _currentChallenge.value = challenges[challengeIndex]
    }
}
