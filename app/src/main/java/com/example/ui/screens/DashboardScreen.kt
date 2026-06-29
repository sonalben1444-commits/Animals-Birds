package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AnimalViewModel
import com.example.ui.viewmodel.DailyChallengeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AnimalViewModel,
    onCategoryClick: (String) -> Unit,
    onQuizClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onParentsClick: () -> Unit,
    onAiExplorerClick: () -> Unit,
    onAdventureClick: () -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    val progress by viewModel.userProgress.collectAsState()
    val dailyState by viewModel.dailyChallengeState.collectAsState()
    val dailyQuizCompleted by viewModel.dailyQuizCompletedToday.collectAsState()
    val dailyMissionCompleted by viewModel.dailyMissionCompletedToday.collectAsState()
    val studyHistory by viewModel.studyHistory.collectAsState()
    val quizScores by viewModel.quizScores.collectAsState()
    val dailyMissions by viewModel.dailyMissions.collectAsState()

    var showXpHubDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.checkDailyChallengeStatus()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "🌍 ",
                            fontSize = 28.sp
                        )
                        Text(
                            if (lang == "hi") "जीव और पक्षी जगत"
                            else if (lang == "gu") "પ્રાણી અને પક્ષી જગત"
                            else "Animal & Bird World",
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        val categories = remember(lang) {
            listOf(
                CategoryItem(
                    title = if (lang == "hi") "पक्षी" else if (lang == "gu") "પક્ષીઓ" else "Birds",
                    emoji = "🦜",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFF81C784), Color(0xFF4CAF50))),
                    id = "Birds"
                ),
                CategoryItem(
                    title = if (lang == "hi") "जंगली जानवर" else if (lang == "gu") "જંગલી પ્રાણીઓ" else "Wild Animals",
                    emoji = "🦁",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFFFFB74D), Color(0xFFF57C00))),
                    id = "Wild Animals"
                ),
                CategoryItem(
                    title = if (lang == "hi") "पालतू जानवर" else if (lang == "gu") "પાળેલા પ્રાણીઓ" else "Farm Animals",
                    emoji = "🐄",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFFFFD54F), Color(0xFFFFB300))),
                    id = "Farm Animals"
                ),
                CategoryItem(
                    title = if (lang == "hi") "घर के पालतू" else if (lang == "gu") "ઘરના પાલતુ" else "Pets",
                    emoji = "🐶",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFF64B5F6), Color(0xFF1E88E5))),
                    id = "Pets"
                ),
                CategoryItem(
                    title = if (lang == "hi") "समुद्री जीव" else if (lang == "gu") "દરિયાઈ જીવો" else "Sea Animals",
                    emoji = "🐬",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1))),
                    id = "Sea Animals"
                ),
                CategoryItem(
                    title = if (lang == "hi") "कीड़े-मकोड़े" else if (lang == "gu") "જીવજંતુઓ" else "Insects",
                    emoji = "🦋",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFFBA68C8), Color(0xFF8E24AA))),
                    id = "Insects"
                ),
                CategoryItem(
                    title = if (lang == "hi") "रेंगने वाले जीव" else if (lang == "gu") "સરિસૃપ" else "Reptiles",
                    emoji = "🐊",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFFE57373), Color(0xFFD32F2F))),
                    id = "Reptiles"
                ),
                CategoryItem(
                    title = if (lang == "hi") "उभयचर" else if (lang == "gu") "ઉભયજીવી" else "Amphibians",
                    emoji = "🐸",
                    bgGradient = Brush.linearGradient(listOf(Color(0xFF4DB6AC), Color(0xFF00897B))),
                    id = "Amphibians"
                )
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .background(MaterialTheme.colorScheme.background)
        ) {
            // --- Welcome & Language Card (Span 2) ---
            item(span = { GridItemSpan(2) }) {
                WelcomeLanguageCard(lang = lang, viewModel = viewModel)
            }

            // --- Progress Summary (Span 2) ---
            item(span = { GridItemSpan(2) }) {
                ProgressSummaryCard(
                    xp = progress.xp,
                    level = progress.level,
                    stars = progress.stars,
                    lang = lang,
                    onClick = { showXpHubDialog = true }
                )
            }

            // --- Daily Challenge Banner (Span 2) ---
            item(span = { GridItemSpan(2) }) {
                DailyChallengeBanner(
                    state = dailyState,
                    lang = lang,
                    onComplete = {
                        viewModel.completeDailyChallengeGame()
                    }
                )
            }

            // --- Daily Missions Card (Span 2) ---
            item(span = { GridItemSpan(2) }) {
                DailyMissionsCard(
                    missions = dailyMissions,
                    lang = lang,
                    onQuizClick = onQuizClick,
                    onAiExplorerClick = onAiExplorerClick,
                    onCategoryClick = onCategoryClick
                )
            }

            // --- Play & Explore Section Title (Span 2) ---
            item(span = { GridItemSpan(2) }) {
                Text(
                    text = if (lang == "hi") "खेलें और सीखें! 🎮"
                    else if (lang == "gu") "રમો और શીખો! 🎮"
                    else "Play & Explore! 🎮",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            // --- Adventure Mode Feature Card (Span 2) ---
            item(span = { GridItemSpan(2) }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(24.dp))
                        .clickable { onAdventureClick() }
                        .testTag("adventure_mode_banner_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == "hi") "नया: एडवेंचर मोड! 🗺️"
                                    else if (lang == "gu") "નવું: એડવેન્ચર મોડ! 🗺️"
                                    else "NEW: Adventure Mode! 🗺️",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (lang == "hi") "जंगल, आर्कटिक और समुद्र के रोमांचक मिशन खेलें!"
                                    else if (lang == "gu") "જંગલ, આર્કટિક અને સમુદ્રના રોમાંચક મિશન રમો!"
                                    else "Explore climates & solve fun animal quests!",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = onAdventureClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (lang == "hi") "शुरू करें 🚀"
                                    else if (lang == "gu") "શરૂ કરો 🚀"
                                    else "Play 🚀",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // --- Shortcut Cards (Span 1 each) ---
            // 1. Quiz Card
            item(span = { GridItemSpan(1) }) {
                BentoShortcutCard(
                    title = if (lang == "hi") "क्विज़ खेलें" else if (lang == "gu") "ક્વિઝ રમો" else "Fun Quiz",
                    subtitle = if (lang == "hi") "ज्ञान परखें 🏆" else if (lang == "gu") "જ્ઞાન ચકાસો 🏆" else "Test skills! 🏆",
                    emoji = "🎮",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = onQuizClick,
                    testTag = "quiz_shortcut_button"
                )
            }

            // 2. AI Explorer Card
            item(span = { GridItemSpan(1) }) {
                BentoShortcutCard(
                    title = if (lang == "hi") "एआई खोजकर्ता" else if (lang == "gu") "AI શોધક" else "AI Explorer",
                    subtitle = if (lang == "hi") "कुछ भी पूछें 🤖" else if (lang == "gu") "ગમે તે પૂછો 🤖" else "Ask anything! 🤖",
                    emoji = "🤖",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = onAiExplorerClick,
                    testTag = "ai_explorer_shortcut_button"
                )
            }

            // 3. Favorites Card
            item(span = { GridItemSpan(1) }) {
                BentoShortcutCard(
                    title = if (lang == "hi") "मनपसंद जीव" else if (lang == "gu") "મનપસંદ જીવો" else "Favorites",
                    subtitle = if (lang == "hi") "प्यारे जीव ⭐" else if (lang == "gu") "વહાલા જીવો ⭐" else "My collection ⭐",
                    emoji = "🦁",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    onClick = onFavoritesClick,
                    testTag = "favorites_shortcut_button"
                )
            }

            // 4. Parents Zone Card
            item(span = { GridItemSpan(1) }) {
                BentoShortcutCard(
                    title = if (lang == "hi") "अभिभावक क्षेत्र" else if (lang == "gu") "વાલીઓ માટે" else "Parent Zone",
                    subtitle = if (lang == "hi") "प्रगति रिपोर्ट 🔒" else if (lang == "gu") "પ્રગતિ રીપોર્ટ 🔒" else "Track growth 🔒",
                    emoji = "📊",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onParentsClick,
                    testTag = "parents_shortcut_button"
                )
            }

            // --- Categories Header (Span 2) ---
            item(span = { GridItemSpan(2) }) {
                Text(
                    text = if (lang == "hi") "मनपसंद श्रेणियां चुनें:"
                    else if (lang == "gu") "મનપસંદ શ્રેણીઓ પસંદ કરો:"
                    else "Pick a Learning Adventure!",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }

            // --- Categories Items ---
            items(categories) { item ->
                CategoryCard(item = item, onClick = { onCategoryClick(item.id) })
            }
        }

        if (showXpHubDialog) {
            XpHubDialog(
                xp = progress.xp,
                level = progress.level,
                stars = progress.stars,
                dailyChallengeCompleted = dailyState == DailyChallengeState.Completed,
                dailyQuizCompleted = dailyQuizCompleted,
                dailyMissionCompleted = dailyMissionCompleted,
                studyHistory = studyHistory,
                quizScores = quizScores,
                lang = lang,
                onDismiss = { showXpHubDialog = false },
                onPlayQuiz = {
                    showXpHubDialog = false
                    onQuizClick()
                },
                onPlayAdventure = {
                    showXpHubDialog = false
                    onAdventureClick()
                },
                dailyMissions = dailyMissions,
                onCategoryClick = { catId ->
                    showXpHubDialog = false
                    onCategoryClick(catId)
                },
                onAiExplorerClick = {
                    showXpHubDialog = false
                    onAiExplorerClick()
                }
            )
        }
    }
}

@Composable
fun WelcomeLanguageCard(lang: String, viewModel: AnimalViewModel) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(28.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(
                    text = "👋",
                    fontSize = 32.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (lang == "hi") "नमस्ते नन्हे खोजकर्ता!"
                        else if (lang == "gu") "કેમ છો નાના સંશોધક!"
                        else "Hello, Little Explorer!",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = if (lang == "hi") "चलो कुछ नया सीखते हैं!"
                        else if (lang == "gu") "ચાલો નવું શીખીએ!"
                        else "Let's explore the world together!",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            // Language Switcher Row inside the card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val languages = listOf(
                    Triple("en", "English 🇬🇧", "en"),
                    Triple("hi", "हिंदी 🇮🇳", "hi"),
                    Triple("gu", "ગુજરાતી 🌾", "gu")
                )
                languages.forEach { (code, label, tag) ->
                    val isActive = lang == code
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_btn_$label")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.setLanguage(code) }
                            .background(
                                if (isActive) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BentoShortcutCard(
    title: String,
    subtitle: String,
    emoji: String,
    containerColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large colorful emoji container
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emoji,
                        fontSize = 24.sp
                    )
                }

                // Arrow icon indicator
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Go",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 13.sp
                )
            }
        }
    }
}

