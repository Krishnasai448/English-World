package com.example.domain.models

enum class AppLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val speechLocaleTag: String,
    val sampleGreeting: String
) {
    TELUGU("te", "Telugu", "తెలుగు", "te-IN", "నమస్కారం!"),
    TAMIL("ta", "Tamil", "தமிழ்", "ta-IN", "வணக்கம்!"),
    HINDI("hi", "Hindi", "हिन्दी", "hi-IN", "नमस्ते!"),
    ENGLISH("en", "English", "English", "en-IN", "Hello!");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: TELUGU
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class AlphabetItem(
    val letter: String,
    val lower: String,
    val sound: String,
    val word: String,
    val wordTe: String,
    val wordTa: String,
    val wordHi: String,
    val pronTe: String,
    val pronTa: String,
    val pronHi: String,
    val sample: String,
    val sampleTe: String,
    val sampleTa: String,
    val sampleHi: String
) {
    fun meaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> wordTe
        AppLanguage.TAMIL -> wordTa
        AppLanguage.HINDI -> wordHi
        AppLanguage.ENGLISH -> word
    }

    fun pron(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> pronTe
        AppLanguage.TAMIL -> pronTa
        AppLanguage.HINDI -> pronHi
        AppLanguage.ENGLISH -> sound
    }

    fun sampleMeaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> sampleTe
        AppLanguage.TAMIL -> sampleTa
        AppLanguage.HINDI -> sampleHi
        AppLanguage.ENGLISH -> sample
    }
}

data class VocabItem(
    val id: String,
    val word: String,
    val category: String,
    val level: String,
    val icon: String,
    val te: String,
    val ta: String,
    val hi: String,
    val pronTe: String,
    val pronTa: String,
    val pronHi: String,
    val example: String,
    val usageTe: String,
    val usageTa: String,
    val usageHi: String
) {
    fun meaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> te
        AppLanguage.TAMIL -> ta
        AppLanguage.HINDI -> hi
        AppLanguage.ENGLISH -> {
            val clue = example.replace(Regex(Regex.escape(word), RegexOption.IGNORE_CASE), "___")
            if (clue != example) clue else "$word ($category)"
        }
    }

    fun pron(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> pronTe
        AppLanguage.TAMIL -> pronTa
        AppLanguage.HINDI -> pronHi
        AppLanguage.ENGLISH -> word
    }

    fun usage(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> usageTe
        AppLanguage.TAMIL -> usageTa
        AppLanguage.HINDI -> usageHi
        AppLanguage.ENGLISH -> "Category: $category • Level $level"
    }
}

data class WordBreakdown(
    val en: String,
    val te: String,
    val ta: String,
    val hi: String
) {
    fun meaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> te
        AppLanguage.TAMIL -> ta
        AppLanguage.HINDI -> hi
        AppLanguage.ENGLISH -> en
    }
}

data class TranslationEntry(
    val id: String,
    val category: String,
    val level: String,
    val english: String,
    val directLiteral: String,
    val formalEnglish: String,
    val informalEnglish: String,
    val inputTe: String,
    val inputTa: String,
    val inputHi: String,
    val pronTe: String,
    val pronTa: String,
    val pronHi: String,
    val usageTe: String,
    val usageTa: String,
    val usageHi: String,
    val grammarTe: String,
    val grammarTa: String,
    val grammarHi: String,
    val words: List<WordBreakdown>,
    val similar: List<String>,
    val keywords: List<String>
) {
    fun regionalSentence(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> inputTe
        AppLanguage.TAMIL -> inputTa
        AppLanguage.HINDI -> inputHi
        AppLanguage.ENGLISH -> english
    }

    fun pron(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> pronTe
        AppLanguage.TAMIL -> pronTa
        AppLanguage.HINDI -> pronHi
        AppLanguage.ENGLISH -> english
    }

    fun usage(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> usageTe
        AppLanguage.TAMIL -> usageTa
        AppLanguage.HINDI -> usageHi
        AppLanguage.ENGLISH -> "Polite: $formalEnglish"
    }

    fun grammar(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> grammarTe
        AppLanguage.TAMIL -> grammarTa
        AppLanguage.HINDI -> grammarHi
        AppLanguage.ENGLISH -> "Avoid literal phrasing (\"$directLiteral\"). Natural: \"$english\""
    }
}

