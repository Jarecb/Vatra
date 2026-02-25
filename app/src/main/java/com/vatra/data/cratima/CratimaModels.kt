package com.vatra.data.cratima

sealed class Token {
    data class Word(val text: String) : Token()
    data class Hyphen(val isCorrect: Boolean? = null) : Token()
}

data class Sentence(val tokens: List<Token>)
