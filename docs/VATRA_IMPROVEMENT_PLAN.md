# Vatra — Improvement & Learning Experience Plan

## Executive summary

Vatra has the beginnings of a useful Romanian-learning toolkit: courses, dictionary, conversation, grammar checking, pronunciation/speech recognition, a hyphenation exercise, and several focused grammar experiments. The main weakness is that many of the learning experiences are currently **demonstrations rather than complete teaching loops**.

A learner often sees a prompt or a highlighted example, but is not consistently guided through:

1. what they are expected to learn;
2. a short, clear explanation;
3. a worked example;
4. an attempt that requires recall or application;
5. feedback explaining *why* an answer is right or wrong;
6. a second attempt or a slightly harder transfer task;
7. a record of what they have mastered and what needs revision.

The highest-value direction is to turn each stream into a small, structured lesson with teaching, practice, feedback and progress—not simply add more screens or more AI.

## 1. Highest-priority findings

| Priority | Finding in the current code | Why it hurts usability/learning | Recommended direction |
|---|---|---|---|
| P0 | Several learning screens contain only a few hard-coded examples. | The learner quickly exhausts the content and cannot build a reliable skill. | Build a reusable lesson/exercise content model with enough varied, levelled examples. |
| P0 | `ListenEchoScreen` displays a placeholder waveform matcher and only shows Android speech-to-text output. | It does not actually compare pronunciation with a reference, identify sounds to improve, or give meaningful coaching. | Make the limitation explicit now; later add reference audio, phrase-level transcription comparison and targeted feedback. |
| P0 | `CaseMasterViewModel` provides one noun and only a partial case map; the screen changes a slider rather than asking the learner to use a case. | It can display blank forms and does not teach the function or usage of the cases. | Replace the slider demo with a guided explanation and contextual choice/production exercises. |
| P0 | `NeuterNavigatorViewModel` has two static sentences; the screen only colour-codes nouns. | Recognition is passive, colour alone is not an explanation, and the sample is too small to teach noun gender. | Teach the masculine/feminine/neuter pattern, then ask learners to classify and predict forms in new contexts. |
| P0 | `CratimaLabViewModel` has five fixed challenges; the screen uses exact string equality and reveals the full answer after a wrong attempt. | A correct answer with a harmless punctuation/spacing difference can be rejected; feedback does not teach the rule; the answer reveal removes the opportunity to learn from the error. | Normalise superficial differences, accept meaningful variants where appropriate, and show rule-based feedback with a retry. |
| P0 | Cultural module detail screen shows only a title and description. | The module promises a cultural learning experience but contains no dialogue, vocabulary, context, task or review. | Turn each module into a scenario-based mini-course with useful language and cultural notes. |
| P1 | The newer `com.vatra.ui` learning screens are not represented in the shown `NavGraph` routes or the `HomeScreen` feature list. | Some work may be inaccessible from the main user journey. | Audit intended entry points and add clear navigation for each finished learning stream. |
| P1 | Home screen is a list of feature cards with generic descriptions. | It presents tools, not a learning plan; users have no obvious “continue learning” or next best action. | Make Home a learning dashboard: continue, daily goal, due review, skill progress and a small set of clear destinations. |
| P1 | Grammar Sentinel returns a single text blob and parses model output by matching labels. | Formatting changes can break parsing; users cannot easily distinguish correction, explanation, confidence or uncertain cases. | Use structured model output, typed UI state and clear correction/explanation sections. |
| P1 | Learning progress and spaced repetition exist in the project, but the reviewed standalone streams do not appear consistently connected to them. | Practice may feel disconnected and effort may not translate into visible progress or future review. | Route every exercise attempt into a shared progress/review system. |

## 2. Redesign the learning streams

### 2.1 Listen & Echo / Pronunciation

