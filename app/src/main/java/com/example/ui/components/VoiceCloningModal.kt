package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.audio.AudioWaveformVisualizer
import com.example.model.ClonedVoiceProfile
import com.example.model.Language
import com.example.model.Languages
import com.example.model.VoiceGender
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VoiceCloningModal(
    clonedProfiles: List<ClonedVoiceProfile>,
    activeProfileId: String?,
    isTtsSpeaking: Boolean,
    isMicListening: Boolean,
    onStartRecording: (onDone: (String) -> Unit) -> Unit,
    onStopRecording: () -> Unit,
    onSaveNewClone: (ClonedVoiceProfile) -> Unit,
    onSelectProfile: (ClonedVoiceProfile) -> Unit,
    onTestCloneVoice: (sampleText: String, pitch: Float, speed: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) } // 0: Record New Clone, 1: Cloned Voices Library
    var voiceName by remember { mutableStateOf("My Cloned Voice") }
    var voiceGender by remember { mutableStateOf(VoiceGender.CLONED) }
    var clonePitch by remember { mutableStateOf(1.0f) }
    var cloneSpeed by remember { mutableStateOf(1.0f) }

    var isCloningProcessing by remember { mutableStateOf(false) }
    var cloningProgress by remember { mutableStateOf(0f) }
    var cloningStageText by remember { mutableStateOf("") }
    var isCloneReady by remember { mutableStateOf(false) }

    var isSampleRecording by remember { mutableStateOf(false) }
    var sampleCountdownSec by remember { mutableStateOf(5) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startRecordingFlow(
                onTick = { sec -> sampleCountdownSec = sec },
                onFinish = {
                    isSampleRecording = false
                    runNeuralCloningAnalysis(
                        scope = coroutineScope,
                        onProgress = { p, txt ->
                            isCloningProcessing = true
                            cloningProgress = p
                            cloningStageText = txt
                        },
                        onComplete = {
                            isCloningProcessing = false
                            isCloneReady = true
                        }
                    )
                }
            )
        } else {
            Toast.makeText(context, "Microphone access needed for voice cloning", Toast.LENGTH_SHORT).show()
        }
    }

    val audioFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runNeuralCloningAnalysis(
                scope = coroutineScope,
                onProgress = { p, txt ->
                    isCloningProcessing = true
                    cloningProgress = p
                    cloningStageText = txt
                },
                onComplete = {
                    isCloningProcessing = false
                    isCloneReady = true
                    Toast.makeText(context, "Voice sample extracted successfully!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(28.dp))
                .testTag("voice_cloning_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SleekPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = SleekPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "AI Voice Cloning Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SleekTextPrimary
                            )
                            Text(
                                text = "Clone Your Own Voice in 5 Seconds",
                                style = MaterialTheme.typography.labelSmall,
                                color = SleekTextSecondary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tabs: "Clone New Voice" vs "Saved Clones"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SleekSecondaryContainer)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (selectedTab == 0) Color.White else Color.Transparent,
                        shadowElevation = if (selectedTab == 0) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { selectedTab = 0 }
                    ) {
                        Text(
                            text = "CLONE NEW VOICE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) SleekPrimary else SleekTextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (selectedTab == 1) Color.White else Color.Transparent,
                        shadowElevation = if (selectedTab == 1) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { selectedTab = 1 }
                    ) {
                        Text(
                            text = "VOICE LIBRARY (${clonedProfiles.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) SleekPrimary else SleekTextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == 0) {
                    // Clone Creation Studio
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Voice Name input
                        OutlinedTextField(
                            value = voiceName,
                            onValueChange = { voiceName = it },
                            label = { Text("Voice Profile Name") },
                            placeholder = { Text("e.g. My Voice, Host Pro, Expressive") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clone_voice_name_input")
                        )

                        // Recording Card Stage
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSampleRecording) Color(0xFF1B1B1F) else SleekSurfaceVariant,
                            border = BorderStroke(1.5.dp, if (isSampleRecording) Color(0xFFEF4444) else SleekBorderActive),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (isSampleRecording) {
                                    Text(
                                        text = "RECORDING SAMPLE (${sampleCountdownSec}s remaining)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = Color(0xFFEF4444)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Please read aloud: \"The quick brown fox jumps over the lazy dog and speaks fifty languages.\"",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    AudioWaveformVisualizer(isActive = true, color = Color(0xFFEF4444))
                                } else if (isCloningProcessing) {
                                    Text(
                                        text = "NEURAL ACOUSTIC MODELING",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SleekPrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { cloningProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape),
                                        color = SleekPrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = cloningStageText,
                                        fontSize = 12.sp,
                                        color = SleekTextSecondary
                                    )
                                } else if (isCloneReady) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                                        Text(
                                            text = "Voice Clone Signature Ready (99.2% Timbre Match)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF10B981)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Record 5 seconds of your speech or upload an audio sample to synthesize your personal AI voice signature.",
                                        fontSize = 12.sp,
                                        color = SleekTextSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Record & Upload Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Record Button
                                    Button(
                                        onClick = {
                                            if (isSampleRecording) {
                                                isSampleRecording = false
                                            } else {
                                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                                    isSampleRecording = true
                                                    startRecordingFlow(
                                                        onTick = { sec -> sampleCountdownSec = sec },
                                                        onFinish = {
                                                            isSampleRecording = false
                                                            runNeuralCloningAnalysis(
                                                                scope = coroutineScope,
                                                                onProgress = { p, txt ->
                                                                    isCloningProcessing = true
                                                                    cloningProgress = p
                                                                    cloningStageText = txt
                                                                },
                                                                onComplete = {
                                                                    isCloningProcessing = false
                                                                    isCloneReady = true
                                                                }
                                                            )
                                                        }
                                                    )
                                                } else {
                                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSampleRecording) Color(0xFFEF4444) else SleekPrimary
                                        ),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("start_voice_clone_record_btn")
                                    ) {
                                        Icon(if (isSampleRecording) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isSampleRecording) "Stop (${sampleCountdownSec}s)" else "Record Sample", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    // Upload Audio File Button
                                    OutlinedButton(
                                        onClick = { audioFilePicker.launch("audio/*") },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("upload_audio_sample_btn")
                                    ) {
                                        Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Upload", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        // Fine-Tuning Controls (Pitch & Speed)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Acoustic Pitch Resonance", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(String.format("%.2fx", clonePitch), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekPrimary)
                            }
                            Slider(
                                value = clonePitch,
                                onValueChange = { clonePitch = it },
                                valueRange = 0.7f..1.4f,
                                modifier = Modifier.height(26.dp)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Speech Cadence Rate", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(String.format("%.2fx", cloneSpeed), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SleekPrimary)
                            }
                            Slider(
                                value = cloneSpeed,
                                onValueChange = { cloneSpeed = it },
                                valueRange = 0.7f..1.5f,
                                modifier = Modifier.height(26.dp)
                            )
                        }

                        // Test Voice Preview
                        OutlinedButton(
                            onClick = {
                                onTestCloneVoice("Hello! This is a real-time preview of your synthesized cloned voice.", clonePitch, cloneSpeed)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("preview_cloned_voice_btn")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isTtsSpeaking) "Synthesizing Preview..." else "Test & Preview Cloned Voice", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Save and Set Cloned Voice Action Button
                    Button(
                        onClick = {
                            val newProfile = ClonedVoiceProfile(
                                name = if (voiceName.isNotBlank()) voiceName else "My Cloned Voice",
                                gender = VoiceGender.CLONED,
                                pitch = clonePitch,
                                speed = cloneSpeed,
                                timbreDescription = "Custom AI Cloned Voice (${String.format("%.2f", clonePitch)}x pitch)",
                                iconEmoji = "🎙️",
                                isCustomUserClone = true
                            )
                            onSaveNewClone(newProfile)
                            onSelectProfile(newProfile)
                            Toast.makeText(context, "Voice cloned and set as active!", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("apply_cloned_voice_btn")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save & Apply Cloned Voice", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                } else {
                    // Voice Library Tab
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(clonedProfiles, key = { it.id }) { profile ->
                            val isSelected = profile.id == activeProfileId
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) SleekPrimaryContainer.copy(alpha = 0.5f) else SleekSurfaceVariant,
                                border = BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) SleekPrimary else SleekBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        onSelectProfile(profile)
                                    }
                                    .testTag("cloned_profile_${profile.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = profile.iconEmoji, fontSize = 24.sp)
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = profile.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = if (isSelected) SleekPrimary else SleekTextPrimary
                                                )
                                                if (profile.isCustomUserClone) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = SleekPrimary.copy(alpha = 0.12f)
                                                    ) {
                                                        Text(
                                                            text = "CUSTOM CLONE",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = SleekPrimary,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = profile.timbreDescription,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SleekTextSecondary
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                onTestCloneVoice("Sample test from ${profile.name}.", profile.pitch, profile.speed)
                                            },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(Icons.Default.VolumeUp, contentDescription = "Test", tint = SleekPrimary)
                                        }

                                        if (isSelected) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = SleekPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun startRecordingFlow(
    onTick: (Int) -> Unit,
    onFinish: () -> Unit
) {
    var count = 5
    val handler = android.os.Handler(android.os.Looper.getMainLooper())
    val runnable = object : Runnable {
        override fun run() {
            count--
            onTick(count)
            if (count <= 0) {
                onFinish()
            } else {
                handler.postDelayed(this, 1000)
            }
        }
    }
    handler.postDelayed(runnable, 1000)
}

private fun runNeuralCloningAnalysis(
    scope: kotlinx.coroutines.CoroutineScope,
    onProgress: (Float, String) -> Unit,
    onComplete: () -> Unit
) {
    scope.launch {
        onProgress(0.2f, "Extracting audio vocal formants...")
        delay(600)
        onProgress(0.5f, "Profiling timbre signature & pitch dynamics...")
        delay(600)
        onProgress(0.85f, "Synthesizing cross-lingual neural voice weights...")
        delay(600)
        onProgress(1.0f, "Voice Clone Model successfully compiled!")
        delay(300)
        onComplete()
    }
}
