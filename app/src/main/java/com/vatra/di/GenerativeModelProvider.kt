package com.vatra.di

import com.google.ai.client.generativeai.GenerativeModel
import com.vatra.BuildConfig

object GenerativeModelProvider {

    fun getGenerativeModel(): GenerativeModel {
        return GenerativeModel(
            modelName = "gemini-pro",
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }
}
