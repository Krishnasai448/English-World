package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :id LIMIT 1")
    suspend fun getById(id: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LessonProgressEntity)
}

@Dao
interface GameResultDao {
    @Query("SELECT * FROM game_results ORDER BY playedAt DESC LIMIT 50")
    fun observeRecent(): Flow<List<GameResultEntity>>

    @Query("SELECT COUNT(*) FROM game_results")
    fun observeTotalCount(): Flow<Int>

    @Insert
    suspend fun insert(entity: GameResultEntity)
}

@Dao
interface VocabularyProgressDao {
    @Query("SELECT * FROM vocabulary_progress ORDER BY lastReviewedAt DESC")
    fun observeAll(): Flow<List<VocabularyProgressEntity>>

    @Query("SELECT * FROM vocabulary_progress WHERE wordId = :wordId LIMIT 1")
    suspend fun getByWordId(wordId: String): VocabularyProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: VocabularyProgressEntity)
}

@Dao
interface SavedSentenceDao {
    @Query("SELECT * FROM saved_sentences ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<SavedSentenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavedSentenceEntity)

    @Query("DELETE FROM saved_sentences WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistakes ORDER BY lastMadeAt DESC")
    fun observeAll(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MistakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MistakeEntity)

    @Query("DELETE FROM mistakes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SpeakingAttemptDao {
    @Query("SELECT * FROM speaking_attempts ORDER BY createdAt DESC LIMIT 40")
    fun observeRecent(): Flow<List<SpeakingAttemptEntity>>

    @Query("SELECT COUNT(*) FROM speaking_attempts")
    fun observeTotalCount(): Flow<Int>

    @Insert
    suspend fun insert(entity: SpeakingAttemptEntity)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY unlockedAt DESC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM achievements WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: AchievementEntity)
}

@Dao
interface DailyMissionDao {
    @Query("SELECT * FROM daily_mission_progress WHERE dateIso = :dateIso")
    fun observeForDate(dateIso: String): Flow<List<DailyMissionProgressEntity>>

    @Query("SELECT * FROM daily_mission_progress WHERE missionKey = :key AND dateIso = :dateIso LIMIT 1")
    suspend fun get(key: String, dateIso: String): DailyMissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyMissionProgressEntity)
}

@Dao
interface XpHistoryDao {
    @Query("SELECT EXISTS(SELECT 1 FROM xp_history WHERE sourceKey = :key)")
    suspend fun exists(key: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: XpHistoryEntity)

    @Query("SELECT COALESCE(SUM(xpAmount), 0) FROM xp_history")
    fun observeTotalXp(): Flow<Int>
}

@Dao
interface SyncQueueDao {
    @Query("SELECT COUNT(*) FROM sync_queue WHERE synced = 0")
    fun observePendingCount(): Flow<Int>

    @Insert
    suspend fun insert(entity: SyncQueueEntity)
}
