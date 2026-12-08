package com.vatra.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CratimaChallenge(val squished: String, val correct: String)

class CratimaLabViewModel : ViewModel() {

    private val challenges = listOf(
        CratimaChallenge("Mamdus la piata.", "M-am dus la piață."),
        CratimaChallenge("Ceas vazut acolo?", "Ce-ai văzut acolo?"),
        CratimaChallenge("Nare niciun ban.", "N-are niciun ban."),
        CratimaChallenge("Lam vazut ieri.", "L-am văzut ieri."),
        CratimaChallenge("Sal suni maine.", "Să-l suni mâine.")
    )

    private val _currentChallenge = MutableStateFlow(challenges.first())
    val currentChallenge: StateFlow<CratimaChallenge> = _currentChallenge.asStateFlow()

    private var challengeIndex = 0

    fun nextChallenge() {
        challengeIndex = (challengeIndex + 1) % challenges.size
        _currentChallenge.value = challenges[challengeIndex]
    }
}
