# Product Requirements Document (PRD): `LessonScreen` Redesign & Learning Loop Upgrade

## 1. Overview & Problem Statement
Based on a review of the Vatra codebase (`next.md`, `ui.md`, and `VATRA_IMPROVEMENT_PLAN.md`), the current `LessonScreen` acts primarily as a static list of vocabulary items rather than an interactive, guided learning step. While it displays nouns, verbs, example sentences, a **"Start Quiz"** button, and a **"Tell me more"** link to Grammar Sentinel, it suffers from critical navigation bugs, missing pedagogical scaffolding, and disconnected progress tracking.

### Key Gaps Identified
* **Broken Quiz Navigation:** `LessonScreen` navigates using the literal route template (`"${NavGraph.QUIZ_SCREEN}/..."`) instead of interpolating `"quiz/${lessonData.lessonType}/$wordIdsJson"`, breaking route resolution.
* **Unencoded Query Parameters:** Passing `?sentence=$sentence` to Grammar Sentinel lacks `Uri.encode(sentence)`, risking route corruption when sentences contain `?`, `&`, `#`, or `%`.
* **Passive Learning Experience:** Learners are shown raw forms without a structured *"Learn → See it → Try it → Review"* loop, clear learning objectives, or English glosses/translations.
* **Missing Audio & Phonetics:** There is no `TextToSpeech` (`ro-RO`) playback on vocabulary items or example sentences, forcing learners to read without hearing Romanian pronunciation.
* **Disconnected Progress & Inline DI:** `CourseScreen` hardcodes lesson progress to `0.5f` instead of computing real completion from `WordProgress`, and `LessonScreen` instantiates database/ViewModel dependencies inline during composition.

---

## 2. Goals & Success Metrics

| Goal | Objective | Success Metric |
| :--- | :--- | :--- |
| **Fix Critical Routing Bugs** | Eliminate navigation failures when launching Quizzes or Grammar Sentinel from a lesson. | 0% route resolution errors on `Start Quiz` and `Tell me more` actions. |
| **Establish a Guided Lesson Loop** | Transform `LessonScreen` into a structured mini-lesson (*Overview → Vocabulary & Grammar → Guided Check → Quiz*). | ≥ 80% of learners who open a lesson proceed to complete the lesson quiz. |
| **Enable Audio & Translation Scaffolding** | Add `ro-RO` audio playback and toggleable English translations/glosses for all vocabulary and examples. | ≥ 60% of lesson sessions utilize audio playback or translation toggles. |
| **Accurate Progress Tracking** | Connect lesson completion and inline checks to `WordProgress` and `CourseScreen` progress bars. | `CourseScreen` dynamically reflects actual `WordProgress` mastery (`0%–100%`). |

---

## 3. Target User Flow
1. **Lesson Entry & Objective:** The learner selects a unit on `CourseScreen` and lands on `LessonScreen`, viewing the lesson title, CEFR level, estimated time, and a concise **"What you'll learn"** summary.
2. **Guided Concept & Vocabulary Walkthrough:** The learner scrolls through categorized sections: Core Vocabulary, Grammar Rule Spotlight, and Example Sentences in Context.
3. **Interactive Comprehension ("See It & Hear It"):** The learner taps speaker icons to hear `ro-RO` pronunciation (normal and slow speeds), toggles English translations to test recall, and optionally taps **"Analyze in Grammar Sentinel"** on complex sentences.
4. **Quick Checkpoint ("Try It"):** Before launching the full quiz, an inline micro-check (e.g., matching a word to its meaning or selecting the right definite article) warms up active recall.
5. **Transition to Targeted Quiz:** The learner taps **"Start Lesson Quiz"** (or **"Review Lesson"** if already completed), launching `QuizScreen` with properly encoded route arguments.

---

## 4. Functional Requirements

