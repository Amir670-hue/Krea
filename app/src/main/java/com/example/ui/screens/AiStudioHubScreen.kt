package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ApkExportDialog
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.viewmodel.TranslatorViewModel

enum class AiStudioHubSubTab(val title: String) {
    GEMINI_CHATBOT("Gemini Chatbot"),
    VEO_VIDEO_GEN("Veo 3 Video AI")
}

@Composable
fun AiStudioHubScreen(
    viewModel: TranslatorViewModel,
    onNavigateToDubbing: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf(AiStudioHubSubTab.GEMINI_CHATBOT) }
    var showApkDialog by remember { mutableStateOf(false) }

    if (showApkDialog) {
        ApkExportDialog(onDismiss = { showApkDialog = false })
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Switcher Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, SleekBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Segmented Toggle Tabs
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, SleekBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Gemini Chatbot Tab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (activeSubTab == AiStudioHubSubTab.GEMINI_CHATBOT) SleekPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeSubTab = AiStudioHubSubTab.GEMINI_CHATBOT }
                                .testTag("hub_subtab_chatbot")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = if (activeSubTab == AiStudioHubSubTab.GEMINI_CHATBOT) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI Chatbot",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (activeSubTab == AiStudioHubSubTab.GEMINI_CHATBOT) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Veo Video Generator Tab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (activeSubTab == AiStudioHubSubTab.VEO_VIDEO_GEN) SleekPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeSubTab = AiStudioHubSubTab.VEO_VIDEO_GEN }
                                .testTag("hub_subtab_veo")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VideoLibrary,
                                    contentDescription = null,
                                    tint = if (activeSubTab == AiStudioHubSubTab.VEO_VIDEO_GEN) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Veo 3 Video",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (activeSubTab == AiStudioHubSubTab.VEO_VIDEO_GEN) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // APK / Download Help Button
                FilledTonalIconButton(
                    onClick = { showApkDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = SleekPrimaryContainer,
                        contentColor = SleekPrimary
                    ),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("open_apk_download_info_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = "APK Download Guide",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Active Tab Screen Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (activeSubTab) {
                AiStudioHubSubTab.GEMINI_CHATBOT -> {
                    GeminiChatbotScreen(viewModel = viewModel)
                }
                AiStudioHubSubTab.VEO_VIDEO_GEN -> {
                    VeoVideoGenScreen(
                        viewModel = viewModel,
                        onNavigateToDubbing = onNavigateToDubbing
                    )
                }
            }
        }
    }
}
