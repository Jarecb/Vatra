package com.vatra.net

import kotlinx.coroutines.delay

class GrammarSentinelService {

    suspend fun checkGrammar(sentence: String): String {
        // Simulate a network call
        delay(2000)

        // Mock response for demonstration purposes
        return if (sentence.contains("pe care")) {
            "Correct!"
        } else {
            "Possible error: You might be missing \"pe care\"."
        }
    }
}