**Current behaviour observed**
- `ListenEchoScreen` offers five short hard-coded phrases.
- It launches Android's recognizer using `ro-RO` and displays the best recognised text.
- The “Waveform Matcher” is explicitly a placeholder.
- The Next button advances the phrase, but the spoken result is not evaluated against the target and is not reset as part of a complete exercise state.
- There is also a separate `SpeechRecognitionScreen` and `SpeechRecognitionViewModel` path. These should be reviewed together so Vatra does not maintain two overlapping pronunciation experiences.

**Recommended learner flow**
1. Show a phrase, its English meaning and a short note about the sound or rhythm being practised.
2. Let the learner hear a native-speaker recording at normal speed and, optionally, slower speed.
3. Let them listen again, then record/speak.
4. Show the recognised words beside the target, highlighting likely omissions or substitutions.
5. Give one actionable coaching point, e.g. “Try the final syllable again” rather than a vague “Good job”.
6. Let them retry immediately.
7. End with a short mixed review of previously difficult sounds.

**Important technical/product distinction**
Android speech recognition is not a phoneme-level pronunciation assessment. A matching transcript does not prove that pronunciation, stress or intonation is native-like. Do not display a precise pronunciation score unless the implementation has a validated source for that score. Until then, label feedback as *transcription match* or *recognition result*, not pronunciation accuracy.

**Features to add**
- Native audio for every target phrase, ideally recorded by a fluent Romanian speaker.
- Meaning, literal translation where useful, and syllable/stress highlighting.
- Repeat-after-me, listen-only and speak-from-memory modes.
- A “compare target / what we heard” view.
- Optional self-rating: easy / difficult / repeat later.
- A personal difficult-sounds list and scheduled review.
- Clear permission-denied, offline, recognizer-unavailable and no-speech states.
- A setting for audio playback speed and microphone/privacy explanation.

**UI changes**
- Replace the placeholder waveform with a real recording state only if real audio data is being captured and visualised.
- Make the primary action contextual: “Play example”, “Record”, “Try again” or “Next”.
- Show progress such as “Phrase 2 of 8”.
- Keep the target phrase, translation and feedback visible together; avoid a large empty centre layout.

### 2.2 Case Master

**Current behaviour observed**
- `CaseMasterViewModel` starts with one noun (`fată`).
- Only the nominative form is populated; genitive/vocative examples are commented out.
- The slider maps to nominative, genitive and vocative. Other cases are not included in the slider sequence.
- `CaseMasterScreen` displays a sentence with the selected form, but does not explain the case or ask the learner to make a decision.
- If a selected form is missing from `variations`, the highlighted text can be empty.

**Recommended learner flow**
1. Introduce one case at a time: its core job, common question words and a simple example.
2. Contrast two short contexts that change the case, with the changed word highlighted.
3. Ask the learner to choose the correct form in a sentence.
4. Explain the grammatical role and why the tempting alternative is wrong.
5. Move from recognition to production: ask the learner to complete or construct a sentence.
6. Mix previously learned cases into review only after each has been introduced.

**Content model**
- Store complete forms and validated example sentences for every supported noun.
- Store case name, function, common triggers/prepositions, example, translation and a short explanation.
- Include both singular and plural where the lesson supports them.
- Mark unsupported forms as unavailable rather than rendering an empty string.
- Have Romanian language content reviewed for grammatical accuracy before release.

**UI changes**
- Replace the slider with labelled case tabs/chips or a guided “Previous / Next” lesson sequence.
- Add a compact “What this case does” explanation card.
- Use a sentence completion interaction with answer choices first; offer typed answers as a harder mode.
- Show a contrastive example and a “Why?” explanation after answering.
- Include a small mastery indicator for each case.

### 2.3 Neuter Navigator / Noun gender

**Current behaviour observed**
- The screen colour-codes nouns in two hard-coded sentences.
- Gender is represented by fixed blue, red and magenta colours.
- There is no legend that explains the grammatical rule, no translation, no question, no answer feedback and no progress.
- Finding a noun with `indexOf` can highlight only the first matching occurrence, and repeated/overlapping forms need more robust token/span handling.

