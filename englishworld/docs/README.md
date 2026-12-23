# EnglishWorld

**Think in Your Language. Speak Confidently in English.**

An offline-first, free-first Android application built with Kotlin, Jetpack Compose, Room, and DataStore for Telugu, Tamil, Hindi, and English learners.

## Highlights
- **Zero paid APIs or mandatory accounts** — core lessons, 12 games, 15 roleplay scenarios, and the My Language to English coach work offline out of the box.
- **Regional-Language Coach** — speak or type in Telugu (`te`), Tamil (`ta`), or Hindi (`hi`) to get natural English, native-script pronunciation, word breakdowns, tone comparisons, and simple grammar tips.
- **Pronunciation Lab** — real Android `TextToSpeech` and `SpeechRecognizer` with transparent word-level matching and typing fallback.
- **12 Playable Games** — Word Hunter, Sentence Builder, Speak and Win, Listen Detective, Picture Vocabulary, Grammar Detective, Missing Word, Match the Pairs, Fast Five, Conversation Challenge, Memory Master, and Story Builder.
- **Adventure Map** — 12 unlockable destinations plus an accessible List View.

## Free-Tier Notes & Honest Limitations
- Android `SpeechRecognizer` and `TextToSpeech` depend on the voice packs and recognition services installed on the user's device; offline support varies by device and language. Typing fallback is always available.
- The offline coach uses a curated multilingual phrase library and honest fallback suggestions rather than claiming unverified generative translations.
- Optional Supabase Free cloud sync SQL files live in `backend/`. Free-tier projects have database size, bandwidth, and inactivity pause limits.
- Completing the app aligns broadly with CEFR A1–C1 outcomes and does not award an official CEFR certificate.
