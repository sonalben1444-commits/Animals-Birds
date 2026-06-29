package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AnimalViewModel
import com.example.ui.viewmodel.MemoryCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: AnimalViewModel,
    onBackClick: () -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    
    // Internal state: which game is active (null = main selection, 1 = MCQ, 2 = Memory Match)
    var activeGameMode by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (activeGameMode == 1) {
                            if (lang == "hi") "क्विज़ खेलें 🎮" else if (lang == "gu") "ક્વિઝ રમો 🎮" else "Quiz Game 🎮"
                        } else if (activeGameMode == 2) {
                            if (lang == "hi") "दिमाग का खेल 🧠" else if (lang == "gu") "મગજની રમત 🧠" else "Memory Match 🧠"
                        } else if (activeGameMode == 3) {
                            if (lang == "hi") "आवाज पहेली 🎵" else if (lang == "gu") "અવાજ કોયડો 🎵" else "Sound Puzzle 🎵"
                        } else {
                            if (lang == "hi") "मनोरंजक खेल जगत" else if (lang == "gu") "રમત જગત" else "Fun Game Zone"
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (activeGameMode != null) {
                                activeGameMode = null
                            } else {
                                onBackClick()
                            }
                        },
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
        ) {
            when (activeGameMode) {
                1 -> McqGameView(viewModel = viewModel, lang = lang)
                2 -> MemoryGameView(viewModel = viewModel, lang = lang)
                3 -> SoundPuzzleView(viewModel = viewModel, lang = lang)
                else -> GameSelectionView(lang = lang, onSelect = { mode ->
                    activeGameMode = mode
                    if (mode == 1) viewModel.startNewMcqQuiz()
                    if (mode == 2) viewModel.startNewMemoryGame()
                    if (mode == 3) viewModel.startNewSoundPuzzle()
                })
            }
        }
    }
}

@Composable
fun GameSelectionView(lang: String, onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (lang == "hi") "खेलें और सीखें! 🎨" else if (lang == "gu") "રમો અને શીખો! 🎨" else "Play & Learn! 🎨",
            fontWeight = FontWeight.Black,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = if (lang == "hi") "अपने ज्ञान का परीक्षण करने के लिए एक मजेदार खेल चुनें:"
            else if (lang == "gu") "તમારા જ્ઞાનની ચકાસણી કરવા માટે એક રમત પસંદ કરો:"
            else "Pick a game below to test your animal wisdom and earn stars!",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 32.dp)
        )

        // Game 1 Card: MCQ Guessing
        GameCard(
            title = if (lang == "hi") "जीव पहचानें क्विज़ 🦁" else if (lang == "gu") "પ્રાણી ઓળખો ક્વિઝ 🦁" else "Animal Guessing MCQ 🦁",
            description = if (lang == "hi") "इमोजी, आवाज और मजेदार तथ्यों से सही जानवर का अनुमान लगाएं।"
            else if (lang == "gu") "ઇમોજી, અવાજ અને રસપ્રદ વાતો પરથી પ્રાણી ઓળખો."
            else "Guess the correct animal using emoji, sounds, and fun facts! 5 exciting questions.",
            icon = Icons.Default.Gamepad,
            color = Color(0xFFFFB74D),
            onClick = { onSelect(1) },
            testTag = "mcq_game_select_card"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Game 2 Card: Memory Card Match
        GameCard(
            title = if (lang == "hi") "दिमागी जोड़ी मिलाओ 🧠" else if (lang == "gu") "મગજ પાવર રમત 🧠" else "Memory Card Match 🧠",
            description = if (lang == "hi") "अनोखे कार्ड पलटें और उनके सही चित्रों को शब्दों से मिलाएं।"
            else if (lang == "gu") "અલગ અલગ કાર્ડ ફેરવીને પ્રાણી અને તેના ઇમોજી જોડો."
            else "Flip cards and find matches between animal emojis and their names. Fun memory workout!",
            icon = Icons.Default.Psychology,
            color = Color(0xFF81C784),
            onClick = { onSelect(2) },
            testTag = "memory_game_select_card"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Game 3 Card: Sound Puzzle
        GameCard(
            title = if (lang == "hi") "आवाज पहेली 🎵" else if (lang == "gu") "અવાજ કોયડો 🎵" else "Sound Puzzle 🎵",
            description = if (lang == "hi") "अनोखी आवाजें सुनें और सही जीव के चित्र पर टैप करें।"
            else if (lang == "gu") "અલગ અલગ અવાજો સાંભળીને સાચું ચિત્ર શોધો."
            else "Listen to real-life animal sounds and find the correct animal card! Great auditory game.",
            icon = Icons.Default.VolumeUp,
            color = Color(0xFF4FC3F7),
            onClick = { onSelect(3) },
            testTag = "sound_puzzle_select_card"
        )
    }
}

