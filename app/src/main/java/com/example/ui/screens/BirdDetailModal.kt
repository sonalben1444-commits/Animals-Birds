package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.Animal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirdDetailModal(
    animal: Animal,
    lang: String,
    onDismissRequest: () -> Unit,
    onSpeak: (String) -> Unit,
    onViewFullDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val scrollState = rememberScrollState()

    // Animation for entrance scale
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isVisible = true
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onDismissRequest() },
            contentAlignment = Alignment.Center
        ) {
            // Modal Container
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF0F1A1C) else Color(0xFFFFFDF6)
                ),
                modifier = modifier
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.85f)
                    .shadow(16.dp, RoundedCornerShape(32.dp))
                    .clickable(enabled = false) { } // prevent clicks from closing dialog
                    .testTag("bird_detail_modal_${animal.id}")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // --- Modal Header with Close Button ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "🦜",
                                fontSize = 24.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = if (lang == "hi") "पक्षी पासपोर्ट" else if (lang == "gu") "પક્ષી પાસપોર્ટ" else "Bird Passport",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onDismissRequest,
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f),
                                    CircleShape
                                )
                                .testTag("close_modal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // --- Scrollable Bento Content ---
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        
                        // 1. Bento Header Card (Full Width)
                        BentoHeaderCell(
                            animal = animal,
                            lang = lang,
                            isDark = isDark,
                            onSpeak = onSpeak
                        )

                        // 2. Bento Row 1: Habitat & Diet (Asymmetrical/Equal Double Columns)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            BentoHabitatCell(
                                animal = animal,
                                lang = lang,
                                isDark = isDark,
                                modifier = Modifier.weight(1f)
                            )
                            BentoDietCell(
                                animal = animal,
                                lang = lang,
                                isDark = isDark,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // 3. Bento Row 2: Physical Stats & Tracks
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            BentoStatsCell(
                                animal = animal,
                                lang = lang,
                                isDark = isDark,
                                modifier = Modifier.weight(1.1f)
                            )
                            BentoTracksCell(
                                animal = animal,
                                lang = lang,
                                isDark = isDark,
                                modifier = Modifier.weight(0.9f)
                            )
                        }

                        // 4. Bento Fun Facts (Full Width)
                        BentoFunFactsCell(
                            animal = animal,
                            lang = lang,
                            isDark = isDark
                        )

                        // 5. Bento Interesting Facts / Secret Info (Full Width)
                        BentoInterestingFactsCell(
                            animal = animal,
                            lang = lang,
                            isDark = isDark
                        )

                        // Empty space for layout safety
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // --- Bottom Actions Panel ---
                    Surface(
                        tonalElevation = 8.dp,
                        color = if (isDark) Color(0xFF1E2E30) else Color(0xFFFFFDF6),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismissRequest,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    if (lang == "hi") "बंद करें" else if (lang == "gu") "બંધ કરો" else "Close",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = onViewFullDetail,
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("view_full_detail_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Launch,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (lang == "hi") "पूरी जानकारी 📕" 
                                    else if (lang == "gu") "પૂરી વિગત 📕" 
                                    else "Full Details 📕",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// BENTO CELLS IMPLEMENTATIONS
// ==========================================

@Composable
fun BentoHeaderCell(
    animal: Animal,
    lang: String,
    isDark: Boolean,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1E2E30) else Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
    ) {
        Column {
            // Top Image Header with Overlay Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                AsyncImage(
                    model = animal.imageUrl,
                    contentDescription = animal.getName(lang),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Linear Gradient Overlay for text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.1f),
                                    Color.Black.copy(alpha = 0.7f)
                                )
                            )
                        )
                )

                // Floating Action Sound / Read aloud Button
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentAlignment = Alignment.TopEnd
                ) {
                    IconButton(
                        onClick = {
                            val textToSpeak = "${animal.getName(lang)}. Scientific name: ${animal.scientificName}. " +
                                    (if (lang == "hi") "यह पक्षी " + animal.liveHi + " में रहता है।" else if (lang == "gu") "આ પક્ષી " + animal.liveGu + " માં રહે છે." else "This bird lives in " + animal.liveEn)
                            onSpeak(textToSpeak)
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .shadow(4.dp, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak Details",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Bottom Content Over Image (Emoji and Name)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = animal.emoji,
                        fontSize = 48.sp,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = animal.getName(lang),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = animal.scientificName,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Quick Badges below image
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flying badge
                BentoBadge(
                    emoji = if (animal.canFly) "🦅" else "🐧",
                    label = if (animal.canFly) {
                        if (lang == "hi") "उड़ सकता है" else if (lang == "gu") "ઊડી શકે" else "Can Fly"
                    } else {
                        if (lang == "hi") "उड़ नहीं सकता" else if (lang == "gu") "ઊડી ન શકે" else "Flightless"
                    },
                    bgColor = if (animal.canFly) Color(0xFFE3F2FD) else Color(0xFFFFEBEE),
                    textColor = if (animal.canFly) Color(0xFF1E88E5) else Color(0xFFE53935)
                )

                // Swimming badge
                if (animal.canSwim) {
                    BentoBadge(
                        emoji = "🏊",
                        label = if (lang == "hi") "तैर सकता है" else if (lang == "gu") "તરી શકે" else "Can Swim",
                        bgColor = Color(0xFFE0F7FA),
                        textColor = Color(0xFF00838F)
                    )
                }

                // Lifestyle / Diet badge
                BentoBadge(
                    emoji = "🌲",
                    label = animal.lifestyle,
                    bgColor = Color(0xFFF1F8E9),
                    textColor = Color(0xFF558B2F)
                )
            }
        }
    }
}

