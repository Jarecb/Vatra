package com.vatra.net

import com.google.ai.client.generativeai.GenerativeModel
import com.vatra.BuildConfig

class GrammarSentinelService {

    suspend fun checkGrammar(sentence: String): String {
        val generativeModel = GenerativeModel(
            modelName = "gemini-pro",
            apiKey = BuildConfig.GEMINI_API_KEY
        )

        val prompt = "You are a Romanian grammar expert. A user wants to know if their sentence is grammatically correct. Analyze the following sentence and provide a concise, helpful explanation of any errors, focusing on the use of cases like Accusative vs. Dative. If the sentence is correct, confirm it and briefly explain why it's well-structured. The sentence is: '$sentence'"

        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Error: Could not get a response from the AI."
        } catch (e: Exception) {
            "Error: An error occurred while connecting to the AI service. Please check your network connection and API key."
        }
    }
}
