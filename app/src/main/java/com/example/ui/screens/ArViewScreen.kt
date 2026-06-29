package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import com.example.ui.viewmodel.AnimalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArViewScreen(
    viewModel: AnimalViewModel,
    animalId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    
    val lang by viewModel.selectedLanguage.collectAsState()
    val animal = remember(animalId) { viewModel.getAnimalById(animalId) }

    // State for Camera Permission
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // AR Model transformations
    var scale by remember { mutableStateOf(1.0f) }
    var rotation by remember { mutableStateOf(0.0f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    
    // UI HUD States
    var isPlaced by remember { mutableStateOf(false) }
    var showFlashEffect by remember { mutableStateOf(false) }
    var captureMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (lang == "hi") "${animal?.getName(lang)} एआर वर्ल्ड"
                        else if (lang == "gu") "${animal?.getName(lang)} AR વર્લ્ડ"
                        else "${animal?.getName(lang)} AR Camera",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .testTag("ar_back_button")
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier.statusBarsPadding()
            )
        }
    ) { innerPadding ->
        if (animal == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Error: Animal not found!")
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (hasCameraPermission) {
                // --- Camera Preview Background ---
                val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        val executor = ContextCompat.getMainExecutor(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().apply {
                                setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview
                                )
                            } catch (e: Exception) {
                                Log.e("ArViewScreen", "Camera binding failed", e)
                            }
                        }, executor)
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // --- 3D Grid Guide Overlay ---
                if (!isPlaced) {
                    ArFloorGridOverlay(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, _, _ ->
                                    // Let dragging work even before placement
                                    offsetX += pan.x
                                    offsetY += pan.y
                                }
                            },
                        lang = lang,
                        onPlaceClick = {
                            isPlaced = true
                            viewModel.speak(
                                if (lang == "hi") "${animal.getName(lang)} यहाँ स्थापित हो गया है!"
                                else if (lang == "gu") "${animal.getName(lang)} અહીં ગોઠવાઈ ગયું છે!"
                                else "${animal.getName(lang)} placed in your room!"
                            )
                        }
                    )
                }

                // --- Interactive Floating Animal Model ---
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, rotationChange ->
                                if (isPlaced) {
                                    scale = (scale * zoom).coerceIn(0.3f, 4.0f)
                                    rotation += rotationChange
                                    offsetX += pan.x
                                    offsetY += pan.y
                                }
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                            .align(Alignment.Center)
                            .size(280.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Subtle breathing/floating animation
                        val infiniteTransition = rememberInfiniteTransition(label = "ar_float")
                        val floatOffset by infiniteTransition.animateFloat(
                            initialValue = -10f,
                            targetValue = 10f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1800, easing = EaseInOutSine),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "float"
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    rotationZ = rotation
                                    translationY = floatOffset
                                }
                        ) {
                            // Render Animal Model (Image/Fallback Emoji)
                            SubcomposeAsyncImage(
                                model = animal.imageUrl,
                                contentDescription = animal.getName(lang),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(200.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .testTag("ar_animal_model"),
                                loading = {
                                    CircularProgressIndicator(color = Color.White)
                                },
                                error = {
                                    Text(
                                        text = animal.emoji,
                                        fontSize = 130.sp,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            )

                            // 3D Shadow underneath animal
                            Spacer(modifier = Modifier.height(8.dp))
                            Canvas(
                                modifier = Modifier
                                    .width(140.dp)
                                    .height(16.dp)
                                    .graphicsLayer { alpha = 0.4f }
                            ) {
                                drawOval(
                                    color = Color.Black,
                                    topLeft = Offset.Zero,
                                    size = size
                                )
                            }
                        }
                    }
                }

                // --- Bottom Control Panel (Bento Grid Style) ---
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color.Black.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(28.dp)
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Display Tips
                        Text(
                            text = if (!isPlaced) {
                                if (lang == "hi") "👇 स्क्रीन पर हिलाएं और 'यहाँ रखें' दबाएं!"
                                else if (lang == "gu") "👇 સ્ક્રીન પર ફેરવો અને 'અહીં ગોઠવો' દબાવો!"
                                else "👇 Drag to position, then tap 'Place Here'!"
                            } else {
                                if (lang == "hi") "✨ दोनों उँगलियों से घुमाएं और बड़ा/छोटा करें!"
                                else if (lang == "gu") "✨ બે આંગળીથી ફેરવો અને મોટું/નાનું કરો!"
                                else "✨ Drag to move, pinch to scale, and twist to rotate!"
                            },
                            color = Color.Yellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rotate Slider or Left/Right rotation buttons
                            IconButton(
                                onClick = { rotation -= 15f },
                                enabled = isPlaced,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RotateLeft,
                                    contentDescription = "Rotate Left",
                                    tint = if (isPlaced) Color.White else Color.Gray
                                )
                            }

                            // Capture Button (Shutter Action)
                            Button(
                                onClick = {
                                    scope.launch {
                                        showFlashEffect = true
                                        viewModel.speak(
                                            if (lang == "hi") "तस्वीर खींची गई! गैलरी में सुरक्षित!"
                                            else if (lang == "gu") "ફોટો લેવાઈ ગયો! ગેલેરીમાં સુરક્ષિત!"
                                            else "Say cheese! Fantastic photo saved!"
                                        )
                                        captureMessage = if (lang == "hi") "📸 फोटो लिया गया!"
                                        else if (lang == "gu") "📸 ફોટો લીધો!"
                                        else "📸 Photo Captured!"
                                        delay(100)
                                        showFlashEffect = false
                                        delay(2000)
                                        captureMessage = null
                                    }
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                modifier = Modifier
                                    .size(72.dp)
                                    .border(4.dp, Color.Red, CircleShape)
                                    .testTag("capture_photo_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Color.White, CircleShape)
                                )
                            }

                            // Rotate Right Button
                            IconButton(
                                onClick = { rotation += 15f },
                                enabled = isPlaced,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RotateRight,
                                    contentDescription = "Rotate Right",
                                    tint = if (isPlaced) Color.White else Color.Gray
                                )
                            }
                        }

                        // Play Animal Sound shortcut in AR
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    viewModel.speak(animal.getSoundTranscription(lang))
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (lang == "hi") "आवाज सुनें" else if (lang == "gu") "અવાજ સાંભળો" else "Hear Sound",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (isPlaced) {
                                Button(
                                    onClick = {
                                        isPlaced = false
                                        scale = 1.0f
                                        rotation = 0.0f
                                        offsetX = 0f
                                        offsetY = 0f
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Red.copy(alpha = 0.7f)
                                    )
                                ) {
                                    Text(
                                        text = if (lang == "hi") "फिर से रखें" else if (lang == "gu") "ફરીથી ગોઠવો" else "Reset Position",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

            } else {
                // --- Camera Permission Denied View ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "📷",
                        fontSize = 72.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (lang == "hi") "कैमरा अनुमति आवश्यक है!"
                        else if (lang == "gu") "કેમેરા મંજૂરી જરૂરી છે!"
                        else "Camera Access Needed!",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (lang == "hi") "इस जादुई जीव को अपने कमरे में स्थापित करने के लिए कैमरा अनुमति की आवश्यकता है।"
                        else if (lang == "gu") "આ જાદુઈ પ્રાણીને તમારા રૂમમાં જોવા માટે કેમેરાની પરવાનગી આપો."
                        else "We need camera permission to render 3D-realistic animals onto your real-world floors!",
                        color = Color.LightGray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = if (lang == "hi") "अनुमति दें 🔑" else if (lang == "gu") "મંજૂરી આપો 🔑" else "Grant Access 🔑",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- Visual Flash Effect ---
            AnimatedVisibility(
                visible = showFlashEffect,
                enter = fadeIn(animationSpec = tween(50)),
                exit = fadeOut(animationSpec = tween(300))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                )
            }

            // --- Capture Confirmation Notification ---
            AnimatedVisibility(
                visible = captureMessage != null,
                enter = slideInVertically(initialOffsetY = { -100 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -100 }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 80.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.shadow(8.dp)
                ) {
                    Text(
                        text = captureMessage ?: "",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ArFloorGridOverlay(
    modifier: Modifier = Modifier,
    lang: String,
    onPlaceClick: () -> Unit
) {
    Box(
        modifier = modifier
    ) {
        // Perspective Grid drawing on floor
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.BottomCenter)
        ) {
            val width = size.width
            val height = size.height
            val gridColor = Color.Cyan.copy(alpha = 0.35f)
            
            // Draw perspective lines
            val horizonY = 50f
            val numLines = 9
            for (i in 0 until numLines) {
                val t = i.toFloat() / (numLines - 1)
                val startX = t * width
                drawOutlineLine(
                    color = gridColor,
                    start = Offset(width / 2, horizonY),
                    end = Offset(startX, height),
                    strokeWidth = 2f
                )
            }
            
            // Draw horizontal lines increasing with distance (perspective effect)
            val numHorizontals = 6
            for (i in 0 until numHorizontals) {
                val progress = i.toFloat() / (numHorizontals - 1)
                // Use quadratic progression for distance scaling
                val currentY = horizonY + (progress * progress) * (height - horizonY)
                drawOutlineLine(
                    color = gridColor,
                    start = Offset(0f, currentY),
                    end = Offset(width, currentY),
                    strokeWidth = 2f
                )
            }
        }

        // Tap to Place Target
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .border(2.dp, Color.Cyan, CircleShape)
                    .background(Color.Cyan.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Camera,
                    contentDescription = null,
                    tint = Color.Cyan,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onPlaceClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Cyan),
                shape = RoundedCornerShape(20.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier = Modifier.testTag("ar_place_here_button")
            ) {
                Text(
                    text = if (lang == "hi") "यहाँ रखें" else if (lang == "gu") "અહીં ગોઠવો" else "Place Here",
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOutlineLine(
    color: Color,
    start: Offset,
    end: Offset,
    strokeWidth: Float
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
    )
}