@Composable
fun BentoHabitatCell(
    animal: Animal,
    lang: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val containerBg = if (isDark) Color(0xFF0F2C30) else Color(0xFFE0F7FA)
    val textColor = if (isDark) Color(0xFF80DEEA) else Color(0xFF006064)
    val bodyColor = if (isDark) Color(0xFFE0F7FA) else Color(0xFF00363A)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        modifier = modifier
            .height(140.dp)
            .shadow(2.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🏡", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == "hi") "आवास" else if (lang == "gu") "રહેઠાણ" else "Habitat",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
            Text(
                text = animal.getLive(lang),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = bodyColor,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BentoDietCell(
    animal: Animal,
    lang: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val isCarnivore = animal.diet.contains("Carnivore", ignoreCase = true)
    val isHerbivore = animal.diet.contains("Herbivore", ignoreCase = true)

    val containerBg = if (isDark) {
        if (isCarnivore) Color(0xFF3E1F24) else if (isHerbivore) Color(0xFF1A331E) else Color(0xFF332A18)
    } else {
        if (isCarnivore) Color(0xFFFFEBEE) else if (isHerbivore) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
    }

    val textColor = if (isDark) {
        if (isCarnivore) Color(0xFFEF9A9A) else if (isHerbivore) Color(0xFFA5D6A7) else Color(0xFFFFCC80)
    } else {
        if (isCarnivore) Color(0xFFC62828) else if (isHerbivore) Color(0xFF2E7D32) else Color(0xFFEF6C00)
    }

    val bodyColor = if (isDark) Color(0xFFECEFF1) else Color(0xFF263238)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        modifier = modifier
            .height(140.dp)
            .shadow(2.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isCarnivore) "🥩" else if (isHerbivore) "🥬" else "🍇", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (lang == "hi") "आहार" else if (lang == "gu") "ખોરાક" else "Diet",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
                
                Surface(
                    color = textColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = animal.diet,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = animal.getEat(lang),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = bodyColor,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BentoStatsCell(
    animal: Animal,
    lang: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val containerBg = if (isDark) Color(0xFF2B2315) else Color(0xFFFFF8E1)
    val textColor = if (isDark) Color(0xFFFFD54F) else Color(0xFFF57F17)
    val labelColor = if (isDark) Color(0xFFB0BEC5) else Color(0xFF546E7A)
    val valColor = if (isDark) Color.White else Color(0xFF212121)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        modifier = modifier
            .height(180.dp)
            .shadow(2.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📏", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == "hi") "शारीरिक माप" else if (lang == "gu") "શારીરિક માપ" else "Body Stats",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }

            // Stat 1: Size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (lang == "hi") "आकार" else if (lang == "gu") "કદ" else "Size",
                    fontSize = 11.sp,
                    color = labelColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    animal.size,
                    fontSize = 12.sp,
                    color = valColor,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Stat 2: Weight
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (lang == "hi") "वजन" else if (lang == "gu") "વજન" else "Weight",
                    fontSize = 11.sp,
                    color = labelColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    animal.weight,
                    fontSize = 12.sp,
                    color = valColor,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Stat 3: Speed
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (lang == "hi") "गति" else if (lang == "gu") "ઝડપ" else "Speed",
                    fontSize = 11.sp,
                    color = labelColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    animal.speed,
                    fontSize = 12.sp,
                    color = valColor,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun BentoTracksCell(
    animal: Animal,
    lang: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val containerBg = if (isDark) Color(0xFF2D1826) else Color(0xFFFCE4EC)
    val textColor = if (isDark) Color(0xFFF48FB1) else Color(0xFFC2185B)
    val bodyColor = if (isDark) Color(0xFFFCE4EC) else Color(0xFF880E4F)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        modifier = modifier
            .height(180.dp)
            .shadow(2.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("👣", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == "hi") "पदचिह्न" else if (lang == "gu") "પગલાં" else "Tracks",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }

            Text(
                text = animal.footprints,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = bodyColor,
                lineHeight = 16.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Conservation Level bottom tag
            Surface(
                color = textColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = animal.conservationStatus,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun BentoFunFactsCell(
    animal: Animal,
    lang: String,
    isDark: Boolean
) {
    val facts = animal.getFunFacts(lang)
    if (facts.isEmpty()) return

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF15182C) else Color(0xFFF3E5F5)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✨", fontSize = 22.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == "hi") "रोचक तथ्य" else if (lang == "gu") "રસપ્રદ તથ્યો" else "Amazing Facts",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color(0xFFCE93D8) else Color(0xFF6A1B9A)
                )
            }

            facts.forEachIndexed { index, fact ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "${index + 1}. ",
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFCE93D8) else Color(0xFF7B1FA2),
                        fontSize = 14.sp
                    )
                    Text(
                        text = fact,
                        fontSize = 13.sp,
                        color = if (isDark) Color(0xFFECEFF1) else Color(0xFF4A148C),
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun BentoInterestingFactsCell(
    animal: Animal,
    lang: String,
    isDark: Boolean
) {
    val facts = animal.getInterestingFacts(lang)
    if (facts.isEmpty()) return

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1E2E30) else Color(0xFFFFF9C4)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🧠", fontSize = 22.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == "hi") "ज्ञान कोना" else if (lang == "gu") "જ્ઞાન કોર્નર" else "Secret Knowledge",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color(0xFFFFF176) else Color(0xFFF57F17)
                )
            }

            facts.forEachIndexed { index, fact ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "• ",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color(0xFFFFF176) else Color(0xFFF57F17),
                        fontSize = 16.sp
                    )
                    Text(
                        text = fact,
                        fontSize = 13.sp,
                        color = if (isDark) Color(0xFFECEFF1) else Color(0xFF5D4037),
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun BentoBadge(
    emoji: String,
    label: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}