sealed interface TranslationMatchResult {
    data class ExactOrCurated(val entry: TranslationEntry, val isApproximate: Boolean) : TranslationMatchResult
    data class PartialSuggestions(val query: String, val suggestions: List<TranslationEntry>, val matchedVocab: List<VocabItem>) : TranslationMatchResult
}

data class GrammarItem(
    val id: String,
    val topic: String,
    val level: String,
    val wrong: String,
    val correct: String,
    val options: List<String>,
    val rule: String,
    val expTe: String,
    val expTa: String,
    val expHi: String
) {
    fun explanation(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> expTe
        AppLanguage.TAMIL -> expTa
        AppLanguage.HINDI -> expHi
        AppLanguage.ENGLISH -> rule
    }
}

data class RoleplayOption(
    val text: String,
    val reply: String,
    val isBest: Boolean,
    val tip: String
)

data class RoleplayStep(
    val speaker: String,
    val line: String,
    val hintTe: String,
    val hintTa: String,
    val hintHi: String,
    val options: List<RoleplayOption>
) {
    fun hint(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> hintTe
        AppLanguage.TAMIL -> hintTa
        AppLanguage.HINDI -> hintHi
        AppLanguage.ENGLISH -> "Try: ${options.firstOrNull { it.isBest }?.text ?: options.firstOrNull()?.text.orEmpty()}"
    }
}

data class RoleplayScenario(
    val id: String,
    val title: String,
    val setting: String,
    val role: String,
    val partner: String,
    val level: String,
    val icon: String,
    val steps: List<RoleplayStep>
)

data class StoryPanel(
    val order: Int,
    val icon: String,
    val label: String,
    val sentence: String
)

data class StorySequence(
    val id: String,
    val title: String,
    val panels: List<StoryPanel>
)

data class DestinationItem(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val cefr: String,
    val requiredXp: Int,
    val category: String,
    val icon: String,
    val mapX: Float,
    val mapY: Float,
    val descTe: String,
    val descTa: String,
    val descHi: String
) {
    fun desc(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> descTe
        AppLanguage.TAMIL -> descTa
        AppLanguage.HINDI -> descHi
        AppLanguage.ENGLISH -> subtitle
    }
}

data class PronunciationItem(
    val word: String,
    val contrast: String,
    val sentence: String
)

data class PronunciationDrill(
    val id: String,
    val title: String,
    val pair: String,
    val tipTe: String,
    val tipTa: String,
    val tipHi: String,
    val items: List<PronunciationItem>
) {
    fun tip(lang: AppLanguage): String = when (lang) {
        AppLanguage.TELUGU -> tipTe
        AppLanguage.TAMIL -> tipTa
        AppLanguage.HINDI -> tipHi
        AppLanguage.ENGLISH -> "Focus on $pair. Listen slowly and repeat each sentence aloud."
    }
}

enum class SpeechFeedbackCategory(val label: String, val encouragement: String) {
    UNDERSTOOD("Sentence understood correctly", "Great job! Your words came through clearly."),
    PARTIAL("Some words were recognised", "Nice effort! Check the highlighted words and try once more."),
    TRY_CLEARER("Try speaking more clearly", "Take your time, speak a little slower, and try again."),
    TRY_AGAIN("Please try again", "No worries! Mistakes help you learn. Give it another go.")
}

data class WordDiff(val word: String, val matched: Boolean)

