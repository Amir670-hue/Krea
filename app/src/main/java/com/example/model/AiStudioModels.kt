package com.example.model

import android.graphics.Bitmap

enum class ChatbotRole(
    val id: String,
    val title: String,
    val description: String,
    val systemInstruction: String,
    val defaultModel: GeminiModelOption,
    val iconName: String
) {
    POLYGLOT_TUTOR(
        id = "polyglot_tutor",
        title = "Language Tutor",
        description = "Interactive language learning, grammar coaching & pronunciation",
        systemInstruction = """
            You are a world-class polyglot language tutor and linguistic coach.
            Your goal is to help the user master languages, explain grammatical nuances, break down vocabulary, provide pronunciation guides (IPA/phonetic), and engage in natural interactive practice in over 50 languages.
            Format responses clearly with bullet points, examples, and pronunciation aids.
        """.trimIndent(),
        defaultModel = GeminiModelOption.GEMINI_3_5_FLASH,
        iconName = "School"
    ),
    DUBBING_DIRECTOR(
        id = "dubbing_director",
        title = "Dubbing Director",
        description = "Screenplay writing, subtitle timing & voice casting director",
        systemInstruction = """
            You are a creative cinema director specializing in multilingual video dubbing, subtitling, and voice acting casting.
            You help craft synchronized subtitle lines (with estimated timecodes), write captivating multilingual scripts, recommend voice genders (Male, Female, Cloned), and suggest voice tone/pitch adjustments.
        """.trimIndent(),
        defaultModel = GeminiModelOption.GEMINI_3_1_PRO,
        iconName = "Movie"
    ),
    TRAVEL_INTERPRETER(
        id = "travel_interpreter",
        title = "Travel & Culture",
        description = "Real-time local etiquette, slang & location-aware translations",
        systemInstruction = """
            You are a culturally savvy global travel interpreter and local guide.
            Provide accurate translations with cultural context, local customs, politeness levels, slang breakdowns, and practical survival phrases.
        """.trimIndent(),
        defaultModel = GeminiModelOption.GEMINI_3_5_FLASH,
        iconName = "Explore"
    ),
    RAPID_ASSISTANT(
        id = "rapid_assistant",
        title = "Fast AI Assistant",
        description = "Ultra-fast answers, quick conversions & multilingual queries",
        systemInstruction = """
            You are an ultra-fast, helpful multilingual AI assistant powered by Gemini. Provide concise, direct, accurate translations and answers.
        """.trimIndent(),
        defaultModel = GeminiModelOption.GEMINI_3_1_FLASH_LITE,
        iconName = "Bolt"
    )
}

enum class GeminiModelOption(
    val modelId: String,
    val displayName: String,
    val description: String,
    val badge: String
) {
    GEMINI_3_1_PRO(
        modelId = "gemini-3.1-pro-preview",
        displayName = "Gemini 3.1 Pro",
        description = "Best for complex reasoning, grammar analysis & scriptwriting",
        badge = "Deep Reasoning"
    ),
    GEMINI_3_5_FLASH(
        modelId = "gemini-3.5-flash",
        displayName = "Gemini 3.5 Flash",
        description = "Balanced intelligence and speed for general multi-turn chat",
        badge = "General"
    ),
    GEMINI_3_1_FLASH_LITE(
        modelId = "gemini-3.1-flash-lite-preview",
        displayName = "Gemini 3.1 Flash-Lite",
        description = "Ultra-fast response times for rapid tasks and quick lookups",
        badge = "Fast"
    )
}

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString() + "_" + (100..999).random(),
    val role: String, // "user" or "model"
    val text: String,
    val imageBitmap: Bitmap? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val modelUsed: String? = null,
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

enum class VeoAspectRatio(val ratioStr: String, val displayName: String, val widthAspect: Float, val heightAspect: Float) {
    LANDSCAPE_16_9("16:9", "16:9 Landscape", 16f, 9f),
    PORTRAIT_9_16("9:16", "9:16 Portrait (Reels/Shorts)", 9f, 16f)
}

enum class VideoGenerationMode {
    TEXT_TO_VIDEO,
    IMAGE_TO_VIDEO
}

data class GeneratedVeoVideo(
    val id: String,
    val prompt: String,
    val mode: VideoGenerationMode,
    val aspectRatio: VeoAspectRatio,
    val videoUrl: String?,
    val thumbnailBitmap: Bitmap? = null,
    val initialImageBitmap: Bitmap? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Completed", // "Generating", "Completed", "Failed"
    val durationSeconds: Float = 6.0f,
    val modelName: String = "veo-3.1-fast-generate-preview"
)