@Composable
fun LanguageButton(label: String, isActive: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .testTag("lang_btn_$label")
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = if (isActive) 8.dp else 0.dp
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ProgressSummaryCard(xp: Int, level: Int, stars: Int, lang: String, onClick: () -> Unit) {
    val nextLevelXp = level * 100
    val prevLevelXp = (level - 1) * 100
    val progressFraction = (xp - prevLevelXp).toFloat() / 100f

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(28.dp))
            .clickable { onClick() }
            .testTag("progress_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎓", fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (lang == "hi") "स्तर $level" else if (lang == "gu") "લેવલ $level" else "Level $level",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$xp XP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("⭐", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$stars",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (lang == "hi") "सितारे" else if (lang == "gu") "તારા" else "Stars",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (lang == "hi") "अगला स्तर" else if (lang == "gu") "આગલું લેવલ" else "Progress to next level",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "${xp % 100}/100 XP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { progressFraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                )
            }
        }
    }
}

@Composable
fun DailyChallengeBanner(state: DailyChallengeState, lang: String, onComplete: () -> Unit) {
    val containerColor = when (state) {
        DailyChallengeState.Completed -> Color(0xFFE8F5E9)
        else -> MaterialTheme.colorScheme.errorContainer
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clickable(enabled = state == DailyChallengeState.Ready) { onComplete() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            if (state == DailyChallengeState.Completed) Color(0xFFC8E6C9)
                            else MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.15f),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state == DailyChallengeState.Completed) "🏆" else "⚡",
                        fontSize = 26.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (lang == "hi") "दैनिक चुनौती" else if (lang == "gu") "દૈનિક પડકાર" else "Daily Challenge",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = if (state == DailyChallengeState.Completed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = if (state == DailyChallengeState.Completed) {
                            if (lang == "hi") "बधाई हो! आज का इनाम मिल गया।"
                            else if (lang == "gu") "અભિનંદન! આજનું ઇનામ મળી ગયું."
                            else "Excellent! You claimed +50 XP and 10 Stars today!"
                        } else {
                            if (lang == "hi") "चुनौती पूरी करें और +50 XP कमाएं!"
                            else if (lang == "gu") "પડકાર પૂરો કરો અને +50 XP મેળવો!"
                            else "Claim your daily +50 XP & 10 Stars!"
                        },
                        fontSize = 12.sp,
                        color = if (state == DailyChallengeState.Completed) Color(0xFF2E7D32).copy(alpha = 0.8f) else MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
            }

            if (state == DailyChallengeState.Ready) {
                Button(
                    onClick = onComplete,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        if (lang == "hi") "शुरू करें" else if (lang == "gu") "રમો" else "Play",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            } else if (state == DailyChallengeState.Completed) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

data class CategoryItem(
    val title: String,
    val emoji: String,
    val bgGradient: Brush,
    val id: String
)

@Composable
fun CategoryCard(item: CategoryItem, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(item.bgGradient)
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.emoji,
                    fontSize = 32.sp
                )
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ShortcutButton(label: String, containerColor: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier.height(50.dp)
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XpHubDialog(
    xp: Int,
    level: Int,
    stars: Int,
    dailyChallengeCompleted: Boolean,
    dailyQuizCompleted: Boolean,
    dailyMissionCompleted: Boolean,
    studyHistory: List<Pair<com.example.data.model.Animal, Long>>,
    quizScores: List<com.example.data.model.QuizScoreEntity>,
    lang: String,
    onDismiss: () -> Unit,
    onPlayQuiz: () -> Unit,
    onPlayAdventure: () -> Unit,
    dailyMissions: List<com.example.ui.viewmodel.DailyMission> = emptyList(),
    onCategoryClick: (String) -> Unit = {},
    onAiExplorerClick: () -> Unit = {}
) {
    val nextLevelXp = level * 100
    val prevLevelXp = (level - 1) * 100
    val progressFraction = (xp - prevLevelXp).toFloat() / 100f
    
    val recentEvents = remember(studyHistory, quizScores) {
        val list = mutableListOf<Pair<String, String>>()
        
        quizScores.forEach { score ->
            if (score.category.startsWith("Mission:")) {
                val missionName = score.category.substringAfter("Mission:")
                val label = if (lang == "hi") "मिशन: $missionName 🗺️" else if (lang == "gu") "મિશન: $missionName 🗺️" else "Mission: $missionName 🗺️"
                list.add(label to "+80 XP")
            } else {
                val label = if (lang == "hi") "क्विज़: ${score.category} 🎮" else if (lang == "gu") "ક્વિઝ: ${score.category} 🎮" else "Quiz: ${score.category} 🎮"
                val earned = (score.score * 20) + 10
                list.add(label to "+$earned XP")
            }
        }
        
        studyHistory.forEach { (animal, _) ->
            val label = if (lang == "hi") "देखा: ${animal.getName(lang)} ${animal.emoji}" else if (lang == "gu") "જોયું: ${animal.getName(lang)} ${animal.emoji}" else "Read: ${animal.getName(lang)} ${animal.emoji}"
            list.add(label to "+10 XP")
        }
        
        list.take(4)
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .testTag("xp_hub_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🏆", fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == "hi") "एक्सपी हब" else if (lang == "gu") "એક્સપી હબ" else "Explorer's XP Hub",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("xp_hub_close_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = if (lang == "hi") "स्तर $level खोजकर्ता" else if (lang == "gu") "લેવલ $level સંશોધક" else "Level $level Explorer",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "$xp Total XP",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Text("⭐ $stars", fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = { progressFraction.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (lang == "hi") "अगले स्तर के लिए ${100 - (xp % 100)} XP चाहिए"
                            else if (lang == "gu") "આગલા લેવલ માટે ${100 - (xp % 100)} XP જોઈએ"
                            else "${100 - (xp % 100)} XP needed to Level ${level + 1}!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (lang == "hi") "आज के दैनिक मिशन:" else if (lang == "gu") "આજના દૈનિક મિશન:" else "Today's Daily Quests:",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuestRowItem(
                        title = if (lang == "hi") "दैनिक चुनौती (+50 XP)" else if (lang == "gu") "દૈનિક પડકાર (+50 XP)" else "Daily Challenge (+50 XP)",
                        isCompleted = dailyChallengeCompleted,
                        lang = lang,
                        onActionClick = null
                    )

                    dailyMissions.forEach { mission ->
                        val actionClick: (() -> Unit)? = when (mission.id) {
                            "take_quiz" -> onPlayQuiz
                            "ai_explore" -> onAiExplorerClick
                            "learn_wild" -> { { onCategoryClick("Wild Animals") } }
                            "learn_bird" -> { { onCategoryClick("Birds") } }
                            "learn_sea" -> { { onCategoryClick("Sea Animals") } }
                            "learn_farm" -> { { onCategoryClick("Farm Animals") } }
                            else -> null
                        }
                        
                        QuestRowItem(
                            title = "${mission.getTitle(lang)} (+${mission.xpBonus} XP)",
                            isCompleted = mission.isCompleted,
                            lang = lang,
                            onActionClick = actionClick
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (lang == "hi") "हाल ही की उपलब्धियां:" else if (lang == "gu") "હાલની સિદ્ધિઓ:" else "Recent Explorer Achievements:",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (recentEvents.isEmpty()) {
                    Text(
                        text = if (lang == "hi") "सीखना शुरू करें और XP कमाएं! 🚀" else if (lang == "gu") "શીખવાનું શરૂ કરો અને XP મેળવો! 🚀" else "Start exploring and playing to earn XP! 🚀",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            recentEvents.forEachIndexed { idx, ev ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ev.first,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = ev.second,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (idx < recentEvents.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuestRowItem(
    title: String,
    isCompleted: Boolean,
    lang: String,
    onActionClick: (() -> Unit)?
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            if (isCompleted) Color(0xFFC8E6C9) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            RoundedCornerShape(6.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Text("✅", fontSize = 12.sp)
                    } else {
                        Text("🎯", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCompleted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                )
            }

            if (!isCompleted && onActionClick != null) {
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        text = if (lang == "hi") "खेलें" else if (lang == "gu") "રમો" else "Play",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            } else if (!isCompleted && onActionClick == null) {
                Text(
                    text = if (lang == "hi") "तैयार" else if (lang == "gu") "તૈયાર" else "Ready",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }
    }
}

@Composable
fun DailyMissionsCard(
    missions: List<com.example.ui.viewmodel.DailyMission>,
    lang: String,
    onQuizClick: () -> Unit,
    onAiExplorerClick: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    val completedCount = missions.count { it.isCompleted }
    
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(24.dp))
            .testTag("daily_missions_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📅", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == "hi") "आज के दैनिक मिशन" 
                               else if (lang == "gu") "આજના દૈનિક મિશન" 
                               else "Today's Daily Quests",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "$completedCount / ${missions.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (missions.isEmpty()) {
                Text(
                    text = if (lang == "hi") "कोई मिशन नहीं" else if (lang == "gu") "કોઈ મિશન નથી" else "No quests active.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    missions.forEach { mission ->
                        val actionClick: (() -> Unit)? = when (mission.id) {
                            "take_quiz" -> onQuizClick
                            "ai_explore" -> onAiExplorerClick
                            "learn_wild" -> { { onCategoryClick("Wild Animals") } }
                            "learn_bird" -> { { onCategoryClick("Birds") } }
                            "learn_sea" -> { { onCategoryClick("Sea Animals") } }
                            "learn_farm" -> { { onCategoryClick("Farm Animals") } }
                            else -> null
                        }
                        
                        QuestRowItem(
                            title = "${mission.getTitle(lang)} (+${mission.xpBonus} XP)",
                            isCompleted = mission.isCompleted,
                            lang = lang,
                            onActionClick = actionClick
                        )
                    }
                }
            }
        }
    }
}