### P0 — Critical Bug Fixes & Core Architecture
* **FR-1.1 Fix Quiz Navigation Route:** Replace `"${NavGraph.QUIZ_SCREEN}/..."` with `"quiz/${lessonData.lessonType}/$wordIdsJson"` so `NavGraph` resolves `{lessonType}` and `{wordIds}` cleanly.
* **FR-1.2 URL-Encode Sentence Arguments:** Wrap sentence parameters passed to `GrammarSentinelScreen` in `Uri.encode(sentence)` to safely handle punctuation and special characters.
* **FR-1.3 Refactor ViewModel & Dependency Injection:** Remove inline `AppDatabase`, repository, and `ViewModelProvider.Factory` instantiation inside `LessonScreen` composable paths; inject `LessonViewModel` cleanly (via Hilt or `AppContainer`) and expose a single immutable `LessonUiState` (`Loading`, `Ready`, `Error`) using `collectAsStateWithLifecycle()`.
* **FR-1.4 Complete Lesson Content Schema:** Ensure `Lesson`, `Noun`, and `Verb` models populated from versioned JSON assets (`lessons.json`, `nouns.json`, `verbs.json`) include English glosses, grammatical metadata (gender, definiteness, conjugation group), and validated example sentences—never rendering blank strings for missing inflections.

### P1 — Pedagogical & Interactive Learning Enhancements
* **FR-2.1 Structured Lesson Header & Goal Card:** Render `LessonScreen` inside a `Scaffold` with `VatraAppBar` (title, back navigation, completion badge) and an introductory card outlining the unit's learning goal and grammar focus.
* **FR-2.2 `ro-RO` Audio Playback (TTS):** Integrate Android `TextToSpeech` configured to `Locale("ro", "RO")` (with graceful fallback handling if Romanian voice data is unavailable) on every vocabulary item and example sentence, supporting **1.0x (Normal)** and **0.75x (Slow)** playback speeds.
* **FR-2.3 Revealable English Translations:** Hide English translations by default on example sentences (with a global *"Show/Hide Translations"* toggle and per-card tap-to-reveal) to encourage active reading comprehension before revealing answers.
* **FR-2.4 Expandable Inflection & Grammar Preview:** Allow learners to tap a vocabulary card to expand key forms (e.g., indefinite/definite singular & plural for nouns; present tense paradigms for verbs) alongside explicit text gender badges (`[M]`, `[F]`, `[N]`) so color is never the sole indicator.
* **FR-2.5 Save to Review Queue / Bookmark:** Add a bookmark/star icon on individual vocabulary items or example phrases so learners can explicitly flag tricky items into their SRS `WordProgress` queue.

### P2 — Polish, Accessibility & Gamification
* **FR-3.1 Inline Warm-Up Micro-Check:** Include 1–2 low-stakes interactive comprehension cards at the bottom of the lesson (e.g., tap-to-complete a sentence from the lesson) prior to launching the full `QuizScreen`.
* **FR-3.2 Dynamic Progress Sync:** Record lesson view/completion state and sync vocabulary mastery back to `CourseScreen` so `LinearProgressIndicator` displays real completion ratios rather than `0.5f`.
* **FR-3.3 Semantic Theming & Edge-to-Edge Insets:** Replace any hardcoded colors with `MaterialTheme.colorScheme` / `VatraSemanticColors` tokens, ensure WCAG AA contrast compliance in light/dark themes, and apply `Scaffold` `paddingValues` and `navigationBarsPadding()` for the sticky bottom **"Start Quiz"** CTA.

---

## 5. Non-Functional & Technical Requirements
* **State & Lifecycle Safety:** All async data loading and `TextToSpeech` initialization must handle cancellation and release resources cleanly in `ViewModel.onCleared()` / `DisposableEffect`.
* **Offline & Error Resilience:** If `TextToSpeech` lacks `ro-RO` language data offline, gracefully disable audio buttons with an explanatory label rather than crashing or failing silently.
* **Automated Test Coverage:**
  * Unit tests for `LessonViewModel` covering state transitions, URI encoding, progress calculation, and bookmarking.
  * Compose UI tests (`createComposeRule`) verifying card rendering, translation toggling, `Start Quiz` route dispatch, and `Tell me more` navigation.

---

## 6. Out of Scope (For This Milestone)
* Rebuilding `QuizScreen` grading mechanics or `SrsAlgorithm` SM-2 intervals (tracked separately under Quiz & SRS improvements).
* Recording custom native-speaker studio audio files (Phase 1 uses `ro-RO` TTS; native audio assets can swap into the same audio interface later).

