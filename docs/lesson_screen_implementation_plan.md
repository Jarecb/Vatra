# Implementation Plan: `LessonScreen` Redesign & Learning Loop Upgrade

This plan translates `prd.md` into phased engineering deliverables strictly governed by **Test-Driven Development (TDD)**, **Clean Architecture**, **SOLID**, **DRY**, **Cognitive Complexity < 10**, and **Mutation Testing ≥ 97%**.

---

## 1. Engineering Standards & Quality Gates

Every step in this plan must satisfy the following mandatory quality gates before merging:

* **Strict Red-Green-Refactor (TDD):** No production code may be written without a failing unit or Compose UI test first. Each step begins with test specification (`Red`), minimal implementation (`Green`), and structural cleanup (`Refactor`).
* **Clean Architecture & Dependency Rule:**
  * **Domain Layer (`com.vatra.domain`):** Pure Kotlin models, Use Cases, and repository/audio interfaces. Zero Android SDK or Jetpack Compose imports.
  * **Data Layer (`com.vatra.data`):** Room DAOs, JSON asset loaders, and repository implementations mapping DTOs to Domain entities.
  * **Presentation Layer (`com.vatra.ui.lesson`):** Unidirectional Data Flow (`LessonUiState` + `LessonUiEvent`), thin `LessonViewModel` delegating to Use Cases, and stateless Compose components.
* **SOLID Principles:**
  * **SRP:** Separate Use Cases for loading lesson content, toggling SRS bookmarks, evaluating micro-checks, encoding navigation routes, and calculating progress.
  * **OCP:** Extensible `LessonBlock` and `MicroCheckEvaluator` strategies so new question or content types require zero edits to existing evaluators.
  * **LSP:** Any `AudioPlayer` implementation (`AndroidRomanianTtsPlayer`, `FakeAudioPlayer`) honors identical state contracts and fallback guarantees.
  * **ISP:** Segregated interfaces (`SpeechPlayer`, `SpeechSpeedController`, `SpeechLifecycleObserver`) instead of a monolithic TTS class.
  * **DIP:** High-level ViewModels and Use Cases depend exclusively on domain abstractions injected via constructor DI.
