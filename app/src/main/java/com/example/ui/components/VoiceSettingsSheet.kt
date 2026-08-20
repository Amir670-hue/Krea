package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioWaveformVisualizer
import com.example.model.Language
import com.example.model.VoiceGender
import com.example.ui.theme.FemaleVoicePink
import com.example.ui.theme.MaleVoiceBlue
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSettingsSheet(
    currentGender: VoiceGender,
    currentPitch: Float,
    currentSpeed: Float,
    isSpeaking: Boolean,
    sampleLanguage: Language,
    onGenderChange: (VoiceGender) -> Unit,
    onPitchChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTestVoice: (String, Language, VoiceGender) -> Unit,
    onOpenVoiceCloning: () -> Unit = {},
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("voice_settings_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding()
        ) {
            // Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Voice & Speech Engine",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // AI Voice Clone Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SleekPrimaryContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, SleekPrimary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        onDismiss()
                        onOpenVoiceCloning()
                    }
                    .testTag("open_voice_clone_banner_btn")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "✨", fontSize = 24.sp)
                        Column {
                            Text(
                                text = "AI Voice Cloning Studio",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = SleekPrimary
                            )
                            Text(
                                text = "Clone your voice from a 5s sample or audio",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = SleekPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gender Selector Cards (Male / Female / Cloned)
            Text(
                text = "Voice Profile Type",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Male Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentGender == VoiceGender.MALE) MaleVoiceBlue.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    border = BorderStroke(
                        width = if (currentGender == VoiceGender.MALE) 2.dp else 1.dp,
                        color = if (currentGender == VoiceGender.MALE) MaleVoiceBlue else Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onGenderChange(VoiceGender.MALE) }
                        .testTag("voice_gender_male")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "👨", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Male",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (currentGender == VoiceGender.MALE) MaleVoiceBlue else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Female Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentGender == VoiceGender.FEMALE) FemaleVoicePink.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    border = BorderStroke(
                        width = if (currentGender == VoiceGender.FEMALE) 2.dp else 1.dp,
                        color = if (currentGender == VoiceGender.FEMALE) FemaleVoicePink else Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onGenderChange(VoiceGender.FEMALE) }
                        .testTag("voice_gender_female")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "👩", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Female",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (currentGender == VoiceGender.FEMALE) FemaleVoicePink else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Cloned Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentGender == VoiceGender.CLONED) SleekPrimary.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    border = BorderStroke(
                        width = if (currentGender == VoiceGender.CLONED) 2.dp else 1.dp,
                        color = if (currentGender == VoiceGender.CLONED) SleekPrimary else Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onGenderChange(VoiceGender.CLONED) }
                        .testTag("voice_gender_cloned")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🎙️", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "AI Cloned",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (currentGender == VoiceGender.CLONED) SleekPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Speech Speed (Rate)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Speech Speed",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = String.format("%.2fx", currentSpeed),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = currentSpeed,
                onValueChange = onSpeedChange,
                valueRange = 0.5f..2.0f,
                steps = 5,
                modifier = Modifier.testTag("voice_speed_slider")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Voice Pitch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pitch Tone",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = String.format("%.2fx", currentPitch),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Slider(
                value = currentPitch,
                onValueChange = onPitchChange,
                valueRange = 0.6f..1.5f,
                steps = 8,
                modifier = Modifier.testTag("voice_pitch_slider")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Audio Waveform
            AudioWaveformVisualizer(
                isActive = isSpeaking,
                color = when (currentGender) {
                    VoiceGender.MALE -> MaleVoiceBlue
                    VoiceGender.FEMALE -> FemaleVoicePink
                    VoiceGender.CLONED -> SleekPrimary
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Test Preview Button
            Button(
                onClick = {
                    val previewPhrase = when (sampleLanguage.code) {
                        "es" -> "Hola, esta es una vista previa de la voz sintética."
                        "fr" -> "Bonjour, ceci est un aperçu de la voix de synthèse."
                        "ja" -> "こんにちは、これは音声プレビューです。"
                        "zh" -> "你好，这是语音合成预览。"
                        "de" -> "Hallo, dies ist eine Sprachvorschau."
                        else -> "Hello! This is a real-time preview of the selected voice."
                    }
                    onTestVoice(previewPhrase, sampleLanguage, currentGender)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("test_voice_preview_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (currentGender) {
                        VoiceGender.MALE -> MaleVoiceBlue
                        VoiceGender.FEMALE -> FemaleVoicePink
                        VoiceGender.CLONED -> SleekPrimary
                    }
                )
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isSpeaking) "Speaking Preview..." else "Test & Preview Voice",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
