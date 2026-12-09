# Vatra — Project Review & Next Improvements (`next.md`)

This document captures concrete improvements across **Code & Architecture**, **GUI & UX**, and **Learning Elements** based on a review of the current Vatra codebase.

---

## 1. Code & Architecture Improvements

### 1.1 Wire Unconnected Screens & Resolve Duplicate Implementations
Several screens exist in `com.vatra.ui` and `com.vatra.composables` but are never registered in `NavGraph.kt` or reachable from `HomeScreen`:
* **Unreachable screens:** `CaseMasterScreen`, `CratimaLabScreen`, `ListenEchoScreen`, `CulturalModulesScreen`, `CulturalModuleDetailScreen`, `WordMorpherScreen`, and both `NeuterNavigatorScreen` variants (`com.vatra.ui.NeuterNavigatorScreen` and `com.vatra.composables.NeuterNavigatorScreen`) are absent from `NavGraph.kt`.
* **Duplicate implementations:**
  * `com.vatra.ui.NeuterNavigatorScreen` / `NeuterNavigatorViewModel` vs. `com.vatra.composables.NeuterNavigatorScreen` / `com.vatra.viewmodel.NeuterNavigatorViewModel`.
  * `com.vatra.ui.CratimaLabScreen` / `CratimaLabViewModel` vs. `com.vatra.composables.CratimaScreen` / `com.vatra.viewmodel.CratimaViewModel`.
  * **Action:** Consolidate each duplicate into a single canonical screen + ViewModel and register all active features in `NavGraph.kt` and `HomeScreen.kt`.

### 1.2 Fix Critical Bugs in Existing Features
* **`DictionaryScreen.kt` broken input field:** `OutlinedTextField(value = "", onValueChange = { viewModel.onSearchQueryChange(it) })` hardcodes `value = ""`, so typed text never appears in the search box. Expose `searchQuery` as a `StateFlow<String>` from `DictionaryViewModel` and bind it to `value`.
* **`QuizViewModel` & `QuizScreen` bugs:**
  * **Verb quiz ignores user input feedback & skips end-of-quiz state:** `QuizScreen` renders a `Next` button only when `selectedOption != null` (noun path), while the verb path calls `viewModel.answerQuestion()` directly without showing right/wrong feedback or navigating to a results summary when the last question is answered.
  * **Verb `WordProgress` foreign key collision:** `WordProgress` has a `ForeignKey` referencing `Noun(id)` on `nounId`, yet `QuizViewModel.answerQuestion()` inserts `Verb.id` into `nounId` when `lessonType == LessonType.VERB`. This will fail with a SQLite `FOREIGN KEY constraint failed` error or collide with Noun IDs. Separate progress tracking by word type (`wordType: LessonType` + `wordId`, or separate tables `noun_progress` / `verb_progress`).
  * **Hardcoded quiz prompts:** Nouns always ask for `GENITIVE` singular and verbs always ask for `presentIndicative.values.first().values.first()`. Parameterize questions across cases, numbers, and persons.
  * **Map iteration order fragility:** Expressions like `noun.forms.values.first().values.first()` and `presentIndicative.values.first().values.first()` rely on map iteration order instead of explicitly requesting `forms[CaseEnum.NOMINATIVE]?.get(NumberEnum.SINGULAR)` or `presentIndicative[Person.FIRST]?.get(NumberEnum.SINGULAR)`.
* **Navigation & URL encoding issues:**
  * `LessonScreen` navigates to `"${NavGraph.QUIZ_SCREEN}/..."` instead of `"quiz/${lessonData.lessonType}/$wordIdsJson"`—because `NavGraph.QUIZ_SCREEN` is the template `"quiz/{lessonType}/{wordIds}"`, navigating with it literally breaks route resolution.
  * `LessonScreen` passes `?sentence=$sentence` without `Uri.encode(sentence)` (sentences containing `?`, `&`, `#`, or `%` can corrupt route arguments).
  * `DailyWidgetProvider` sets `"destination"` to `"quiz/$nounIdsJson"`, missing the `{lessonType}` segment expected by `NavGraph.QUIZ_SCREEN` (`"quiz/{lessonType}/{wordIds}"`).
