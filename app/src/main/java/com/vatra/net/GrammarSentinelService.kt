package com.vatra.net

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GrammarSentinelService(private val generativeModel: GenerativeModel) {

    companion object {
        private const val TAG = "GrammarSentinelService"
    }

    suspend fun checkSentence(sentence: String): String? = withContext(Dispatchers.IO) {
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

            val response = generativeModel.generateContent(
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

    // Placeholder for other potential grammar checking functionalities
    fun checkCratima(text: String): String {
        // TODO: Implement Cratima checker logic
        return "Cratima check not implemented yet."
    }
}