**Recommended learner flow**
1. Teach the Romanian pattern that masculine and neuter nouns behave alike in the singular and feminine and neuter nouns behave alike in the plural. Present this as a useful pattern, not a substitute for learning each noun.
2. Show a noun with its article and an example in context.
3. Ask the learner to identify the gender from a useful clue (article, singular/plural form or known vocabulary).
4. Ask them to predict a form or choose the correct article/adjective agreement.
5. Explain the clue used and note exceptions/irregular forms when relevant.
6. Revisit missed nouns later.

**Features to add**
- A searchable noun deck with article, plural, translation, audio and example sentence.
- Separate “identify gender” and “use gender” practice modes.
- Minimal-pair comparisons that make the pattern visible.
- A confidence prompt (“How sure were you?”) to help prioritise uncertain knowledge.
- A personal noun list for words the learner repeatedly misses.

**UI changes**
- Use text labels and icons as well as colour; never make colour the only source of meaning.
- Add a persistent legend: Masculine / Feminine / Neuter.
- Highlight the article and noun ending separately.
- Put the explanation directly below the example, followed by a short question.
- Add a sentence counter and “why this answer?” explanation.

### 2.4 Cratimă Lab

**Current behaviour observed**
- There are only five fixed challenge strings.
- The answer is checked with exact equality after trimming.
- A wrong answer immediately displays the complete correct answer.
- The challenge model contains only the squashed sentence and answer; it has no rule, explanation, hint, difficulty or accepted alternatives.

**Recommended learner flow**
1. Present a sentence with a missing or incorrect hyphen.
2. Ask the learner to repair it.
3. If incorrect, identify the specific segment that needs attention and offer a hint before revealing the answer.
4. After the answer, explain the rule in plain language and contrast it with a similar construction.
5. Give a new example testing the same rule in a different sentence.
6. Mix old rules into a later review.

**Features to add**
- Categories/rule families (e.g. common clitic constructions, elision and other curriculum-approved patterns).
- Difficulty levels and a short explanation for each rule.
- Hints that reveal progressively more information.
- Accepted-answer normalisation for case, repeated spaces and punctuation; preserve Romanian diacritics and grammatical distinctions.
- Carefully curated accepted variants rather than assuming every string has one valid form.
- A “why not?” explanation for common mistakes.
- A review queue based on errors.

**UI changes**
- Show the target sentence in a readable, focused card.
- Make the answer field full width and support keyboard submission.
- Use separate “Check”, “Hint” and “Show explanation” actions.
- Do not reveal the full solution immediately after the first wrong attempt.
- After checking, show the user's answer and corrected segment side by side.

### 2.5 Cultural modules

**Current behaviour observed**
- `CulturalModulesScreen` lists three modules: a market (`Piață`), `Dor`, and politely refusing more food.
- `CulturalModuleDetailScreen` displays only the title and description.
- The module data is just `title` and `description`; there is no lesson content model.

**Recommended format for every cultural module**
- **Goal:** what the learner will be able to do in a real situation.
- **Context:** who is speaking, where they are and what is happening.
- **Useful phrases:** Romanian phrase, natural English meaning, pronunciation/audio and register (formal, informal, familiar).
- **Mini-dialogue:** a realistic exchange with translations revealed progressively.
- **Cultural note:** explain what is customary and what may vary by person/region; avoid presenting stereotypes as universal rules.
- **Comprehension check:** one or two questions about meaning and intent.
- **Role-play:** let the learner choose or type a response.
- **Takeaway:** three phrases to remember.
- **Review:** save useful vocabulary and schedule it for later.

