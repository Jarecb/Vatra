# Vatra User Interface Guide

Welcome to the **Vatra** user guide! Vatra is an interactive Romanian language learning app designed to guide you through vocabulary acquisition, complex grammar mechanics (such as grammatical cases and hyphens), speech recognition, and AI-assisted conversation.

This guide details the layout and functionality of each GUI panel in the application.

---

## Table of Contents

1. [Home Dashboard](#1-home-dashboard)
2. [Courses & SRS Review Queue](#2-courses--srs-review-queue)
3. [Lesson Screen](#3-lesson-screen)
4. [Interactive Quiz Panel](#4-interactive-quiz-panel)
5. [Grammar Sentinel (AI Assistant)](#5-grammar-sentinel-ai-assistant)
6. [Pronunciation & Listen & Echo](#6-pronunciation--listen--echo)
7. [Cratimă Lab (Hyphenation Laboratory)](#7-cratimă-lab-hyphenation-laboratory)
8. [Dictionary Search Panel](#8-dictionary-search-panel)
9. [AI Conversation Panel](#9-ai-conversation-panel)
10. [Case Master Panel](#10-case-master-panel)
11. [Neuter Navigator Panel](#11-neuter-navigator-panel)
12. [Word Morpher Panel](#12-word-morpher-panel)
13. [Cultural Modules Panel](#13-cultural-modules-panel)

---

## 1. Home Dashboard

**Overview:**  
The Home Dashboard serves as the central hub of Vatra. From here, you can quickly jump to any learning module or tool in the application.

**GUI Elements & Controls:**
* **Feature Cards:** Displays a list of quick-access cards for primary features:
  * **Courses:** Access lessons and SRS flashcard reviews.
  * **Grammar Sentinel:** Analyze custom Romanian sentences using AI.
  * **Pronunciation:** Practice speaking and view audio waveforms.
  * **Cratimă Lab:** Train on hyphenated word combinations.
  * **Dictionary:** Search nouns and verbs with full inflected forms.
  * **Conversation:** Chat with an AI language tutor in real-time.
* **Navigation Action:** Tapping any feature card navigates directly to that panel.

---

## 2. Courses & SRS Review Queue

**Overview:**  
The Courses panel lists available structured learning modules and manages your Spaced Repetition System (SRS) review queue.

**GUI Elements & Controls:**
* **Review Button:** Located at the top of the screen (`Review (Count)`). Indicates how many words are due for review based on the SRS algorithm. Tapping this button launches a targeted quiz session.
* **Course Lesson Cards:** Displays lesson titles, descriptions, icons, and progress indicators. Tapping a card opens the detailed **Lesson Screen**.

---

## 3. Lesson Screen

**Overview:**  
The Lesson Screen presents the vocabulary and grammar rules introduced in a specific unit, complete with authentic example sentences.

**GUI Elements & Controls:**
* **App Bar:** Includes the lesson title and a back navigation button.
* **Start Quiz Button:** Launches a quiz focused on the vocabulary taught in the current lesson.
* **Vocabulary Cards:** Displays nouns and verbs along with their primary forms.
* **Example Sentences & "Tell me more":** Each vocabulary item includes example usage in Romanian. Tapping **"Tell me more"** next to a sentence automatically passes it to the **Grammar Sentinel** for AI-powered breakdown.

---

## 4. Interactive Quiz Panel

**Overview:**  
The Quiz Panel tests your comprehension of Romanian noun cases (e.g., Genitive/Dative forms) and verb conjugations.

**GUI Elements & Controls:**
* **Question Card:** Displays the prompt (e.g., *"What is the genitive of carte?"* or *"What is the first person singular of a fi?"*).
* **Multiple Choice Options (Nouns):** Select from multiple option buttons. 
  * Correct choices highlight in **Green**.
  * Incorrect choices highlight in **Red**.
* **Text Input Field (Verbs):** Type the conjugated verb form manually into the answer box and tap **Submit**.
* **Next Button:** Advances to the subsequent question.
* **Score Tracker:** Displays your current session score at the bottom of the screen.

---

## 5. Grammar Sentinel (AI Assistant)

**Overview:**  
Powered by Gemini AI, the Grammar Sentinel analyzes Romanian text to explain complex case usage, clitic pronouns, and hyphenation rules.

**GUI Elements & Controls:**
* **Sentence Input Field:** Type or paste any Romanian sentence (or auto-populate it from lesson example sentences).
* **Check Grammar Button:** Evaluates Dative/Accusative case structures, pronoun agreements, and word order.
* **Check Cratimă Button:** Analyzes hyphenation and elision rules (e.g., *s-a*, *m-am*, *trage-o*).
* **Loading Indicator & Feedback View:** Displays real-time progress while AI processes the request, followed by detailed grammatical explanations.

---

## 6. Pronunciation & Listen & Echo

**Overview:**  
The Pronunciation panels combine speech recognition with audio visualization to help you master Romanian phonetics and accent marks.

**GUI Elements & Controls:**
* **Waveform Canvas:** Provides real-time visual representation of audio volume and speech output.
* **Start Listening Button:** Requests microphone permissions and initiates Romanian speech recognition (`ro-RO`).
* **Spoken Text Feedback:** Displays the recognized text transcript.
* **Listen & Echo Challenge Cards:** Displays a target Romanian phrase to repeat aloud. Includes a **Next** button to advance challenges.

---

## 7. Cratimă Lab (Hyphenation Laboratory)

**Overview:**  
The Cratimă Lab focuses on mastering the Romanian hyphen (*cratimă*), which joins merged words or marks omitted vowels.

**GUI Elements & Controls:**
* **Interactive Token Row:** Displays sentence tokens as clickable hyphen buttons between words.
* **Squished Sentence Repair:** Displays a sentence missing proper hyphenation (e.g., *"sa dus"* -> *"s-a dus"*).
* **Text Answer Input:** Enter the corrected hyphenated form.
* **Check Answer Button & Haptic Feedback:** Validates your answer and triggers a tactile vibration upon success.
* **Result Banner:** Highlights correct answers in green or provides the correct solution in red.

---

## 8. Dictionary Search Panel

**Overview:**  
The Dictionary Panel allows rapid searching across all nouns and verbs stored in the Vatra database.

**GUI Elements & Controls:**
* **Search Input Field:** Type any word or root form to filter results dynamically.
* **Results List:** Displays matching entries, showing nominative/singular noun forms and verb infinitives.

---

## 9. AI Conversation Panel

**Overview:**  
The Conversation Screen enables interactive dialogue with an AI language tutor to practice conversational Romanian in context.

**GUI Elements & Controls:**
* **Chat Message List:** Scrollable history of user messages and AI tutor responses.
* **Message Input Bar:** Text field to type your Romanian message.
* **Send Button:** Submits your input to the conversation engine and generates an in-context reply.

---

## 10. Case Master Panel

**Overview:**  
Case Master provides interactive visual exploration of how Romanian noun endings shift between grammatical cases.

**GUI Elements & Controls:**
* **Dynamic Sentence Display:** Shows a sentence with the target noun highlighted in bold.
* **Case Slider:** A smooth 3-step slider representing:
  * Step 0: **Nominative/Accusative**
  * Step 1: **Genitive/Dative**
  * Step 2: **Vocative**
* **Real-time Word Transformation:** Moving the slider dynamically updates the noun form inside the sentence in real-time.

---

## 11. Neuter Navigator Panel

**Overview:**  
Romanian features three grammatical genders: Masculine, Feminine, and Neuter (which behaves as masculine in singular and feminine in plural). The Neuter Navigator uses color coding to build intuitive gender recognition.

**GUI Elements & Controls:**
* **Color-Coded Text View:** Highlights nouns within sentences using distinct gender colors:
  * **Masculine:** Blue
  * **Feminine:** Red / Pink
  * **Neuter:** Purple
* **Next Sentence Button:** Loads a new sentence containing highlighted gender examples.

---

## 12. Word Morpher Panel

**Overview:**  
Word Morpher showcases animated transitions between different inflected forms of Romanian vocabulary.

**GUI Elements & Controls:**
* **Morphing Text View:** Displays animated text changes when selecting different grammatical attributes.
* **Case Selection Buttons:** Select **Nominative**, **Genitive**, or **Vocative**.
* **Number Selection Buttons:** Toggle between **Singular** and **Plural**.

---

## 13. Cultural Modules Panel

**Overview:**  
Understanding Romanian culture is essential to mastering the language. Cultural Modules cover social norms, local customs, and idiomatic expressions.

**GUI Elements & Controls:**
* **Module Selection Cards:** Select from topics such as:
  * *Navigating a Piață* (buying produce at traditional Romanian markets).
  * *Understanding Dor* (exploring the untranslatable concept of deep longing).
  * *The Art of Refusal* (polite etiquette for declining food offers).
* **Detail Screen:** Displays full cultural context and practical conversation tips.
