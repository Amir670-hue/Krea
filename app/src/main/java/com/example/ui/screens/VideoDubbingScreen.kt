package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioWaveformVisualizer
import com.example.model.Language
import com.example.model.Languages
import com.example.model.SubtitleDubLine
import com.example.model.VideoDubProject
import com.example.model.VoiceGender
import com.example.ui.components.ExportDownloadDialog
import com.example.ui.components.LanguageSelectionDialog
import com.example.ui.components.TextEditModal
import com.example.ui.components.VoiceCloningModal
import com.example.ui.theme.*
import com.example.ui.viewmodel.TranslatorViewModel
import com.example.util.ExportHelper

@Composable
fun VideoDubbingScreen(
    viewModel: TranslatorViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val projects by viewModel.videoProjects.collectAsState()
    val currentProject by viewModel.currentVideoProject.collectAsState()
    val dubbingTargetLang by viewModel.dubbingTargetLang.collectAsState()
    val isPlaying by viewModel.isVideoPlaying.collectAsState()
    val currentTimeSec by viewModel.videoCurrentSec.collectAsState()
    val activeLine by viewModel.activeSubtitleLine.collectAsState()
    val isRealTimeDubbing by viewModel.isRealTimeDubbing.collectAsState()
    val isTtsSpeaking by viewModel.isTtsSpeaking.collectAsState()
    val clonedProfiles by viewModel.clonedVoiceProfiles.collectAsState()
    val activeClonedId by viewModel.activeClonedVoiceId.collectAsState()

    var showTargetLangDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showVoiceCloneModal by remember { mutableStateOf(false) }
    var editingSubtitleLine by remember { mutableStateOf<SubtitleDubLine?>(null) }
    var showAddLineDialog by remember { mutableStateOf(false) }

    // Video File picker for custom videos
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val fileName = uri.lastPathSegment ?: "Uploaded Video"
            viewModel.uploadCustomVideo(title = fileName, uriString = uri.toString(), durationSec = 25f)
            Toast.makeText(context, "Video uploaded! Ready for AI dubbing.", Toast.LENGTH_SHORT).show()
        }
    }

    // Subtitle / Script File picker (.srt, .json, .txt)
    val scriptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val content = stream.bufferedReader().readText()
                    viewModel.uploadSubtitleFile(content)
                    Toast.makeText(context, "Dubbing script imported & translated!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to import script: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
    ) {
        // Top Action Bar with Upload, Download & Voice Clone Studio
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, SleekBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SleekPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SlowMotionVideo,
                                contentDescription = null,
                                tint = SleekPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Video Dubbing Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SleekTextPrimary
                            )
                            Text(
                                text = "Real-Time AI Voice Dubbing & Sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = SleekTextSecondary
                            )
                        }
                    }

                    // Voice Clone Trigger Button
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SleekPrimaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showVoiceCloneModal = true }
                            .testTag("dubbing_voice_clone_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "✨", fontSize = 12.sp)
                            Text(
                                text = "CLONE VOICE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Prominent Action Buttons: Upload Video, Upload Subtitle, Download Dubbed Package
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Upload Video Button
                    Button(
                        onClick = { videoPickerLauncher.launch("video/*") },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_video_button")
                    ) {
                        Icon(Icons.Outlined.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Upload Video", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Upload Script / Subtitle Button
                    OutlinedButton(
                        onClick = { scriptPickerLauncher.launch("*/*") },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SleekBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("upload_subtitle_script_button")
                    ) {
                        Icon(Icons.Outlined.Subtitles, contentDescription = null, modifier = Modifier.size(16.dp), tint = SleekTextPrimary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Upload Script", fontSize = 11.sp, color = SleekTextPrimary, fontWeight = FontWeight.Bold)
                    }

                    // Download / Export Dubbed Audio & Subtitles
                    Button(
                        onClick = { showExportDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("download_dubbing_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Download Dub", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Preset Scenario Picker
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(SleekSurfaceVariant)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(projects) { proj ->
                val isSelected = proj.id == currentProject.id
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) SleekPrimary else Color.White,
                    border = BorderStroke(1.dp, if (isSelected) SleekPrimary else SleekBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.selectVideoProject(proj) }
                        .testTag("video_preset_${proj.id}")
                ) {
                    Text(
                        text = proj.title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else SleekTextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Video Player & Real-Time Dubbing Canvas
        Surface(
            color = Color(0xFF0B0F19),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val gradient = Brush.radialGradient(
                    colors = listOf(
                        SleekPrimary.copy(alpha = 0.35f),
                        Color(0xFF131B2E),
                        Color(0xFF070A10)
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradient)
                )

                // Visualizer and Video Scene Graphic
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = when (currentProject.id) {
                            "sample_travel" -> "🗼 🗾 🍜"
                            "sample_ai_keynote" -> "🌐 🤖 ⚡"
                            "sample_cooking" -> "🍝 🧀 👨‍🍳"
                            else -> "🎬 🎥 🔊"
                        },
                        fontSize = 32.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentProject.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    // Audio Waveform during playback
                    if (isPlaying) {
                        Spacer(modifier = Modifier.height(6.dp))
                        AudioWaveformVisualizer(
                            isActive = true,
                            color = when (activeLine?.gender) {
                                VoiceGender.FEMALE -> FemaleVoicePink
                                VoiceGender.CLONED -> SleekPrimary
                                else -> MaleVoiceBlue
                            },
                            modifier = Modifier.width(180.dp)
                        )
                    }
                }

                // Live Dubbed Subtitles Overlay
                if (activeLine != null) {
                    Surface(
                        color = Color(0xE6000000),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            when (activeLine?.gender) {
                                VoiceGender.FEMALE -> FemaleVoicePink.copy(alpha = 0.8f)
                                VoiceGender.CLONED -> SleekPrimary.copy(alpha = 0.8f)
                                else -> MaleVoiceBlue.copy(alpha = 0.8f)
                            }
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("live_subtitle_overlay")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = when (activeLine?.gender) {
                                        VoiceGender.FEMALE -> "👩 ${activeLine?.speaker}"
                                        VoiceGender.CLONED -> "🎙️ ${activeLine?.speaker} (Cloned Voice)"
                                        else -> "👨 ${activeLine?.speaker}"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (activeLine?.gender) {
                                        VoiceGender.FEMALE -> FemaleVoicePink
                                        VoiceGender.CLONED -> SleekPrimary
                                        else -> MaleVoiceBlue
                                    }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "(${dubbingTargetLang.code.uppercase()} DUB)",
                                    fontSize = 9.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = activeLine?.translatedText ?: "",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Time Indicator (Top Right)
                Surface(
                    color = Color(0x99000000),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${String.format("%.1f", currentTimeSec)}s / ${currentProject.durationSeconds.toInt()}s",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Video Player Scrubber & Transport Controls
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, SleekBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                // Seek slider
                Slider(
                    value = currentTimeSec,
                    onValueChange = { viewModel.seekVideo(it) },
                    valueRange = 0f..currentProject.durationSeconds,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .testTag("video_timeline_slider")
                )

                // Controls Row: Dubbing Target Language + Real-time Dub & Play
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Target Dubbing Language Button
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SleekSecondaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showTargetLangDialog = true }
                            .testTag("dubbing_target_lang_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dub: ${dubbingTargetLang.flag} ${dubbingTargetLang.name.uppercase()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = SleekPrimary, modifier = Modifier.size(16.dp))
                        }
                    }

                    // Play / Dub Controls
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.toggleVideoPlayback(enableDubbing = true) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlaying) Color(0xFFEF4444) else SleekPrimary
                            ),
                            modifier = Modifier.testTag("toggle_video_dubbing_btn")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) "Pause" else "Dub & Play",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Subtitle Timeline Header: Segments, + Add Line, Re-translate All
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DUBBING SCRIPT TIMELINE (${currentProject.subtitleLines.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = SleekTextSecondary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Add Segment Button
                TextButton(
                    onClick = {
                        viewModel.addNewSubtitleLine(
                            speaker = "Speaker ${currentProject.subtitleLines.size + 1}",
                            sourceText = "New spoken line for video dubbing...",
                            translatedText = "Nueva línea hablada para doblaje...",
                            gender = VoiceGender.MALE
                        )
                        Toast.makeText(context, "Added new dubbing line segment!", Toast.LENGTH_SHORT).show()
                    },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = SleekPrimary)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("+ Add Segment", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekPrimary)
                }

                // Re-translate All Subtitles Button
                TextButton(
                    onClick = { viewModel.translateAllVideoSubtitles(dubbingTargetLang) },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("retranslate_subtitles_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Translate All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Subtitle Lines List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(currentProject.subtitleLines, key = { it.id }) { line ->
                val isLineActive = currentTimeSec >= line.startTimeSec && currentTimeSec <= line.endTimeSec
                val genderColor = when (line.gender) {
                    VoiceGender.FEMALE -> FemaleVoicePink
                    VoiceGender.CLONED -> SleekPrimary
                    else -> MaleVoiceBlue
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isLineActive) SleekPrimaryContainer.copy(alpha = 0.4f) else SleekSurfaceVariant,
                    border = BorderStroke(
                        if (isLineActive) 1.5.dp else 1.dp,
                        if (isLineActive) SleekPrimary else SleekBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subtitle_line_${line.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Line Header: Timestamp, Speaker, Gender Toggle (Male/Female/Cloned), Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SleekSecondaryContainer
                                ) {
                                    Text(
                                        text = "${line.startTimeSec}s - ${line.endTimeSec}s",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Speaker Gender Toggle Pill (Cycle: Male -> Female -> Cloned)
                                Surface(
                                    shape = CircleShape,
                                    color = genderColor.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, genderColor),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            val nextGender = when (line.gender) {
                                                VoiceGender.MALE -> VoiceGender.FEMALE
                                                VoiceGender.FEMALE -> VoiceGender.CLONED
                                                VoiceGender.CLONED -> VoiceGender.MALE
                                            }
                                            viewModel.updateSubtitleLine(line.id, line.sourceText, line.translatedText, nextGender)
                                        }
                                ) {
                                    Text(
                                        text = when (line.gender) {
                                            VoiceGender.MALE -> "👨 Male"
                                            VoiceGender.FEMALE -> "👩 Female"
                                            VoiceGender.CLONED -> "🎙️ Cloned Voice"
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = genderColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                // Speak Line Preview
                                IconButton(
                                    onClick = {
                                        viewModel.speakCustom(line.translatedText, dubbingTargetLang, line.gender)
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Test Audio", tint = genderColor, modifier = Modifier.size(18.dp))
                                }

                                // Edit Subtitle Line
                                IconButton(
                                    onClick = { editingSubtitleLine = line },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit Line", modifier = Modifier.size(16.dp))
                                }

                                // Delete Subtitle Line
                                IconButton(
                                    onClick = { viewModel.deleteSubtitleLine(line.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete Line", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Source speech
                        Text(
                            text = "Original: ${line.sourceText}",
                            fontSize = 11.sp,
                            color = SleekTextSecondary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Dubbed translated speech
                        Text(
                            text = "Dubbed: ${line.translatedText}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SleekTextPrimary
                        )
                    }
                }
            }
        }
    }

    // Dubbing Target Language Dialog
    if (showTargetLangDialog) {
        LanguageSelectionDialog(
            currentSelection = dubbingTargetLang,
            showAutoDetect = false,
            title = "Select Dubbing Language",
            onDismiss = { showTargetLangDialog = false },
            onLanguageSelected = { viewModel.setDubbingTargetLanguage(it) }
        )
    }

    // Subtitle Line Edit Modal
    editingSubtitleLine?.let { line ->
        TextEditModal(
            initialText = line.translatedText,
            title = "Edit Dubbed Line (${line.speaker})",
            onSave = { edited ->
                viewModel.updateSubtitleLine(line.id, line.sourceText, edited, line.gender)
                editingSubtitleLine = null
            },
            onDismiss = { editingSubtitleLine = null }
        )
    }

    // Export & Download Dialog
    if (showExportDialog) {
        ExportDownloadDialog(
            title = "Download Dubbed Video & Subtitles (${currentProject.title})",
            contentGenerator = { format ->
                ExportHelper.formatVideoDubLines(
                    videoTitle = currentProject.title,
                    lines = currentProject.subtitleLines,
                    format = format
                )
            },
            filenamePrefix = "dubbed_${currentProject.id}_${dubbingTargetLang.code}",
            onDismiss = { showExportDialog = false }
        )
    }

    // Voice Cloning Modal
    if (showVoiceCloneModal) {
        VoiceCloningModal(
            clonedProfiles = clonedProfiles,
            activeProfileId = activeClonedId,
            isTtsSpeaking = isTtsSpeaking,
            isMicListening = viewModel.isMicListening.collectAsState().value,
            onStartRecording = { onDone ->
                // Handled in modal
            },
            onStopRecording = { },
            onSaveNewClone = { profile ->
                viewModel.addNewClonedVoice(profile)
            },
            onSelectProfile = { profile ->
                viewModel.selectClonedVoice(profile)
            },
            onTestCloneVoice = { sample, pitch, speed ->
                viewModel.speakCustom(sample, dubbingTargetLang, VoiceGender.CLONED)
            },
            onDismiss = { showVoiceCloneModal = false }
        )
    }
}
