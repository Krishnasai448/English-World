package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        GameResultEntity::class,
        VocabularyProgressEntity::class,
        SavedSentenceEntity::class,
        MistakeEntity::class,
        SpeakingAttemptEntity::class,
        AchievementEntity::class,
        DailyMissionProgressEntity::class,
        XpHistoryEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun gameResultDao(): GameResultDao
    abstract fun vocabularyProgressDao(): VocabularyProgressDao
    abstract fun savedSentenceDao(): SavedSentenceDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun speakingAttemptDao(): SpeakingAttemptDao
    abstract fun achievementDao(): AchievementDao
    abstract fun dailyMissionDao(): DailyMissionDao
    abstract fun xpHistoryDao(): XpHistoryDao
    abstract fun syncQueueDao(): SyncQueueDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "englishworld_local.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
