package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import com.example.data.local.ConversationMessageEntity
import com.example.data.local.TranslationEntity
import com.example.model.SubtitleDubLine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportHelper {

    enum class ExportFormat(val extension: String, val displayName: String, val mimeType: String) {
        TXT("txt", "Plain Text (.txt)", "text/plain"),
        SRT("srt", "SubRip Subtitles (.srt)", "application/x-subrip"),
        JSON("json", "JSON Transcript (.json)", "application/json")
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    fun shareText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val chooser = Intent.createChooser(intent, "Export / Share via")
        chooser.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(chooser)
    }

    fun formatSingleTranslation(item: TranslationEntity, format: ExportFormat): String {
        return when (format) {
            ExportFormat.TXT -> {
                """
                === Translation Export ===
                Date: ${formatTimestamp(item.timestamp)}
                From: ${item.sourceLangCode.uppercase()}
                To: ${item.targetLangCode.uppercase()}
                
                [Original Text]
                ${item.sourceText}
                
                [Translated Text]
                ${item.translatedText}
                
                ${if (item.pronunciation.isNotBlank()) "Pronunciation: ${item.pronunciation}\n" else ""}
                Generated with World Voice & Dubbing Translator
                """.trimIndent()
            }
            ExportFormat.JSON -> {
                JSONObject().apply {
                    put("id", item.id)
                    put("sourceText", item.sourceText)
                    put("translatedText", item.translatedText)
                    put("sourceLang", item.sourceLangCode)
                    put("targetLang", item.targetLangCode)
                    put("pronunciation", item.pronunciation)
                    put("timestamp", item.timestamp)
                    put("category", item.category)
                }.toString(2)
            }
            ExportFormat.SRT -> {
                """
                1
                00:00:00,000 --> 00:00:05,000
                ${item.translatedText}
                """.trimIndent()
            }
        }
    }

    fun formatConversation(
        title: String,
        messages: List<ConversationMessageEntity>,
        format: ExportFormat
    ): String {
        return when (format) {
            ExportFormat.TXT -> {
                val sb = StringBuilder()
                sb.appendLine("=== $title ===")
                sb.appendLine("Date: ${formatTimestamp(System.currentTimeMillis())}")
                sb.appendLine("Total Messages: ${messages.size}")
                sb.appendLine("----------------------------------------\n")
                messages.forEachIndexed { index, msg ->
                    sb.appendLine("[${index + 1}] ${msg.speaker} (${msg.fromLangCode.uppercase()} ➔ ${msg.toLangCode.uppercase()}):")
                    sb.appendLine("Original: ${msg.originalText}")
                    sb.appendLine("Translated: ${msg.translatedText}")
                    sb.appendLine()
                }
                sb.appendLine("----------------------------------------")
                sb.appendLine("Exported via World Voice & Dubbing Translator")
                sb.toString()
            }
            ExportFormat.JSON -> {
                val root = JSONObject()
                root.put("title", title)
                root.put("exportedAt", System.currentTimeMillis())
                val array = JSONArray()
                messages.forEach { msg ->
                    val obj = JSONObject().apply {
                        put("speaker", msg.speaker)
                        put("fromLang", msg.fromLangCode)
                        put("toLang", msg.toLangCode)
                        put("originalText", msg.originalText)
                        put("translatedText", msg.translatedText)
                        put("timestamp", msg.timestamp)
                        put("voiceGender", msg.voiceGender)
                    }
                    array.put(obj)
                }
                root.put("messages", array)
                root.toString(2)
            }
            ExportFormat.SRT -> {
                val sb = StringBuilder()
                var currentSec = 0f
                messages.forEachIndexed { index, msg ->
                    val startStr = formatSrtTime(currentSec)
                    val endSec = currentSec + (msg.translatedText.length * 0.08f + 2.0f).coerceAtLeast(3.0f)
                    val endStr = formatSrtTime(endSec)
                    sb.appendLine("${index + 1}")
                    sb.appendLine("$startStr --> $endStr")
                    sb.appendLine("[${msg.speaker}] ${msg.translatedText}")
                    sb.appendLine()
                    currentSec = endSec + 0.5f
                }
                sb.toString()
            }
        }
    }

    fun formatVideoDubLines(
        videoTitle: String,
        lines: List<SubtitleDubLine>,
        format: ExportFormat
    ): String {
        return when (format) {
            ExportFormat.SRT -> {
                val sb = StringBuilder()
                lines.forEachIndexed { index, line ->
                    val startStr = formatSrtTime(line.startTimeSec)
                    val endStr = formatSrtTime(line.endTimeSec)
                    sb.appendLine("${index + 1}")
                    sb.appendLine("$startStr --> $endStr")
                    sb.appendLine(line.translatedText)
                    sb.appendLine()
                }
                sb.toString()
            }
            ExportFormat.TXT -> {
                val sb = StringBuilder()
                sb.appendLine("=== Video Dubbing Script: $videoTitle ===")
                sb.appendLine("Date: ${formatTimestamp(System.currentTimeMillis())}")
                sb.appendLine("----------------------------------------\n")
                lines.forEachIndexed { index, line ->
                    sb.appendLine("[${index + 1}] (${formatSeconds(line.startTimeSec)} - ${formatSeconds(line.endTimeSec)}) - ${line.speaker} [${line.gender.name}]")
                    sb.appendLine("Source: ${line.sourceText}")
                    sb.appendLine("Dubbed: ${line.translatedText}")
                    sb.appendLine()
                }
                sb.toString()
            }
            ExportFormat.JSON -> {
                val root = JSONObject()
                root.put("videoTitle", videoTitle)
                val arr = JSONArray()
                lines.forEach { line ->
                    val obj = JSONObject().apply {
                        put("startTimeSec", line.startTimeSec)
                        put("endTimeSec", line.endTimeSec)
                        put("speaker", line.speaker)
                        put("sourceText", line.sourceText)
                        put("translatedText", line.translatedText)
                        put("voiceGender", line.gender.name)
                        put("pitch", line.pitch)
                        put("speed", line.speed)
                    }
                    arr.put(obj)
                }
                root.put("subtitles", arr)
                root.toString(2)
            }
        }
    }

    fun saveFileToDevice(
        context: Context,
        filenameWithoutExt: String,
        content: String,
        format: ExportFormat
    ): String {
        return try {
            val safeName = filenameWithoutExt.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val fileName = "${safeName}_${System.currentTimeMillis()}.${format.extension}"
            
            val exportDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) 
                ?: context.filesDir
            if (!exportDir.exists()) exportDir.mkdirs()

            val file = File(exportDir, fileName)
            FileOutputStream(file).use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
            }
            Toast.makeText(context, "Saved: ${file.name}", Toast.LENGTH_LONG).show()
            file.absolutePath
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to save file: ${e.message}", Toast.LENGTH_SHORT).show()
            ""
        }
    }

    private fun formatTimestamp(time: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(time))
    }

    private fun formatSeconds(sec: Float): String {
        val mins = (sec / 60).toInt()
        val remainingSecs = (sec % 60).toInt()
        return String.format(Locale.US, "%02d:%02d", mins, remainingSecs)
    }

    private fun formatSrtTime(totalSec: Float): String {
        val hours = (totalSec / 3600).toInt()
        val minutes = ((totalSec % 3600) / 60).toInt()
        val seconds = (totalSec % 60).toInt()
        val millis = ((totalSec - totalSec.toInt()) * 1000).toInt()
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, minutes, seconds, millis)
    }
}
