package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val destinationId: String,
    val score: Int,
    val bestScore: Int,
    val completed: Boolean,
    val attempts: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_results")
data class GameResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameType: String,
    val score: Int,
    val totalQuestions: Int,
    val xpAwarded: Int,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocabulary_progress")
data class VocabularyProgressEntity(
    @PrimaryKey val wordId: String,
    val masteryLevel: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val isSaved: Boolean = false,
    val lastReviewedAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_sentences")
data class SavedSentenceEntity(
    @PrimaryKey val id: String,
    val english: String,
    val regionalLanguage: String,
    val regionalText: String,
    val pronunciation: String,
    val note: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey val id: String,
    val prompt: String,
    val wrongAnswer: String,
    val correctAnswer: String,
    val category: String,
    val explanationTe: String,
    val explanationTa: String,
    val explanationHi: String,
    val mistakeCount: Int = 1,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastMadeAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "speaking_attempts")
data class SpeakingAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetText: String,
    val recognizedText: String,
    val category: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_mission_progress", primaryKeys = ["missionKey", "dateIso"])
data class DailyMissionProgressEntity(
    val missionKey: String,
    val dateIso: String,
    val progressCount: Int = 0,
    val targetCount: Int = 1,
    val completed: Boolean = false,
    val xpAwarded: Boolean = false
)

@Entity(tableName = "xp_history")
data class XpHistoryEntity(
    @PrimaryKey val sourceKey: String,
    val xpAmount: Int,
    val awardedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
