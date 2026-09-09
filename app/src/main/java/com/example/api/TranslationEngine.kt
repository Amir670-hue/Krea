package com.example.api

import android.util.Log
import com.example.model.Language
import com.example.model.Languages
import com.example.model.TranslationTone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class TranslationResult(
    val translatedText: String,
    val detectedSourceLanguage: Language? = null,
    val pronunciation: String = "",
    val isAiPowered: Boolean = true
)

object TranslationEngine {

    suspend fun translate(
        text: String,
        sourceLanguage: Language,
        targetLanguage: Language,
        tone: TranslationTone = TranslationTone.STANDARD
    ): TranslationResult = withContext(Dispatchers.IO) {
        if (text.isBlank()) {
            return@withContext TranslationResult("")
        }

        val apiKey = GeminiClient.getApiKey()
        if (apiKey.isNotBlank() && !apiKey.contains("MY_GEMINI_API_KEY") && !apiKey.contains("placeholder")) {
            try {
                val sourcePrompt = if (sourceLanguage.code == "auto") "auto-detect the source language" else "${sourceLanguage.name} (${sourceLanguage.code})"
                val targetPrompt = "${targetLanguage.name} (${targetLanguage.code})"
                
                val prompt = """
                    You are a world-class translation engine.
                    Translate the following text from $sourcePrompt to $targetPrompt.
                    Style/Tone: ${tone.promptModifier}.
                    
                    Respond strictly in this JSON format:
                    {
                      "translatedText": "the accurate translated text in ${targetLanguage.name}",
                      "detectedLanguageCode": "2-letter ISO code if auto-detected, otherwise ${sourceLanguage.code}",
                      "pronunciation": "Latin alphabet phonetic reading/romaji/pinyin if target is non-Latin, otherwise empty string"
                    }
                    
                    Text to translate:
                    "$text"
                """.trimIndent()

                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(
                            parts = listOf(GeminiPart(text = prompt))
                        )
                    ),
                    generationConfig = GeminiGenerationConfig(
                        temperature = 0.2f
                    )
                )

                val response = GeminiClient.service.generateContent(
                    model = "gemini-3.5-flash",
                    apiKey = apiKey,
                    request = request
                )
                val rawResponse = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                
                val parsed = parseTranslationJson(rawResponse)
                if (parsed != null && parsed.translatedText.isNotBlank()) {
                    val detectedLang = if (sourceLanguage.code == "auto" && parsed.detectedLanguageCode.isNotBlank()) {
                        Languages.findByCode(parsed.detectedLanguageCode)
                    } else null

                    return@withContext TranslationResult(
                        translatedText = parsed.translatedText,
                        detectedSourceLanguage = detectedLang,
                        pronunciation = parsed.pronunciation,
                        isAiPowered = true
                    )
                }
            } catch (e: Exception) {
                Log.w("TranslationEngine", "Gemini API translation failed, falling back to built-in translator: ${e.message}")
            }
        }

        // Offline / Built-in Smart Dictionary & Fallback Engine
        val fallback = BuiltInDictionary.translate(text, sourceLanguage.code, targetLanguage.code)
        return@withContext TranslationResult(
            translatedText = fallback.text,
            detectedSourceLanguage = if (sourceLanguage.code == "auto") Languages.findByCode(fallback.detectedCode) else null,
            pronunciation = fallback.pronunciation,
            isAiPowered = false
        )
    }

    private data class JsonParsedResult(
        val translatedText: String,
        val detectedLanguageCode: String,
        val pronunciation: String
    )

    private fun parseTranslationJson(jsonString: String): JsonParsedResult? {
        try {
            val cleanJson = jsonString
                .substringAfter("{")
                .substringBeforeLast("}")
            if (cleanJson.isBlank()) return null
            
            val fullObj = "{$cleanJson}"
            val obj = org.json.JSONObject(fullObj)
            return JsonParsedResult(
                translatedText = obj.optString("translatedText", "").trim(),
                detectedLanguageCode = obj.optString("detectedLanguageCode", "").trim(),
                pronunciation = obj.optString("pronunciation", "").trim()
            )
        } catch (e: Exception) {
            // Fallback string extraction if JSON parsing is imperfect
            val textMatch = Regex("\"translatedText\"\\s*:\\s*\"([^\"]+)\"").find(jsonString)
            if (textMatch != null) {
                return JsonParsedResult(
                    translatedText = textMatch.groupValues[1],
                    detectedLanguageCode = "",
                    pronunciation = ""
                )
            }
            return null
        }
    }
}