* **AI Conversation & `GrammarSentinelService` issues:**
  * `ConversationViewModel.sendMessage` calls `grammarService.checkSentence(text)` (which returns a strict grammar correction template) instead of a multi-turn conversational chat prompt/session using Gemini `startChat(...)`. Also, `ConversationScreen` does not clear the input field after pressing **Send** and ignores empty/blank submissions.
  * `GenerativeModelProvider` uses `"gemini-pro"`, which is deprecated/retired on newer Gemini API endpoints. Update to a current supported model (e.g., `gemini-2.5-flash` or configurable via BuildConfig/settings) and upgrade or migrate off the legacy `com.google.ai.client.generativeai:generativeai` (`0.9.0`) SDK if needed.
  * Guard against missing `BuildConfig.GEMINI_API_KEY` (`"null"` string when `GEMINI_API_KEY` is absent from `../local.properties`—note `localProperties.getProperty("GEMINI_API_KEY")` evaluates to `"null"` in `build.gradle.kts`).

### 1.3 Widgets (`WordOfTheDayWidget` & `DailyWidgetProvider`)
* **`WordOfTheDayWidget` uses `androidx.compose.material3.Text` and Compose `Modifier` instead of Glance composables:** In a `GlanceAppWidget`, `provideContent` must use `androidx.glance.text.Text`, `androidx.glance.layout.Column`, `androidx.glance.GlanceModifier`, etc.—standard `androidx.compose.material3` components will fail at runtime inside `RemoteViews` composition.
* **`WordOfTheDayWidgetReceiver` & `WidgetUpdateWorker` have unfinished TODOs:** `WidgetUpdateWorker.doWork()` queries `dueForReview` and discards it without updating `DailyWidgetProvider` or `WordOfTheDayWidget`. Schedule periodic `WorkManager` updates and call `AppWidgetManager.updateAppWidget` / `WordOfTheDayWidget.updateAll(context)`.

### 1.4 Dependency Injection, Database & Platform Modernization
* **Manual DI boilerplate in Composables:** Screens instantiate `AppDatabase`, repositories, `SrsAlgorithm`, `GenerativeModel`, and `ViewModelProvider.Factory` inline on every recomposition path. Introduce **Hilt** (or a clean manual `AppContainer` on `Application`) to provide singletons and `hiltViewModel()`.
* **Database migrations & JSON efficiency:**
  * Replace `.fallbackToDestructiveMigration()` in `AppDatabase` with explicit `Migration` classes before any user data (SRS progress) is shipped.
  * Avoid creating a new `Gson()` instance inside every `Converters` method call; reuse a single `Gson` instance (or use `kotlinx.serialization`, which is already in `libs.versions.toml`).
  * `ContentLoader.loadInitialContent()` uses a fire-and-forget `CoroutineScope(Dispatchers.IO)` and calls `dao.insert` one item at a time. Use `insertAll` batch inserts inside a Room transaction and track seeding completion/versioning so new assets can be added on app updates without wiping progress.
* **Deprecated APIs & unused dependencies:**
  * Replace deprecated `Vibrator` (`@Suppress("DEPRECATION")`) in `CratimaLabScreen` and align `minSdk` (`33`) usage cleanly with `VibratorManager` / `HapticFeedback` (`LocalHapticFeedback`).
  * Remove unused `accompanist-navigation-animation` (Compose Navigation `2.9.7` already has built-in animated transitions, as used in `NavGraph.kt`).
  * `SpeechRecognitionViewModel` checks `SpeechRecognizer.isRecognitionAvailable` and starts listening, but doesn't expose error codes (`onError(error: Int)`) or partial results (`onPartialResults`) to the UI.
* **Testing:**
  * Add Robolectric / Compose UI tests (`createComposeRule`) for critical flows (`QuizScreen`, `DictionaryScreen`, `LessonScreen`, `GrammarSentinelScreen`).
  * Add unit tests for `ConversationViewModel`, `CratimaViewModel`, `SpeechRecognitionViewModel`, and `ContentLoader`.

---

