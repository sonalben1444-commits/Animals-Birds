package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val animalId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // Guess the Animal, Guess the Sound, Card Match, Memory Game, Daily Challenge
    val score: Int,
    val total: Int,
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val stars: Int = 0,
    val level: Int = 1,
    val dailyChallengeCompletedDate: String = "" // YYYY-MM-DD format
)

@Entity(tableName = "study_history")
data class StudyHistoryEntity(
    @PrimaryKey val animalId: String,
    val timestamp: Long = System.currentTimeMillis()
)
