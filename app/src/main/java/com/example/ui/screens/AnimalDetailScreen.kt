package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.Animal
import com.example.ui.viewmodel.AnimalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalDetailScreen(
    viewModel: AnimalViewModel,
    animalId: String,
    onArClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    val isFav by viewModel.isAnimalFavorite(animalId).collectAsState(initial = false)
    val animal = remember(animalId) { viewModel.getAnimalById(animalId) }
    var showBentoModal by remember { mutableStateOf(false) }

    LaunchedEffect(animalId) {
        viewModel.viewAnimalDetails(animalId)
    }

    if (animal == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Oops! Creature not found.", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        animal.getName(lang),
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Favorite Toggle
                    IconButton(
                        onClick = { viewModel.toggleFavorite(animal.id) },
                        modifier = Modifier.testTag("favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Favorite Toggle",
                            tint = if (isFav) Color(0xFFFBC02D) else MaterialTheme.colorScheme.onSurface
                        )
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // --- SECTION 1: HD Picture & Image Gallery ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .shadow(4.dp, RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                // Coil loading image, falling back gracefully to giant emoji if offline
                SubcomposeAsyncImage(
                    model = animal.imageUrl,
                    contentDescription = animal.getName(lang),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        // Offline Fallback - Display huge, stunning emoji representing the animal
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = animal.emoji,
                                fontSize = 110.sp
                            )
                        }
                    }
                )

                // Quick Pronunciation overlay button
                IconButton(
                    onClick = {
                        viewModel.speak(animal.getName(lang) + ". " + animal.getSoundTranscription(lang))
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .size(54.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .shadow(4.dp, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speak Pronunciation",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Emoji Badge overlay at top-left
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .size(48.dp),
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(animal.emoji, fontSize = 24.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- SECTION 2: Header Info & Speech Trigger ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = animal.getName(lang),
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "🔬 ${animal.scientificName}",
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "🏷️ ${animal.getLocalName(lang)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- Augmented Reality (AR) Button ---
            Button(
                onClick = {
                    onArClick(animal.id)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("view_in_ar_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = "View in AR",
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == "hi") "एआर में देखें (View in AR) 🎥"
                        else if (lang == "gu") "AR માં જુઓ (View in AR) 🎥"
                        else "View in AR 🎥",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                }
            }

            // If bird, show "View Bento Grid Passport"
            if (animal.category.equals("Birds", ignoreCase = true)) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        showBentoModal = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("view_bento_passport_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text("🦜 ", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (lang == "hi") "बेंटो पासपोर्ट देखें (Bento Passport) 🎫"
                            else if (lang == "gu") "બેન્ટો પાસપોર્ટ જુઓ (Bento Passport) 🎫"
                            else "View Bento Passport 🎫",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- SECTION 3: Information Grid Table ---
            Text(
                text = if (lang == "hi") "जीव संबंधी बुनियादी जानकारी:"
                else if (lang == "gu") "પ્રાણી સંબંધી સામાન્ય માહિતી:"
                else "Creature Facts Sheet",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow(
                        icon = "🏡",
                        label = if (lang == "hi") "घर / कहाँ रहता है" else if (lang == "gu") "રહેઠાણ" else "Habitat",
                        value = animal.getLive(lang)
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                    InfoRow(
                        icon = "🍎",
                        label = if (lang == "hi") "क्या खाता है" else if (lang == "gu") "ખોરાક" else "Eats",
                        value = animal.getEat(lang)
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                    InfoRow(
                        icon = "📈",
                        label = if (lang == "hi") "संरक्षण की स्थिति" else if (lang == "gu") "સંરક્ષણ સ્થિતિ" else "Status",
                        value = animal.conservationStatus
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                    InfoRow(
                        icon = "🐾",
                        label = if (lang == "hi") "पैरों के निशान" else if (lang == "gu") "પગલાની છાપ" else "Footprints",
                        value = animal.footprints
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- SECTION 4: Kids terminology (Baby, Group) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BabyGroupCard(
                    title = if (lang == "hi") "शिशु / बच्चा 👶" else if (lang == "gu") "બચ્ચું 👶" else "Baby Name 👶",
                    name = animal.getBabyName(lang),
                    modifier = Modifier.weight(1f)
                )
                BabyGroupCard(
                    title = if (lang == "hi") "समूह / झुंड 👥" else if (lang == "gu") "ટોળું 👥" else "Group Name 👥",
                    name = animal.getGroupName(lang),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- SECTION 5: Interesting & Fun Facts (Interactive TTS) ---
            Text(
                text = if (lang == "hi") "दिलचस्प बातें ✨" else if (lang == "gu") "રસપ્રદ વાતો ✨" else "Interesting Facts ✨",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            animal.getInterestingFacts(lang).forEach { fact ->
                InteractiveFactCard(fact = fact, onSpeak = { viewModel.speak(fact) })
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (lang == "hi") "मज़ेदार तथ्य 🎉" else if (lang == "gu") "રમુજી વાતો 🎉" else "Fun Facts 🎉",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            animal.getFunFacts(lang).forEach { fact ->
                InteractiveFactCard(fact = fact, onSpeak = { viewModel.speak(fact) })
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- SECTION 6: Metrics Card ---
            MetricsGrid(animal = animal, lang = lang)

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showBentoModal && animal.category.equals("Birds", ignoreCase = true)) {
        BirdDetailModal(
            animal = animal,
            lang = lang,
            onDismissRequest = { showBentoModal = false },
            onSpeak = { text -> viewModel.speak(text) },
            onViewFullDetail = { showBentoModal = false }
        )
    }
}

@Composable
fun InfoRow(icon: String, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 22.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BabyGroupCard(title: String, name: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = modifier.shadow(2.dp, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun InteractiveFactCard(fact: String, onSpeak: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .shadow(1.dp, RoundedCornerShape(16.dp))
            .clickable { onSpeak() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "💡",
                fontSize = 20.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = fact,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.VolumeUp,
                contentDescription = "Speak Fact",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(20.dp)
            )
        }
    }
}

@Composable
fun MetricsGrid(animal: Animal, lang: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (lang == "hi") "शारीरिक विशेषताएँ" else if (lang == "gu") "શારીરિક વિશેષતાઓ" else "Physical Features",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                MetricItem(
                    label = if (lang == "hi") "जीवनकाल" else if (lang == "gu") "આયુષ્ય" else "Lifespan",
                    value = animal.lifespan,
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    label = if (lang == "hi") "आकार" else if (lang == "gu") "કદ" else "Size",
                    value = animal.size,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                MetricItem(
                    label = if (lang == "hi") "वजन" else if (lang == "gu") "વજન" else "Weight",
                    value = animal.weight,
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    label = if (lang == "hi") "गति / रफ़्तार" else if (lang == "gu") "ઝડપ" else "Speed",
                    value = animal.speed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
