# AI Integration Setup Guide

This guide will walk you through the process of integrating the Gemini API to power the "Grammar Sentinel" feature in Vatra.

## 1. Obtain an API Key

First, you'll need to obtain an API key from Google AI Studio:

1.  Go to [Google AI Studio](https://aistudio.google.com/).
2.  Sign in with your Google account.
3.  Click on **"Get API key"** to generate a new key.
4.  Copy the key and keep it somewhere safe. You'll need it in the next step.

## 2. Add the API Key to Your Project

To keep your API key secure, it's best to store it in your `local.properties` file. This file is not checked into version control, so it won't be exposed publicly.

1.  Open the `local.properties` file in the root of your project.
2.  Add the following line, replacing `YOUR_API_KEY` with the key you obtained in the previous step:

```
GEMINI_API_KEY=YOUR_API_KEY
```

## 3. Update the Build Files

Next, you need to add the necessary dependencies to your project.

### a. Add the Kotlin Serialization Plugin

Open your `app/build.gradle.kts` file and add the following plugin to the `plugins` block:

```kotlin
plugins {
    // ...
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.0"
}
```

### b. Add the Dependencies

In the same `app/build.gradle.kts` file, add the following dependencies to the `dependencies` block:

```kotlin
dependencies {
    // ...
    implementation("com.google.ai.client.generativeai:generativeai:0.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}
```

### c. Sync Your Project

After adding the dependencies, click **"Sync Now"** in the notification bar that appears at the top of the editor.

## 4. Implement the Grammar Sentinel Service

Now, you'll replace the placeholder `GrammarSentinelService` with the real implementation that calls the Gemini API.

1.  Open the `app/src/main/java/com/vatra/net/GrammarSentinelService.kt` file.
2.  Replace the entire contents of the file with the following code:

```kotlin
package com.vatra.net

import com.google.ai.client.generativeai.GenerativeModel
import com.vatra.BuildConfig

class GrammarSentinelService {

    suspend fun checkGrammar(sentence: String): String {
        val generativeModel = GenerativeModel(
            modelName = "gemini-pro",
            apiKey = BuildConfig.GEMINI_API_KEY
        )

        val prompt = "Identify if the user used the Accusative instead of the Dative case in this Romanian sentence. Explain the error simply: $sentence"

        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Error: Could not get a response from the AI."
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
```

## 5. Expose the API Key to the Build

You need to expose the API key to the `BuildConfig` file so that it can be accessed by the `GrammarSentinelService`. 

1.  Open your `app/build.gradle.kts` file.
2.  Add the following to the `android` block:

```kotlin
android {
    // ...
    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // ...
        buildConfigField("String", "GEMINI_API_KEY", "\"${getApiKey()}\"")
    }
}

fun getApiKey(): String {
    val properties = java.util.Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        properties.load(java.io.FileInputStream(localPropertiesFile))
    }
    return properties.getProperty("GEMINI_API_KEY", "")
}
```

## 6. Run the App

That's it! You can now run the app and test the "Grammar Sentinel" feature. When you enter a sentence and click "Check Grammar," the app will now send a request to the Gemini API and display the response.