---

## 7. Acceptance Criteria (ACs)

### Navigation & Routing
* **AC-1 (Quiz Route Resolution):** Given a learner is on `LessonScreen` for any lesson type (`NOUN` or `VERB`), when they tap **"Start Quiz"**, then the app navigates to `"quiz/{lessonType}/{wordIds}"` with valid JSON-encoded word IDs and loads `QuizScreen` without route exceptions.
* **AC-2 (Safe Grammar Sentinel Deep-Link):** Given an example sentence contains special characters (e.g., `?`, `&`, `#`, `%`, or Romanian diacritics `ă, â, î, ș, ț`), when the learner taps **"Tell me more"**, then the sentence parameter is URL-encoded via `Uri.encode()` and pre-populates the `GrammarSentinelScreen` input field intact.
* **AC-3 (Back Navigation):** Given a learner is viewing `LessonScreen`, when they tap the top bar back arrow or trigger system back, then they return cleanly to `CourseScreen` without leaking active TTS audio playback.

### Architecture & State Management
* **AC-4 (Immutable UI State):** Given `LessonScreen` is opened, when data is loading, loaded, or fails to load, then the UI renders distinct `Loading`, `Ready`, and `Error` (with retry button) states driven by a single `StateFlow<LessonUiState>`.
* **AC-5 (No Inline DI in Composables):** Given `LessonScreen` recomposes (e.g., on theme change or rotation), then `AppDatabase`, repositories, and `ViewModel` instances are not re-instantiated inside Composable functions.

### Learning Content & Scaffolding
* **AC-6 (Lesson Goal & Grammar Spotlight):** Given a valid lesson is loaded, then the top of the screen displays a goal card summarizing the lesson objective, CEFR level, and primary grammar rule before listing vocabulary items.
* **AC-7 (No Blank Inflections):** Given a vocabulary card is expanded to view noun cases or verb conjugations, if a specific form is unavailable in the dataset, then it is omitted or labeled `"N/A"`—never rendered as an empty blank string.
* **AC-8 (Accessible Gender Badges):** Given a noun card is displayed, then its grammatical gender is indicated with both semantic theme color and an explicit text label (`[M]`, `[F]`, or `[N]`).

### Audio & Translation Controls
* **AC-9 (`ro-RO` TTS Playback):** Given a device with Romanian TTS support, when the learner taps the play button on a vocabulary word or example sentence, then the app speaks the Romanian text at `1.0x` speed (or `0.75x` when slow mode is toggled) and shows a visual playing state.
* **AC-10 (Missing TTS Fallback):** Given a device where `ro-RO` TTS data is missing or unsupported, then audio playback controls are disabled with a clear message indicating Romanian voice data is unavailable, without crashing.
* **AC-11 (Toggleable Translations):** Given example sentences are rendered on `LessonScreen`, then English translations are hidden by default and can be revealed either individually by tapping the sentence card or globally via a **"Show Translations"** toggle.

### Practice, Bookmarks & Progress Sync
* **AC-12 (SRS Bookmarking):** Given a learner taps the bookmark/star icon on a vocabulary item, then the item is persisted in `WordProgress` for SRS review and the icon immediately reflects its saved state.
* **AC-13 (Inline Micro-Check):** Given a learner reaches the checkpoint section of a lesson, when they answer the inline warm-up prompt, then immediate visual feedback and a brief explanation are shown without navigating away from `LessonScreen`.
* **AC-14 (Dynamic Course Progress):** Given a learner completes a lesson or masters words in its quiz, when they return to `CourseScreen`, then the lesson's `LinearProgressIndicator` displays the actual ratio of mastered/reviewed words (`0.0f` to `1.0f`) instead of a hardcoded `0.5f`.

### UI, Accessibility & Insets
* **AC-15 (Theme & Inset Compliance):** Given `LessonScreen` is rendered in both Light and Dark themes on an edge-to-edge display, then all text/badges meet WCAG AA contrast guidelines using `MaterialTheme.colorScheme` tokens, and the sticky bottom **"Start Quiz"** button respects `navigationBarsPadding()` without overlapping scrollable content.