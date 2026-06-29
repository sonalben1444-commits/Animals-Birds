package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AnimalViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentsScreen(
    viewModel: AnimalViewModel,
    onBackClick: () -> Unit
) {
    val lang by viewModel.selectedLanguage.collectAsState()
    val progress by viewModel.userProgress.collectAsState()
    val history by viewModel.studyHistory.collectAsState()
    val quizScores by viewModel.quizScores.collectAsState()

    // --- State: Parental Control Gate ---
    var gateUnlocked by remember { mutableStateOf(false) }
    
    // Generate simple random math question (e.g., 5 to 15)
    val num1 = remember { (6..12).random() }
    val num2 = remember { (4..9).random() }
    val correctAnswer = remember { num1 + num2 }
    
    var parentInputAnswer by remember { mutableStateOf("") }
    var showGateErrorMessage by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (lang == "hi") "शिक्षक एवं अभिभावक अनुभाग 🔒"
                        else if (lang == "gu") "શિક્ષક અને વાલીઓ માટે 🔒"
                        else "Parent & Teacher Section 🔒",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!gateUnlocked) {
                // --- PARENTAL GATE MODAL ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (lang == "hi") "केवल वयस्कों के लिए" else if (lang == "gu") "માત્ર વડીલો માટે" else "Parents / Teachers Only",
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (lang == "hi") "पहुंचने के लिए कृपया इस गणितीय प्रश्न का उत्तर दें:"
                        else if (lang == "gu") "પ્રવેશ મેળવવા માટે કૃપા કરીને આ ગણિતના પ્રશ્નનો જવાબ આપો:"
                        else "To verify your identity, please solve this math problem:",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                    )

                    // Math Equation Box
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = " $num1  +  $num2  =  ? ",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }

                    // Input Field
                    OutlinedTextField(
                        value = parentInputAnswer,
                        onValueChange = { parentInputAnswer = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        placeholder = { Text("Answer") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .width(140.dp)
                            .testTag("parent_gate_answer_input")
                    )

                    if (showGateErrorMessage) {
                        Text(
                            text = if (lang == "hi") "गलत उत्तर! कृपया पुनः प्रयास करें।"
                            else if (lang == "gu") "ખોટો જવાબ! ફરી પ્રયત્ન કરો."
                            else "Wrong answer! Please try again.",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (parentInputAnswer.trim() == correctAnswer.toString()) {
                                gateUnlocked = true
                            } else {
                                showGateErrorMessage = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                            .testTag("parent_gate_submit_button")
                    ) {
                        Text(
                            if (lang == "hi") "सत्यापित करें" else if (lang == "gu") "ખરાઈ કરો" else "Verify",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                // --- GATE UNLOCKED: PARENTS STATS SCREEN ---
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (lang == "hi") "सीखने की प्रगति रिपोर्ट 📊"
                            else if (lang == "gu") "પ્રગતિ અહેવાલ 📊"
                            else "Child Learning Progress 📊",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Score Analytics Card
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (lang == "hi") "कुल शैक्षिक आँकड़े"
                                    else if (lang == "gu") "કુલ શૈક્ષણિક આંકડા"
                                    else "Cumulative Performance Metrics",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    ProgressMetricItem(
                                        emoji = "🎓",
                                        label = if (lang == "hi") "स्तर" else if (lang == "gu") "લેવલ" else "Level",
                                        value = "${progress.level}"
                                    )
                                    ProgressMetricItem(
                                        emoji = "⚡",
                                        label = "XP",
                                        value = "${progress.xp}"
                                    )
                                    ProgressMetricItem(
                                        emoji = "⭐",
                                        label = if (lang == "hi") "सितारे" else if (lang == "gu") "તારા" else "Stars",
                                        value = "${progress.stars}"
                                    )
                                }
                            }
                        }
                    }

                    // Study History Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (lang == "hi") "हाल ही में सीखे गए जीव 📚"
                                else if (lang == "gu") "હાલમાં શીખેલા જીવો 📚"
                                else "Recently Studied Creatures 📚",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            if (history.isNotEmpty()) {
                                IconButton(onClick = { viewModel.clearStudyHistory() }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Clear Logs",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    // Study history feed
                    if (history.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (lang == "hi") "अभी तक कोई जीव नहीं पढ़ा गया है।"
                                    else if (lang == "gu") "હજી સુધી કોઈ જીવ ભણવામાં આવ્યા નથી."
                                    else "No creatures studied yet. Encourage your child to view animal details!",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(history.take(6)) { (animal, timestamp) ->
                            val formattedTime = remember(timestamp) {
                                SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault()).format(Date(timestamp))
                            }
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(1.dp, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(animal.emoji, fontSize = 28.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(animal.getName(lang), fontWeight = FontWeight.Black, fontSize = 15.sp)
                                            Text(animal.category, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                        }
                                    }
                                    Text(
                                        text = formattedTime,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Recent Quiz Scores
                    item {
                        Text(
                            text = if (lang == "hi") "क्विज़ परिणाम इतिहास 🎮"
                            else if (lang == "gu") "ક્વિઝ પરિણામ ઇતિહાસ 🎮"
                            else "Quiz Performance Logs 🎮",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (quizScores.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 24.dp)
                            ) {
                                Text(
                                    text = if (lang == "hi") "कोई क्विज़ रिकॉर्ड नहीं मिला!"
                                    else if (lang == "gu") "કોઈ ક્વિઝ પરિણામ મળ્યા નથી!"
                                    else "No quiz results recorded yet. Play games to generate statistics!",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(quizScores.take(5)) { score ->
                            val scoreDate = remember(score.date) {
                                SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(score.date))
                            }
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(1.dp, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = score.category,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = scoreDate,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${score.score} / ${score.total}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp,
                                            color = if (score.score >= 4) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "🎯",
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressMetricItem(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = emoji, fontSize = 32.sp)
        Text(
            text = value,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 2.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}
