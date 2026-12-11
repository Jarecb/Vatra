# Suggested PRD: Lesson Screen Learning Loop

## Problem

The lesson screen presents vocabulary and examples, but learners may lack the translations, explanations, practice, and clear next step needed to learn from them. Routing and progress tracking may also be unreliable, according to `next.md`.

## Goal

Help a learner understand a lesson's key vocabulary or grammar, try it in context, and move smoothly into the lesson quiz.

## MVP requirements

- Show the lesson title and a concise learning goal.
- Present vocabulary with available key forms and example sentences; don't display missing forms as blank values.
- Let learners reveal English translations, hidden by default where recall is the goal.
- Include one short checkpoint with immediate correctness feedback and a brief explanation.
- Make **Start Quiz** reliably open the quiz for the current lesson.
- Make **Tell me more** pass the example sentence intact to Grammar Sentinel, including punctuation and Romanian diacritics.
- Show lesson progress based on a defined measure of quiz results or reviewed words, not a hard-coded value.

## Success measures

Track lesson-to-quiz starts and quiz completions, plus translation reveals and checkpoint completion if suitable analytics are available. Establish a baseline before setting improvement targets; percentage targets should be grounded in evidence.

## Out of scope for the first release

A broad dependency-injection or architecture migration, a new SRS algorithm, expanding the full curriculum, and pronunciation scoring. Treat TTS as a follow-up unless Romanian voice availability and lifecycle behavior are confirmed.

## Product decision to resolve

Bookmarking an item and scheduling it for SRS review aren't necessarily the same action. Define that relationship before making bookmarks alter review state.

## Delivery guidance

Keep the first release focused on the learner flow rather than broad architecture changes. Mutation-testing thresholds and strict complexity limits should remain outside this PRD unless they are already project-wide engineering requirements; they add substantial scope without defining a learner outcome.
