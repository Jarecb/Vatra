package com.vatra.net

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

open class GrammarSentinelService(private val generativeModel: GenerativeModel? = null) {

    companion object {
        private const val TAG = "GrammarSentinelService"
    }

    open suspend fun checkSentence(sentence: String): String? = withContext(Dispatchers.IO) {
        val model = generativeModel ?: return@withContext "Error: Generative model unavailable."
        try {
            val prompt = """
                Analyze the following Romanian sentence and identify any errors related to noun cases (Dative vs. Accusative).
                If there are errors, provide a corrected sentence and explain the grammatical reasoning.
                If the sentence is grammatically correct, respond with "Correct".

                Sentence: "$sentence"

                Provide the output in the following format:
                Corrected Sentence: [corrected sentence or original if correct]
                Explanation: [explanation of the error and correction, or "N/A" if correct]
            """.trimIndent()

            val response = model.generateContent(
                content {
                    text(prompt)
                }
            )

            val rawResult = response.text
            Log.d(TAG, "Gemini API response: $rawResult")

            // Parse the response to extract corrected sentence and explanation
            val correctedSentence = rawResult?.substringAfter("Corrected Sentence: ")?.substringBefore("\n")?.trim()
            val explanation = rawResult?.substringAfter("Explanation: ")?.trim()

            if (correctedSentence == "Correct") {
                "Correct"
            } else {
                val finalExplanation = explanation ?: "Could not analyze."
                "Incorrect: ${correctedSentence ?: sentence}\nExplanation: $finalExplanation"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error communicating with Gemini API", e)
            "Error: Could not analyze sentence due to an API error."
        }
    }

    open suspend fun checkCratima(text: String): String? = withContext(Dispatchers.IO) {
        val model = generativeModel ?: return@withContext "Error: Generative model unavailable."
        try {
            val prompt = """
                Analyze the following Romanian sentence or text for correct usage of the cratima (hyphen / elision, e.g., m-am, n-are, s-a, c-am, etc.).
                Identify any errors in hyphenation, missing cratima, or incorrect cratima usage.
                If there are errors, provide corrected text and explain the cratima rules applied.
                If the text is grammatically correct regarding cratima, respond with "Correct".

                Text: "$text"

                Provide the output in the following format:
                Corrected Text: [corrected text or original if correct]
                Explanation: [explanation of cratima usage and correction, or "N/A" if correct]
            """.trimIndent()

            val response = model.generateContent(
                content {
                    text(prompt)
                }
            )

            val rawResult = response.text
            Log.d(TAG, "Gemini API response (Cratima): $rawResult")

            val correctedText = rawResult?.substringAfter("Corrected Text: ")?.substringBefore("\n")?.trim()
            val explanation = rawResult?.substringAfter("Explanation: ")?.trim()

            if (correctedText == "Correct") {
                "Correct"
            } else {
                val finalExplanation = explanation ?: "Could not analyze cratima."
                "Incorrect: ${correctedText ?: text}\nExplanation: $finalExplanation"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error communicating with Gemini API for Cratima", e)
            "Error: Could not analyze cratima due to an API error."
        }
    }
}
