package com.justbreathe.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

// Data models
data class BreathingTechnique(
    val name: String,
    val inhale: Float,
    val hold1: Float,
    val exhale: Float,
    val hold2: Float,
)

data class VoiceOption(val displayName: String, val voiceId: String)

val techniques = listOf(
    BreathingTechnique("Resonant Breathing", 5.5f, 0f, 5.5f, 0f),
    BreathingTechnique("Box Breathing", 4f, 4f, 4f, 4f),
    BreathingTechnique("Relaxing Breath (4-7-8)", 4f, 7f, 8f, 0f),
    BreathingTechnique("Create Your Own", 4f, 4f, 4f, 0f)
)

val voiceOptions = listOf(
    VoiceOption("Female 1 (Soft)", "en-us-x-iog-local"),
    VoiceOption("Female 2 (Soothing)", "en-us-x-tpf-local"),
    VoiceOption("Male 1 (Deep)", "en-us-x-iom-local"),
    VoiceOption("Male 2 (Brisk)", "en-us-x-iol-local")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    // Core Application State
    var currentPhase by remember { mutableStateOf("Ready") }
    var currentCount by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var timeLeftSeconds by remember { mutableIntStateOf(300) } // 5 minutes default
    var durationMinutes by remember { mutableIntStateOf(5) }

    // User Preferences State
    var hapticsEnabled by remember { mutableStateOf(false) }
    var heartbeatEnabled by remember { mutableStateOf(false) }
    var feedbackMode by remember { mutableStateOf("VOICE") }
    var toneMode by remember { mutableStateOf("LOW") }
    var selectedTechnique by remember { mutableStateOf(techniques[0]) }
    var selectedVoice by remember { mutableStateOf(voiceOptions[0]) }

    // Format time left as MM:SS
    val timeLeftStr = "${timeLeftSeconds / 60}:${(timeLeftSeconds % 60).toString().padStart(2, '0')}"

    // The Timer Logic (Replaces the Android BreathingService)
    LaunchedEffect(isRunning, selectedTechnique, durationMinutes) {
        if (isRunning) {
            timeLeftSeconds = durationMinutes * 60
            while (isActive && timeLeftSeconds > 0 && isRunning) {

                // Inhale Phase
                if (isRunning && timeLeftSeconds > 0) {
                    currentPhase = "Inhale"
                    val time = selectedTechnique.inhale.toInt()
                    for (i in time downTo 1) {
                        if (!isRunning) break
                        currentCount = i
                        delay(1000)
                        timeLeftSeconds--
                    }
                }

                // Hold 1 Phase
                if (isRunning && timeLeftSeconds > 0 && selectedTechnique.hold1 > 0f) {
                    currentPhase = "Hold"
                    val time = selectedTechnique.hold1.toInt()
                    for (i in time downTo 1) {
                        if (!isRunning) break
                        currentCount = i
                        delay(1000)
                        timeLeftSeconds--
                    }
                }

                // Exhale Phase
                if (isRunning && timeLeftSeconds > 0) {
                    currentPhase = "Exhale"
                    val time = selectedTechnique.exhale.toInt()
                    for (i in time downTo 1) {
                        if (!isRunning) break
                        currentCount = i
                        delay(1000)
                        timeLeftSeconds--
                    }
                }

                // Hold 2 Phase
                if (isRunning && timeLeftSeconds > 0 && selectedTechnique.hold2 > 0f) {
                    currentPhase = "Hold"
                    val time = selectedTechnique.hold2.toInt()
                    for (i in time downTo 1) {
                        if (!isRunning) break
                        currentCount = i
                        delay(1000)
                        timeLeftSeconds--
                    }
                }
            }
            isRunning = false
            currentPhase = "Ready"
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF81D4FA),
            secondary = Color(0xFF0288D1),
            tertiary = Color(0xFFBDE9FF)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            BreathingUI(
                currentPhase = currentPhase,
                currentCount = currentCount,
                timeLeftStr = timeLeftStr,
                isRunning = isRunning,
                hapticsEnabled = hapticsEnabled,
                heartbeatEnabled = heartbeatEnabled,
                feedbackMode = feedbackMode,
                toneMode = toneMode,
                selectedTechnique = selectedTechnique,
                selectedVoice = selectedVoice,
                durationMinutes = durationMinutes,
                onDurationChange = { durationMinutes = it },
                toggleHaptics = { hapticsEnabled = it },
                toggleHeartbeat = { heartbeatEnabled = it },
                toggleFeedback = { feedbackMode = it },
                toggleTones = { toneMode = it },
                changeTechnique = { selectedTechnique = it },
                changeVoice = { selectedVoice = it },
                toggleSession = { isRunning = !isRunning }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingUI(
    currentPhase: String,
    currentCount: Int,
    timeLeftStr: String,
    isRunning: Boolean,
    hapticsEnabled: Boolean,
    heartbeatEnabled: Boolean,
    feedbackMode: String,
    toneMode: String,
    selectedTechnique: BreathingTechnique,
    selectedVoice: VoiceOption,
    durationMinutes: Int,
    onDurationChange: (Int) -> Unit,
    toggleHaptics: (Boolean) -> Unit,
    toggleHeartbeat: (Boolean) -> Unit,
    toggleFeedback: (String) -> Unit,
    toggleTones: (String) -> Unit,
    changeTechnique: (BreathingTechnique) -> Unit,
    changeVoice: (VoiceOption) -> Unit,
    toggleSession: () -> Unit
) {
    var targetScale by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(currentPhase, isRunning) {
        if (!isRunning) {
            targetScale = 1f
        } else {
            when (currentPhase) {
                "Inhale" -> targetScale = 3f
                "Exhale" -> targetScale = 1f
            }
        }
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = if (isRunning && (currentPhase == "Inhale" || currentPhase == "Exhale")) {
                ((if (currentPhase == "Inhale") selectedTechnique.inhale else selectedTechnique.exhale) * 1000).toInt()
            } else 500,
            easing = LinearOutSlowInEasing
        ),
        label = "Circle Animation"
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val text = "Just Breathe"
                    val spacingFactor = (animatedScale - 1f) / 2f

                    Row(
                        modifier = Modifier.wrapContentSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        text.forEachIndexed { index, char ->
                            val baseScaleX = 1f + (animatedScale - 1f) * 0.06f
                            val baseScaleY = 1f + (animatedScale - 1f) * 0.02f
                            val middleIndex = (text.length - 1) / 2f
                            val extraSpacing = 5.0f * spacingFactor
                            val totalOffset = (index - middleIndex) * extraSpacing

                            Text(
                                text = char.toString(),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    color = Color.White
                                ),
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = baseScaleX * 1.15f
                                        scaleY = baseScaleY * 1.1f
                                        translationX = totalOffset.dp.toPx()
                                    }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // --- Settings Section ---
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Technique Toggle
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        techniques.forEachIndexed { index, technique ->
                            val label = when(index) {
                                0 -> "Resonance"
                                1 -> "Box"
                                2 -> "Relaxing"
                                3 -> "Custom"
                                else -> technique.name
                            }
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = techniques.size),
                                onClick = { changeTechnique(technique) },
                                selected = selectedTechnique.name == technique.name,
                                enabled = !isRunning
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
                            }
                        }
                    }

                    val techniqueDescription = when (selectedTechnique.name) {
                        "Resonant Breathing" -> "Resonance - 5.5s inhale, 5.5s exhale"
                        "Box Breathing" -> "Box - 4s inhale, 4s hold, 4s exhale, 4s hold"
                        "Relaxing Breath (4-7-8)" -> "Relaxing - 4s inhale, 7s hold, 8s exhale"
                        else -> "Custom - Adjust sliders below"
                    }
                    Text(
                        text = techniqueDescription,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (selectedTechnique.name == "Create Your Own") {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Inhale: ${selectedTechnique.inhale.formatOneDecimal()}s", modifier = Modifier.width(120.dp), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                    Slider(value = selectedTechnique.inhale, onValueChange = { changeTechnique(selectedTechnique.copy(inhale = it)) }, valueRange = 1f..15f, steps = 27, enabled = !isRunning, modifier = Modifier.weight(1f).padding(start = 4.dp))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Hold: ${selectedTechnique.hold1.formatOneDecimal()}s", modifier = Modifier.width(120.dp), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                    Slider(value = selectedTechnique.hold1, onValueChange = { changeTechnique(selectedTechnique.copy(hold1 = it)) }, valueRange = 0f..15f, steps = 29, enabled = !isRunning, modifier = Modifier.weight(1f).padding(start = 4.dp))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Exhale: ${selectedTechnique.exhale.formatOneDecimal()}s", modifier = Modifier.width(120.dp), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                    Slider(value = selectedTechnique.exhale, onValueChange = { changeTechnique(selectedTechnique.copy(exhale = it)) }, valueRange = 1f..15f, steps = 27, enabled = !isRunning, modifier = Modifier.weight(1f).padding(start = 4.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Duration: $durationMinutes min")
                        Slider(
                            value = durationMinutes.toFloat(),
                            onValueChange = { onDurationChange(it.toInt()) },
                            valueRange = 1f..30f,
                            steps = 29,
                            modifier = Modifier.width(180.dp),
                            enabled = !isRunning
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        val modes = listOf("SILENT", "VOICE", "TONE", "BELL", "OCEAN")
                        SingleChoiceSegmentedButtonRow {
                            modes.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                                    onClick = { toggleFeedback(mode) },
                                    selected = feedbackMode == mode,
                                    enabled = !isRunning
                                ) {
                                    Text(mode, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    if (feedbackMode == "SILENT") {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            Text("Heart Beat", style = MaterialTheme.typography.labelMedium)
                            Switch(checked = heartbeatEnabled, onCheckedChange = { toggleHeartbeat(it) }, modifier = Modifier.padding(start = 8.dp), enabled = !isRunning)
                        }
                    }

                    if (feedbackMode == "VOICE") {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            SingleChoiceSegmentedButtonRow {
                                voiceOptions.forEachIndexed { index, voice ->
                                    val label = when(index) { 0 -> "Female 1"; 1 -> "Female 2"; 2 -> "Male 1"; 3 -> "Male 2"; else -> voice.displayName }
                                    SegmentedButton(
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = voiceOptions.size),
                                        onClick = { changeVoice(voice) },
                                        selected = selectedVoice.voiceId == voice.voiceId,
                                        enabled = !isRunning
                                    ) {
                                        Text(label, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // --- Animation Section ---
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "Living Animation")

                    val haloAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.1f, targetValue = 0.35f,
                        animationSpec = infiniteRepeatable(animation = tween(4000, easing = LinearOutSlowInEasing), repeatMode = RepeatMode.Reverse),
                        label = "Halo Pulse"
                    )
                    val colorShift by infiniteTransition.animateFloat(
                        initialValue = 0.2f, targetValue = 0.8f,
                        animationSpec = infiniteRepeatable(animation = tween(5000, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
                        label = "Color Shift"
                    )
                    val wobbleX1 by infiniteTransition.animateFloat(initialValue = 0.94f, targetValue = 1.06f, animationSpec = infiniteRepeatable(tween(3500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "Wobble X1")
                    val wobbleY1 by infiniteTransition.animateFloat(initialValue = 1.06f, targetValue = 0.94f, animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "Wobble Y1")
                    val wobbleX2 by infiniteTransition.animateFloat(initialValue = 0.92f, targetValue = 1.08f, animationSpec = infiniteRepeatable(tween(5100, easing = LinearOutSlowInEasing), RepeatMode.Reverse), label = "Wobble X2")
                    val wobbleY2 by infiniteTransition.animateFloat(initialValue = 1.08f, targetValue = 0.92f, animationSpec = infiniteRepeatable(tween(6300, easing = LinearOutSlowInEasing), RepeatMode.Reverse), label = "Wobble Y2")

                    fun createOrganicShape(wX: Float, wY: Float) = GenericShape { size, _ ->
                        val w = size.width; val h = size.height; val cX = w / 2f; val cY = h / 2f
                        moveTo(cX, 0f)
                        cubicTo(w * 0.8f * wX, 0f, w, h * 0.2f * wY, w, cY)
                        cubicTo(w, h * 0.8f * wY, w * 0.8f * wX, h, cX, h)
                        cubicTo(w * 0.2f * wX, h, 0f, h * 0.8f * wY, 0f, cY)
                        cubicTo(0f, h * 0.2f * wY, w * 0.2f * wX, 0f, cX, 0f)
                        close()
                    }

                    val shape1 = createOrganicShape(wobbleX1, wobbleY1)
                    val shape2 = createOrganicShape(wobbleX2, wobbleY2)

                    val normalizedBreath = (animatedScale - 1f) / 2f
                    val glowScale = 1.2f + (normalizedBreath * 1.8f) - (normalizedBreath * normalizedBreath * 0.3f)

                    Box(modifier = Modifier.size(200.dp).scale(glowScale).background(brush = Brush.radialGradient(0.0f to Color.White.copy(alpha = 0.15f), 1.0f to Color.Transparent), shape = shape1))

                    val tide1 by infiniteTransition.animateFloat(initialValue = 1.2f, targetValue = 1.6f, animationSpec = infiniteRepeatable(tween(9000, easing = LinearOutSlowInEasing), RepeatMode.Reverse), label = "Tide 1")

                    Box(modifier = Modifier.size(100.dp).scale(animatedScale * tide1).background(brush = Brush.radialGradient(0.0f to Color.White.copy(alpha = haloAlpha * 0.12f), 1.0f to Color.Transparent), shape = shape2))
                    Box(modifier = Modifier.size(100.dp).scale(animatedScale).background(brush = Brush.radialGradient(0.0f to Color(0xFFBDE9FF).copy(alpha = 0.8f), colorShift to Color(0xFF81D4FA).copy(alpha = 0.6f), 1.0f to Color(0xFF0288D1).copy(alpha = 0.4f)), shape = shape1))

                    Box(
                        modifier = Modifier.fillMaxSize().padding(16.dp).clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { toggleSession() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isRunning) "$currentPhase: $currentCount" else "Ready",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Time Left: $timeLeftStr",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { toggleSession() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isRunning) "Tap to Stop" else "Tap to Start",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Haptics", style = MaterialTheme.typography.labelMedium)
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = { toggleHaptics(it) },
                        modifier = Modifier.padding(start = 8.dp),
                        enabled = !isRunning
                    )
                }
            }
        }
    }
}

internal fun Float.formatOneDecimal(): String {
    val rounded = kotlin.math.round(this * 10f) / 10f
    val str = rounded.toString()
    return if (str.contains('.')) {
        val parts = str.split('.')
        if (parts[1].length == 1) str else "${parts[0]}.${parts[1].take(1)}"
    } else {
        "$str.0"
    }
}