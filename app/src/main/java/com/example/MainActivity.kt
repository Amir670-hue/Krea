package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ApkExportDialog
import com.example.ui.screens.AiStudioHubScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.HistorySavedScreen
import com.example.ui.screens.TranslatorScreen
import com.example.ui.screens.VideoDubbingScreen
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.WorldTranslatorTheme
import com.example.ui.viewmodel.TranslatorViewModel

enum class MainNavigationTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TRANSLATOR("Translate", Icons.Filled.Translate, Icons.Outlined.Translate),
    CONVERSATION("Dialogue", Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    VIDEO_DUBBING("Video Dub", Icons.Filled.MovieCreation, Icons.Outlined.MovieFilter),
    AI_STUDIO("AI Studio", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    SAVED_HISTORY("History", Icons.Filled.History, Icons.Outlined.History)
}

class MainActivity : ComponentActivity() {

    private val viewModel: TranslatorViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorldTranslatorTheme {
                var currentTab by remember { mutableStateOf(MainNavigationTab.TRANSLATOR) }
                var showApkExportDialog by remember { mutableStateOf(false) }

                if (showApkExportDialog) {
                    ApkExportDialog(onDismiss = { showApkExportDialog = false })
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = {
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
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SleekPrimaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Translate,
                                                contentDescription = null,
                                                tint = SleekPrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "LingoSync",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = (-0.5).sp
                                            )
                                            Text(
                                                text = "50+ Languages • Voice Dub • Veo 3 AI",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // Top Bar Action (Download APK Info Button)
                                    FilledTonalButton(
                                        onClick = { showApkExportDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = SleekPrimaryContainer,
                                            contentColor = SleekPrimary
                                        ),
                                        modifier = Modifier.testTag("topbar_apk_download_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "APK",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    },
                    bottomBar = {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, SleekBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NavigationBar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("main_navigation_bar"),
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                MainNavigationTab.values().forEach { tab ->
                                    val isSelected = currentTab == tab
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.title
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.title.uppercase(),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                letterSpacing = (-0.3).sp
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SleekPrimary,
                                            selectedTextColor = SleekPrimary,
                                            indicatorColor = SleekPrimaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            MainNavigationTab.TRANSLATOR -> {
                                TranslatorScreen(
                                    viewModel = viewModel,
                                    onSwitchToDubbing = { currentTab = MainNavigationTab.VIDEO_DUBBING }
                                )
                            }
                            MainNavigationTab.CONVERSATION -> {
                                ConversationScreen(
                                    viewModel = viewModel
                                )
                            }
                            MainNavigationTab.VIDEO_DUBBING -> {
                                VideoDubbingScreen(
                                    viewModel = viewModel
                                )
                            }
                            MainNavigationTab.AI_STUDIO -> {
                                AiStudioHubScreen(
                                    viewModel = viewModel,
                                    onNavigateToDubbing = { currentTab = MainNavigationTab.VIDEO_DUBBING }
                                )
                            }
                            MainNavigationTab.SAVED_HISTORY -> {
                                HistorySavedScreen(
                                    viewModel = viewModel,
                                    onOpenTranslationInEditor = { entity ->
                                        viewModel.loadFromHistory(entity)
                                        currentTab = MainNavigationTab.TRANSLATOR
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
