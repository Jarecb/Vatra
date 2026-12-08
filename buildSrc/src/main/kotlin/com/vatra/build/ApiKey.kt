package com.vatra.build

import java.util.Properties
import org.gradle.api.Project

fun getApiKey(rootProject: Project): String {
    val properties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        properties.load(localPropertiesFile.inputStream())
    }
    return properties.getProperty("GEMINI_API_KEY", "")
}
