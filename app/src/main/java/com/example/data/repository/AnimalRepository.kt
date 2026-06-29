package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class AnimalRepository(
    private val db: AppDatabase,
    private val context: Context
) {
    private val favoritesDao = db.favoritesDao()
    private val quizScoresDao = db.quizScoresDao()
    private val userProgressDao = db.userProgressDao()
    private val studyHistoryDao = db.studyHistoryDao()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // --- Static Animal Data Access ---
    fun getAllAnimals(): List<Animal> = AnimalData.list

    fun getAnimalById(id: String): Animal? = AnimalData.list.find { it.id == id }

    fun getAnimalsByCategory(category: String): List<Animal> {
        return AnimalData.list.filter { it.category.equals(category, ignoreCase = true) }
    }

    fun searchAnimals(query: String, lang: String): List<Animal> {
        if (query.isBlank()) return AnimalData.list
        val lowerQuery = query.lowercase(Locale.getDefault())
        return AnimalData.list.filter { animal ->
            animal.getName(lang).lowercase(Locale.getDefault()).contains(lowerQuery) ||
            animal.id.contains(lowerQuery) ||
            animal.category.lowercase(Locale.getDefault()).contains(lowerQuery) ||
            animal.lifestyle.lowercase(Locale.getDefault()).contains(lowerQuery) ||
            animal.diet.lowercase(Locale.getDefault()).contains(lowerQuery) ||
            animal.getEat(lang).lowercase(Locale.getDefault()).contains(lowerQuery) ||
            animal.getLive(lang).lowercase(Locale.getDefault()).contains(lowerQuery)
        }
    }

    // --- Favorites ---
    val allFavorites: Flow<List<Animal>> = favoritesDao.getAllFavorites().map { entities ->
        entities.mapNotNull { entity -> getAnimalById(entity.animalId) }
    }

    fun isFavorite(id: String): Flow<Boolean> = favoritesDao.isFavoriteFlow(id)

    suspend fun toggleFavorite(id: String) = withContext(Dispatchers.IO) {
        if (favoritesDao.isFavorite(id)) {
            favoritesDao.deleteFavorite(FavoriteEntity(id))
        } else {
            favoritesDao.insertFavorite(FavoriteEntity(id))
        }
    }

    // --- History ---
    val studyHistory: Flow<List<Pair<Animal, Long>>> = studyHistoryDao.getAllHistory().map { entities ->
        entities.mapNotNull { entity ->
            val animal = getAnimalById(entity.animalId)
            if (animal != null) animal to entity.timestamp else null
        }
    }

    suspend fun registerAnimalView(id: String) = withContext(Dispatchers.IO) {
        studyHistoryDao.insertHistory(StudyHistoryEntity(id))
        awardXp(10) // 10 XP for reading about an animal
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        studyHistoryDao.clearHistory()
    }

    // --- Quiz Scores ---
    val allQuizScores: Flow<List<QuizScoreEntity>> = quizScoresDao.getAllQuizScores()

    suspend fun saveQuizScore(category: String, score: Int, total: Int) = withContext(Dispatchers.IO) {
        quizScoresDao.insertScore(QuizScoreEntity(category = category, score = score, total = total))
        // Award XP: 20 XP per correct answer + 10 XP participation
        val xpEarned = (score * 20) + 10
        awardXp(xpEarned)
    }

    // --- User Progress & Gamification ---
    val userProgress: Flow<UserProgressEntity> = userProgressDao.getUserProgress().map { it ?: UserProgressEntity() }

    suspend fun awardXp(amount: Int) = withContext(Dispatchers.IO) {
        val currentProgress = userProgressDao.getUserProgressSync() ?: UserProgressEntity()
        val newXp = currentProgress.xp + amount
        
        // Simple level threshold: every 100 XP is a level
        val newLevel = (newXp / 100) + 1
        val isLevelUp = newLevel > currentProgress.level
        val newStars = currentProgress.stars + if (isLevelUp) 5 else 0 // 5 stars bonus for level up

        userProgressDao.insertOrUpdateProgress(
            currentProgress.copy(
                xp = newXp,
                level = newLevel,
                stars = newStars + (amount / 10) // 1 star per 10 XP
            )
        )
    }

    suspend fun completeDailyChallenge() = withContext(Dispatchers.IO) {
        val currentProgress = userProgressDao.getUserProgressSync() ?: UserProgressEntity()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        if (currentProgress.dailyChallengeCompletedDate != today) {
            val newProgress = currentProgress.copy(
                xp = currentProgress.xp + 50, // 50 XP bonus
                stars = currentProgress.stars + 10, // 10 stars bonus
                dailyChallengeCompletedDate = today
            )
            userProgressDao.insertOrUpdateProgress(newProgress)
            return@withContext true
        }
        return@withContext false
    }

    // --- Gemini AI Explorer ---
    suspend fun exploreAnimalWithAI(animalName: String, lang: String): AiExploreResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext AiExploreResult.Error(
                if (lang == "hi") "कृपया ऐप सेटिंग्स में मिथुन (Gemini) एपीआई कुंजी जोड़ें।"
                else if (lang == "gu") "કૃપા કરીને એપ્લિકેશન સેટિંગ્સમાં જેમિની (Gemini) API કી ઉમેરો."
                else "Please configure the Gemini API key in the secrets panel to use AI Explorer!"
            )
        }

        val promptLanguage = when (lang) {
            "hi" -> "Hindi (हिंदी)"
            "gu" -> "Gujarati (ગુજરાતી)"
            else -> "English"
        }

        val prompt = """
            You are a playful, child-friendly AI helper in the "Animal & Bird World" kids educational app.
            Teach kids (aged 6 to 11) about this animal: "$animalName".
            Generate accurate, interesting, and humorous facts suitable for a primary school student.
            Respond strictly in the language: $promptLanguage.
            You MUST return the response strictly as a single JSON object with these keys:
            - name: (translated name of the animal)
            - emoji: (one matching emoji, e.g., 🦁)
            - description: (a simple, 2-3 sentence overview using words easy for kids to understand)
            - interestingFact: (one amazing mind-blowing fact about this animal)
            - funFact: (one cute, funny, or humorous fact)
            - diet: (one word: Herbivore, Carnivore, or Omnivore)
            - lifestyle: (one word: Wild or Domestic)
            - live: (where it lives, e.g. "African Savannas")
            - soundText: (onomatopoeic sound it makes, e.g., "Roar!", "Trumpet!", "Meow!")
            
            Do not include any markdown formatting like ```json or ```, return only the raw JSON.
        """.trimIndent()

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            
            // Build the standard JSON request
            val partsObj = JSONObject().put("text", prompt)
            val partsArray = JSONArray().put(partsObj)
            val contentObj = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObj)
            
            // Add JSON response constraint
            val responseFormatText = JSONObject().put("mimeType", "application/json")
            val responseFormat = JSONObject().put("responseFormat", responseFormatText)
            
            val requestBodyJson = JSONObject()
                .put("contents", contentsArray)
                .put("generationConfig", responseFormat)
                .toString()

            val request = Request.Builder()
                .url(url)
                .post(requestBodyJson.toRequestBody("application/json".toMediaType()))
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext AiExploreResult.Error("API returned error code ${response.code}")
            }

            val bodyString = response.body?.string() ?: return@withContext AiExploreResult.Error("Empty response body")
            Log.d("AnimalRepo", "AI Response: $bodyString")

            val responseJson = JSONObject(bodyString)
            val text = responseJson
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            val animalJson = JSONObject(text.trim())
            
            val result = AiExploreResult.Success(
                name = animalJson.optString("name", animalName),
                emoji = animalJson.optString("emoji", "🐾"),
                description = animalJson.optString("description", "A very cool creature!"),
                interestingFact = animalJson.optString("interestingFact", "It is unique."),
                funFact = animalJson.optString("funFact", "It likes to play!"),
                diet = animalJson.optString("diet", "Omnivore"),
                lifestyle = animalJson.optString("lifestyle", "Wild"),
                live = animalJson.optString("live", "Earth"),
                soundText = animalJson.optString("soundText", "Squeak!")
            )
            
            // Award XP for discovering a new animal with AI
            awardXp(15)
            
            result
        } catch (e: Exception) {
            Log.e("AnimalRepo", "AI generation failed", e)
            AiExploreResult.Error("Failed to explore: ${e.localizedMessage}")
        }
    }
}

sealed interface AiExploreResult {
    data class Success(
        val name: String,
        val emoji: String,
        val description: String,
        val interestingFact: String,
        val funFact: String,
        val diet: String,
        val lifestyle: String,
        val live: String,
        val soundText: String
    ) : AiExploreResult
    
    data class Error(val message: String) : AiExploreResult
}