**Examples**
- *Navigating a Piață:* greeting a vendor, asking the price per kilogram, requesting a quantity, asking whether produce is local, understanding amounts, and politely closing the interaction.
- *Understanding Dor:* explain how the word is used in context, compare several natural example sentences, distinguish literal translation from emotional meaning, and ask the learner to choose the best context.
- *The Art of Refusal:* practise a warm, polite refusal, a softer alternative, thanking the host and responding naturally if the offer is repeated. Include register and relationship context rather than treating one phrase as universally appropriate.

These should be real, teachable modules—not just entertaining descriptions. Have a fluent Romanian speaker review phrases, translations and cultural claims.

### 2.6 Grammar Sentinel

**Current behaviour observed**
- The screen has a text field and two buttons: Dative/Accusative checking and cratimă checking.
- The service asks Gemini to return labelled text and then extracts the answer using `substringAfter` / `substringBefore`.
- The result is displayed as a single text block.
- The ViewModel catches errors, but uses the same correction string for both user-facing feedback and error messages. Loading state is not protected by `finally`, so an unexpected exception path can leave the UI loading.
- There is no explicit empty-input or overly-long-input handling in the screen.

**Recommended improvements**
- Return a structured result: status, original text, corrected text, explanation, issue list, rule/category and optional examples.
- Parse structured JSON or use a response schema if supported by the model SDK; do not rely on exact prose labels.
- Separate network/API errors from grammar findings.
- Always reset loading in `finally`; prevent duplicate concurrent requests or cancel superseded requests.
- Validate empty input and set a sensible maximum length.
- Make the model state uncertainty and avoid claiming that a disputed/ambiguous construction is definitely wrong.
- Present corrections as annotated differences, with an explanation and a short follow-up question.
- Add “Practise this rule” to turn an identified error into a small exercise.
- Make it clear that AI feedback can be imperfect and should not be treated as an authoritative grammar reference.

## 3. Make the whole app feel like a learning product

### Home screen: from feature directory to learning dashboard

The current `HomeScreen` is a vertical list of generic feature cards. It does not show the learner where to start, what to do next or whether their practice is helping.

Recommended home hierarchy:

1. **Continue learning** — resume the last course/lesson at the last useful point.
2. **Today's plan** — a manageable session (for example, due reviews plus one new concept).
3. **Review due** — number of items ready for spaced repetition.
4. **Skill progress** — vocabulary, grammar, listening/speaking and conversation.
5. **Explore** — dictionary, cultural modules and focused practice tools.

Keep the primary action obvious. Avoid putting every feature at equal visual priority.

### Navigation and naming

- Audit the intended routes for `CaseMasterScreen`, `NeuterNavigatorScreen`, `CratimaLabScreen`, `ListenEchoScreen` and cultural modules. The inspected `NavGraph` only registers the older home/course/lesson/quiz/grammar/pronunciation/cratimă/dictionary/conversation destinations.
- Ensure every visible card leads to a finished screen and every finished stream has a discoverable entry point.
- Group learning by learner goal (Learn, Practise, Review, Explore) rather than by internal feature name.
- Use plain-language subtitles: explain the skill and the benefit, not only a playful product name.
- Provide consistent top bars, back navigation, progress, empty states and error states.

### Consistent lesson pattern

Adopt one shared pattern across all streams:

1. **Learn** — concise explanation, one key idea.
2. **See it** — worked example with meaning and highlighting.
3. **Try it** — one focused task.
4. **Understand** — corrective feedback with a reason.
5. **Use it** — a new context or production task.
6. **Remember it** — save to review and show progress.

This consistency makes the app easier to learn even when the subject changes.

## 4. New features worth adding

Prioritise features that strengthen the learning loop rather than adding unrelated tools.

### Tier 1 — high value
- **Daily learning plan:** short, adjustable sessions with new material and due reviews.
- **Spaced repetition across all streams:** vocabulary, noun gender, cases, cratimă rules and phrases should share one review system.
- **Error notebook:** automatically collect missed questions, corrections and explanations; allow retry.
- **Lesson checkpoints:** a short mastery check before moving on.
- **Saved phrases and vocabulary:** save from lessons, dictionary, conversations and cultural modules.
- **Audio examples:** native-speaker audio for words, phrases and example sentences.