data class SpeechComparisonResult(
    val expected: String,
    val recognized: String,
    val category: SpeechFeedbackCategory,
    val wordDiffs: List<WordDiff>
)

data class DailyMissionDef(
    val key: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val xpReward: Int,
    val icon: String
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val icon: String
)

enum class GameType(
    val title: String,
    val subtitle: String,
    val icon: String,
    val accentIndex: Int
) {
    WORD_HUNTER("Word Hunter", "Pick the right English word", "search", 0),
    SENTENCE_BUILDER("Sentence Builder", "Arrange shuffled words", "view_module", 1),
    SPEAK_AND_WIN("Speak and Win", "Say it out loud to win", "mic", 2),
    LISTEN_DETECTIVE("Listen Detective", "Hear English & pick meaning", "hearing", 0),
    PICTURE_VOCAB("Picture Vocabulary", "Match visual clues & words", "image", 1),
    GRAMMAR_DETECTIVE("Grammar Detective", "Spot and fix mistakes", "rule", 2),
    MISSING_WORD("Missing Word", "Fill in the blank", "edit", 0),
    MATCH_PAIRS("Match the Pairs", "Link English & meaning", "compare_arrows", 1),
    FAST_FIVE("Fast Five", "5 quick rounds (timed/calm)", "bolt", 2),
    CONVERSATION_CHALLENGE("Conversation Challenge", "Choose real-life replies", "forum", 0),
    MEMORY_MASTER("Memory Master", "Flip & recall word pairs", "psychology", 1),
    STORY_BUILDER("Story Builder", "Order pictures into a story", "auto_stories", 2)
}

object StaticCatalogs {
    val dailyMissions = listOf(
        DailyMissionDef("mission_words", "Learn 5 Words", "Study 5 vocabulary cards", 5, 25, "menu_book"),
        DailyMissionDef("mission_speak", "Speak 3 Sentences", "Practise speaking in Speak Lab", 3, 30, "mic"),
        DailyMissionDef("mission_translate", "Translate 1 Thought", "Use My Language to English", 1, 20, "translate"),
        DailyMissionDef("mission_game", "Play 1 Game", "Finish any educational game", 1, 25, "sports_esports"),
        DailyMissionDef("mission_grammar", "Fix 3 Grammar Errors", "Solve Grammar Detective items", 3, 25, "rule"),
        DailyMissionDef("mission_roleplay", "1 Real-Life Roleplay", "Complete a conversation scene", 1, 35, "forum")
    )

    val achievements = listOf(
        AchievementDef("ach_first_word", "First English Word", "Learned your first word", "eco"),
        AchievementDef("ach_ten_words", "10 Words Strong", "Practised 10 vocabulary words", "star"),
        AchievementDef("ach_first_speak", "First Speaking Try", "Attempted speaking out loud", "mic"),
        AchievementDef("ach_first_translate", "Thought Bridge", "Used My Language to English", "translate"),
        AchievementDef("ach_first_game", "Game Starter", "Completed your first game", "sports_esports"),
        AchievementDef("ach_first_roleplay", "First Conversation", "Finished a real-life roleplay", "forum"),
        AchievementDef("ach_grammar_star", "Grammar Detective", "Solved 5 grammar fixes", "rule"),
        AchievementDef("ach_streak_3", "3-Day Habit", "Learned 3 days in a row", "local_fire_department"),
        AchievementDef("ach_streak_7", "7-Day Streak", "A full week of learning!", "whatshot"),
        AchievementDef("ach_xp_100", "Century Learner", "Earned 100 total XP", "workspace_premium"),
        AchievementDef("ach_xp_300", "Rising Speaker", "Earned 300 total XP", "trending_up"),
        AchievementDef("ach_champion", "English Champion", "Earned 750 total XP", "emoji_events")
    )

    fun levelFromXp(xp: Int): Int = (xp / 100) + 1
    fun xpIntoLevel(xp: Int): Int = xp % 100
}
