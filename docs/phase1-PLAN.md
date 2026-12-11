# Phase 1 Implementation Plan: Lesson Screen Learning Loop

This plan delivers the MVP in [phase1-PRD.md](phase1-PRD.md). It follows test-first development and keeps the existing app architecture: Room and repositories own data access, ViewModels coordinate screen state, and Composables render state and emit events. It does not introduce a new domain module or dependency-injection framework.

## Delivery rules

- **TDD:** For each behavior, write a focused failing test first, implement the smallest change that passes, then refactor while keeping the tests green.
- **Clean boundaries:** Keep database and repository access out of Composables. Keep navigation construction and answer/progress calculations out of UI callbacks. ViewModels expose screen-ready state and accept user actions.
- **DRY:** Reuse one route helper for lesson-originated navigation and shared UI for repeated lesson content/checkpoint patterns. Extract helpers only where behavior is genuinely shared.
- **Scope control:** Reuse the existing lesson description as the learning goal. Do not add TTS, a new SRS algorithm, analytics infrastructure, broad DI changes, or curriculum expansion in this phase.
- **Room safety:** Any entity change requires an explicit migration and migration test. Do not rely on destructive migration for learner progress.
- **Existing test setup:** Prefer local unit tests under `app/src/test`; use Compose/instrumented tests for user-visible navigation and interactions where the existing test setup supports them.

## Execution matrix

| ID | Step | Main scope | Blockers | TDD gate / completion criteria | Parallel work |
|---|---|---|---|---|---|
| 0 | Confirm data and progress contracts | Define example translation/checkpoint fields and the meaning of lesson progress. The agreed progress measure is the ratio of distinct lesson words attempted at least once; an empty lesson reports 0%. Confirm a preserving migration for existing `WordProgress`. | None | Contract is documented before implementation. Progress distinguishes noun and verb IDs; current `WordProgress` references nouns only, while `QuizViewModel` writes verb IDs into that field. | None |
| 1 | Correct lesson navigation | Add focused tests for quiz route construction and sentence query encoding; fix `Start Quiz` and `Tell me more` navigation. Keep route templates in `NavGraph` and pass concrete routes through one small helper. | 0 | Tests cover noun and verb lesson types, JSON word IDs, and sentences containing `?`, `&`, `#`, `%`, spaces, and Romanian diacritics. Navigation restores the exact original sentence. | 2, 3 |
| 2 | Add lesson learning content | Extend the existing content model/assets with English example translations and one curated checkpoint prompt, answer, and explanation. Reuse `Lesson.description` as the learning goal. Update loading/mapping only as needed. | 0 | Tests verify bundled content loads, translations align with examples, checkpoint data is complete, and older/optional content cannot produce blank UI values. Any Room schema change has a preserving migration test. | 1, 3 |
| 3 | Test checkpoint and progress rules | Implement small, independently testable functions for checkpoint answer evaluation and the agreed progress ratio. Keep them in the existing feature/data patterns unless reuse across features is demonstrated. | 0 | Unit tests cover correct/incorrect answers, normalization policy, zero words, no attempts, partial attempts, and fully attempted lessons. No UI or database dependency is required for these rules. | 1, 2 |
| 4 | Persist typed review progress | Make progress identify both word type and word ID, preserve existing noun progress through an explicit Room migration, and update quiz writes/reads to use the typed identity. Do not change SRS scheduling behavior. | 0, 3 | DAO/repository tests prove noun and verb IDs cannot collide, existing noun progress survives migration, and attempt counts drive the agreed progress calculation. | None; coordinate with step 2 if both change Room entities/version |
| 5 | Expose lesson screen state | Expand `LessonViewModel` to load the lesson and its words, expose translations/checkpoint/progress state, and handle reveal/check actions. Assemble repositories outside Composables; use the existing factory pattern and add only a minimal application-level provider if required. | 1, 2, 3, 4 | ViewModel tests cover loading/ready/error or empty content, translation reveal, checkpoint feedback, and state updates from progress. Existing flows remain lifecycle-safe. | 7 after the state contract is agreed |
| 6 | Build the lesson learning loop UI | Refactor `LessonScreen` to render goal, vocabulary/examples, hidden/revealable translations, checkpoint feedback, and the primary quiz action from ViewModel state. Keep shared components small and stateless; include loading/error/empty states where applicable. | 1, 2, 5 | Compose tests verify translations start hidden and reveal, checkpoint feedback is visible, quiz action dispatches the correct destination, and Grammar Sentinel receives the intact sentence. | 7 |
| 7 | Show real course progress | Replace the hard-coded progress indicator with the typed attempted-word ratio for each lesson. Handle zero-word lessons and missing progress without crashing or showing invalid values. | 3, 4 | Tests cover no attempts, partial attempts, complete attempts, empty lessons, and noun/verb lessons. The value stays within 0.0–1.0 and updates when progress changes. | 5 after the progress API is stable; otherwise 6 |
| 8 | Verify the complete flow | Run focused unit tests and available Compose/instrumented tests for lesson-to-quiz, lesson-to-Grammar-Sentinel, checkpoint, and course progress. Review changed code for boundary violations and duplicated logic. | 1–7 | All relevant tests pass; Room migration is exercised; no lesson action uses a literal route template; manual/device check confirms the back stack and rendered states where an emulator is available. | None |

## Step 0 contract decisions

- **Learning goal:** Reuse `Lesson.description`; do not add a duplicate goal field.
- **Examples and translations:** Represent each example as a structured pair containing the Romanian sentence and its English translation. Keep translation attached to its sentence rather than maintaining parallel lists. Update noun/verb assets and their persisted representation together.
- **Checkpoint:** Store one curated checkpoint per lesson with a prompt, accepted answer(s), and short explanation. The first implementation can use a single-answer interaction; the model should not require multiple-choice UI.
- **Progress:** For the current user (`userId = 0`), calculate `attempted distinct words / distinct lesson word IDs`. A word counts as attempted after a submitted quiz answer, whether correct or incorrect. Empty lessons report `0.0`; clamp the result to `0.0..1.0`.
- **Typed word identity:** Key progress by `(userId, lessonType, wordId)` so a noun and verb with the same numeric ID remain distinct. Preserve all existing `word_progress` values by migrating legacy rows as `NOUN`, retaining review counts and scheduling fields. Remove the noun-only foreign-key assumption because the progress table now represents both word types.
- **Migration gate:** The current Room database is version 8 and uses destructive fallback for missing migrations. Add an explicit version 8-to-9 migration and test the preserved values before relying on typed progress; do not change the SRS algorithm in this phase.

## Dependency and parallelism notes

- Steps **1**, **2**, and **3** can proceed in parallel after step **0** because they focus on navigation, content contracts, and pure behavior respectively.
- Step **4** follows the progress contract and must be coordinated with any content-model Room migration in step **2** so schema versions and migration paths remain coherent.
- Steps **5** and **7** can proceed in parallel once the progress API and lesson UI-state contract are stable. Step **6** depends on the ViewModel contract; it can be developed alongside step **7** after step **5**.
- Step **8** is the integration gate and begins only after all implementation tracks are complete.

## Definition of done

- Every new behavior has a focused test written before its production implementation.
- Quiz and Grammar Sentinel navigation work with real lesson content, including punctuation and diacritics.
- A learner can reveal a translation, complete the checkpoint, and see an explanation without leaving the lesson.
- Course progress reflects attempted words for both nouns and verbs, with existing noun progress preserved.
- The screen has no direct database/repository construction in its Composable, and repeated behavior is implemented once rather than copied between noun and verb paths.
- No unrelated SRS, DI, analytics, audio, or curriculum work is included.