### Tier 2 — strong additions
- **Guided conversation missions:** scenarios with a goal, useful vocabulary, suggested opening and feedback after the learner responds.
- **Grammar practice generator:** generate controlled exercises from a curated rule/content bank; AI can explain or vary examples, but should not invent unreviewed core teaching content.
- **Listening comprehension:** hear a short clip, answer meaning questions, then inspect transcript and vocabulary.
- **Reading snippets:** short levelled texts with tap-to-reveal translations and comprehension checks.
- **Personal learning settings:** target level, daily time, preferred translation visibility, audio speed and reminder preferences.
- **Progress insights:** show which skills are improving and which recurring errors deserve attention.

### Tier 3 — later
- Offline lesson packs and audio.
- Downloadable vocabulary decks.
- More advanced role-play with difficulty and topic selection.
- Optional widgets/reminders tied to a real daily learning plan.
- A placement check to recommend an appropriate starting level.

## 5. Code and architecture improvements

### 5.1 Create a shared learning domain model

The current streams each have their own small data classes and hard-coded lists. Introduce reusable concepts such as:

- `LearningModule`: id, title, description, skill, level, estimated duration.
- `LearningStep`: explanation, example, prompt, or review step.
- `Exercise`: id, type, prompt, accepted answers, hint, explanation, difficulty and tags.
- `ExerciseAttempt`: submitted answer, correctness/feedback, timestamp and time spent.
- `LearningProgress`: mastery, last practiced, next review and streak/session metadata.

Keep content separate from Compose UI and ViewModels. Store stable lesson content in versioned JSON or a local database, validate it on load, and make it possible to add material without editing UI code.

### 5.2 Share exercise behaviour

Build reusable Compose components for:
- exercise header and progress;
- answer choices and text input;
- hint and explanation panels;
- correct/incorrect feedback;
- next/retry controls;
- audio playback and recording state;
- completion summary.

Keep the exercise-specific rules in testable Kotlin classes, not embedded in Composable click handlers.

### 5.3 Improve state handling

- Represent screens with a single immutable UI state where practical (`Loading`, `Ready`, `Submitting`, `Feedback`, `Error`, `Complete`).
- Use `collectAsStateWithLifecycle()` for flows collected by Compose.
- Keep transient UI state (e.g. a text field) separate from durable learning progress.
- Reset answer/feedback when the challenge changes.
- Ensure async work uses `try/catch/finally` and exposes useful error states.
- Avoid constructing API services repeatedly inside Composables; provide them through a stable dependency-injection or application-level provider.
- Avoid storing secrets in `BuildConfig` for a client app. A Gemini key embedded in an APK can be extracted; proxy sensitive model calls through a backend or use an appropriately restricted key strategy.

### 5.4 Make content reliable

- Add content validation for missing translations, blank explanations, missing case forms and duplicate IDs.
- Add unit tests for answer normalisation and accepted variants.
- Add tests for case-form lookup and noun-gender data.
- Keep a clear distinction between curated instructional content and AI-generated supplementary content.
- Have Romanian grammar, translations and cultural notes reviewed by a fluent speaker.
- Avoid silently treating a model-generated answer as a canonical correct answer.

### 5.5 Quality and maintainability

- Remove placeholder UI once the underlying feature is ready; otherwise label it as “not available yet”.
- Consolidate the overlapping speech/pronunciation implementations after deciding which is the canonical user journey.
- Replace hard-coded colours with theme semantic colours; support light/dark mode and accessible contrast.
- Add accessibility labels to icon-only controls, scalable text and adequate touch targets.
- Add Compose previews for loading, empty, error, correct and incorrect states.
- Add unit tests for ViewModels and services, plus UI tests for the core lesson flow.
- Enable release minification only after validating the required keep rules and release build.
- Review logging so learner text and API content are not unnecessarily written to production logs.

