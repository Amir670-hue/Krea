package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.model.Language
import com.example.model.VoiceGender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TtsManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentUtteranceId = MutableStateFlow<String?>(null)
    val currentUtteranceId: StateFlow<String?> = _currentUtteranceId.asStateFlow()

    private var currentGender = VoiceGender.MALE
    private var currentPitch = 1.0f
    private var currentRate = 1.0f

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            tts?.language = Locale.ENGLISH
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                    _currentUtteranceId.value = utteranceId
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    _currentUtteranceId.value = null
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    _currentUtteranceId.value = null
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                    _currentUtteranceId.value = null
                    Log.w("TtsManager", "TTS error $errorCode for $utteranceId")
                }
            })
        } else {
            Log.e("TtsManager", "TextToSpeech init failed with status: $status")
        }
    }

    fun speak(
        text: String,
        language: Language,
        gender: VoiceGender = currentGender,
        pitch: Float = currentPitch,
        speed: Float = currentRate,
        utteranceId: String = "utt_${System.currentTimeMillis()}"
    ) {
        if (!isInitialized || text.isBlank()) return

        try {
            val locale = language.toLocale()
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to general language if specific country variant fails
                tts?.setLanguage(Locale(language.code))
            }

            // Adjust pitch according to gender preference
            val basePitch = when (gender) {
                VoiceGender.MALE -> 0.82f * pitch
                VoiceGender.FEMALE -> 1.30f * pitch
                VoiceGender.CLONED -> 1.02f * pitch
            }
            tts?.setPitch(basePitch)
            tts?.setSpeechRate(speed)

            // Attempt to pick gender-specific voice from system engine if available
            tryFindSystemVoice(locale, gender)

            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        } catch (e: Exception) {
            Log.e("TtsManager", "TTS speak failed", e)
            _isSpeaking.value = false
        }
    }

    private fun tryFindSystemVoice(locale: Locale, gender: VoiceGender) {
        try {
            val voices = tts?.voices ?: return
            val matchingVoices = voices.filter { it.locale.language == locale.language }
            if (matchingVoices.isNotEmpty()) {
                val keyword = if (gender == VoiceGender.MALE) "male" else "female"
                val matched = matchingVoices.find { voice ->
                    voice.name.lowercase().contains(keyword) ||
                    (gender == VoiceGender.MALE && voice.name.lowercase().contains("man")) ||
                    (gender == VoiceGender.FEMALE && (voice.name.lowercase().contains("woman") || voice.name.lowercase().contains("fem")))
                } ?: matchingVoices.first()
                tts?.voice = matched
            }
        } catch (e: Exception) {
            // Voice selection optional on older devices
        }
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        _currentUtteranceId.value = null
    }

    fun setVoiceConfig(gender: VoiceGender, pitch: Float, rate: Float) {
        currentGender = gender
        currentPitch = pitch
        currentRate = rate
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
