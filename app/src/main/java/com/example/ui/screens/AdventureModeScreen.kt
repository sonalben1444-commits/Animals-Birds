package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Animal
import com.example.ui.viewmodel.AnimalViewModel

data class Mission(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val titleGu: String,
    val targetAnimalId: String,
    val clueEn: String,
    val clueHi: String,
    val clueGu: String,
    val rewardXp: Int = 30,
    val rewardStars: Int = 3
) {
    fun getTitle(lang: String): String = when (lang) {
        "hi" -> titleHi
        "gu" -> titleGu
        else -> titleEn
    }

    fun getClue(lang: String): String = when (lang) {
        "hi" -> clueHi
        "gu" -> clueGu
        else -> clueEn
    }
}

data class Environment(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameGu: String,
    val emoji: String,
    val gradientColors: List<Color>,
    val missions: List<Mission>
) {
    fun getName(lang: String): String = when (lang) {
        "hi" -> nameHi
        "gu" -> nameGu
        else -> nameEn
    }
}

val environments = listOf(
    Environment(
        id = "jungle",
        nameEn = "Jungle Safari",
        nameHi = "जंगली सफारी",
        nameGu = "જંગલ સફારી",
        emoji = "🌴",
        gradientColors = listOf(Color(0xFF2E7D32), Color(0xFF81C784)),
        missions = listOf(
            Mission(
                id = "jungle_lion",
                titleEn = "The Mighty Mane",
                titleHi = "महान अयाल वाला",
                titleGu = "મહાન કેશવાળી વાળો",
                targetAnimalId = "lion",
                clueEn = "I am a powerful wild cat with a majestic mane. My roar can be heard 5 miles away!",
                clueHi = "मैं एक शानदार अयाल वाला शक्तिशाली जंगली बिल्ली हूँ। मेरी दहाड़ 5 मील दूर तक सुनी जा सकती है!",
                clueGu = "હું એક ભવ્ય કેશવાળી વાળું શક્તિશાળી જંગલી બિલાડી છું. મારી ગર્જના 5 માઈલ દૂર સુધી સાંભળી શકાય છે!"
            ),
            Mission(
                id = "jungle_panda",
                titleEn = "Bamboo Muncher",
                titleHi = "बांस खाने वाला",
                titleGu = "વાંસ ખાનાર",
                targetAnimalId = "panda",
                clueEn = "I have black patches around my eyes and love munching on sweet green bamboo all day!",
                clueHi = "मेरी आँखों के चारों ओर काले धब्बे हैं और मुझे दिन भर मीठे हरे बाँस चबाना बहुत पसंद है!",
                clueGu = "મારી આંખોની ફરતે કાળા ડાઘ છે અને મને આખો દિવસ મીઠા લીલા વાંસ ચાવવાનું ખૂબ ગમે છે!"
            ),
            Mission(
                id = "jungle_cheetah",
                titleEn = "The Spotted Sprinter",
                titleHi = "चित्तीदार धावक",
                titleGu = "ચિત્તીદાર દોડવીર",
                targetAnimalId = "cheetah",
                clueEn = "I am covered in spots and have tear-stripes on my face. I can run faster than a highway car!",
                clueHi = "मैं काले धब्बों से ढका हूँ और मेरे चेहरे पर आँसू जैसी रेखाएँ हैं। मैं हाईवे की कार से भी तेज़ दौड़ सकता हूँ!",
                clueGu = "હું કાળા ડાઘથી ઢંકાયેલો છું અને મારા ચહેરા પર આંસુ જેવી રેખાઓ છે. હું હાઇવેની કાર કરતાં પણ ઝડપથી દોડી શકું છું!"
            )
        )
    ),
    Environment(
        id = "arctic",
        nameEn = "Arctic Expedition",
        nameHi = "आर्कटिक अभियान",
        nameGu = "આર્કટિક અભિયાન",
        emoji = "❄️",
        gradientColors = listOf(Color(0xFF0277BD), Color(0xFF4FC3F7)),
        missions = listOf(
            Mission(
                id = "arctic_polar_bear",
                titleEn = "Giant of the Ice",
                titleHi = "बर्फ का विशालकाय",
                titleGu = "બરફનો વિશાળકાય",
                targetAnimalId = "polar bear",
                clueEn = "I am a massive white bear. My thick fur keeps me warm on frozen ice sheets!",
                clueHi = "मैं एक विशाल सफेद भालू हूँ। मेरा घना रोयाँ मुझे जमी हुई बर्फ की परतों पर गर्म रखता है!",
                clueGu = "હું એક વિશાળ સફેદ રીંછ છું. મારી જાડી રુંવાટી મને જામી ગયેલા બરફ પર ગરમ રાખે છે!"
            ),
            Mission(
                id = "arctic_fox",
                titleEn = "Snow Shadow",
                titleHi = "बर्फ की परछाई",
                titleGu = "બરફનો પડછાયો",
                targetAnimalId = "arctic fox",
                clueEn = "I am a small fox with fluffy white fur that changes to grey in summer. I blend perfectly with snow!",
                clueHi = "मैं रोएँदार सफेद बालों वाली एक छोटी लोमड़ी हूँ जो गर्मियों में भूरी हो जाती है। मैं बर्फ में पूरी तरह मिल जाती हूँ!",
                clueGu = "હું રુંવાટીદાર સફેદ વાળવાળું એક નાનું શિયાળ છું જે ઉનાળામાં ભૂખરું થઈ જાય છે. હું બરફમાં સંપૂર્ણ ભળી જાઉં છું!"
            ),
            Mission(
                id = "arctic_reindeer",
                titleEn = "The Sleigh Runner",
                titleHi = "स्लेज धावक",
                titleGu = "સ્લેજ દોડવીર",
                targetAnimalId = "reindeer",
                clueEn = "I have large, beautiful antlers and help pull sleighs in the cold north poles!",
                clueHi = "मेरे पास बड़े, सुंदर सींग (एंटलर) हैं और मैं ठंडे उत्तरी ध्रुव में स्लेज खींचने में मदद करता हूँ!",
                clueGu = "મારી પાસે મોટા, સુંદર શિંગડા છે અને હું ઠંડા ઉત્તર ધ્રુવમાં સ્લેજ ખેંચવામાં મદદ કરું છું!"
            )
        )
    ),
    Environment(
        id = "desert",
        nameEn = "Desert Trek",
        nameHi = "रेगिस्तानी यात्रा",
        nameGu = "રણ પ્રવાસ",
        emoji = "🏜️",
        gradientColors = listOf(Color(0xFFE65100), Color(0xFFFFB74D)),
        missions = listOf(
            Mission(
                id = "desert_camel",
                titleEn = "Desert Ship",
                titleHi = "रेगिस्तान का जहाज",
                titleGu = "રણનું વહાણ",
                targetAnimalId = "camel",
                clueEn = "I have humps on my back to store fat and can go days without drinking a single drop of water!",
                clueHi = "मेरी पीठ पर वसा जमा करने के लिए कूबड़ हैं और मैं पानी की एक बूंद पिए बिना कई दिनों तक रह सकता हूँ!",
                clueGu = "મારી પીઠ પર ચરબી સંગ્રહ કરવા માટે ખૂંધ છે અને હું પાણીનું એક ટીપું પીધા વગર ઘણા દિવસો સુધી રહી શકું છું!"
            ),
            Mission(
                id = "desert_coyote",
                titleEn = "The Prairie Singer",
                titleHi = "प्रेयरी गायक",
                titleGu = "પ્રેરી ગાયક",
                targetAnimalId = "coyote",
                clueEn = "I am a clever wild canine who howls at the desert moon and looks like a small wolf.",
                clueHi = "मैं एक चतुर जंगली कुत्ता हूँ जो रेगिस्तानी चाँद पर चिल्लाता है और एक छोटे भेड़िये जैसा दिखता हूँ।",
                clueGu = "હું એક ચતુર જંગલી કૂતરો છું જે રણના ચંદ્ર તરફ જોઈને લાળી કરે છે અને નાના વરુ જેવો દેખાવું છું."
            )
        )
    ),
    Environment(
        id = "ocean",
        nameEn = "Ocean Deep-Dive",
        nameHi = "समुद्र की गहराई",
        nameGu = "સમુદ્ર સફર",
        emoji = "🌊",
        gradientColors = listOf(Color(0xFF0D47A1), Color(0xFF00B0FF)),
        missions = listOf(
            Mission(
                id = "ocean_otter",
                titleEn = "River Playmate",
                titleHi = "नदी का साथी",
                titleGu = "નદીનો સાથી",
                targetAnimalId = "otter",
                clueEn = "I love to float on my back, hold hands with my friends, and use stones to crack open shells!",
                clueHi = "मुझे अपनी पीठ के बल तैरना, दोस्तों के हाथ पकड़ना और कड़े शेल खोलने के लिए पत्थरों का उपयोग करना पसंद है!",
                clueGu = "મને મારી પીઠ પર તરવું, મિત્રોના હાથ પકડવા અને કડક શેલ ખોલવા માટે પથ્થરોનો ઉપયોગ કરવો ગમે છે!"
            ),
            Mission(
                id = "ocean_platypus",
                titleEn = "Dino Bill",
                titleHi = "डायनासोर जैसी चोंच",
                titleGu = "ડાયનાસોર જેવી ચાંચ",
                targetAnimalId = "platypus",
                clueEn = "I have a bill like a duck, a beaver tail, lay eggs, but I am still a mammal!",
                clueHi = "मेरी बत्तख जैसी चोंच और बीवर जैसी पूंछ है, मैं अंडे देता हूँ, लेकिन फिर भी मैं एक स्तनधारी हूँ!",
                clueGu = "મારી બતક જેવી ચાંચ અને બીવર જેવી પૂંછડી છે, હું ઈંડા મુકું છું, પણ તેમ છતાં હું એક સસ્તન પ્રાણી છું!"
            )
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdventureModeScreen(
    viewModel: AnimalViewModel,
    onBackClick: () -> Unit,
    onAnimalClick: (String) -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    val progress by viewModel.userProgress.collectAsState()
    val completedMissions by viewModel.completedMissions.collectAsState()

    // Screen state
    var selectedEnv by remember { mutableStateOf<Environment?>(null) }
    var activeMission by remember { mutableStateOf<Mission?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (lang == "hi") "साहसिक एडवेंचर मोड 🗺️"
                        else if (lang == "gu") "સાહસિક એડવેન્ચર મોડ 🗺️"
                        else "Adventure Mode 🗺️",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("adventure_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.resetAdventureMode() },
                        modifier = Modifier.testTag("adventure_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Missions",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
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
        ) {
            // Header Stats Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (lang == "hi") "आपकी प्रगति" else if (lang == "gu") "તમારી પ્રગતિ" else "Your Stats",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Level ${progress.level} Explorer",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐ ", fontSize = 20.sp)
                            Text(
                                text = "${progress.stars}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⚡ ", fontSize = 20.sp)
                            Text(
                                text = "${progress.xp} XP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Screen Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = if (lang == "hi") "एक वातावरण चुनें और खोज शुरू करें!"
                        else if (lang == "gu") "એક વાતાવરણ પસંદ કરો અને શોધ શરૂ કરો!"
                        else "Choose an environment to start your discovery mission!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                }

                items(environments) { env ->
                    val completedCount = env.missions.count { completedMissions.contains(it.id) }
                    val totalMissions = env.missions.size
                    val isAllCompleted = completedCount == totalMissions

                    EnvironmentCard(
                        env = env,
                        lang = lang,
                        completedCount = completedCount,
                        totalMissions = totalMissions,
                        isAllCompleted = isAllCompleted,
                        onClick = {
                            selectedEnv = env
                        }
                    )
                }
            }
        }
    }

    // Interactive Environment Detail Drawer / Bottom View representation using Dialog
    selectedEnv?.let { env ->
        Dialog(
            onDismissRequest = { selectedEnv = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // Header inside environment sheet
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(env.emoji, fontSize = 36.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = env.getName(lang),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (lang == "hi") "दैनिक रोमांच मिशन" else if (lang == "gu") "દૈનિક સાહસ મિશન" else "Wild Discovery Quests",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { selectedEnv = null }
                        ) {
                            Text("✕", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Missions list
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(env.missions) { mission ->
                            val isCompleted = completedMissions.contains(mission.id)
                            MissionItemRow(
                                mission = mission,
                                lang = lang,
                                isCompleted = isCompleted,
                                onClick = {
                                    activeMission = mission
                                }
                            )
                        }
                    }

                    Button(
                        onClick = { selectedEnv = null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (lang == "hi") "वापस जाएँ" else if (lang == "gu") "પાછા જાઓ" else "Back to Map",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Active Mission Dialogue / Interactive Play State
    activeMission?.let { mission ->
        var isWrongSelected by remember { mutableStateOf(false) }
        var isCorrectSelected by remember { mutableStateOf(false) }
        var selectedAnswerId by remember { mutableStateOf<String?>(null) }

        // Dynamic multi-choice options generation
        val options = remember(mission) {
            val correctAnimal = viewModel.getAnimalById(mission.targetAnimalId)
            val allAnimals = viewModel.filteredAnimals.value
            val wrgList = allAnimals.filter { it.id != mission.targetAnimalId }.shuffled().take(2)
            if (correctAnimal != null) {
                (wrgList + correctAnimal).shuffled()
            } else {
                wrgList.shuffled()
            }
        }

        Dialog(
            onDismissRequest = {
                activeMission = null
            },
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .shadow(16.dp, RoundedCornerShape(28.dp))
                    .testTag("mission_dialog_${mission.id}")
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Mission Goal Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎯 ", fontSize = 24.sp)
                            Text(
                                text = mission.getTitle(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { activeMission = null }) {
                            Text("✕", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Clue Banner Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lang == "hi") "सुराग सुनो! 👇" else if (lang == "gu") "કડી સાંભળો! 👇" else "Listen to Clue! 👇",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                )
                                IconButton(
                                    onClick = { viewModel.speak(mission.getClue(lang)) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "Read Clue",
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mission.getClue(lang),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                textAlign = TextAlign.Left
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Choice options
                    Text(
                        text = if (lang == "hi") "इस जीव को पहचानें:" else if (lang == "gu") "આ જીવને ઓળખો:" else "Identify this creature:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    options.forEach { animal ->
                        val isThisCorrect = animal.id == mission.targetAnimalId
                        val isSelected = selectedAnswerId == animal.id
                        val btnColor = if (isCorrectSelected && isThisCorrect) {
                            Color(0xFF81C784) // green success
                        } else if (isWrongSelected && isSelected) {
                            Color(0xFFE57373) // red fail
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }

                        val textColor = if ((isCorrectSelected && isThisCorrect) || (isWrongSelected && isSelected)) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = btnColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable(enabled = !isCorrectSelected) {
                                    selectedAnswerId = animal.id
                                    if (isThisCorrect) {
                                        isCorrectSelected = true
                                        isWrongSelected = false
                                        viewModel.completeMission(mission.id, mission.rewardXp)
                                        viewModel.speak(
                                            if (lang == "hi") "बधाई हो! आपने ${animal.getName(lang)} को खोज निकाला!"
                                            else if (lang == "gu") "અભિનંદન! તમે ${animal.getName(lang)} ને શોધી કાઢ્યું!"
                                            else "Awesome job! You discovered the ${animal.getName(lang)}!"
                                        )
                                    } else {
                                        isWrongSelected = true
                                        viewModel.speak(
                                            if (lang == "hi") "ओह! यह गलत है। फिर से प्रयास करें।"
                                            else if (lang == "gu") "અરેરે! આ ખોટું છે. ફરીથી પ્રયત્ન કરો."
                                            else "Oh, that is not it! Let's try again!"
                                        )
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(animal.emoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(
                                        text = animal.getName(lang),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = textColor
                                    )
                                }
                                if (isCorrectSelected && isThisCorrect) {
                                    Text("✅", fontSize = 18.sp)
                                } else if (isWrongSelected && isSelected) {
                                    Text("❌", fontSize = 18.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mission Completion Message & Navigation Details Button
                    AnimatedVisibility(
                        visible = isCorrectSelected,
                        enter = fadeIn() + expandVertically()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (lang == "hi") "मिशन सफलतापूर्वक पूरा हुआ! 🎉\n+${mission.rewardXp} XP, +${mission.rewardStars} सितारे"
                                else if (lang == "gu") "મિશન સફળતાપૂર્વક પૂર્ણ થયું! 🎉\n+${mission.rewardXp} XP, +${mission.rewardStars} તારા"
                                else "Mission Complete! 🎉\n+${mission.rewardXp} XP, +${mission.rewardStars} Stars",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF388E3C),
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        activeMission = null
                                        onAnimalClick(mission.targetAnimalId)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(
                                        text = if (lang == "hi") "विवरण पढ़ें 📖" else if (lang == "gu") "વિગત વાંચો 📖" else "Read Details 📖",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = { activeMission = null },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = if (lang == "hi") "अगला मिशन" else if (lang == "gu") "બીજું મિશન" else "Next Mission",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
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
fun EnvironmentCard(
    env: Environment,
    lang: String,
    completedCount: Int,
    totalMissions: Int,
    isAllCompleted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("env_card_${env.id}"),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(env.gradientColors))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.7f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = env.getName(lang),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    Text(
                        text = if (lang == "hi") "मिशन पूरे हुए: $completedCount/$totalMissions"
                        else if (lang == "gu") "મિશન પૂર્ણ થયા: $completedCount/$totalMissions"
                        else "Completed: $completedCount/$totalMissions",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isAllCompleted) {
                            if (lang == "hi") "पूर्ण ✅" else if (lang == "gu") "પૂર્ણ ✅" else "Finished ✅"
                        } else {
                            if (lang == "hi") "अन्वेषण करें 🗺️" else if (lang == "gu") "અન્વેષણ કરો 🗺️" else "Explore 🗺️"
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Floating Emoji Anchor
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = env.emoji,
                    fontSize = 64.sp
                )
            }
        }
    }
}

@Composable
fun MissionItemRow(
    mission: Mission,
    lang: String,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("mission_item_${mission.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        border = if (isCompleted) {
            CardDefaults.outlinedCardBorder().copy(
                brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))
            )
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isCompleted) "✅" else "🎯",
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = mission.getTitle(lang),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (lang == "hi") "+${mission.rewardXp} XP • +${mission.rewardStars} सितारे"
                        else if (lang == "gu") "+${mission.rewardXp} XP • +${mission.rewardStars} તારા"
                        else "+${mission.rewardXp} XP • +${mission.rewardStars} Stars",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = if (isCompleted) {
                    if (lang == "hi") "पूर्ण" else if (lang == "gu") "પૂર્ણ" else "Done"
                } else {
                    if (lang == "hi") "खेलें" else if (lang == "gu") "રમો" else "Play"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
        }
    }
}
