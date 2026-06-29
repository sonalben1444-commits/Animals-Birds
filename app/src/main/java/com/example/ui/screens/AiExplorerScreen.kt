package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AiExploreUiState
import com.example.ui.viewmodel.AnimalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiExplorerScreen(
    viewModel: AnimalViewModel,
    onBackClick: () -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    val aiState by viewModel.aiExploreState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    // Popular cute AI searches for kids to tap
    val suggestions = remember {
        listOf(
            "Giraffe" to "🦒",
            "Koala" to "🐨",
            "Panda" to "🐼",
            "Kangaroo" to "🦘",
            "Snail" to "🐌"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (lang == "hi") "एआई पशु खोजकर्ता 🤖"
                        else if (lang == "gu") "AI પ્રાણી શોધક 🤖"
                        else "AI Animal Explorer 🤖",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("back_button")) {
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
            // --- AI HEADER AND TIPS ---
            Text(
                text = if (lang == "hi") "किसी भी जीव के बारे में पूछें!"
                else if (lang == "gu") "કોઈપણ પ્રાણી વિશે પૂછો!"
                else "Discover Any Animal in the World!",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = if (lang == "hi") "एआई रोबोट तुरंत सुंदर चित्र और जानकारी तैयार करेगा।"
                else if (lang == "gu") "AI રોબોટ તરત જ સુંદર માહિતી અને અવાજ તૈયાર કરશે."
                else "Our friendly AI Robot helper can find facts, sounds, and stories for any animal!",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // --- INPUT FIELD ---
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (lang == "hi") "उदाहरण: कंगारू, जिराफ, या पंडा..."
                        else if (lang == "gu") "ઉદાહરણ: કાંગારૂ, જિરાફ, અથવા પાંડા..."
                        else "Type: Kangaroo, Koala, Whale..."
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (searchQuery.isNotBlank()) {
                                viewModel.exploreWithAI(searchQuery)
                            }
                        },
                        modifier = Modifier
                            .testTag("ai_explore_submit_button")
                            .padding(end = 4.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Search with AI",
                            tint = Color.White
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_explorer_input_field")
            )

            // --- QUICK SUGGESTIONS BUBBLES ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { (name, emoji) ->
                    SuggestionChip(
                        onClick = {
                            searchQuery = name
                            viewModel.exploreWithAI(name)
                        },
                        label = { Text("$emoji $name") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("ai_suggest_$name")
                    )
                }
            }

            // --- RENDERING STATE VIEWS ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (val state = aiState) {
                    AiExploreUiState.Idle -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("✨🤖✨", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (lang == "hi") "रोबोट आपकी खोज का इंतजार कर रहा है!"
                                else if (lang == "gu") "રોબોટ તમારી શોધની રાહ જોઈ રહ્યો છે!"
                                else "AI Robot is Ready!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    AiExploreUiState.Loading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 5.dp,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (lang == "hi") "एआई रोबोट जानकारी ढूंढ रहा है..."
                                else if (lang == "gu") "AI રોબોટ માહિતી શોધી રહ્યો છે..."
                                else "AI is exploring the wilderness...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    is AiExploreUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("💡🧩", fontSize = 64.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = state.message,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                    is AiExploreUiState.Success -> {
                        AiExplorerSuccessView(
                            animal = state.animal,
                            lang = lang,
                            onSpeak = { text -> viewModel.speak(text) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiExplorerSuccessView(
    animal: com.example.data.repository.AiExploreResult.Success,
    lang: String,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- ANIMAL HEADER AND SPEAK ---
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(animal.emoji, fontSize = 48.sp)
                    IconButton(
                        onClick = {
                            onSpeak(animal.name + ". " + animal.description)
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak Pronunciation",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = animal.name,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = animal.description,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // --- GENERAL SPEC SHEET ---
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SpecBadge(emoji = "🏡", label = "Lives", value = animal.live)
                SpecBadge(emoji = "🍎", label = "Diet", value = animal.diet)
                SpecBadge(emoji = "🦁", label = "Type", value = animal.lifestyle)
            }
        }

        // --- FACTS LIST ---
        Text(
            text = if (lang == "hi") "रोबोट के दिलचस्प तथ्य: ✨"
            else if (lang == "gu") "રોબોટની રસપ્રદ વાતો: ✨"
            else "AI Fact Cards: ✨",
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
        )

        // Interesting Fact
        InteractiveFactCard(fact = animal.interestingFact, onSpeak = { onSpeak(animal.interestingFact) })

        // Fun Fact
        InteractiveFactCard(fact = animal.funFact, onSpeak = { onSpeak(animal.funFact) })

        // --- KID SAFE GUARDRAIL WARNING BANNER ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⚠️", fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                Text(
                    text = if (lang == "hi") "याद रखें: एआई कभी-कभी मजेदार मनगढ़ंत कहानियां बना सकता है! हमेशा माता-पिता से जांचें।"
                    else if (lang == "gu") "યાદ રાખો: AI ક્યારેક રમુજી કાલ્પનિક વાતો કહી શકે છે! હંમેશા વાલીઓ સાથે ખાતરી કરો."
                    else "Friendly Reminder: AI is a fun robot helper, but sometimes it makes up silly stories! Always double-check facts in a book!",
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SpecBadge(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = emoji, fontSize = 24.sp)
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