@Composable
fun GameCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = color,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun McqGameView(viewModel: AnimalViewModel, lang: String) {
    val question by viewModel.currentQuestion.collectAsState()
    val score by viewModel.quizScore.collectAsState()
    val index by viewModel.questionIndex.collectAsState()
    val finished by viewModel.quizFinished.collectAsState()

    if (finished) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎉", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (lang == "hi") "क्विज़ समाप्त!" else if (lang == "gu") "ક્વિઝ પુરી થઈ!" else "Well Done!",
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (lang == "hi") "आपका स्कोर: $score / 5" else if (lang == "gu") "તમારો સ્કોર: $score / 5" else "Your Score: $score / 5",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Text(
                text = if (lang == "hi") "आपने +${(score * 20) + 10} XP और सितारे कमाए!"
                else if (lang == "gu") "તમે +${(score * 20) + 10} XP અને તારા મેળવ્યા!"
                else "You earned +${(score * 20) + 10} XP & Stars!",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 32.dp, end = 32.dp, bottom = 24.dp)
            )

            Button(
                onClick = { viewModel.startNewMcqQuiz() },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("play_again_btn")
            ) {
                Text(
                    if (lang == "hi") "फिर से खेलें 🔄" else if (lang == "gu") "ફરીથી રમો 🔄" else "Play Again 🔄",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
        return
    }

    val q = question ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress text
        Text(
            text = if (lang == "hi") "प्रश्न ${index + 1} / 5" else if (lang == "gu") "પ્રશ્ન ${index + 1} / 5" else "Question ${index + 1} of 5",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 14.sp
        )

        LinearProgressIndicator(
            progress = { (index).toFloat() / 5f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Question card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .shadow(2.dp, RoundedCornerShape(24.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = q.questionText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    IconButton(
                        onClick = { viewModel.speak(q.questionText) },
                        modifier = Modifier
                            .size(54.dp)
                            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gamepad,
                            contentDescription = "Speak Question",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Option Cards
        q.options.forEach { option ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .shadow(1.dp, RoundedCornerShape(16.dp))
                    .clickable { viewModel.submitAnswer(option) }
                    .testTag("mcq_option_${option.id}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(option.emoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = option.getName(lang),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun MemoryGameView(viewModel: AnimalViewModel, lang: String) {
    val cards by viewModel.memoryCards.collectAsState()
    val solved by viewModel.memoryGameSolved.collectAsState()

    if (solved) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🧠✨", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (lang == "hi") "शानदार! दिमागी खेल जीता!" else if (lang == "gu") "વાહ! વિજેતા બહાદુર!" else "Fantastic Job!",
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (lang == "hi") "सभी जोड़ियाँ सफलतापूर्वक मिल गईं।"
                else if (lang == "gu") "બધા જ સરખા જોડકાં મળી ગયા છે."
                else "You matched all cards successfully!",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            Button(
                onClick = { viewModel.startNewMemoryGame() },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("play_again_memory_btn")
            ) {
                Text(
                    if (lang == "hi") "फिर से खेलें 🔄" else if (lang == "gu") "ફરીથી રમો 🔄" else "Play Again 🔄",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = if (lang == "hi") "सभी जोड़ियाँ मिलाएँ:"
            else if (lang == "gu") "જોડકાં જોડો:"
            else "Match Emojis to Names:",
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(cards) { index, card ->
                MemoryCardView(card = card, onClick = { viewModel.selectMemoryCard(index) }, index = index)
            }
        }
    }
}

@Composable
fun MemoryCardView(card: MemoryCard, onClick: () -> Unit, index: Int) {
    val cardBg = when {
        card.isMatched -> Color(0xFFC8E6C9) // Friendly soft green for matched pairs
        card.isRevealed -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier
            .aspectRatio(1f)
            .shadow(if (card.isRevealed) 1.dp else 4.dp, RoundedCornerShape(18.dp))
            .clickable(enabled = !card.isRevealed && !card.isMatched) { onClick() }
            .testTag("memory_card_$index")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (card.isRevealed || card.isMatched) {
                Text(
                    text = card.display,
                    fontSize = if (card.isEmoji) 36.sp else 12.sp,
                    fontWeight = FontWeight.Black,
                    color = if (card.isEmoji) Color.Unspecified else MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(4.dp)
                )
            } else {
                Text(
                    text = "❓",
                    fontSize = 24.sp
                )
            }
        }
    }
}

@Composable
fun SoundPuzzleView(viewModel: AnimalViewModel, lang: String) {
    val question by viewModel.soundPuzzleQuestion.collectAsState()
    val score by viewModel.soundPuzzleScore.collectAsState()
    val index by viewModel.soundPuzzleIndex.collectAsState()
    val finished by viewModel.soundPuzzleFinished.collectAsState()

    if (finished) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎵🎉", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (lang == "hi") "शानदार! आवाज पहेली पूरी हुई!" else if (lang == "gu") "અદ્ભુત! અવાજ કોયડો પુરો થયો!" else "Excellent Listening!",
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (lang == "hi") "आपका स्कोर: $score / 5" else if (lang == "gu") "તમારો સ્કોર: $score / 5" else "Your Score: $score / 5",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Text(
                text = if (lang == "hi") "आपने +${(score * 20) + 10} XP और सितारे कमाए!"
                else if (lang == "gu") "તમે +${(score * 20) + 10} XP અને તારા મેળવ્યા!"
                else "You earned +${(score * 20) + 10} XP & Stars!",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 32.dp, end = 32.dp, bottom = 24.dp)
            )

            Button(
                onClick = { viewModel.startNewSoundPuzzle() },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("play_again_sound_btn")
            ) {
                Text(
                    if (lang == "hi") "फिर से खेलें 🔄" else if (lang == "gu") "ફરીથી રમો 🔄" else "Play Again 🔄",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
        return
    }

    val q = question ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (lang == "hi") "ध्वनि पहेली: प्रश्न ${index + 1} / 5" else if (lang == "gu") "અવાજ કોયડો: પ્રશ્ન ${index + 1} / 5" else "Sound Puzzle: ${index + 1} of 5",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )
            Text(
                text = "⭐ $score",
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 16.sp
            )
        }

        LinearProgressIndicator(
            progress = { (index).toFloat() / 5f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .shadow(4.dp, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (lang == "hi") "किस जीव की आवाज है यह?" else if (lang == "gu") "આ કયા પ્રાણીનો અવાજ છે?" else "Which animal makes this sound?",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { viewModel.playSoundPuzzleTarget() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .size(110.dp)
                        .testTag("play_target_sound_btn"),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🔊", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (lang == "hi") "सुनें" else if (lang == "gu") "સાંભળો" else "Listen",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(q.options) { _, option ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .shadow(4.dp, RoundedCornerShape(20.dp))
                        .clickable { viewModel.submitSoundPuzzleAnswer(option) }
                        .testTag("sound_option_${option.id}")
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(option.emoji, fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = option.getName(lang),
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
