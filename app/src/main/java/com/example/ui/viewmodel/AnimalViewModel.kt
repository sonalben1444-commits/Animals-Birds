package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.model.Animal
import com.example.data.model.QuizScoreEntity
import com.example.data.model.UserProgressEntity
import com.example.data.repository.AiExploreResult
import com.example.data.repository.AnimalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AnimalViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "animal_bird_world_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = AnimalRepository(db, application)

    // --- State: Language ---
    private val _selectedLanguage = MutableStateFlow("en") // "en", "hi", "gu"
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    // --- State: Search and Animals ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    // Combined Flow for Animals filtering (Search query + selected Category)
    val filteredAnimals: StateFlow<List<Animal>> = combine(
        _searchQuery,
        _selectedCategory,
        _selectedLanguage
    ) { query, category, lang ->
        val results = if (category != null) {
            repository.getAnimalsByCategory(category)
        } else {
            repository.getAllAnimals()
        }

        if (query.isBlank()) {
            results
        } else {
            val lowerQuery = query.lowercase(Locale.getDefault())
            results.filter { animal ->
                animal.getName(lang).lowercase(Locale.getDefault()).contains(lowerQuery) ||
                animal.category.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                animal.lifestyle.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                animal.diet.lowercase(Locale.getDefault()).contains(lowerQuery) ||
                animal.getLive(lang).lowercase(Locale.getDefault()).contains(lowerQuery)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getAllAnimals())

    // --- State: Favorites ---
    val favoriteAnimals: StateFlow<List<Animal>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State: Study History ---
    val studyHistory: StateFlow<List<Pair<Animal, Long>>> = repository.studyHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State: User Progression ---
    val userProgress: StateFlow<UserProgressEntity> = repository.userProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProgressEntity())

    // --- State: Quiz History ---
    val quizScores: StateFlow<List<QuizScoreEntity>> = repository.allQuizScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State: Adventure Mode Completed Missions ---
    private val prefs = application.getSharedPreferences("adventure_mode_prefs", Context.MODE_PRIVATE)
    private val _completedMissions = MutableStateFlow<Set<String>>(emptySet())
    val completedMissions: StateFlow<Set<String>> = _completedMissions.asStateFlow()

    private val _dailyQuizCompletedToday = MutableStateFlow(false)
    val dailyQuizCompletedToday: StateFlow<Boolean> = _dailyQuizCompletedToday.asStateFlow()

    private val _dailyMissionCompletedToday = MutableStateFlow(false)
    val dailyMissionCompletedToday: StateFlow<Boolean> = _dailyMissionCompletedToday.asStateFlow()

    // --- State: Daily Missions ---
    private val _dailyMissions = MutableStateFlow<List<DailyMission>>(emptyList())
    val dailyMissions: StateFlow<List<DailyMission>> = _dailyMissions.asStateFlow()

    private val missionPool = listOf(
        DailyMission("learn_wild", "Learn about a Wild Animal 🦁", "एक जंगली जानवर के बारे में जानें 🦁", "એક જંગલી પ્રાણી વિશે જાણો 🦁"),
        DailyMission("learn_bird", "Find and learn about a Bird 🐦", "एक पक्षी के बारे में जानें 🐦", "એક પક્ષી વિશે જાણો 🐦"),
        DailyMission("learn_sea", "Learn about a Sea Creature 🐬", "एक समुद्री जीव के बारे में जानें 🐬", "એક દરિયાઈ જીવ વિશે જાણો 🐬"),
        DailyMission("learn_farm", "Learn about a Farm Animal 🐮", "एक पालतू/फार्म जानवर के बारे में जानें 🐮", "એક પાલતુ/ફાર્મ પ્રાણી વિશે જાણો 🐮"),
        DailyMission("take_quiz", "Complete any Quiz 🎮", "कोई भी क्विज़ खेलें 🎮", "કોઈ પણ ક્વિઝ રમો 🎮"),
        DailyMission("favorite_animal", "Favorite any animal ❤️", "किसी भी जानवर को पसंदीदा बनाएं ❤️", "કોઈપણ પ્રાણીને મનપસંદ બનાવો ❤️"),
        DailyMission("ai_explore", "Use AI Explorer 🤖", "एआई एक्सप्लोरर का उपयोग करें 🤖", "એઆઈ એક્સપ્લોરરનો ઉપયોગ કરો 🤖"),
        DailyMission("listen_sound", "Listen to an animal sound 🔊", "जानवर की आवाज़ सुनें 🔊", "પ્રાણીનો અવાજ સાંભળો 🔊")
    )

    fun generateDailyMissions() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val savedDate = prefs.getString("daily_missions_date", "") ?: ""
        
        if (savedDate != today) {
            val shuffled = missionPool.shuffled()
            val selectedMissions = shuffled.take(3)
            
            val editor = prefs.edit()
            editor.putString("daily_missions_date", today)
            selectedMissions.forEachIndexed { index, mission ->
                editor.putString("daily_mission_${index + 1}_id", mission.id)
                editor.putInt("daily_mission_${index + 1}_progress", 0)
                editor.putBoolean("daily_mission_${index + 1}_completed", false)
            }
            editor.apply()
        }
        
        loadDailyMissions()
    }

    fun loadDailyMissions() {
        val list = mutableListOf<DailyMission>()
        for (i in 1..3) {
            val id = prefs.getString("daily_mission_${i}_id", null) ?: continue
            val progress = prefs.getInt("daily_mission_${i}_progress", 0)
            val completed = prefs.getBoolean("daily_mission_${i}_completed", false)
            
            val blueprint = missionPool.find { it.id == id } ?: continue
            list.add(
                blueprint.copy(
                    progress = progress,
                    isCompleted = completed
                )
            )
        }
        _dailyMissions.value = list
    }

    fun updateMissionProgress(missionId: String, amount: Int = 1) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val savedDate = prefs.getString("daily_missions_date", "") ?: ""
        if (savedDate != today) {
            generateDailyMissions()
        }

        val currentList = _dailyMissions.value
        val index = currentList.indexOfFirst { it.id == missionId }
        if (index != -1) {
            val mission = currentList[index]
            if (!mission.isCompleted) {
                val newProgress = (mission.progress + amount).coerceAtMost(mission.target)
                val completedNow = newProgress >= mission.target
                
                val updatedMission = mission.copy(
                    progress = newProgress,
                    isCompleted = completedNow
                )
                
                val prefIndex = index + 1
                prefs.edit()
                    .putInt("daily_mission_${prefIndex}_progress", newProgress)
                    .putBoolean("daily_mission_${prefIndex}_completed", completedNow)
                    .apply()
                    
                val newList = currentList.toMutableList()
                newList[index] = updatedMission
                _dailyMissions.value = newList
                
                if (completedNow) {
                    viewModelScope.launch {
                        repository.awardXp(mission.xpBonus)
                        val msg = when (_selectedLanguage.value) {
                            "hi" -> "बहुत बढ़िया! दैनिक मिशन पूरा हुआ: ${mission.getTitle("hi")}! आपको ${mission.xpBonus} एक्सपी मिले!"
                            "gu" -> "સરસ! દૈનિક મિશન પૂરું થયું: ${mission.getTitle("gu")}! તમને ${mission.xpBonus} એક્સપી મળ્યા!"
                            else -> "Great job! Daily quest completed: ${mission.getTitle("en")}! You earned ${mission.xpBonus} XP!"
                        }
                        speak(msg)
                    }
                }
            }
        }
    }

    // --- Game: Daily Challenge State ---
    private val _dailyChallengeState = MutableStateFlow<DailyChallengeState>(DailyChallengeState.Check)
    val dailyChallengeState: StateFlow<DailyChallengeState> = _dailyChallengeState.asStateFlow()

    // --- Text To Speech (TTS) ---
    private var tts: TextToSpeech? = null
    private val _isTtsReady = MutableStateFlow(false)
    val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

    init {
        try {
            tts = TextToSpeech(application, this)
        } catch (e: Exception) {
            Log.e("AnimalViewModel", "Failed to initialize TextToSpeech", e)
        }
        _completedMissions.value = prefs.getStringSet("completed_missions", emptySet()) ?: emptySet()
        checkDailyChallengeStatus()
        generateDailyMissions()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                _isTtsReady.value = true
            }
        } else {
            Log.e("AnimalViewModel", "TTS Initialization failed!")
        }
    }

    fun speak(text: String) {
        if (_isTtsReady.value) {
            // Set language dynamically based on selected app language
            val locale = when (_selectedLanguage.value) {
                "hi" -> Locale("hi", "IN")
                "gu" -> Locale("gu", "IN")
                else -> Locale.US
            }
            tts?.language = locale
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }

    // --- Setters & Toggles ---
    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(animalId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(animalId)
            updateMissionProgress("favorite_animal")
        }
    }

    fun isAnimalFavorite(animalId: String): Flow<Boolean> = repository.isFavorite(animalId)

    fun getAnimalById(animalId: String): Animal? = repository.getAnimalById(animalId)

    fun viewAnimalDetails(animalId: String) {
        viewModelScope.launch {
            repository.registerAnimalView(animalId)
            val animal = repository.getAnimalById(animalId)
            if (animal != null) {
                if (animal.lifestyle.equals("Wild", ignoreCase = true) || animal.category.equals("Wild Animals", ignoreCase = true)) {
                    updateMissionProgress("learn_wild")
                }
                if (animal.category.equals("Birds", ignoreCase = true)) {
                    updateMissionProgress("learn_bird")
                }
                if (animal.category.equals("Sea Animals", ignoreCase = true)) {
                    updateMissionProgress("learn_sea")
                }
                if (animal.category.equals("Farm Animals", ignoreCase = true)) {
                    updateMissionProgress("learn_farm")
                }
            }
        }
    }

    fun clearStudyHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // --- Game: MCQ Generator ---
    private val _currentQuestion = MutableStateFlow<McqQuestion?>(null)
    val currentQuestion: StateFlow<McqQuestion?> = _currentQuestion.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _questionIndex = MutableStateFlow(0)
    val questionIndex: StateFlow<Int> = _questionIndex.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    fun startNewMcqQuiz() {
        _quizScore.value = 0
        _questionIndex.value = 0
        _quizFinished.value = false
        generateNextQuestion()
    }

    fun generateNextQuestion() {
        if (_questionIndex.value >= 5) {
            _quizFinished.value = true
            viewModelScope.launch {
                repository.saveQuizScore("Guess the Animal", _quizScore.value, 5)
                markDailyQuizCompleted()
            }
            return
        }

        val allAnimals = repository.getAllAnimals()
        if (allAnimals.size < 4) return

        val correctAnimal = allAnimals.random()
        val wrongAnimals = allAnimals.filter { it.id != correctAnimal.id }.shuffled().take(3)
        val options = (wrongAnimals + correctAnimal).shuffled()

        // Choose a random question type:
        // 0: Guess by Emoji
        // 1: Guess by Fact
        // 2: Guess by Sound Description
        // 3: Guess by Baby Name
        val questionType = (0..3).random()
        val lang = _selectedLanguage.value

        val questionText = when (questionType) {
            0 -> when (lang) {
                "hi" -> "इस अनोखे इमोजी ${correctAnimal.emoji} वाले जीव को पहचानें:"
                "gu" -> "આ અનોખા ઇમોજી ${correctAnimal.emoji} વાળા પ્રાણીને ઓળખો:"
                else -> "Identify the creature represented by this emoji ${correctAnimal.emoji}:"
            }
            1 -> {
                val fact = correctAnimal.getFunFacts(lang).randomOrNull() ?: correctAnimal.getInterestingFacts(lang).first()
                when (lang) {
                    "hi" -> "कौन सा जीव: \"$fact\"?"
                    "gu" -> "કયું પ્રાણી: \"$fact\"?"
                    else -> "Which creature: \"$fact\"?"
                }
            }
            2 -> when (lang) {
                "hi" -> "कौन सा जीव \"${correctAnimal.getSoundTranscription(lang)}\" (${correctAnimal.soundMimicText}) की आवाज़ निकालता है?"
                "gu" -> "કયું પ્રાણી \"${correctAnimal.getSoundTranscription(lang)}\" (${correctAnimal.soundMimicText}) જેવો અવાજ કરે છે?"
                else -> "Which animal makes the sound \"${correctAnimal.getSoundTranscription(lang)}\" (${correctAnimal.soundMimicText})?"
            }
            else -> when (lang) {
                "hi" -> "किस जीव के बच्चे को \"${correctAnimal.getBabyName(lang)}\" कहा जाता है?"
                "gu" -> "કયા પ્રાણીના બચ્ચાને \"${correctAnimal.getBabyName(lang)}\" કહેવાય છે?"
                else -> "Which creature's baby is called a \"${correctAnimal.getBabyName(lang)}\"?"
            }
        }

        _currentQuestion.value = McqQuestion(
            questionText = questionText,
            options = options,
            correctOption = correctAnimal,
            soundToPlay = correctAnimal.soundMimicText
        )
    }

    fun submitAnswer(selected: Animal) {
        val current = _currentQuestion.value ?: return
        val isCorrect = selected.id == current.correctOption.id
        if (isCorrect) {
            _quizScore.value++
            speak(if (_selectedLanguage.value == "hi") "बिल्कुल सही!" else if (_selectedLanguage.value == "gu") "સાચો જવાબ!" else "Awesome, correct!")
        } else {
            speak(if (_selectedLanguage.value == "hi") "ओह! कोशिश करते रहें।" else if (_selectedLanguage.value == "gu") "અરેરે! ફરી પ્રયત્ન કરો." else "Keep trying!")
        }
        _questionIndex.value++
        generateNextQuestion()
    }

    // --- Game: Memory Match Card Game ---
    private val _memoryCards = MutableStateFlow<List<MemoryCard>>(emptyList())
    val memoryCards: StateFlow<List<MemoryCard>> = _memoryCards.asStateFlow()

    private val _firstSelectedCardIndex = MutableStateFlow<Int?>(null)
    private val _memoryGameSolved = MutableStateFlow(false)
    val memoryGameSolved: StateFlow<Boolean> = _memoryGameSolved.asStateFlow()

    fun startNewMemoryGame() {
        val allAnimals = repository.getAllAnimals().shuffled().take(6)
        val cardsList = mutableListOf<MemoryCard>()
        
        // Generate pairs: 6 emojis and 6 English/Local names
        allAnimals.forEach { animal ->
            cardsList.add(MemoryCard(animalId = animal.id, display = animal.emoji, isEmoji = true))
            cardsList.add(MemoryCard(animalId = animal.id, display = animal.getName(_selectedLanguage.value), isEmoji = false))
        }
        
        _memoryCards.value = cardsList.shuffled()
        _firstSelectedCardIndex.value = null
        _memoryGameSolved.value = false
    }

    fun selectMemoryCard(index: Int) {
        val cards = _memoryCards.value.toMutableList()
        val clickedCard = cards[index]
        
        // Ignore clicks on already revealed or matched cards
        if (clickedCard.isRevealed || clickedCard.isMatched) return

        clickedCard.isRevealed = true
        _memoryCards.value = cards

        val firstIndex = _firstSelectedCardIndex.value
        if (firstIndex == null) {
            _firstSelectedCardIndex.value = index
        } else {
            // Compare the cards
            val firstCard = cards[firstIndex]
            if (firstCard.animalId == clickedCard.animalId) {
                // Match found!
                firstCard.isMatched = true
                clickedCard.isMatched = true
                speak(if (_selectedLanguage.value == "hi") "जोड़ी मिल गई!" else if (_selectedLanguage.value == "gu") "જોડકું મળી ગયું!" else "Match found!")
                
                // Check if solved
                if (cards.all { it.isMatched }) {
                    _memoryGameSolved.value = true
                    viewModelScope.launch {
                        repository.saveQuizScore("Memory Game", 10, 10)
                        markDailyQuizCompleted()
                    }
                }
            } else {
                // No match, flip them back after a slight delay
                viewModelScope.launch {
                    kotlinx.coroutines.delay(1000)
                    firstCard.isRevealed = false
                    clickedCard.isRevealed = false
                    _memoryCards.value = cards.toList()
                }
            }
            _firstSelectedCardIndex.value = null
        }
    }

    // --- Game: Sound Puzzle Game Mode ---
    private val _soundPuzzleQuestion = MutableStateFlow<SoundPuzzleQuestion?>(null)
    val soundPuzzleQuestion: StateFlow<SoundPuzzleQuestion?> = _soundPuzzleQuestion.asStateFlow()

    private val _soundPuzzleScore = MutableStateFlow(0)
    val soundPuzzleScore: StateFlow<Int> = _soundPuzzleScore.asStateFlow()

    private val _soundPuzzleIndex = MutableStateFlow(0)
    val soundPuzzleIndex: StateFlow<Int> = _soundPuzzleIndex.asStateFlow()

    private val _soundPuzzleFinished = MutableStateFlow(false)
    val soundPuzzleFinished: StateFlow<Boolean> = _soundPuzzleFinished.asStateFlow()

    fun startNewSoundPuzzle() {
        _soundPuzzleScore.value = 0
        _soundPuzzleIndex.value = 0
        _soundPuzzleFinished.value = false
        generateNextSoundPuzzleQuestion()
    }

    fun generateNextSoundPuzzleQuestion() {
        if (_soundPuzzleIndex.value >= 5) {
            _soundPuzzleFinished.value = true
            viewModelScope.launch {
                repository.saveQuizScore("Guess the Sound", _soundPuzzleScore.value, 5)
                markDailyQuizCompleted()
            }
            return
        }

        val allAnimals = repository.getAllAnimals()
        if (allAnimals.size < 4) return

        val correctAnimal = allAnimals.random()
        val wrongAnimals = allAnimals.filter { it.id != correctAnimal.id }.shuffled().take(3)
        val options = (wrongAnimals + correctAnimal).shuffled()

        _soundPuzzleQuestion.value = SoundPuzzleQuestion(
            correctOption = correctAnimal,
            options = options
        )
        
        speakSoundPuzzlePrompt()
    }

    fun playSoundPuzzleTarget() {
        val current = _soundPuzzleQuestion.value ?: return
        speak(current.correctOption.getSoundTranscription(_selectedLanguage.value))
    }

    fun speakSoundPuzzlePrompt() {
        val current = _soundPuzzleQuestion.value ?: return
        val lang = _selectedLanguage.value
        val promptText = when (lang) {
            "hi" -> "इस आवाज को सुनें और सही जीव का चुनाव करें!"
            "gu" -> "આ અવાજ સાંભળો અને સાચું પ્રાણી પસંદ કરો!"
            else -> "Listen to this sound and choose the correct animal!"
        }
        viewModelScope.launch {
            speak(promptText)
            kotlinx.coroutines.delay(1800)
            playSoundPuzzleTarget()
        }
    }

    fun submitSoundPuzzleAnswer(selected: Animal) {
        val current = _soundPuzzleQuestion.value ?: return
        val isCorrect = selected.id == current.correctOption.id
        if (isCorrect) {
            _soundPuzzleScore.value++
            speak(if (_selectedLanguage.value == "hi") "बिल्कुल सही जवाब! बहुत बढ़िया!" else if (_selectedLanguage.value == "gu") "સાચો જવાબ! ખૂબ સરસ!" else "Splendid, that is correct!")
        } else {
            speak(if (_selectedLanguage.value == "hi") "ओह! यह ${current.correctOption.getName(_selectedLanguage.value)} की आवाज़ थी।" else if (_selectedLanguage.value == "gu") "અરેરે! આ ${current.correctOption.getName(_selectedLanguage.value)} નો અવાજ હતો." else "Oh! That was the sound of a ${current.correctOption.getName(_selectedLanguage.value)}.")
        }
        _soundPuzzleIndex.value++
        generateNextSoundPuzzleQuestion()
    }

    // --- State: AI Animal Explorer ---
    private val _aiExploreState = MutableStateFlow<AiExploreUiState>(AiExploreUiState.Idle)
    val aiExploreState: StateFlow<AiExploreUiState> = _aiExploreState.asStateFlow()

    fun exploreWithAI(query: String) {
        if (query.isBlank()) return
        _aiExploreState.value = AiExploreUiState.Loading
        viewModelScope.launch {
            val result = repository.exploreAnimalWithAI(query, _selectedLanguage.value)
            _aiExploreState.value = when (result) {
                is AiExploreResult.Success -> {
                    updateMissionProgress("ai_explore")
                    AiExploreUiState.Success(result)
                }
                is AiExploreResult.Error -> AiExploreUiState.Error(result.message)
            }
        }
    }

    fun resetAiExplorer() {
        _aiExploreState.value = AiExploreUiState.Idle
    }

    // --- Game: Daily Challenge ---

    fun checkDailyChallengeStatus() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val progress = userProgress.value
        
        if (progress.dailyChallengeCompletedDate == today) {
            _dailyChallengeState.value = DailyChallengeState.Completed
        } else {
            _dailyChallengeState.value = DailyChallengeState.Ready
        }

        _dailyQuizCompletedToday.value = prefs.getString("daily_quiz_completed_date", "") == today
        _dailyMissionCompletedToday.value = prefs.getString("daily_mission_completed_date", "") == today
    }

    fun completeDailyChallengeGame() {
        viewModelScope.launch {
            val success = repository.completeDailyChallenge()
            if (success) {
                _dailyChallengeState.value = DailyChallengeState.Completed
                speak(if (_selectedLanguage.value == "hi") "बधाई हो! आज की चुनौती पूरी हुई!" else if (_selectedLanguage.value == "gu") "અભિનંદન! આજનો પડકાર પૂરો થયો!" else "Congrats! Daily Challenge Completed!")
            }
        }
    }

    fun markDailyQuizCompleted() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val alreadyDone = prefs.getString("daily_quiz_completed_date", "") == today
        if (!alreadyDone) {
            prefs.edit().putString("daily_quiz_completed_date", today).apply()
            _dailyQuizCompletedToday.value = true
            viewModelScope.launch {
                repository.awardXp(100)
                speak(if (_selectedLanguage.value == "hi") "शानदार! दैनिक क्विज़ बोनस मिला!" else if (_selectedLanguage.value == "gu") "સરસ! દૈનિક ક્વિઝ બોનસ મળ્યું!" else "Superb! Daily Quiz Bonus Claimed!")
            }
        }
        updateMissionProgress("take_quiz")
    }

    fun completeMission(missionId: String, xpAmount: Int) {
        val updated = _completedMissions.value.toMutableSet().apply { add(missionId) }
        _completedMissions.value = updated
        prefs.edit().putStringSet("completed_missions", updated).apply()
        
        viewModelScope.launch {
            repository.awardXp(xpAmount)
            repository.saveQuizScore("Mission: $missionId", 1, 1)

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val alreadyDone = prefs.getString("daily_mission_completed_date", "") == today
            if (!alreadyDone) {
                prefs.edit().putString("daily_mission_completed_date", today).apply()
                _dailyMissionCompletedToday.value = true
                repository.awardXp(50) // Extra 50 XP daily mission bonus
                speak(if (_selectedLanguage.value == "hi") "बधाई हो! आज का पहला मिशन पूरा हुआ!" else if (_selectedLanguage.value == "gu") "અભિનંદન! આજનું પહેલું મિશન પૂરું થયું!" else "Awesome! Today's first mission completed!")
            }
        }
    }

    fun resetAdventureMode() {
        _completedMissions.value = emptySet()
        prefs.edit().remove("completed_missions")
            .remove("daily_quiz_completed_date")
            .remove("daily_mission_completed_date")
            .remove("daily_missions_date")
            .remove("daily_mission_1_id")
            .remove("daily_mission_1_progress")
            .remove("daily_mission_1_completed")
            .remove("daily_mission_2_id")
            .remove("daily_mission_2_progress")
            .remove("daily_mission_2_completed")
            .remove("daily_mission_3_id")
            .remove("daily_mission_3_progress")
            .remove("daily_mission_3_completed")
            .apply()
        _dailyQuizCompletedToday.value = false
        _dailyMissionCompletedToday.value = false
        generateDailyMissions()
    }
}

// Data structures
data class McqQuestion(
    val questionText: String,
    val options: List<Animal>,
    val correctOption: Animal,
    val soundToPlay: String
)

data class SoundPuzzleQuestion(
    val correctOption: Animal,
    val options: List<Animal>
)

data class MemoryCard(
    val animalId: String,
    val display: String,
    val isEmoji: Boolean,
    var isRevealed: Boolean = false,
    var isMatched: Boolean = false
)

sealed interface AiExploreUiState {
    object Idle : AiExploreUiState
    object Loading : AiExploreUiState
    data class Success(val animal: AiExploreResult.Success) : AiExploreUiState
    data class Error(val message: String) : AiExploreUiState
}

sealed interface DailyChallengeState {
    object Check : DailyChallengeState
    object Ready : DailyChallengeState
    object Completed : DailyChallengeState
}

data class DailyMission(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val titleGu: String,
    val target: Int = 1,
    var progress: Int = 0,
    val xpBonus: Int = 40,
    var isCompleted: Boolean = false
) {
    fun getTitle(lang: String): String = when (lang) {
        "hi" -> titleHi
        "gu" -> titleGu
        else -> titleEn
    }
}
