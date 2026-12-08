package com.vatra.ui

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Gender(val color: Color) {
    MASCULINE(Color.Blue),
    FEMININE(Color.Red),
    NEUTER(Color.Magenta)
}

data class NounInfo(val word: String, val gender: Gender)

data class AnnotatedSentence(val originalText: String, val nouns: List<NounInfo>)

class NeuterNavigatorViewModel : ViewModel() {

    private val sentences = listOf(
        AnnotatedSentence(
            "Un băiat a văzut un tramvai. O fată a citit o carte. Un scaun este un obiect.",
            listOf(
                NounInfo("băiat", Gender.MASCULINE),
                NounInfo("tramvai", Gender.NEUTER),
                NounInfo("fată", Gender.FEMININE),
                NounInfo("carte", Gender.FEMININE),
                NounInfo("scaun", Gender.NEUTER),
                NounInfo("obiect", Gender.NEUTER)
            )
        ),
        AnnotatedSentence(
            "Un prieten mi-a dat un sfat bun.",
            listOf(
                NounInfo("prieten", Gender.MASCULINE),
                NounInfo("sfat", Gender.NEUTER)
            )
        )
    )

    private val _currentSentence = MutableStateFlow(sentences.first())
    val currentSentence: StateFlow<AnnotatedSentence> = _currentSentence.asStateFlow()

    private var sentenceIndex = 0

    fun nextSentence() {
        sentenceIndex = (sentenceIndex + 1) % sentences.size
        _currentSentence.value = sentences[sentenceIndex]
    }
}