## 6. Suggested visual direction

Aim for a calm, focused language-learning interface rather than a collection of unrelated utility screens.

- One clear primary action per screen.
- Strong hierarchy: lesson title, progress, task, answer, feedback.
- Comfortable line length and spacing for Romanian examples and translations.
- Use semantic colour consistently for success, correction, hint and neutral information.
- Use cards only to group meaningful content; avoid making every line a separate card.
- Keep translations hidden/revealable when the goal is recall.
- Make progress visible but not noisy.
- Use a consistent audio control with play, replay and speed.
- Avoid relying on colour alone for noun gender or answer status.
- Provide a clear empty state when a user has no saved words or reviews due.

## 7. Recommended implementation roadmap

### Phase 1 — fix broken learning loops
1. Add complete, reviewed content to Case Master and remove the blank-form path.
2. Replace Cratimă Lab's exact-string-only feedback with normalisation, hints and rule explanations.
3. Remove or clearly label the fake waveform matcher; define exactly what pronunciation feedback can be supported.
4. Turn Cultural Module Detail into an actual mini-lesson.
5. Add discoverable navigation for the finished learning streams.

**Acceptance criteria:** every stream explains the goal, lets the learner attempt something, gives useful feedback and provides a meaningful next step.

### Phase 2 — unify the experience
1. Introduce shared lesson/exercise models and reusable Compose components.
2. Redesign Home around Continue / Today's plan / Review due.
3. Standardise progress, feedback, loading, error and completion states.
4. Connect attempts to the existing progress and spaced-repetition infrastructure.

**Acceptance criteria:** a learner can move between streams without having to relearn the interface, and their practice is retained.

### Phase 3 — expand learning quality
1. Add native audio and a more useful listen-and-repeat experience.
2. Add contextual case and noun-gender practice.
3. Expand cultural modules into dialogues and role-play.
4. Add an error notebook, saved phrases and skill-level insights.

**Acceptance criteria:** practice is varied, contextual, cumulative and adapted to the learner's weak areas.

### Phase 4 — harden and polish
1. Add content validation, unit tests and core UI tests.
2. Improve API security and robust AI response handling.
3. Verify accessibility, dark mode, offline/error states and release builds.
4. Conduct short usability tests with actual Romanian learners and revise confusing steps.

## 8. What I would build first

If only one substantial improvement is made, build a **shared “Learn → Try → Explain → Review” exercise flow** and use it to rebuild Cratimă Lab first.

Why start there:
- It already has a simple, testable prompt/answer interaction.
- Its current weakness is easy to see: exact string matching and answer reveal do not teach the rule.
- The improved pattern can then be reused for Case Master, Neuter Navigator and cultural comprehension.
- It gives Vatra a consistent learning experience before adding more features.

A good first Cratimă exercise should show one rule, give one example, ask the learner to repair a sentence, offer a hint after an incorrect attempt, explain the correction, and then ask a new question testing the same rule. Save the attempt so the rule can return in review.

## 9. Important scope notes

- The recommendations above are based on code and content present in the ZIP. Some screens may be wired elsewhere or intentionally experimental; verify intended product scope before deleting or replacing them.
- I did not verify grammatical correctness of every Romanian example. The current examples should be reviewed by a fluent Romanian speaker before being treated as authoritative teaching material.
- I did not run the project, so build errors, runtime crashes, device-specific behaviour and visual layout issues remain unverified.
- AI-generated grammar explanations and speech recognition should be presented with appropriate uncertainty; neither should be treated as a guaranteed source of linguistic truth.

---

**Overall recommendation:** make Vatra feel like a guided course with a connected practice system, not a menu of clever experiments. Better explanations, meaningful feedback, varied examples and visible progress will improve the learning experience more than a large number of new features.
