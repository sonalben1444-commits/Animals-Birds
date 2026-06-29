package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.Animal
import com.example.ui.viewmodel.AnimalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalListScreen(
    viewModel: AnimalViewModel,
    categoryName: String?,
    onAnimalClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val rawAnimals by viewModel.filteredAnimals.collectAsState()

    // Interactive UI Filters
    var filterFlying by remember { mutableStateOf(false) }
    var filterSwimming by remember { mutableStateOf(false) }
    var filterDangerous by remember { mutableStateOf(false) }
    var selectedDietFilter by remember { mutableStateOf<String?>(null) } // "Herbivore", "Carnivore", "Omnivore"
    var selectedBirdForModal by remember { mutableStateOf<Animal?>(null) }

    val displayAnimals = remember(rawAnimals, filterFlying, filterSwimming, filterDangerous, selectedDietFilter) {
        rawAnimals.filter { animal ->
            (!filterFlying || animal.canFly) &&
            (!filterSwimming || animal.canSwim) &&
            (!filterDangerous || animal.isDangerous) &&
            (selectedDietFilter == null || animal.diet.equals(selectedDietFilter, ignoreCase = true))
        }
    }

    LaunchedEffect(categoryName) {
        viewModel.selectCategory(categoryName)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = categoryName ?: (if (lang == "hi") "सभी जीव" else if (lang == "gu") "બધા જીવો" else "All Creatures"),
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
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
            // --- Search Field ---
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = {
                    Text(
                        if (lang == "hi") "यहाँ नाम या भोजन खोजें..."
                        else if (lang == "gu") "અહીં નામ અથવા ખોરાક શોધો..."
                        else "Search by name, diet, or habitat..."
                    )
                },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("animal_search_input")
            )

            // --- Interactive Filter Row ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Flying Filter
                FilterChip(
                    selected = filterFlying,
                    onClick = { filterFlying = !filterFlying },
                    label = { Text("✈️ Flying") },
                    shape = RoundedCornerShape(16.dp)
                )

                // Swimming Filter
                FilterChip(
                    selected = filterSwimming,
                    onClick = { filterSwimming = !filterSwimming },
                    label = { Text("🏊 Swim") },
                    shape = RoundedCornerShape(16.dp)
                )

                // Dangerous Filter
                FilterChip(
                    selected = filterDangerous,
                    onClick = { filterDangerous = !filterDangerous },
                    label = { Text("🦖 Safe/Danger") },
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Diet Selection Sub-Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Herbivore", "Carnivore", "Omnivore").forEach { diet ->
                    val isSelected = selectedDietFilter == diet
                    val labelEmoji = when (diet) {
                        "Herbivore" -> "🥬"
                        "Carnivore" -> "🥩"
                        else -> "🍕"
                    }
                    SuggestionChip(
                        onClick = {
                            selectedDietFilter = if (isSelected) null else diet
                        },
                        label = { Text("$labelEmoji $diet") },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // --- Empty State ---
            if (displayAnimals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (lang == "hi") "कोई जीव नहीं मिला!"
                            else if (lang == "gu") "કોઈ જીવ મળ્યા નથી!"
                            else "No creatures found!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (lang == "hi") "कुछ और खोजने की कोशिश करें"
                            else if (lang == "gu") "કંઈક નવું શોધવાનો પ્રયત્ન કરો"
                            else "Try searching with a different word!",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            } else {
                // --- Grid list of Animals ---
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(displayAnimals) { animal ->
                        AnimalCard(
                            animal = animal,
                            lang = lang,
                            onPlaySound = {
                                viewModel.speak(animal.getName(lang) + ". " + animal.getSoundTranscription(lang))
                            },
                            onClick = {
                                if (animal.category.equals("Birds", ignoreCase = true) || (categoryName != null && categoryName.equals("Birds", ignoreCase = true))) {
                                    selectedBirdForModal = animal
                                } else {
                                    onAnimalClick(animal.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    selectedBirdForModal?.let { bird ->
        BirdDetailModal(
            animal = bird,
            lang = lang,
            onDismissRequest = { selectedBirdForModal = null },
            onSpeak = { text -> viewModel.speak(text) },
            onViewFullDetail = {
                selectedBirdForModal = null
                onAnimalClick(bird.id)
            }
        )
    }
}

@Composable
fun AnimalCard(
    animal: Animal,
    lang: String,
    onPlaySound: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("animal_card_${animal.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Quick action: Tap speaker directly to hear pronunciation
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopEnd
            ) {
                IconButton(
                    onClick = {
                        onPlaySound()
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Hear Sound",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = animal.emoji,
                fontSize = 56.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = animal.getName(lang),
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Text(
                text = animal.scientificName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )

            // Diet indicator badge
            val badgeBg = when (animal.diet) {
                "Herbivore" -> Color(0xFFE8F5E9)
                "Carnivore" -> Color(0xFFFFEBEE)
                else -> Color(0xFFFFF3E0)
            }
            val badgeText = when (animal.diet) {
                "Herbivore" -> Color(0xFF2E7D32)
                "Carnivore" -> Color(0xFFC62828)
                else -> Color(0xFFEF6C00)
            }

            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    text = animal.diet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
