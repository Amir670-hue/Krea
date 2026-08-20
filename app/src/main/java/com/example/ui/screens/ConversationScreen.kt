package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.AudioWaveformVisualizer
import com.example.data.local.ConversationMessageEntity
import com.example.model.Language
import com.example.model.Languages
import com.example.model.VoiceGender
import com.example.ui.components.ExportDownloadDialog
import com.example.ui.components.LanguageSelectionDialog
import com.example.ui.components.TextEditModal
import com.example.ui.theme.FemaleVoicePink
import com.example.ui.theme.MaleVoiceBlue
import com.example.ui.viewmodel.TranslatorViewModel
import com.example.util.ExportHelper

@Composable
fun ConversationScreen(
    viewModel: TranslatorViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val speakerALang by viewModel.speakerALang.collectAsState()
    val speakerBLang by viewModel.speakerBLang.collectAsState()
    val messages by viewModel.conversationMessages.collectAsState()
    val isMicListening by viewModel.isMicListening.collectAsState()
    val isTtsSpeaking by viewModel.isTtsSpeaking.collectAsState()
    val voiceGender by viewModel.voiceGender.collectAsState()

    var activeRecordingSpeaker by remember { mutableStateOf<Boolean?>(null) } // true: Speaker A, false: Speaker B
    var speakerAInputText by remember { mutableStateOf("") }
    var speakerBInputText by remember { mutableStateOf("") }

    var showSpeakerALangDialog by remember { mutableStateOf(false) }
    var showSpeakerBLangDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var editingMessage by remember { mutableStateOf<ConversationMessageEntity?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val isA = activeRecordingSpeaker ?: true
            val lang = if (isA) speakerALang else speakerBLang
            viewModel.speechHelper.startListening(lang) { text ->
                viewModel.sendConversationMessage(isA, text)
                activeRecordingSpeaker = null
            }
        } else {
            Toast.makeText(context, "Microphone permission required", Toast.LENGTH_SHORT).show()
            activeRecordingSpeaker = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Conversation Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Real-Time 2-Way Dialogue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${messages.size} Messages exchanged",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Clear Session
                    IconButton(
                        onClick = { viewModel.clearCurrentConversation() },
                        modifier = Modifier.testTag("clear_conversation_btn")
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear Chat")
                    }

                    // Export / Download Conversation
                    Button(
                        onClick = { showExportDialog = true },
                        enabled = messages.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("export_conversation_btn")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Language Match Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Speaker A Language
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaleVoiceBlue.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, MaleVoiceBlue.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showSpeakerALangDialog = true }
                    .testTag("speaker_a_lang_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Speaker 1: ${speakerALang.flag} ${speakerALang.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaleVoiceBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaleVoiceBlue)
                }
            }

            Icon(Icons.Default.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)

            // Speaker B Language
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = FemaleVoicePink.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, FemaleVoicePink.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showSpeakerBLangDialog = true }
                    .testTag("speaker_b_lang_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Speaker 2: ${speakerBLang.flag} ${speakerBLang.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FemaleVoicePink)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp), tint = FemaleVoicePink)
                }
            }
        }

        // Live Chat Messages Bubble Stream
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Forum,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Real-Time Two-Way Conversation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap Speaker 1 or Speaker 2 microphone below to speak. Translations will play aloud in real-time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.messageId }) { msg ->
                    val isSpeakerA = msg.speaker.contains("Speaker 1")
                    val bubbleColor = if (isSpeakerA) MaleVoiceBlue else FemaleVoicePink

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isSpeakerA) Alignment.Start else Alignment.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isSpeakerA) 4.dp else 16.dp,
                                bottomEnd = if (isSpeakerA) 16.dp else 4.dp
                            ),
                            color = if (isSpeakerA) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, bubbleColor.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .testTag("chat_bubble_${msg.messageId}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                // Header: Speaker Badge & Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = msg.speaker,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = bubbleColor
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        // Edit message
                                        IconButton(
                                            onClick = { editingMessage = msg },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Edit", modifier = Modifier.size(14.dp))
                                        }

                                        // Delete message
                                        IconButton(
                                            onClick = { viewModel.deleteConversationMessage(msg.messageId) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Delete", modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Original text
                                Text(
                                    text = msg.originalText,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Translated text
                                Text(
                                    text = msg.translatedText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Play Audio Button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            val targetLang = Languages.findByCode(msg.toLangCode)
                                            val gender = if (msg.voiceGender == "FEMALE") VoiceGender.FEMALE else VoiceGender.MALE
                                            viewModel.speakCustom(msg.translatedText, targetLang, gender)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.VolumeUp,
                                            contentDescription = "Speak Translated",
                                            tint = bubbleColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active listening waveform bar
        AnimatedVisibility(visible = isMicListening) {
            val isA = activeRecordingSpeaker ?: true
            Surface(
                color = if (isA) MaleVoiceBlue.copy(alpha = 0.1f) else FemaleVoicePink.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Text(
                        text = if (isA) "Speaker 1 is speaking in ${speakerALang.name}..." else "Speaker 2 is speaking in ${speakerBLang.name}...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isA) MaleVoiceBlue else FemaleVoicePink
                    )
                    AudioWaveformVisualizer(
                        isActive = isMicListening,
                        color = if (isA) MaleVoiceBlue else FemaleVoicePink
                    )
                }
            }
        }

        // Bottom Push-To-Talk Controls for Speaker 1 and Speaker 2
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Speaker 1 Push to Talk Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaleVoiceBlue.copy(alpha = 0.12f),
                        border = BorderStroke(
                            2.dp,
                            if (activeRecordingSpeaker == true && isMicListening) MaleVoiceBlue else MaleVoiceBlue.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (isMicListening && activeRecordingSpeaker == true) {
                                    viewModel.stopListening()
                                    activeRecordingSpeaker = null
                                } else {
                                    activeRecordingSpeaker = true
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                        viewModel.speechHelper.startListening(speakerALang) { text ->
                                            viewModel.sendConversationMessage(true, text, VoiceGender.MALE)
                                            activeRecordingSpeaker = null
                                        }
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("speaker_a_push_to_talk_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (activeRecordingSpeaker == true && isMicListening) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Speaker 1 Mic",
                                tint = MaleVoiceBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Speaker 1 (${speakerALang.code.uppercase()})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaleVoiceBlue
                            )
                            Text(
                                text = if (activeRecordingSpeaker == true && isMicListening) "Tap to Stop" else "Tap to Speak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Speaker 2 Push to Talk Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = FemaleVoicePink.copy(alpha = 0.12f),
                        border = BorderStroke(
                            2.dp,
                            if (activeRecordingSpeaker == false && isMicListening) FemaleVoicePink else FemaleVoicePink.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (isMicListening && activeRecordingSpeaker == false) {
                                    viewModel.stopListening()
                                    activeRecordingSpeaker = null
                                } else {
                                    activeRecordingSpeaker = false
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                        viewModel.speechHelper.startListening(speakerBLang) { text ->
                                            viewModel.sendConversationMessage(false, text, VoiceGender.FEMALE)
                                            activeRecordingSpeaker = null
                                        }
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("speaker_b_push_to_talk_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (activeRecordingSpeaker == false && isMicListening) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Speaker 2 Mic",
                                tint = FemaleVoicePink,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Speaker 2 (${speakerBLang.code.uppercase()})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = FemaleVoicePink
                            )
                            Text(
                                text = if (activeRecordingSpeaker == false && isMicListening) "Tap to Stop" else "Tap to Speak",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // Language Dialogs
    if (showSpeakerALangDialog) {
        LanguageSelectionDialog(
            currentSelection = speakerALang,
            showAutoDetect = false,
            title = "Speaker 1 Language",
            onDismiss = { showSpeakerALangDialog = false },
            onLanguageSelected = { viewModel.setSpeakerALanguage(it) }
        )
    }

    if (showSpeakerBLangDialog) {
        LanguageSelectionDialog(
            currentSelection = speakerBLang,
            showAutoDetect = false,
            title = "Speaker 2 Language",
            onDismiss = { showSpeakerBLangDialog = false },
            onLanguageSelected = { viewModel.setSpeakerBLanguage(it) }
        )
    }

    // Edit message modal
    editingMessage?.let { msg ->
        TextEditModal(
            initialText = msg.translatedText,
            title = "Edit Translated Message",
            onSave = { edited ->
                viewModel.editConversationMessage(msg.messageId, msg.originalText, edited)
                editingMessage = null
            },
            onDismiss = { editingMessage = null }
        )
    }

    // Export Dialog
    if (showExportDialog) {
        ExportDownloadDialog(
            title = "Conversation Export (${speakerALang.name} & ${speakerBLang.name})",
            contentGenerator = { format ->
                ExportHelper.formatConversation(
                    title = "Conversation ${speakerALang.name} - ${speakerBLang.name}",
                    messages = messages,
                    format = format
                )
            },
            filenamePrefix = "conversation_${speakerALang.code}_${speakerBLang.code}",
            onDismiss = { showExportDialog = false }
        )
    }
}