## 2. GUI & UX Improvements

### 2.1 Navigation & Information Architecture
* **Unified Home Dashboard / Bottom Navigation or Categorized Grid:** Group features clearly on `HomeScreen` (e.g., *Core Learning*: Courses & SRS Review, Dictionary; *Grammar Labs*: Case Master, Neuter Navigator, Word Morpher, Cratimă Lab; *AI & Speech*: Grammar Sentinel, Conversation, Pronunciation / Listen & Echo; *Culture*: Cultural Modules) so all implemented screens are discoverable.
* **Consistent `Scaffold` + `VatraAppBar`:** Add `Scaffold` and `VatraAppBar` to `HomeScreen`, `CourseScreen`, `CaseMasterScreen`, `CratimaLabScreen`, `ListenEchoScreen`, `NeuterNavigatorScreen`, `WordMorpherScreen`, `CulturalModulesScreen`, and `CulturalModuleDetailScreen` for consistent back navigation and edge-to-edge system bar insets (`paddingValues`).
* **Edge-to-Edge & Safe Insets:** Enable `enableEdgeToEdge()` in `MainActivity` and ensure scrollable lists and bottom input bars (`ConversationScreen`, `QuizScreen`) handle `imePadding()` and `navigationBarsPadding()`.

### 2.2 Visual Polish, Material 3 & Accessibility
* **Avoid hardcoded `Color.Green` / `Color.Red` / `Color.Blue`:** Screens like `QuizScreen`, `CratimaScreen`, `CratimaLabScreen`, `NeuterNavigatorViewModel`, and `WaveformCanvas` use raw primary colors (`Color.Green`, `Color.Red`, `Color(0xFFFFD700)`), which have poor contrast in light/dark themes and fail accessibility contrast checks. Replace them with semantic `MaterialTheme.colorScheme` tokens or a dedicated `VatraSemanticColors` (`CompositionLocal`) palette with verified light/dark contrast.
* **Color-blind friendliness in `NeuterNavigatorScreen`:** Do not rely solely on color to communicate grammatical gender (`MASCULINE`, `FEMININE`, `NEUTER`). Pair colors with subtle badges, underlines, or tooltips (`[M]`, `[F]`, `[N]`) and a visible legend.
* **Real Lesson Progress on `CourseScreen`:** `LinearProgressIndicator(progress = { 0.5f })` is currently hardcoded to `0.5f`. Compute real progress from `WordProgress` (e.g., mastered/reviewed words divided by `lesson.wordIds.size`).
* **Empty, Loading, & Error States:**
  * `DictionaryScreen`: show an empty-search prompt (e.g., *"Search Romanian nouns or verbs..."*) and a *"No results found"* state rather than a blank screen, plus expandable cards showing all inflected forms and example sentences.
  * `QuizScreen`: show a completion summary card (accuracy %, XP/streak, words scheduled for next review, *Retry Mistakes* / *Done* buttons) instead of getting stuck on the final question.
  * `GrammarSentinelScreen` & `ConversationScreen`: render structured feedback cards (Corrected Sentence, Rule Explanation, Highlighted Diff) instead of raw concatenated strings, and show chat bubbles aligned left/right for AI vs. user in `ConversationScreen`.
* **Romanian Diacritics Helper Bar:** On Android keyboards without Romanian layout enabled, typing `ă`, `â`, `î`, `ș`, `ț` is tedious. Add a compact quick-insert diacritic chip bar above text fields in `QuizScreen`, `CratimaLabScreen`, `DictionaryScreen`, `GrammarSentinelScreen`, and `ConversationScreen`.

---

## 3. Learning Elements & Pedagogical Improvements

### 3.1 Deeper Romanian Grammar Coverage
* **Complete the 5-Case & Definiteness System:**
  * `CaseEnum` currently only includes `NOMINATIVE`, `GENITIVE`, and `VOCATIVE` (missing `DATIVE` and `ACCUSATIVE` distinctions, though `words.json` already includes them!).
  * Romanian nouns attach the **definite article as a suffix** (*casă → casa*, *băiat → băiatul*, *carte → cartea*) and change stems in **Genitive/Dative** (*fată → unei fete / fetei*). Expand `Noun` to store indefinite/definite forms across singular and plural so `CaseMasterScreen` and `WordMorpherScreen` teach both case and definiteness.
  * Populate `CaseMasterViewModel` with multiple real nouns (currently `GENITIVE` and `VOCATIVE` are commented out, so moving the slider displays an empty string!).
