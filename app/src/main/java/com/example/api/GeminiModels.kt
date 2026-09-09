package com.example.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "role") val role: String? = null,
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Float = 0.4f,
    @Json(name = "topP") val topP: Float = 0.95f,
    @Json(name = "topK") val topK: Int = 40
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null,
    @Json(name = "error") val error: GeminiError? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null,
    @Json(name = "finishReason") val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiError(
    @Json(name = "code") val code: Int? = null,
    @Json(name = "message") val message: String? = null
)

// --- Veo 3 Video Generation Models ---

@JsonClass(generateAdapter = true)
data class VeoGenerateVideoRequest(
    @Json(name = "prompt") val prompt: String,
    @Json(name = "image") val image: GeminiInlineData? = null,
    @Json(name = "config") val config: VeoConfig? = null
)

@JsonClass(generateAdapter = true)
data class VeoConfig(
    @Json(name = "aspectRatio") val aspectRatio: String = "16:9", // "16:9" or "9:16"
    @Json(name = "numberOfVideos") val numberOfVideos: Int = 1,
    @Json(name = "resolution") val resolution: String = "720p"
)

@JsonClass(generateAdapter = true)
data class VeoOperationResponse(
    @Json(name = "name") val name: String? = null,
    @Json(name = "done") val done: Boolean = false,
    @Json(name = "error") val error: GeminiError? = null,
    @Json(name = "response") val response: VeoResponseWrapper? = null
)

@JsonClass(generateAdapter = true)
data class VeoResponseWrapper(
    @Json(name = "generateVideoResponse") val generateVideoResponse: VeoVideoResult? = null
)

@JsonClass(generateAdapter = true)
data class VeoVideoResult(
    @Json(name = "generatedVideos") val generatedVideos: List<VeoGeneratedVideo>? = null
)

@JsonClass(generateAdapter = true)
data class VeoGeneratedVideo(
    @Json(name = "video") val video: VeoVideoData? = null
)

@JsonClass(generateAdapter = true)
data class VeoVideoData(
    @Json(name = "uri") val uri: String? = null,
    @Json(name = "bytesBase64Encoded") val bytesBase64Encoded: String? = null
)