* **DRY (Don't Repeat Yourself):** Shared route builders (`VatraRoutes`), shared UI atoms (`AudioPlayButton`, `TranslationRevealContainer`, `GenderBadge`), and centralized inflection formatting helpers eliminate duplicated logic across vocabulary and sentence cards.
* **Cognitive Complexity < 10:** Enforce `detekt` rule `CognitiveComplexMethod` with `threshold: 10`. Decompose nested conditionals into small, named helper functions, sealed-state dispatchers, or strategy maps.
* **Mutation Testing ≥ 97%:** Configure **Pitest** (`pitest-kotlin` / `gradle-pitest-plugin`) targeting `com.vatra.domain.lesson.*` and `com.vatra.ui.lesson.*` with mutation score threshold set to `97%` (`mutationThreshold = 97`). All boundary conditions, URI encodings, fallback paths, and state transitions must kill mutants.

---

## 2. Execution Matrix (Dependencies, Blockers & Parallel Tracks)

Steps within the same phase marked as **Parallelizable** have zero mutual dependencies once their listed blockers pass all TDD and Pitest gates.

| Step ID | Phase | Step Name (TDD Cycle) | Layer & Primary Files | Blockers | Parallel With |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **0.1** | Phase 0 | Configure Detekt (`CognitiveComplexity < 10`) & Pitest (`≥ 97%`) | `build.gradle.kts`, `detekt.yml` | None | `0.2` |
| **0.2** | Phase 0 | Define Domain Interfaces & Pure Models (SOLID / ISP / DIP) | `domain/model/LessonModels.kt`, `domain/audio/SpeechContracts.kt`, `domain/repository/LessonRepository.kt` | None | `0.1` |
| **1.1** | Phase 1 | TDD: Pure Route Builder & URI Encoder (`VatraRoutes`) | `domain/navigation/LessonRouteBuilder.kt`, `LessonRouteBuilderTest.kt` | `0.1`, `0.2` | `1.2`, `1.3`, `1.4` |
| **1.2** | Phase 1 | TDD: Domain Use Cases (Load, Bookmark, MicroCheck, Progress) | `domain/usecase/*UseCase.kt`, `domain/usecase/*Test.kt` | `0.1`, `0.2` | `1.1`, `1.3`, `1.4` |
| **1.3** | Phase 1 | TDD: JSON Schema Expansion & Safe Inflection Mapper | `data/mapper/ContentMapper.kt`, `lessons.json`, `nouns.json`, `verbs.json`, `ContentMapperTest.kt` | `0.1`, `0.2` | `1.1`, `1.2`, `1.4` |
| **1.4** | Phase 1 | TDD: `ro-RO` TTS Adapter (`AndroidRomanianTtsPlayer`) | `data/audio/AndroidRomanianTtsPlayer.kt`, `AndroidRomanianTtsPlayerTest.kt` | `0.1`, `0.2` | `1.1`, `1.2`, `1.3` |
| **2.1** | Phase 2 | TDD: `LessonRepositoryImpl` & `WordProgressDao` Sync | `data/repository/LessonRepositoryImpl.kt`, `WordProgressDao.kt`, `LessonRepositoryImplTest.kt` | `1.3` | `2.2`, `2.3` |
| **2.2** | Phase 2 | TDD: Thin `LessonViewModel` & `LessonUiState` Reducer | `ui/lesson/LessonViewModel.kt`, `LessonUiState.kt`, `LessonViewModelTest.kt` | `1.1`, `1.2` | `2.1`, `2.3` |
| **2.3** | Phase 2 | TDD: DRY Reusable UI Atoms & Lesson Cards | `ui/components/AudioPlayButton.kt`, `GenderBadge.kt`, `TranslationRevealContainer.kt`, `LessonCards.kt`, `*Test.kt` | `0.1`, `0.2` | `2.1`, `2.2` |
| **3.1** | Phase 3 | TDD: Stateless `LessonScreen` & `NavGraph` DI Wiring | `ui/lesson/LessonScreen.kt`, `NavGraph.kt`, `LessonScreenTest.kt` | `2.1`, `2.2`, `2.3` | `3.2` |
| **3.2** | Phase 3 | TDD: `CourseViewModel` & `CourseScreen` Live Progress | `ui/course/CourseViewModel.kt`, `CourseScreen.kt`, `CourseProgressTest.kt` | `2.1` | `3.1` |
| **4.1** | Phase 4 | Mutation Testing Audit (`≥ 97%`) & Complexity Verification | Pitest HTML/XML reports, `detektCheck` | `3.1`, `3.2` | `4.2` |
| **4.2** | Phase 4 | End-to-End Compose UI, Theme Contrast & Inset Verification | `LessonEndToEndTest.kt` | `3.1`, `3.2` | `4.1` |

---

## 3. Detailed Phased TDD Breakdown

### Phase 0: Quality Gates & Clean Architecture Contracts
*Goal: Establish automated static analysis, mutation testing thresholds, and pure domain boundaries before writing feature logic.*

* **Step 0.1: Configure Detekt & Pitest Quality Gates**
  * Configure `detekt` with `CognitiveComplexMethod` (`threshold: 10`) and `CyclomaticComplexMethod` (`threshold: 10`).
  * Configure `pitest` on `com.vatra.domain.lesson.*` and `com.vatra.ui.lesson.*` with `mutationThreshold = 97` and `coverageThreshold = 98`.
* **Step 0.2: Define Domain Interfaces & Pure Models (SOLID / ISP / DIP)**
  * Define pure Kotlin domain models: `LessonDetail`, `VocabularyItem`, `InflectionRow`, `ExampleSentence`, `MicroCheckPrompt`, and `GrammarGender` (`MASCULINE`, `FEMININE`, `NEUTER`).
  * Segregate TTS contracts into `SpeechPlayer` (`speak`, `stop`), `SpeechSpeedController` (`setSpeed`, `speed`), and `SpeechAvailabilityObserver` (`isAvailable`, `activeUtteranceId`).

---

### Phase 1: Pure Domain & Data Adapters (Strict Red-Green-Refactor)
*Goal: Implement and mutation-test all business logic, route formatting, data mapping, and TTS wrapping in isolation.*

* **Step 1.1: Pure Route Builder & URI Encoder (`FR-1.1`, `FR-1.2`, `AC-1`, `AC-2`)**
  * **Red:** Write `LessonRouteBuilderTest` asserting exact route strings for `NOUN`/`VERB` quizzes and `Uri.encode()` handling of `?`, `&`, `#`, `%`, spaces, and Romanian diacritics (`ă, â, î, ș, ț`).
  * **Green:** Implement `LessonRouteBuilder` as a pure, single-responsibility class (`Cognitive Complexity ≤ 3`).
  * **Refactor:** Eliminate hardcoded route literals across navigation callers (DRY).
* **Step 1.2: Domain Use Cases (`FR-2.3`, `FR-2.5`, `FR-3.1`, `FR-3.2`, `AC-11`–`AC-14`)**
  * **Red:** Write unit tests for:
    * `GetLessonDetailUseCase` (maps missing inflections to `"N/A"`, never blank strings — `AC-7`).
    * `ToggleBookmarkUseCase` (toggles SRS bookmark state).
    * `EvaluateMicroCheckUseCase` (validates answer selection and returns explanation).
    * `CalculateLessonProgressUseCase` (computes `0.0f..1.0f` ratio; handles empty word lists safely without division by zero).
  * **Green & Refactor:** Keep each Use Case single-purpose with cognitive complexity `< 6` and ≥ 97% Pitest kill rate.
* **Step 1.3: JSON Schema Expansion & Safe Inflection Mapper (`FR-1.4`, `AC-6`, `AC-7`)**
  * **Red:** Write `ContentMapperTest` covering valid lessons, missing optional fields, and empty inflection maps.
  * **Green:** Update `lessons.json`, `nouns.json`, `verbs.json` with CEFR levels, estimated time, learning goals, grammar spotlights, English glosses, and micro-check items; implement `ContentMapper`.
* **Step 1.4: `ro-RO` TTS Adapter (`FR-2.2`, `AC-9`, `AC-10`)**
  * **Red:** Write `AndroidRomanianTtsPlayerTest` verifying `Locale("ro", "RO")` setup, `1.0x`/`0.75x` rate changes, utterance lifecycle callbacks, and graceful fallback (`isAvailable = false`) when `LANG_MISSING_DATA` or `LANG_NOT_SUPPORTED` occurs.
  * **Green & Refactor:** Implement `AndroidRomanianTtsPlayer` adhering to ISP contracts.

---

### Phase 2: Repository Integration, ViewModel Reducer & DRY UI Atoms
*Goal: Connect Room persistence, build a flat-complexity ViewModel, and create reusable Compose atoms.*

* **Step 2.1: `LessonRepositoryImpl` & `WordProgressDao` Sync (`FR-2.5`, `FR-3.2`, `AC-12`, `AC-14`)**
  * **Red:** Write Room in-memory DAO & repository tests verifying bookmark persistence and reactive `Flow<Float>` lesson mastery updates.
  * **Green:** Implement `WordProgressDao` queries and `LessonRepositoryImpl`.
* **Step 2.2: Thin `LessonViewModel` & `LessonUiState` Reducer (`FR-1.3`, `AC-4`, `AC-5`)**
  * **Red:** Write `LessonViewModelTest` using `FakeAudioPlayer` and fake Use Cases to test `Loading`, `Ready`, and `Error` transitions, global/individual translation toggles, card expansion, micro-check submission, and `onCleared()` TTS cleanup.
  * **Green & Refactor:** Delegate all logic to injected Use Cases; route UI actions through a `when (event: LessonUiEvent)` dispatcher keeping every method's cognitive complexity `< 8`.
* **Step 2.3: DRY Reusable UI Atoms & Lesson Cards (`FR-2.1`–`FR-2.4`, `AC-6`, `AC-8`, `AC-11`)**
  * **Red:** Write Compose UI tests for each atom:
    * `GenderBadge`: renders semantic color + explicit `[M]`, `[F]`, or `[N]` text (`AC-8`).
    * `AudioPlayButton`: reflects playing/disabled states and accessibility content descriptions (`AC-9`, `AC-10`).
    * `TranslationRevealContainer`: hides English text by default and reveals on toggle (`AC-11`).
  * **Green & Refactor:** Compose `LessonHeaderCard`, `VocabularyExpandableCard`, `ExampleSentenceCard`, and `LessonMicroCheckCard` from these shared atoms so no layout or toggle logic is duplicated.

---

### Phase 3: Screen Assembly, Course Progress & Theme/Inset Compliance
*Goal: Wire everything into `LessonScreen` and `CourseScreen` with zero inline DI and full accessibility/inset compliance.*

* **Step 3.1: Stateless `LessonScreen` & `NavGraph` DI Wiring (`FR-1.3`, `FR-2.1`, `AC-3`, `AC-5`)**
  * **Red:** Write `LessonScreenTest` verifying `Loading`, `Ready`, `Error` retry, back navigation TTS stop (`DisposableEffect`), and route emission on **"Start Quiz"** and **"Tell me more"**.
  * **Green & Refactor:** Remove all inline `AppDatabase` and `ViewModelProvider.Factory` instantiation from `LessonScreen.kt`. Collect `LessonUiState` via `collectAsStateWithLifecycle()`. Apply `Scaffold` `innerPadding`, `navigationBarsPadding()`, and `MaterialTheme.colorScheme` / `VatraSemanticColors` tokens (`AC-15`).
* **Step 3.2: `CourseViewModel` & `CourseScreen` Live Progress (`FR-3.2`, `AC-14`)**
  * **Red:** Write `CourseProgressTest` verifying `LinearProgressIndicator` updates dynamically when `WordProgress` changes instead of displaying hardcoded `0.5f`.
  * **Green:** Inject `CalculateLessonProgressUseCase` into `CourseViewModel` and bind live progress to `CourseScreen`.

---

### Phase 4: Mutation Testing Audit & Final Verification
*Goal: Prove code resilience with ≥ 97% mutation score, verify cognitive complexity limits, and validate all 15 Acceptance Criteria.*

* **Step 4.1: Mutation Testing Audit (`≥ 97%`) & Detekt Gate**
  * Run `./gradlew detekt pitest`.
  * Inspect surviving mutants in Pitest reports (e.g., negated conditionals, boundary shifts on `0.75f` speed or `0.0f..1.0f` progress, void method call removals on `tts.stop()`).
  * Add targeted unit/UI assertions until mutation score reaches **≥ 97%** and all functions report **Cognitive Complexity < 10**.
* **Step 4.2: End-to-End Compose UI, Theme & Inset Verification (`AC-1`–`AC-15`)**
  * Run full Compose UI suite across Light and Dark themes, verifying touch targets (`≥ 48.dp`), contrast tokens, edge-to-edge bottom bar clearance, and offline `ro-RO` TTS fallback behavior.