* **Verb Conjugation Breadth:**
  * Expand `verbs.json` beyond singular `a fi` and `a avea` to include plural forms (`noi`, `voi`, `ei/ele`), verb conjugation groups (-a, -ea, -e, -i/-î), **perfect compus** (*am mers*, *ai văzut*), **conjunctiv** (*să merg*, *să fiu*), and reflexive verbs (*a se duce*, *a-și aminti*).
* **Cratimă Lab Curriculum & Explanations:**
  * Add structured categories (pronoun + auxiliary clitics like *m-am*, *mi-a*, *te-ai*; negation + verb like *n-am*, *n-are*; *să* + clitics like *să-l*, *să-ți*; prepositions/conjunctions like *într-o*, *dintr-un*).
  * After each check in `CratimaLabScreen` / `CratimaScreen`, display **why** the cratimă is needed (which vowel was elided or which clitic merged).
* **Neuter Gender Intuition:**
  * Teach the core rule visually in `NeuterNavigatorScreen`: show singular vs. plural side-by-side with determiners (*un scaun* [masculine-like] → *două scaune* [feminine-like]) so learners immediately see why neuter nouns shift agreement.

### 3.2 Smarter Spaced Repetition (SRS) & Active Recall
* **Refine `SrsAlgorithm`:**
  * Currently `interval = (progress.correctAnswers * newEaseFactor).roundToLong()`, which yields `0` days on the very first correct answer (`0 * 2.6 = 0`), leaving the word immediately due again. Use standard SM-2 step intervals (e.g., 1 day → 6 days → `previousInterval * easeFactor`) and support graded recall quality (*Again / Hard / Good / Easy*).
  * Track streaks, daily review goals, and separate SRS state for **recognition** (multiple choice) vs. **production** (typed inflection / cloze).
* **Varied Quiz Question Types:**
  * Add **Cloze (fill-in-the-blank) sentences** (e.g., *"Eu îi dau cartea ____ (fată)."*), **gender/article selection** (*un / o / niște*), **listening comprehension**, and **diacritic-tolerant vs. strict grading** (e.g., accepting `fata` with a gentle *"Watch the diacritic: fată"* hint or strict mode toggle).

### 3.3 Audio, Pronunciation & Conversational Immersion
* **Text-to-Speech (TTS) Integration:** Integrate Android `TextToSpeech` with `Locale("ro", "RO")` across `LessonScreen`, `DictionaryScreen`, `WordMorpherScreen`, and `ListenEchoScreen` so learners actually **hear** Romanian phrases before echoing them (currently `ListenEchoScreen` only records speech without playing target audio).
* **Pronunciation Comparison & Feedback:** Compare `SpeechRecognizer` transcripts against the target phrase (normalized for punctuation/case) to show a similarity score and highlight mispronounced words.
* **Guided AI Roleplay Scenarios in `ConversationScreen`:**
  * Replace generic sentence checking with structured scenarios (e.g., *Ordering at a cafenea*, *Buying vegetables at a piață*, *Asking for directions in Bucharest*), beginner/intermediate CEFR difficulty levels, inline gentle corrections, and a **"Translate / Hint"** toggle.
* **Expand Cultural Modules & Content Assets:**
  * Move hardcoded lists from `CratimaLabViewModel`, `ListenEchoViewModel`, `NeuterNavigatorViewModel`, and `CulturalModulesScreen` into rich JSON assets (`cratima.json`, `pronunciation.json`, `cultural_modules.json`) with English translations, audio cues, and key vocabulary links into the Dictionary/SRS.
  * Expand `nouns.json`, `verbs.json`, and `lessons.json` from 2–3 starter entries into a progressive multi-unit curriculum (A1 → B1), including English glosses on every noun, verb, and example sentence.
