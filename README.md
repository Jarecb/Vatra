# Vatra — Romanian Language & Grammar Learning App

**Vatra** is a modern, feature-rich Android application designed to help learners master the Romanian language, with a special emphasis on challenging grammatical concepts, noun/verb paradigms, word morphology, pronunciation, and intelligent error detection.

---

## 🌟 Key Features

### 1. **Interactive Learning Modules**
* **Courses & Lessons**: Structured vocabulary and grammar lessons stored locally and loaded dynamically.
* **Quiz Mode**: Interactive quizzes to test and reinforce knowledge retention with immediate feedback.
* **Dictionary**: Comprehensive Romanian word lookup with detailed morphological data.

### 2. **Advanced Grammatical Labs**
* **Case Master**: Focused practice on Romanian noun cases (Nominative, Genitive, Dative, Accusative, and Vocative).
* **Neuter Navigator**: Dedicated tools and exercises for navigating neuter gender nouns and their unique pluralization rules.
* **Cratima Lab**: Exercises and rules for mastering *cratima* (elision and hyphenation in Romanian).
* **Word Morpher**: Interactive word transformation and inflection exploration.

### 3. **AI-Powered Grammar Sentinel**
* Powered by the **Google Generative AI (Gemini API)** (`gemini-pro`).
* Analyzes user-generated Romanian sentences, detects grammatical nuances (such as case confusion between Accusative and Dative), and provides clear, friendly explanations of errors.

### 4. **Pronunciation & Listening Practice**
* **Listen & Echo**: Audio listening and echo exercises to improve listening comprehension and spoken accent.
* **Speech Recognition**: Integrated speech-to-text capabilities allowing users to practice spoken Romanian with real-time feedback and waveform visualization.

### 5. **Spaced Repetition System (SRS)**
* Built-in SRS algorithm optimizing vocabulary review intervals based on user performance.

### 6. **Android Home Screen Widgets**
* **Word of the Day**: Quick daily vocabulary widgets.
* **Daily Progress**: At-a-glance learning widgets updated via WorkManager.

---

## 🛠️ Tech Stack & Architecture

* **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with [Material 3](https://m3.material.io/) design system.
* **Architecture**: MVVM (Model-View-ViewModel) with unidirectional data flow (UDF) using Kotlin Coroutines and `StateFlow`.
* **Local Persistence**: [Room Database](https://developer.android.com/training/data-storage/room) with TypeConverters and local JSON content loading (`ContentLoader`).
* **AI Integration**: Google Generative AI SDK (`com.google.ai.client.generativeai:generativeai`).
* **Background Processing**: Android WorkManager for periodic widget updates.
* **Navigation**: Compose Navigation.

---

## 📂 Project Structure

```text
com.vatra/
│
├── composables/         # Reusable Jetpack Compose UI components & screens
├── content/             # JSON asset content loaders (lessons, nouns, verbs)
├── data/                # Room entities, DAOs, Database, and TypeConverters
│   └── repository/      # Repositories abstracting data sources
├── di/                  # Dependency providers (e.g., GenerativeModelProvider)
├── navigation/          # Compose NavGraph and route definitions
├── net/                 # Network services (Gemini GrammarSentinelService)
├── srs/                 # Spaced Repetition System scheduling algorithm
├── ui/                  # Feature screens and associated ViewModels (CaseMaster, CratimaLab, etc.)
├── viewmodel/           # App-wide and feature-specific ViewModels
└── widget/              # App widget providers and WorkManager workers
```

---

## 🚀 Getting Started

### Prerequisites
* **Android Studio** (Hedgehog / Iguana / Jellyfish or newer)
* **JDK 17** or higher
* Android SDK (compile SDK 34+)

### Configuration (API Key Setup)
The **GrammarSentinel** feature requires a Google Gemini API key.

1. Obtain an API key from [Google AI Studio](https://aistudio.google.com/).
2. Open or create the `local.properties` file in the root directory of your project.
3. Add your API key:
   ```properties
   GEMINI_API_KEY=your_actual_api_key_here
   ```
4. The build system automatically exposes this key to `BuildConfig` via `buildConfig = true`.

### Building & Running
1. Clone the repository or open the project folder in Android Studio.
2. Sync the project with Gradle files (`File > Sync Project with Gradle Files`).
3. Run the app on an Android emulator or physical device (`Shift + F10` or click **Run**).

---

## 📄 License
This project is developed for educational and personal language-learning purposes.
