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

#### Deploying to a Physical Android Device

To test and run **Vatra** on a physical smartphone:

1. **Enable Developer Mode & USB Debugging on your phone**:
   * Open **Settings** > **About Phone**.
   * Tap **Build Number** 7 times until you see *"You are now a developer!"*.
   * Go to **Settings** > **System** > **Developer options**.
   * Toggle on **USB Debugging** (and optionally **Wireless debugging**).

2. **Connect Your Device**:
   * Connect your phone to your computer via USB.
   * On your phone, tap **Allow** when prompted with *"Allow USB debugging?"*.

3. **Select Device & Run in Android Studio**:
   * In Android Studio, locate the target device dropdown menu in the top toolbar.
   * Select your connected physical device.
   * Click the green **Run** button (`▶`) or press `Shift + F10`.

4. **Command Line Deployment (Optional)**:
   * You can also install the debug APK directly via Gradle:
     ```bash
     ./gradlew installDebug
     ```

#### Deploying the Release (Full) Version

To build and deploy the production-ready **Release** version of **Vatra** to your physical phone:

1. **Configure Signing (Keystore)**:
   * A release build requires a cryptographic signing key. In Android Studio, go to **Build > Generate Signed Bundle / APK...**.
   * Select **APK** and click **Next**.
   * If you don't have a keystore yet, click **Create new...**, fill out the required information (keystore path, password, key alias, validity), and save it securely.
   * Enter your keystore credentials, select **release** as the build variant, and check the signature versions (V1 and V2).

2. **Build and Locate the Release APK**:
   * Click **Finish** to build the signed release APK.
   * Once built, Android Studio will output the signed APK at `app/build/outputs/apk/release/app-release.apk`.

3. **Install on Your Phone**:
   * **Via ADB (Command Line)**:
     ```bash
     adb install app/build/outputs/apk/release/app-release.apk
     ```
   * **Via File Transfer**: Transfer the APK file to your phone's storage, open it using a file manager app, and follow the installation prompts (you may need to allow installation from unknown sources for your file manager or browser).

4. **Gradle Command Line Build**:
   * If you have configured `signingConfigs` in `app/build.gradle.kts`, you can build and install the release version directly via Gradle:
     ```bash
     ./gradlew assembleRelease
     ./gradlew installRelease
     ```

---

## 📄 License
This project is developed for educational and personal language-learning purposes.
