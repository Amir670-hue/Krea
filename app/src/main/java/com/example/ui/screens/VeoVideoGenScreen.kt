package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GeneratedVeoVideo
import com.example.model.VeoAspectRatio
import com.example.model.VideoGenerationMode
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.viewmodel.TranslatorViewModel
import com.example.util.ExportHelper

@Composable
fun VeoVideoGenScreen(
    viewModel: TranslatorViewModel,
    onNavigateToDubbing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val veoPrompt by viewModel.veoPrompt.collectAsState()
    val veoMode by viewModel.veoMode.collectAsState()
    val veoAspectRatio by viewModel.veoAspectRatio.collectAsState()
    val veoSourceImage by viewModel.veoSourceImage.collectAsState()
    val isVeoGenerating by viewModel.isVeoGenerating.collectAsState()
    val veoProgressText by viewModel.veoProgressText.collectAsState()
    val generatedVideos by viewModel.generatedVeoVideos.collectAsState()
    val selectedVideo by viewModel.selectedVeoVideo.collectAsState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, it))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                }
                viewModel.setVeoSourceImage(bitmap)
                viewModel.setVeoMode(VideoGenerationMode.IMAGE_TO_VIDEO)
                Toast.makeText(context, "Photo loaded for Veo 3 animation", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val samplePrompts = listOf(
        "Cinematic slow-motion pan over neon Tokyo street market with vibrant multilingual signs",
        "Gentle camera zoom-in with golden hour sunbeams illuminating flowers in the wind",
        "Futuristic AI translation hologram assistant glowing in a sci-fi research lab",
        "Documentary style tracking shot of a majestic snow leopard in the Himalayas"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SleekPrimaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, SleekPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SleekPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MovieFilter,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Veo 3 Video Generator",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SleekPrimary
                            ) {
                                Text(
                                    text = "FAST",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Model: veo-3.1-fast-generate-preview • Text-to-Video & Image Animation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Mode Selector (Text-to-Video vs Animate Image)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Text to Video Tab
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (veoMode == VideoGenerationMode.TEXT_TO_VIDEO) SleekPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.setVeoMode(VideoGenerationMode.TEXT_TO_VIDEO) }
                            .testTag("veo_mode_text_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TextFields,
                                contentDescription = null,
                                tint = if (veoMode == VideoGenerationMode.TEXT_TO_VIDEO) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Text to Video",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (veoMode == VideoGenerationMode.TEXT_TO_VIDEO) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Animate Image Tab
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (veoMode == VideoGenerationMode.IMAGE_TO_VIDEO) SleekPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.setVeoMode(VideoGenerationMode.IMAGE_TO_VIDEO) }
                            .testTag("veo_mode_image_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = if (veoMode == VideoGenerationMode.IMAGE_TO_VIDEO) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Animate Photo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (veoMode == VideoGenerationMode.IMAGE_TO_VIDEO) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Image Upload Section (If Image-to-Video Mode)
        if (veoMode == VideoGenerationMode.IMAGE_TO_VIDEO) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, SleekBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (veoSourceImage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, SleekBorder, RoundedCornerShape(14.dp))
                            ) {
                                Image(
                                    bitmap = veoSourceImage!!.asImageBitmap(),
                                    contentDescription = "Source Photo",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable { viewModel.setVeoSourceImage(null) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { photoPickerLauncher.launch("image/*") },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SleekBorder)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose Different Photo")
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                    .clickable { photoPickerLauncher.launch("image/*") }
                                    .testTag("upload_veo_photo_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CloudUpload,
                                        contentDescription = "Upload Photo",
                                        tint = SleekPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Tap to upload photo to animate",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SleekPrimary
                                    )
                                    Text(
                                        text = "Supports JPEG, PNG • Veo 3 will add neural motion",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Aspect Ratio Selector (Mandatory 16:9 or 9:16)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Aspect Ratio",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VeoAspectRatio.values().forEach { aspect ->
                            val isSelected = veoAspectRatio == aspect
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) SleekPrimaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) SleekPrimary else SleekBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { viewModel.setVeoAspectRatio(aspect) }
                                    .testTag("veo_aspect_${aspect.ratioStr.replace(":", "_")}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (aspect == VeoAspectRatio.LANDSCAPE_16_9) Icons.Default.CropLandscape else Icons.Default.CropPortrait,
                                        contentDescription = aspect.displayName,
                                        tint = if (isSelected) SleekPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = aspect.displayName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (isSelected) SleekPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Prompt Input Field & Inspiration Chips
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SleekBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (veoMode == VideoGenerationMode.IMAGE_TO_VIDEO) "Animation Direction & Motion Prompt" else "Video Scene Description Prompt",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = veoPrompt,
                        onValueChange = { viewModel.setVeoPrompt(it) },
                        placeholder = {
                            Text(
                                text = if (veoMode == VideoGenerationMode.IMAGE_TO_VIDEO)
                                    "Describe camera movement and animated elements (e.g. gentle camera zoom, waving fabric, sunset transition)..."
                                else
                                    "Describe scenery, lighting, camera motion, atmosphere, and cinematic style...",
                                fontSize = 13.sp
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SleekPrimary,
                            unfocusedBorderColor = SleekBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("veo_prompt_input_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Prompt Inspirations",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(samplePrompts) { promptText ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, SleekBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.setVeoPrompt(promptText) }
                            ) {
                                Text(
                                    text = promptText,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Generate Button
                    Button(
                        onClick = { viewModel.generateVeoVideo() },
                        enabled = !isVeoGenerating && (veoPrompt.isNotBlank() || veoSourceImage != null),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_veo_video_btn")
                    ) {
                        if (isVeoGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = veoProgressText.ifBlank { "Generating Veo 3 Video..." },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (veoMode == VideoGenerationMode.IMAGE_TO_VIDEO) "Animate Image into Video" else "Generate Video with Veo 3",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Generated Videos Gallery & Active Video Player
        if (generatedVideos.isNotEmpty()) {
            item {
                Text(
                    text = "Generated Veo 3 Video Gallery",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    letterSpacing = (-0.3).sp
                )
            }

            items(generatedVideos) { video ->
                GeneratedVideoCard(
                    video = video,
                    onSendToDubbing = {
                        viewModel.sendGeneratedVideoToDubbing(video)
                        onNavigateToDubbing()
                    },
                    onExportVideo = {
                        ExportHelper.shareText(
                            context = context,
                            title = "Veo 3 AI Video: ${video.prompt.take(30)}",
                            content = "Generated with Veo 3 (veo-3.1-fast-generate-preview)\nAspect Ratio: ${video.aspectRatio.ratioStr}\nPrompt: ${video.prompt}"
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun GeneratedVideoCard(
    video: GeneratedVeoVideo,
    onSendToDubbing: () -> Unit,
    onExportVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SleekBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Video Canvas Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (video.aspectRatio == VeoAspectRatio.PORTRAIT_9_16) 240.dp else 180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                if (video.initialImageBitmap != null) {
                    Image(
                        bitmap = video.initialImageBitmap.asImageBitmap(),
                        contentDescription = "Generated Video Frame",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Overlay gradient & info
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (isPlaying) 0.1f else 0.4f))
                )

                // Play / Pause Action Button
                FilledIconButton(
                    onClick = { isPlaying = !isPlaying },
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = SleekPrimary.copy(alpha = 0.9f)
                    ),
                    modifier = Modifier.size(54.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Top badges (Aspect Ratio & Model)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = video.aspectRatio.ratioStr,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SleekPrimary.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = video.modelName,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                // Bottom Progress / Duration Indicator
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "00:06 / HD",
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = video.prompt,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons (Send to Video Dubbing Studio & Share/Export)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSendToDubbing,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("send_veo_to_dubbing_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Dub with AI Voice",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onExportVideo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SleekBorder),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("export_veo_video_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export", fontSize = 12.sp)
                }
            }
        }
    }
}
