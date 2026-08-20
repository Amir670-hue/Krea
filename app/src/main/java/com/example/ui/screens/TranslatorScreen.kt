package com.example.ui.screens

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.AudioWaveformVisualizer
import com.example.audio.SpeechRecognitionState
import com.example.model.DefaultQuickPhrases
import com.example.model.Language
import com.example.model.Languages
import com.example.model.TranslationTone
import com.example.model.VoiceGender
import com.example.ui.components.ExportDownloadDialog
import com.example.ui.components.LanguageSelectionDialog
import com.example.ui.components.TextEditModal
import com.example.ui.components.VoiceCloningModal
import com.example.ui.components.VoiceSettingsSheet
import com.example.ui.theme.*
import com.example.ui.viewmodel.TranslatorViewModel
import com.example.util.ExportHelper

@Composable
fun TranslatorScreen(
    viewModel: TranslatorViewModel,
    onSwitchToDubbing: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sourceLang by viewModel.sourceLang.collectAsState()
    val targetLang by viewModel.targetLang.collectAsState()
    val sourceText by viewModel.sourceText.collectAsState()
    val translatedText by viewModel.translatedText.collectAsState()
    val pronunciation by viewModel.pronunciation.collectAsState()
    val isTranslating by viewModel.isTranslating.collectAsState()
    val detectedLang by viewModel.detectedLang.collectAsState()
    val selectedTone by viewModel.selectedTone.collectAsState()
    val isFavorite by viewModel.isCurrentFavorite.collectAsState()

    val voiceGender by viewModel.voiceGender.collectAsState()
    val voicePitch by viewModel.voicePitch.collectAsState()
    val voiceSpeed by viewModel.voiceSpeed.collectAsState()
    val isTtsSpeaking by viewModel.isTtsSpeaking.collectAsState()
    val isMicListening by viewModel.isMicListening.collectAsState()
    val speechState by viewModel.speechState.collectAsState()

    var showSourceLangDialog by remember { mutableStateOf(false) }
    var showTargetLangDialog by remember { mutableStateOf(false) }
    var showVoiceSettingsSheet by remember { mutableStateOf(false) }
    var showVoiceCloneModal by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showTextEditModal by remember { mutableStateOf(false) }

    val clonedProfiles by viewModel.clonedVoiceProfiles.collectAsState()
    val activeClonedId by viewModel.activeClonedVoiceId.collectAsState()

    // Audio permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startListeningForTranslator()
        } else {
            Toast.makeText(context, "Microphone permission required for voice translation", Toast.LENGTH_SHORT).show()
        }
    }

    // Text File Picker launcher (.txt, .srt, .json)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val content = stream.bufferedReader().readText()
                    viewModel.updateSourceText(content)
                    viewModel.translateCurrentText()
                    Toast.makeText(context, "File imported successfully!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to read file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBackground)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Sleek Mode Switcher Bar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SleekSecondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = SleekPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Text & Voice",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SleekPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSwitchToDubbing() }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Movie,
                            contentDescription = null,
                            tint = SleekTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Video Dub",
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = SleekTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tone & Settings Quick Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(TranslationTone.values()) { tone ->
                    val isSelected = selectedTone == tone
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) SleekPrimary else Color.Transparent,
                        border = BorderStroke(1.dp, if (isSelected) SleekPrimary else SleekBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.setTone(tone) }
                            .testTag("tone_${tone.name.lowercase()}")
                    ) {
                        Text(
                            text = tone.title.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = if (isSelected) Color.White else SleekTextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Voice settings trigger
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SleekPrimaryContainer.copy(alpha = 0.6f),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showVoiceSettingsSheet = true }
                    .testTag("open_voice_settings_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Voice Engine",
                        tint = SleekPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "VOICE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Source Text Card (Sleek Style: #F3F3FA, rounded-3xl, border #DDE1FF)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SleekSurfaceVariant,
            border = BorderStroke(1.5.dp, SleekBorderActive),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header of source card: Language tag + Volume & Clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showSourceLangDialog = true }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                            .testTag("source_lang_picker_btn")
                    ) {
                        Text(
                            text = if (sourceLang.code == "auto" && detectedLang != null) "${sourceLang.flag} AUTO (${detectedLang?.name?.uppercase()})"
                            else "${sourceLang.flag} ${sourceLang.name.uppercase()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = SleekPrimary
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = SleekPrimary, modifier = Modifier.size(16.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (sourceText.isNotBlank()) {
                            IconButton(
                                onClick = { viewModel.speakSource() },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Speak", tint = SleekTextSecondary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { viewModel.updateSourceText("") },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = SleekTextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Source Input Field
                OutlinedTextField(
                    value = sourceText,
                    onValueChange = { viewModel.updateSourceText(it) },
                    placeholder = {
                        Text(
                            text = "Enter text or tap microphone to speak in 50+ languages...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SleekTextSecondary.copy(alpha = 0.6f)
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = SleekTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 90.dp, max = 180.dp)
                        .testTag("source_text_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                // Voice Recording & Listening Waveform
                AnimatedVisibility(visible = isMicListening) {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        Text(
                            text = "Listening in ${sourceLang.name}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = SleekPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        AudioWaveformVisualizer(
                            isActive = isMicListening,
                            color = SleekPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons at bottom of Source Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Mic Button
                        Surface(
                            shape = CircleShape,
                            color = if (isMicListening) Color(0xFFEF4444) else SleekSecondaryContainer,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (isMicListening) viewModel.stopListening()
                                    else {
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            viewModel.startListeningForTranslator()
                                        } else {
                                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                }
                                .testTag("mic_voice_input_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isMicListening) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = "Voice Input",
                                    tint = if (isMicListening) Color.White else SleekTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Upload file button
                        Surface(
                            shape = CircleShape,
                            color = SleekSecondaryContainer,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { filePickerLauncher.launch("text/*") }
                                .testTag("upload_text_file_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.UploadFile,
                                    contentDescription = "Upload",
                                    tint = SleekTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Paste button
                        Surface(
                            shape = CircleShape,
                            color = SleekSecondaryContainer,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val item = clipboard.primaryClip?.getItemAt(0)?.text?.toString() ?: ""
                                    if (item.isNotBlank()) {
                                        viewModel.updateSourceText(item)
                                        viewModel.translateCurrentText()
                                    }
                                }
                                .testTag("paste_source_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = SleekTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Translate button
                    Button(
                        onClick = { viewModel.translateCurrentText() },
                        enabled = sourceText.isNotBlank() && !isTranslating,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                        modifier = Modifier.testTag("translate_action_btn")
                    ) {
                        if (isTranslating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Translate", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Floating Sleek Swap Button (w-12 h-12 rounded-full bg-[#00159E] text-white shadow-lg)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = SleekPrimary,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { viewModel.swapLanguages() }
                    .testTag("swap_languages_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Swap Languages",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Target Output Card (Sleek Style: #E8E7EF, rounded-3xl)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SleekSurfaceSoft,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header of Target Card: Target Lang + Voice Selector + Volume
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showTargetLangDialog = true }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                            .testTag("target_lang_picker_btn")
                    ) {
                        Text(
                            text = "${targetLang.flag} ${targetLang.name.uppercase()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = SleekTextSecondary
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = SleekTextSecondary, modifier = Modifier.size(16.dp))
                    }

                    // Male / Female compact pill selector + Speaker
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.padding(2.dp)
                        ) {
                            Row(modifier = Modifier.padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (voiceGender == VoiceGender.MALE) SleekPrimary else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { viewModel.setVoiceGender(VoiceGender.MALE) }
                                ) {
                                    Text(
                                        text = "MALE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (voiceGender == VoiceGender.MALE) Color.White else SleekTextSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (voiceGender == VoiceGender.FEMALE) SleekPrimary else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { viewModel.setVoiceGender(VoiceGender.FEMALE) }
                                ) {
                                    Text(
                                        text = "FEMALE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (voiceGender == VoiceGender.FEMALE) Color.White else SleekTextSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { if (isTtsSpeaking) viewModel.stopTts() else viewModel.speakTarget() },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = if (isTtsSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                contentDescription = "Speak",
                                tint = SleekPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Translated Content Display
                if (translatedText.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Translated text will appear here in real-time",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SleekTextSecondary.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    Text(
                        text = translatedText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 17.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = SleekTextPrimary
                        ),
                        modifier = Modifier.testTag("translated_text_display")
                    )

                    if (pronunciation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Phonetic: $pronunciation",
                            fontSize = 12.sp,
                            color = SleekPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Audio Waveform during TTS
                AnimatedVisibility(visible = isTtsSpeaking) {
                    AudioWaveformVisualizer(
                        isActive = isTtsSpeaking,
                        color = SleekPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom actions of Target Card: Edit, Star, Copy, Save/Export
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Edit
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showTextEditModal = true }
                                .testTag("edit_translated_text_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = SleekTextSecondary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SleekTextSecondary)
                            }
                        }

                        // Copy
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { ExportHelper.copyToClipboard(context, "Translation", translatedText) }
                                .testTag("copy_translated_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = SleekTextSecondary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SleekTextSecondary)
                            }
                        }

                        // Save / Export
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showExportDialog = true }
                                .testTag("open_export_dialog_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(14.dp), tint = SleekTextSecondary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SleekTextSecondary)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Real-Time Video Dubbing Hero Banner (Sleek dark card #1B1B1F with red pulse)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SleekDarkCard,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { onSwitchToDubbing() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmergencyRecording,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "VIDEO DUBBING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Real-time sync active (50+ Lang)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }

                Button(
                    onClick = { onSwitchToDubbing() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SleekPrimaryContainer,
                        contentColor = SleekPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "OPEN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Travel Phrases Carousel
        Text(
            text = "QUICK PHRASES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = SleekTextSecondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(DefaultQuickPhrases.LIST) { phrase ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SleekSurfaceVariant,
                    border = BorderStroke(1.dp, SleekBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            viewModel.updateSourceText(phrase.sourceText)
                            viewModel.translateCurrentText()
                        }
                        .testTag("quick_phrase_${phrase.category.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = phrase.iconEmoji, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = phrase.category.uppercase(),
                                fontSize = 9.sp,
                                color = SleekPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = phrase.sourceText,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Source Language Selection Dialog
    if (showSourceLangDialog) {
        LanguageSelectionDialog(
            currentSelection = sourceLang,
            showAutoDetect = true,
            title = "Select Source Language",
            onDismiss = { showSourceLangDialog = false },
            onLanguageSelected = { viewModel.setSourceLanguage(it) }
        )
    }

    // Target Language Selection Dialog
    if (showTargetLangDialog) {
        LanguageSelectionDialog(
            currentSelection = targetLang,
            showAutoDetect = false,
            title = "Select Target Language",
            onDismiss = { showTargetLangDialog = false },
            onLanguageSelected = { viewModel.setTargetLanguage(it) }
        )
    }

    // Voice & Speech Settings Bottom Sheet
    if (showVoiceSettingsSheet) {
        VoiceSettingsSheet(
            currentGender = voiceGender,
            currentPitch = voicePitch,
            currentSpeed = voiceSpeed,
            isSpeaking = isTtsSpeaking,
            sampleLanguage = targetLang,
            onGenderChange = { viewModel.setVoiceGender(it) },
            onPitchChange = { viewModel.setVoicePitch(it) },
            onSpeedChange = { viewModel.setVoiceSpeed(it) },
            onTestVoice = { sample, lang, gender ->
                viewModel.speakCustom(sample, lang, gender)
            },
            onOpenVoiceCloning = {
                showVoiceCloneModal = true
            },
            onDismiss = { showVoiceSettingsSheet = false }
        )
    }

    // AI Voice Cloning Modal
    if (showVoiceCloneModal) {
        VoiceCloningModal(
            clonedProfiles = clonedProfiles,
            activeProfileId = activeClonedId,
            isTtsSpeaking = isTtsSpeaking,
            isMicListening = viewModel.isMicListening.collectAsState().value,
            onStartRecording = { },
            onStopRecording = { },
            onSaveNewClone = { profile ->
                viewModel.addNewClonedVoice(profile)
            },
            onSelectProfile = { profile ->
                viewModel.selectClonedVoice(profile)
            },
            onTestCloneVoice = { sample, pitch, speed ->
                viewModel.speakCustom(sample, targetLang, VoiceGender.CLONED)
            },
            onDismiss = { showVoiceCloneModal = false }
        )
    }

    // In-place Text Edit Modal
    if (showTextEditModal) {
        TextEditModal(
            initialText = translatedText,
            title = "Edit Translated Text",
            onSave = { edited ->
                viewModel.updateEditedTranslatedText(edited)
            },
            onDismiss = { showTextEditModal = false }
        )
    }

    // Export & Download Dialog
    if (showExportDialog) {
        ExportDownloadDialog(
            title = "Translation Export (${sourceLang.code.uppercase()} ➔ ${targetLang.code.uppercase()})",
            contentGenerator = { format ->
                val entity = com.example.data.local.TranslationEntity(
                    sourceText = sourceText,
                    translatedText = translatedText,
                    sourceLangCode = sourceLang.code,
                    targetLangCode = targetLang.code,
                    pronunciation = pronunciation
                )
                ExportHelper.formatSingleTranslation(entity, format)
            },
            filenamePrefix = "translation_${sourceLang.code}_to_${targetLang.code}",
            onDismiss = { showExportDialog = false }
        )
    }
}
