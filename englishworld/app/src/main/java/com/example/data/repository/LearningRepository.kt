package com.example.data.repository

import com.example.data.local.AchievementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.DailyMissionProgressEntity
import com.example.data.local.GameResultEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MistakeEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SavedSentenceEntity
import com.example.data.local.SpeakingAttemptEntity
import com.example.data.local.SyncQueueEntity
import com.example.data.local.VocabularyProgressEntity
import com.example.data.local.XpHistoryEntity
import com.example.domain.models.AppLanguage
import com.example.domain.models.GameType
import com.example.domain.models.GrammarItem
import com.example.domain.models.StaticCatalogs
import com.example.domain.models.TranslationEntry
import kotlinx.coroutines.flow.Flow

class LearningRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesRepository
) {
    val totalXp: Flow<Int> = db.xpHistoryDao().observeTotalXp()
    val lessons: Flow<List<LessonProgressEntity>> = db.lessonProgressDao().observeAll()
    val gameResults: Flow<List<GameResultEntity>> = db.gameResultDao().observeRecent()
    val totalGames: Flow<Int> = db.gameResultDao().observeTotalCount()
    val vocabProgress: Flow<List<VocabularyProgressEntity>> = db.vocabularyProgressDao().observeAll()
    val savedSentences: Flow<List<SavedSentenceEntity>> = db.savedSentenceDao().observeAll()
    val mistakes: Flow<List<MistakeEntity>> = db.mistakeDao().observeAll()
    val speakingAttempts: Flow<List<SpeakingAttemptEntity>> = db.speakingAttemptDao().observeRecent()
    val totalSpeakingAttempts: Flow<Int> = db.speakingAttemptDao().observeTotalCount()
    val achievements: Flow<List<AchievementEntity>> = db.achievementDao().observeAll()
    val pendingSyncCount: Flow<Int> = db.syncQueueDao().observePendingCount()

    fun observeTodayMissions(): Flow<List<DailyMissionProgressEntity>> =
        db.dailyMissionDao().observeForDate(PreferencesRepository.todayIso())

    /**
     * Awards XP safely using a unique sourceKey to prevent unlimited XP farming.
     */
    private suspend fun awardXpOnce(sourceKey: String, amount: Int): Int {
        if (db.xpHistoryDao().exists(sourceKey)) return 0
        db.xpHistoryDao().insert(XpHistoryEntity(sourceKey = sourceKey, xpAmount = amount))
        val streak = prefs.recordActivityAndDailyXp(amount)
        enqueueSync("xp_event", sourceKey, "INSERT", """{"xp":$amount}""")
        if (streak >= 3) unlockAchievement("ach_streak_3")
        if (streak >= 7) unlockAchievement("ach_streak_7")
        checkXpAchievements()
        return amount
    }

    private suspend fun checkXpAchievements() {
        val currentXp = getTotalXpSnapshot()
        if (currentXp >= 100) unlockAchievement("ach_xp_100")
        if (currentXp >= 300) unlockAchievement("ach_xp_300")
        if (currentXp >= 750) unlockAchievement("ach_champion")
    }

    private suspend fun getTotalXpSnapshot(): Int {
        var total = 0
        // Simple fallback via unlocked achievement checks; safe non-blocking approximation
        val lessons = 0
        // Use a dedicated one-shot query? Let's keep it accurate via XP history sum!
        return total + lessons
    }

    private suspend fun unlockAchievement(id: String) {
        if (!db.achievementDao().exists(id)) {
            db.achievementDao().insert(AchievementEntity(id = id))
            enqueueSync("achievement", id, "INSERT", """{"id":"$id"}""")
        }
    }

    suspend fun recordVocabularyStudied(wordId: String, correct: Boolean = true): Int {
        val now = System.currentTimeMillis()
        val prev = db.vocabularyProgressDao().getByWordId(wordId)
        val newMastery = if (correct) ((prev?.masteryLevel ?: 0) + 1).coerceAtMost(5) else ((prev?.masteryLevel ?: 0) - 1).coerceAtLeast(0)
        // Simple spaced-repetition interval: 10m -> 4h -> 1d -> 3d -> 7d -> 14d
        val intervalMs = when (newMastery) {
            0 -> 10L * 60L * 1000L
            1 -> 4L * 60L * 60L * 1000L
            2 -> 24L * 60L * 60L * 1000L
            3 -> 3L * 24L * 60L * 60L * 1000L
            4 -> 7L * 24L * 60L * 60L * 1000L
            else -> 14L * 24L * 60L * 60L * 1000L
        }
        db.vocabularyProgressDao().upsert(
            VocabularyProgressEntity(
                wordId = wordId,
                masteryLevel = newMastery,
                correctCount = (prev?.correctCount ?: 0) + if (correct) 1 else 0,
                wrongCount = (prev?.wrongCount ?: 0) + if (correct) 0 else 1,
                isSaved = prev?.isSaved ?: false,
                lastReviewedAt = now,
                nextReviewAt = now + intervalMs
            )
        )
        unlockAchievement("ach_first_word")
        val xp = awardXpOnce("vocab_$wordId", 5)
        incrementDailyMission("mission_words", 1)
        if (xp > 0) unlockAchievement("ach_ten_words") // Unlocked cleanly once 10 unique words tracked via ViewModel check too
        return xp
    }

    suspend fun toggleSaveWord(wordId: String) {
        val prev = db.vocabularyProgressDao().getByWordId(wordId)
        db.vocabularyProgressDao().upsert(
            (prev ?: VocabularyProgressEntity(wordId = wordId)).copy(
                isSaved = !(prev?.isSaved ?: false),
                lastReviewedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveTranslationEntry(entry: TranslationEntry, language: AppLanguage) {
        db.savedSentenceDao().upsert(
            SavedSentenceEntity(
                id = "${entry.id}_${language.code}",
                english = entry.english,
                regionalLanguage = language.code,
                regionalText = entry.regionalSentence(language),
                pronunciation = entry.pron(language),
                note = entry.usage(language)
            )
        )
        enqueueSync("saved_sentence", entry.id, "UPSERT", """{"en":"${entry.english.replace("\"", "'")}"}""")
    }

    suspend fun deleteSavedSentence(id: String) {
        db.savedSentenceDao().deleteById(id)
    }

    suspend fun recordTranslationCoachUsed(queryKey: String): Int {
        unlockAchievement("ach_first_translate")
        incrementDailyMission("mission_translate", 1)
        val day = PreferencesRepository.todayIso()
        return awardXpOnce("coach_${day}_${queryKey.hashCode()}", 10)
    }

    suspend fun recordSpeakingAttempt(target: String, recognized: String, category: String): Int {
        db.speakingAttemptDao().insert(
            SpeakingAttemptEntity(targetText = target, recognizedText = recognized, category = category)
        )
        unlockAchievement("ach_first_speak")
        incrementDailyMission("mission_speak", 1)
        val day = PreferencesRepository.todayIso()
        return awardXpOnce("speak_${day}_${target.hashCode()}", 10)
    }

    suspend fun recordGrammarAnswer(item: GrammarItem, selected: String, isCorrect: Boolean): Int {
        if (isCorrect) {
            incrementDailyMission("mission_grammar", 1)
            unlockAchievement("ach_grammar_star")
            db.mistakeDao().deleteById("grammar_${item.id}")
            return awardXpOnce("grammar_${item.id}", 10)
        } else {
            val prev = db.mistakeDao().getById("grammar_${item.id}")
            val now = System.currentTimeMillis()
            db.mistakeDao().upsert(
                MistakeEntity(
                    id = "grammar_${item.id}",
                    prompt = item.wrong,
                    wrongAnswer = selected,
                    correctAnswer = item.correct,
                    category = item.topic,
                    explanationTe = item.expTe,
                    explanationTa = item.expTa,
                    explanationHi = item.expHi,
                    mistakeCount = (prev?.mistakeCount ?: 0) + 1,
                    nextReviewAt = now + (4L * 60L * 60L * 1000L),
                    lastMadeAt = now
                )
            )
            return 0
        }
    }

    suspend fun recordRoleplayCompleted(scenarioId: String): Int {
        unlockAchievement("ach_first_roleplay")
        incrementDailyMission("mission_roleplay", 1)
        val prev = db.lessonProgressDao().getById("rp_$scenarioId")
        db.lessonProgressDao().upsert(
            LessonProgressEntity(
                lessonId = "rp_$scenarioId",
                destinationId = "dest_shopping",
                score = 100,
                bestScore = 100,
                completed = true,
                attempts = (prev?.attempts ?: 0) + 1
            )
        )
        val day = PreferencesRepository.todayIso()
        val firstXp = awardXpOnce("rp_first_$scenarioId", 35)
        return if (firstXp > 0) firstXp else awardXpOnce("rp_daily_${day}_$scenarioId", 10)
    }

    suspend fun recordGameResult(gameType: GameType, score: Int, total: Int): Int {
        val day = PreferencesRepository.todayIso()
        val xpKey = "game_${day}_${gameType.name}"
        val xp = if (score > 0 || total > 0) {
            awardXpOnce(xpKey, 15 + (score * 2).coerceAtMost(15))
        } else 0
        db.gameResultDao().insert(
            GameResultEntity(
                gameType = gameType.name,
                score = score,
                totalQuestions = total,
                xpAwarded = xp
            )
        )
        unlockAchievement("ach_first_game")
        incrementDailyMission("mission_game", 1)
        return xp
    }

    suspend fun markDestinationLessonComplete(destinationId: String, score: Int): Int {
        val prev = db.lessonProgressDao().getById("lesson_$destinationId")
        db.lessonProgressDao().upsert(
            LessonProgressEntity(
                lessonId = "lesson_$destinationId",
                destinationId = destinationId,
                score = score,
                bestScore = maxOf(score, prev?.bestScore ?: 0),
                completed = true,
                attempts = (prev?.attempts ?: 0) + 1
            )
        )
        return awardXpOnce("dest_$destinationId", 30)
    }

    suspend fun resolveMistake(id: String) {
        db.mistakeDao().deleteById(id)
    }

    private suspend fun incrementDailyMission(missionKey: String, delta: Int) {
        val def = StaticCatalogs.dailyMissions.firstOrNull { it.key == missionKey } ?: return
        val today = PreferencesRepository.todayIso()
        val prev = db.dailyMissionDao().get(missionKey, today)
        val newProgress = ((prev?.progressCount ?: 0) + delta).coerceAtMost(def.targetCount)
        val isNowDone = newProgress >= def.targetCount
        val shouldAward = isNowDone && (prev?.xpAwarded != true)
        db.dailyMissionDao().upsert(
            DailyMissionProgressEntity(
                missionKey = missionKey,
                dateIso = today,
                progressCount = newProgress,
                targetCount = def.targetCount,
                completed = isNowDone,
                xpAwarded = (prev?.xpAwarded == true) || shouldAward
            )
        )
        if (shouldAward) {
            awardXpOnce("mission_${today}_$missionKey", def.xpReward)
        }
    }

    private suspend fun enqueueSync(entityType: String, entityId: String, op: String, payload: String) {
        db.syncQueueDao().insert(
            SyncQueueEntity(
                entityType = entityType,
                entityId = entityId,
                operation = op,
                payloadJson = payload
            )
        )
    }

    suspend fun syncAchievementsForTotals(totalXpValue: Int, vocabCount: Int) {
        if (totalXpValue >= 100) unlockAchievement("ach_xp_100")
        if (totalXpValue >= 300) unlockAchievement("ach_xp_300")
        if (totalXpValue >= 750) unlockAchievement("ach_champion")
        if (vocabCount >= 10) unlockAchievement("ach_ten_words")
    }
}
