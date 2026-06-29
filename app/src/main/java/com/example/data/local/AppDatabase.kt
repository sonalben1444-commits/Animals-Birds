package com.example.data.local

import androidx.room.*
import com.example.data.model.FavoriteEntity
import com.example.data.model.QuizScoreEntity
import com.example.data.model.UserProgressEntity
import com.example.data.model.StudyHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorites ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE animalId = :id)")
    fun isFavoriteFlow(id: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE animalId = :id)")
    suspend fun isFavorite(id: String): Boolean
}

@Dao
interface QuizScoresDao {
    @Query("SELECT * FROM quiz_scores ORDER BY date DESC")
    fun getAllQuizScores(): Flow<List<QuizScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: QuizScoreEntity)
}

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getUserProgressSync(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: UserProgressEntity)
}

@Dao
interface StudyHistoryDao {
    @Query("SELECT * FROM study_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<StudyHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: StudyHistoryEntity)

    @Query("DELETE FROM study_history")
    suspend fun clearHistory()
}

@Database(
    entities = [
        FavoriteEntity::class, 
        QuizScoreEntity::class, 
        UserProgressEntity::class, 
        StudyHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoritesDao(): FavoritesDao
    abstract fun quizScoresDao(): QuizScoresDao
    abstract fun userProgressDao(): UserProgressDao
    abstract fun studyHistoryDao(): StudyHistoryDao
}
