package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.models.AppLanguage
import com.example.domain.models.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "englishworld_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val displayName: String = "Learner",
    val language: AppLanguage = AppLanguage.TELUGU,
    val learningLevel: String = "Absolute Beginner",
    val learningGoal: String = "Daily conversations",
    val dailyGoalMinutes: Int = 10,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val largeText: Boolean = false,
    val reducedMotion: Boolean = false,
    val simpleMode: Boolean = false,
    val soundMuted: Boolean = false,
    val speechRate: Float = 0.9f,
    val streakCount: Int = 0,
    val lastActiveDate: String = "",
    val dailyXpToday: Int = 0,
    val dailyXpDate: String = "",
    val preferredReminderTime: String = "7:00 PM"
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val LANGUAGE = stringPreferencesKey("language")
        val LEVEL = stringPreferencesKey("level")
        val GOAL = stringPreferencesKey("goal")
        val DAILY_MINUTES = intPreferencesKey("daily_minutes")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val SIMPLE_MODE = booleanPreferencesKey("simple_mode")
        val SOUND_MUTED = booleanPreferencesKey("sound_muted")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val STREAK = intPreferencesKey("streak")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val DAILY_XP = intPreferencesKey("daily_xp")
        val DAILY_XP_DATE = stringPreferencesKey("daily_xp_date")
        val REMINDER_TIME = stringPreferencesKey("reminder_time")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { p ->
        val today = todayIso()
        val savedDailyDate = p[Keys.DAILY_XP_DATE] ?: ""
        UserPreferences(
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            displayName = p[Keys.DISPLAY_NAME] ?: "Learner",
            language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: "te"),
            learningLevel = p[Keys.LEVEL] ?: "Absolute Beginner",
            learningGoal = p[Keys.GOAL] ?: "Daily conversations",
            dailyGoalMinutes = p[Keys.DAILY_MINUTES] ?: 10,
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
            largeText = p[Keys.LARGE_TEXT] ?: false,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            simpleMode = p[Keys.SIMPLE_MODE] ?: false,
            soundMuted = p[Keys.SOUND_MUTED] ?: false,
            speechRate = p[Keys.SPEECH_RATE] ?: 0.9f,
            streakCount = p[Keys.STREAK] ?: 0,
            lastActiveDate = p[Keys.LAST_ACTIVE_DATE] ?: "",
            dailyXpToday = if (savedDailyDate == today) p[Keys.DAILY_XP] ?: 0 else 0,
            dailyXpDate = savedDailyDate,
            preferredReminderTime = p[Keys.REMINDER_TIME] ?: "7:00 PM"
        )
    }

    suspend fun completeOnboarding(
        language: AppLanguage,
        level: String,
        goal: String,
        dailyMinutes: Int,
        name: String
    ) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_DONE] = true
            p[Keys.LANGUAGE] = language.code
            p[Keys.LEVEL] = level
            p[Keys.GOAL] = goal
            p[Keys.DAILY_MINUTES] = dailyMinutes
            p[Keys.DISPLAY_NAME] = name.trim().ifBlank { "Learner" }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[Keys.DISPLAY_NAME] = name.trim().ifBlank { "Learner" } }
    }

    suspend fun setLearningLevel(level: String) {
        context.dataStore.edit { it[Keys.LEVEL] = level }
    }

    suspend fun setLearningGoal(goal: String) {
        context.dataStore.edit { it[Keys.GOAL] = goal }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_MINUTES] = minutes }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLargeText(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setSimpleMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SIMPLE_MODE] = enabled }
    }

    suspend fun setSoundMuted(muted: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_MUTED] = muted }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.3f) }
    }

    suspend fun setReminderTime(time: String) {
        context.dataStore.edit { it[Keys.REMINDER_TIME] = time }
    }

    suspend fun recordActivityAndDailyXp(xpGained: Int): Int {
        var newStreak = 1
        context.dataStore.edit { p ->
            val today = todayIso()
            val last = p[Keys.LAST_ACTIVE_DATE] ?: ""
            val currentStreak = p[Keys.STREAK] ?: 0
            newStreak = when {
                last == today -> currentStreak.coerceAtLeast(1)
                last == yesterdayIso() -> currentStreak + 1
                else -> 1 // Kind handling: no harsh penalty, restart fresh gently!
            }
            p[Keys.LAST_ACTIVE_DATE] = today
            p[Keys.STREAK] = newStreak
            val prevDaily = if (p[Keys.DAILY_XP_DATE] == today) p[Keys.DAILY_XP] ?: 0 else 0
            p[Keys.DAILY_XP_DATE] = today
            p[Keys.DAILY_XP] = prevDaily + xpGained
        }
        return newStreak
    }

    companion object {
        fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun yesterdayIso(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }
    }
}
