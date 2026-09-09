package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiAiEngine
import com.example.api.TranslationEngine
import com.example.audio.SpeechRecognitionState
import com.example.audio.SpeechRecognizerHelper
import com.example.audio.TtsManager
import com.example.data.local.AppDatabase
import com.example.data.local.ConversationMessageEntity
import com.example.data.local.ConversationSessionEntity
import com.example.data.local.TranslationEntity
import com.example.data.repository.TranslationRepository
import com.example.model.*
import com.example.util.ExportHelper
import com.example.util.ExportHelper.ExportFormat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TranslatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TranslationRepository
    val ttsManager: TtsManager = TtsManager(application)
    val speechHelper: SpeechRecognizerHelper = SpeechRecognizerHelper(application)

    init {
        val db = AppDatabase.getDatabase(application)
        repository = TranslationRepository(db.translationDao())
    }

    // --- Main Translator State ---
    private val _sourceLang = MutableStateFlow(Languages.ALL.first { it.code == "en" })
    val sourceLang: StateFlow<Language> = _sourceLang.asStateFlow()

    private val _targetLang = MutableStateFlow(Languages.ALL.first { it.code == "es" })
    val targetLang: StateFlow<Language> = _targetLang.asStateFlow()

    private val _sourceText = MutableStateFlow("")
    val sourceText: StateFlow<String> = _sourceText.asStateFlow()

    private val _translatedText = MutableStateFlow("")
    val translatedText: StateFlow<String> = _translatedText.asStateFlow()

    private val _pronunciation = MutableStateFlow("")
    val pronunciation: StateFlow<String> = _pronunciation.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private val _detectedLang = MutableStateFlow<Language?>(null)
    val detectedLang: StateFlow<Language?> = _detectedLang.asStateFlow()

    private val _selectedTone = MutableStateFlow(TranslationTone.STANDARD)
    val selectedTone: StateFlow<TranslationTone> = _selectedTone.asStateFlow()

    private val _currentTranslationId = MutableStateFlow<Long?>(null)
    val currentTranslationId: StateFlow<Long?> = _currentTranslationId.asStateFlow()

    private val _isCurrentFavorite = MutableStateFlow(false)
    val isCurrentFavorite: StateFlow<Boolean> = _isCurrentFavorite.asStateFlow()

    // --- Voice & Audio Settings ---
    private val _voiceGender = MutableStateFlow(VoiceGender.MALE)
    val voiceGender: StateFlow<VoiceGender> = _voiceGender.asStateFlow()

    private val _voicePitch = MutableStateFlow(1.0f)
    val voicePitch: StateFlow<Float> = _voicePitch.asStateFlow()

    private val _voiceSpeed = MutableStateFlow(1.0f)
    val voiceSpeed: StateFlow<Float> = _voiceSpeed.asStateFlow()

    val isTtsSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking
    val isMicListening: StateFlow<Boolean> = speechHelper.isListening
    val speechState: StateFlow<SpeechRecognitionState> = speechHelper.recognitionState

    // --- Voice Cloning State ---
    private val _clonedVoiceProfiles = MutableStateFlow<List<ClonedVoiceProfile>>(PresetClonedVoices.PRESETS)
    val clonedVoiceProfiles: StateFlow<List<ClonedVoiceProfile>> = _clonedVoiceProfiles.asStateFlow()

    private val _activeClonedVoiceId = MutableStateFlow<String?>(PresetClonedVoices.PRESETS.firstOrNull()?.id)
    val activeClonedVoiceId: StateFlow<String?> = _activeClonedVoiceId.asStateFlow()

    // --- Conversation Mode State ---
    private val _speakerALang = MutableStateFlow(Languages.ALL.first { it.code == "en" })
    val speakerALang: StateFlow<Language> = _speakerALang.asStateFlow()

    private val _speakerBLang = MutableStateFlow(Languages.ALL.first { it.code == "es" })
    val speakerBLang: StateFlow<Language> = _speakerBLang.asStateFlow()

    private val _currentSessionId = MutableStateFlow(1L)
    val currentSessionId: StateFlow<Long> = _currentSessionId.asStateFlow()

    private val _conversationMessages = MutableStateFlow<List<ConversationMessageEntity>>(emptyList())
    val conversationMessages: StateFlow<List<ConversationMessageEntity>> = _conversationMessages.asStateFlow()

    // --- Video Dubbing State ---
    private val _videoProjects = MutableStateFlow<List<VideoDubProject>>(SampleVideoProjects.SAMPLES)
    val videoProjects: StateFlow<List<VideoDubProject>> = _videoProjects.asStateFlow()

    private val _currentVideoProject = MutableStateFlow<VideoDubProject>(SampleVideoProjects.SAMPLES[0])
    val currentVideoProject: StateFlow<VideoDubProject> = _currentVideoProject.asStateFlow()

    private val _dubbingTargetLang = MutableStateFlow(Languages.ALL.first { it.code == "es" })
    val dubbingTargetLang: StateFlow<Language> = _dubbingTargetLang.asStateFlow()

    private val _isVideoPlaying = MutableStateFlow(false)
    val isVideoPlaying: StateFlow<Boolean> = _isVideoPlaying.asStateFlow()

    private val _videoCurrentSec = MutableStateFlow(0f)
    val videoCurrentSec: StateFlow<Float> = _videoCurrentSec.asStateFlow()

    private val _activeSubtitleLine = MutableStateFlow<SubtitleDubLine?>(null)
    val activeSubtitleLine: StateFlow<SubtitleDubLine?> = _activeSubtitleLine.asStateFlow()

    private val _isRealTimeDubbing = MutableStateFlow(false)
    val isRealTimeDubbing: StateFlow<Boolean> = _isRealTimeDubbing.asStateFlow()

    private var videoPlaybackJob: Job? = null

    // --- Gemini Chatbot State ---
    private val _selectedChatRole = MutableStateFlow(ChatbotRole.POLYGLOT_TUTOR)
    val selectedChatRole: StateFlow<ChatbotRole> = _selectedChatRole.asStateFlow()

    private val _selectedChatModel = MutableStateFlow(GeminiModelOption.GEMINI_3_5_FLASH)
    val selectedChatModel: StateFlow<GeminiModelOption> = _selectedChatModel.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                role = "model",
                text = "👋 Welcome to Gemini Polyglot AI! Ask me to explain grammar in any language, write translation scripts, or practice real-time dialogues. You can also attach photos of text or menus to inspect and translate.",
                modelUsed = GeminiModelOption.GEMINI_3_5_FLASH.displayName
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _attachedImageBitmap = MutableStateFlow<Bitmap?>(null)
    val attachedImageBitmap: StateFlow<Bitmap?> = _attachedImageBitmap.asStateFlow()

    // --- Veo 3 Video Generator State (veo-3.1-fast-generate-preview) ---
    private val _veoPrompt = MutableStateFlow("A cinematic drone shot gliding over a futuristic multilingual smart city at dusk with neon holographic translation banners")
    val veoPrompt: StateFlow<String> = _veoPrompt.asStateFlow()

    private val _veoMode = MutableStateFlow(VideoGenerationMode.TEXT_TO_VIDEO)
    val veoMode: StateFlow<VideoGenerationMode> = _veoMode.asStateFlow()

    private val _veoAspectRatio = MutableStateFlow(VeoAspectRatio.LANDSCAPE_16_9)
    val veoAspectRatio: StateFlow<VeoAspectRatio> = _veoAspectRatio.asStateFlow()

    private val _veoSourceImage = MutableStateFlow<Bitmap?>(null)
    val veoSourceImage: StateFlow<Bitmap?> = _veoSourceImage.asStateFlow()

    private val _isVeoGenerating = MutableStateFlow(false)
    val isVeoGenerating: StateFlow<Boolean> = _isVeoGenerating.asStateFlow()

    private val _veoProgressText = MutableStateFlow("")
    val veoProgressText: StateFlow<String> = _veoProgressText.asStateFlow()

    private val _generatedVeoVideos = MutableStateFlow<List<GeneratedVeoVideo>>(
        listOf(
            GeneratedVeoVideo(
                id = "veo_sample_1",
                prompt = "A cinematic drone shot gliding over a futuristic multilingual smart city at dusk with neon holographic translation banners",
                mode = VideoGenerationMode.TEXT_TO_VIDEO,
                aspectRatio = VeoAspectRatio.LANDSCAPE_16_9,
                videoUrl = null,
                durationSeconds = 6.0f,
                status = "Completed",
                modelName = "veo-3.1-fast-generate-preview"
            )
        )
    )
    val generatedVeoVideos: StateFlow<List<GeneratedVeoVideo>> = _generatedVeoVideos.asStateFlow()

    private val _selectedVeoVideo = MutableStateFlow<GeneratedVeoVideo?>(null)
    val selectedVeoVideo: StateFlow<GeneratedVeoVideo?> = _selectedVeoVideo.asStateFlow()

    // --- History & Saved Database State ---
    val historyList: StateFlow<List<TranslationEntity>> = repository.history.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoritesList: StateFlow<List<TranslationEntity>> = repository.favorites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedSessions: StateFlow<List<ConversationSessionEntity>> = repository.sessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    // --- Gemini Chatbot Functions ---
    fun setChatbotRole(role: ChatbotRole) {
        _selectedChatRole.value = role
        _selectedChatModel.value = role.defaultModel
    }

    fun setChatModel(model: GeminiModelOption) {
        _selectedChatModel.value = model
    }

    fun setAttachedImage(bitmap: Bitmap?) {
        _attachedImageBitmap.value = bitmap
    }

    fun clearChatHistory() {
        _chatMessages.value = listOf(
            ChatMessage(
                role = "model",
                text = "Hello! I am your ${_selectedChatRole.value.title}. How can I assist you with languages, dubbing, or cultural translations?",
                modelUsed = _selectedChatModel.value.displayName
            )
        )
        _attachedImageBitmap.value = null
    }

    fun sendChatPrompt(promptText: String) {
        if (promptText.isBlank() && _attachedImageBitmap.value == null) return

        val currentImage = _attachedImageBitmap.value
        val userMsg = ChatMessage(
            role = "user",
            text = promptText,
            imageBitmap = currentImage
        )

        _chatMessages.value = _chatMessages.value + userMsg
        _attachedImageBitmap.value = null
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                val reply = GeminiAiEngine.sendChatMessage(
                    messages = _chatMessages.value.dropLast(1),
                    role = _selectedChatRole.value,
                    modelOption = _selectedChatModel.value,
                    newPrompt = promptText,
                    attachedImage = currentImage
                )

                val botMsg = ChatMessage(
                    role = "model",
                    text = reply,
                    modelUsed = _selectedChatModel.value.displayName
                )
                _chatMessages.value = _chatMessages.value + botMsg
            } catch (e: Exception) {
                val errorMsg = ChatMessage(
                    role = "model",
                    text = "I encountered an issue generating a response: ${e.message}. Please check your connection.",
                    isError = true
                )
                _chatMessages.value = _chatMessages.value + errorMsg
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    // --- Veo 3 Video Generator Functions (veo-3.1-fast-generate-preview) ---
    fun setVeoPrompt(prompt: String) {
        _veoPrompt.value = prompt
    }

    fun setVeoMode(mode: VideoGenerationMode) {
        _veoMode.value = mode
    }

    fun setVeoAspectRatio(aspectRatio: VeoAspectRatio) {
        _veoAspectRatio.value = aspectRatio
    }

    fun setVeoSourceImage(bitmap: Bitmap?) {
        _veoSourceImage.value = bitmap
    }

    fun generateVeoVideo() {
        val prompt = _veoPrompt.value.trim()
        val mode = _veoMode.value
        val sourceImg = _veoSourceImage.value

        if (prompt.isBlank() && sourceImg == null) return

        _isVeoGenerating.value = true
        _veoProgressText.value = "Starting Veo 3 Video Model..."

        viewModelScope.launch {
            try {
                val generated = GeminiAiEngine.generateVeoVideo(
                    prompt = if (prompt.isNotBlank()) prompt else "Animated photo with dynamic cinematography",
                    mode = mode,
                    aspectRatio = _veoAspectRatio.value,
                    sourceImage = sourceImg,
                    onProgressUpdate = { statusMsg ->
                        _veoProgressText.value = statusMsg
                    }
                )
                _generatedVeoVideos.value = listOf(generated) + _generatedVeoVideos.value
                _selectedVeoVideo.value = generated
            } catch (e: Exception) {
                _veoProgressText.value = "Generation failed: ${e.message}"
            } finally {
                _isVeoGenerating.value = false
            }
        }
    }

    fun sendGeneratedVideoToDubbing(video: GeneratedVeoVideo) {
        val newDubProject = VideoDubProject(
            id = "veo_dub_${video.id}",
            title = "Veo 3 AI: " + video.prompt.take(24) + "...",
            description = "AI Generated video by Veo 3 (veo-3.1-fast-generate-preview) with synchronized dubbing",
            videoType = VideoType.CUSTOM_DEVICE,
            videoUrlOrUri = video.videoUrl ?: "",
            durationSeconds = video.durationSeconds,
            defaultSourceLang = _sourceLang.value.code,
            defaultTargetLang = _dubbingTargetLang.value.code,
            subtitleLines = listOf(
                SubtitleDubLine(
                    startTimeSec = 0.0f,
                    endTimeSec = 2.8f,
                    speaker = "Narrator",
                    sourceText = "Generated with Google Veo 3 AI video model.",
                    translatedText = "Generado con el modelo de video Google Veo 3 con IA.",
                    gender = VoiceGender.MALE
                ),
                SubtitleDubLine(
                    startTimeSec = 3.2f,
                    endTimeSec = 5.8f,
                    speaker = "Host",
                    sourceText = video.prompt.take(60),
                    translatedText = video.prompt.take(60),
                    gender = VoiceGender.FEMALE
                )
            )
        )
        _videoProjects.value = listOf(newDubProject) + _videoProjects.value
        selectVideoProject(newDubProject)
    }

    // --- Voice Cloning Functions ---
    fun addNewClonedVoice(profile: ClonedVoiceProfile) {
        _clonedVoiceProfiles.value = listOf(profile) + _clonedVoiceProfiles.value
        selectClonedVoice(profile)
    }

    fun selectClonedVoice(profile: ClonedVoiceProfile) {
        _activeClonedVoiceId.value = profile.id
        _voiceGender.value = VoiceGender.CLONED
        _voicePitch.value = profile.pitch
        _voiceSpeed.value = profile.speed
    }

    // --- Language & Translation Actions ---
    fun setSourceLanguage(lang: Language) {
        _sourceLang.value = lang
        if (_sourceText.value.isNotBlank()) {
            translateCurrentText()
        }
    }

    fun setTargetLanguage(lang: Language) {
        _targetLang.value = lang
        if (_sourceText.value.isNotBlank()) {
            translateCurrentText()
        }
    }

    fun swapLanguages() {
        if (_sourceLang.value.code == "auto") {
            val fallback = _detectedLang.value ?: Languages.ALL.first { it.code == "en" }
            val temp = _targetLang.value
            _targetLang.value = fallback
            _sourceLang.value = temp
        } else {
            val temp = _sourceLang.value
            _sourceLang.value = _targetLang.value
            _targetLang.value = temp
        }

        val tempText = _sourceText.value
        _sourceText.value = _translatedText.value
        _translatedText.value = tempText
        if (_sourceText.value.isNotBlank()) {
            translateCurrentText()
        }
    }

    fun updateSourceText(text: String) {
        _sourceText.value = text
        if (text.isBlank()) {
            _translatedText.value = ""
            _pronunciation.value = ""
            _detectedLang.value = null
        }
    }

    fun setTone(tone: TranslationTone) {
        _selectedTone.value = tone
        if (_sourceText.value.isNotBlank()) {
            translateCurrentText()
        }
    }

    fun setVoiceGender(gender: VoiceGender) {
        _voiceGender.value = gender
        ttsManager.setVoiceConfig(gender, _voicePitch.value, _voiceSpeed.value)
    }

    fun setVoicePitch(pitch: Float) {
        _voicePitch.value = pitch
        ttsManager.setVoiceConfig(_voiceGender.value, pitch, _voiceSpeed.value)
    }

    fun setVoiceSpeed(speed: Float) {
        _voiceSpeed.value = speed
        ttsManager.setVoiceConfig(_voiceGender.value, _voicePitch.value, speed)
    }

    fun translateCurrentText() {
        val text = _sourceText.value.trim()
        if (text.isBlank()) return

        _isTranslating.value = true
        viewModelScope.launch {
            try {
                val result = TranslationEngine.translate(
                    text = text,
                    sourceLanguage = _sourceLang.value,
                    targetLanguage = _targetLang.value,
                    tone = _selectedTone.value
                )
                _translatedText.value = result.translatedText
                _pronunciation.value = result.pronunciation
                result.detectedSourceLanguage?.let { _detectedLang.value = it }

                val id = repository.saveTranslation(
                    sourceText = text,
                    translatedText = result.translatedText,
                    sourceLangCode = result.detectedSourceLanguage?.code ?: _sourceLang.value.code,
                    targetLangCode = _targetLang.value.code,
                    pronunciation = result.pronunciation,
                    category = "General"
                )
                _currentTranslationId.value = id
                _isCurrentFavorite.value = false
            } catch (e: Exception) {
                _translatedText.value = "Translation error: ${e.message}"
            } finally {
                _isTranslating.value = false
            }
        }
    }

    fun updateEditedTranslatedText(editedText: String) {
        _translatedText.value = editedText
        _currentTranslationId.value?.let { id ->
            viewModelScope.launch {
                val current = TranslationEntity(
                    id = id,
                    sourceText = _sourceText.value,
                    translatedText = editedText,
                    sourceLangCode = _sourceLang.value.code,
                    targetLangCode = _targetLang.value.code,
                    pronunciation = _pronunciation.value,
                    isFavorite = _isCurrentFavorite.value
                )
                repository.updateTranslation(current)
            }
        }
    }

    fun toggleFavoriteCurrent() {
        _currentTranslationId.value?.let { id ->
            val newFav = !_isCurrentFavorite.value
            _isCurrentFavorite.value = newFav
            viewModelScope.launch {
                repository.toggleFavorite(id, !newFav)
            }
        }
    }

    fun toggleFavoriteById(id: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(id, currentStatus)
        }
    }

    fun speakSource() {
        val lang = _detectedLang.value ?: _sourceLang.value
        val effectiveLang = if (lang.code == "auto") Languages.ALL.first { it.code == "en" } else lang
        ttsManager.speak(
            text = _sourceText.value,
            language = effectiveLang,
            gender = _voiceGender.value,
            pitch = _voicePitch.value,
            speed = _voiceSpeed.value
        )
    }

    fun speakTarget() {
        ttsManager.speak(
            text = _translatedText.value,
            language = _targetLang.value,
            gender = _voiceGender.value,
            pitch = _voicePitch.value,
            speed = _voiceSpeed.value
        )
    }

    fun speakCustom(text: String, language: Language, gender: VoiceGender) {
        ttsManager.speak(
            text = text,
            language = language,
            gender = gender,
            pitch = _voicePitch.value,
            speed = _voiceSpeed.value
        )
    }

    fun stopTts() {
        ttsManager.stop()
    }

    fun startListeningForTranslator() {
        val lang = if (_sourceLang.value.code == "auto") Languages.ALL.first { it.code == "en" } else _sourceLang.value
        speechHelper.startListening(
            language = lang,
            onResult = { final ->
                _sourceText.value = final
                translateCurrentText()
            }
        )
    }

    fun stopListening() {
        speechHelper.stopListening()
    }

    // --- Conversation Dialogue Actions ---
    fun setSpeakerALanguage(lang: Language) {
        _speakerALang.value = lang
    }

    fun setSpeakerBLanguage(lang: Language) {
        _speakerBLang.value = lang
    }

    fun sendConversationMessage(
        isSpeakerA: Boolean,
        text: String,
        gender: VoiceGender = if (isSpeakerA) VoiceGender.MALE else VoiceGender.FEMALE
    ) {
        val fromLang = if (isSpeakerA) _speakerALang.value else _speakerBLang.value
        val toLang = if (isSpeakerA) _speakerBLang.value else _speakerALang.value
        val speakerLabel = if (isSpeakerA) "Speaker 1 (${fromLang.name})" else "Speaker 2 (${fromLang.name})"

        if (text.isBlank()) return
        viewModelScope.launch {
            val transResult = TranslationEngine.translate(
                text = text,
                sourceLanguage = fromLang,
                targetLanguage = toLang,
                tone = _selectedTone.value
            )

            repository.addMessage(
                sessionId = _currentSessionId.value,
                speaker = speakerLabel,
                originalText = text,
                translatedText = transResult.translatedText,
                fromLangCode = fromLang.code,
                toLangCode = toLang.code,
                voiceGender = gender.name
            )

            ttsManager.speak(
                text = transResult.translatedText,
                language = toLang,
                gender = gender,
                pitch = _voicePitch.value,
                speed = _voiceSpeed.value
            )
        }
    }

    fun editConversationMessage(messageId: Long, original: String, translated: String) {
        viewModelScope.launch {
            repository.editMessage(messageId, original, translated)
        }
    }

    fun deleteConversationMessage(messageId: Long) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun clearCurrentConversation() {
        viewModelScope.launch {
            val newSessionId = System.currentTimeMillis()
            _currentSessionId.value = newSessionId
            repository.createSession(
                title = "Conversation ${_speakerALang.value.name} - ${_speakerBLang.value.name}",
                speakerALangCode = _speakerALang.value.code,
                speakerBLangCode = _speakerBLang.value.code
            )
            repository.getMessagesForSession(newSessionId).collect { msgs ->
                _conversationMessages.value = msgs
            }
        }
    }

    // --- Video Dubbing Actions ---
    fun selectVideoProject(project: VideoDubProject) {
        pauseVideoPlayback()
        _currentVideoProject.value = project
        _dubbingTargetLang.value = Languages.findByCode(project.defaultTargetLang)
        _videoCurrentSec.value = 0f
        _activeSubtitleLine.value = project.subtitleLines.firstOrNull()
    }

    fun setDubbingTargetLanguage(lang: Language) {
        _dubbingTargetLang.value = lang
        translateAllVideoSubtitles(lang)
    }

    fun translateAllVideoSubtitles(targetLang: Language) {
        viewModelScope.launch {
            val project = _currentVideoProject.value
            val sourceLang = Languages.findByCode(project.defaultSourceLang)
            val updatedLines = project.subtitleLines.map { line ->
                val res = TranslationEngine.translate(line.sourceText, sourceLang, targetLang)
                line.copy(translatedText = res.translatedText)
            }
            _currentVideoProject.value = project.copy(
                defaultTargetLang = targetLang.code,
                subtitleLines = updatedLines
            )
        }
    }

    fun updateSubtitleLine(lineId: String, sourceText: String, translatedText: String, gender: VoiceGender) {
        val project = _currentVideoProject.value
        val updatedLines = project.subtitleLines.map { line ->
            if (line.id == lineId) {
                line.copy(
                    sourceText = sourceText,
                    translatedText = translatedText,
                    gender = gender
                )
            } else line
        }
        _currentVideoProject.value = project.copy(subtitleLines = updatedLines)
    }

    fun addNewSubtitleLine(
        speaker: String = "Narrator",
        sourceText: String = "New speech line",
        translatedText: String = "Translated speech line",
        gender: VoiceGender = VoiceGender.MALE
    ) {
        val project = _currentVideoProject.value
        val lastEnd = project.subtitleLines.maxOfOrNull { it.endTimeSec } ?: 0f
        val newLine = SubtitleDubLine(
            startTimeSec = lastEnd + 0.5f,
            endTimeSec = (lastEnd + 4.5f).coerceAtMost(project.durationSeconds),
            speaker = speaker,
            sourceText = sourceText,
            translatedText = translatedText,
            gender = gender
        )
        val updated = project.subtitleLines + newLine
        _currentVideoProject.value = project.copy(subtitleLines = updated)
    }

    fun deleteSubtitleLine(lineId: String) {
        val project = _currentVideoProject.value
        val updated = project.subtitleLines.filterNot { it.id == lineId }
        _currentVideoProject.value = project.copy(subtitleLines = updated)
    }

    fun uploadCustomVideo(title: String, uriString: String, durationSec: Float = 20f) {
        val newProj = VideoDubProject(
            id = "custom_${System.currentTimeMillis()}",
            title = if (title.isNotBlank()) title else "Uploaded Video Dub",
            description = "Custom device video with real-time AI dubbing sync",
            videoType = VideoType.CUSTOM_DEVICE,
            videoUrlOrUri = uriString,
            durationSeconds = durationSec,
            defaultSourceLang = _sourceLang.value.code,
            defaultTargetLang = _dubbingTargetLang.value.code,
            subtitleLines = listOf(
                SubtitleDubLine(
                    startTimeSec = 0f,
                    endTimeSec = 4.0f,
                    speaker = "Speaker 1",
                    sourceText = "Welcome! This is the first translated line for this uploaded video.",
                    translatedText = "¡Bienvenidos! Esta es la primera línea traducida para este video subido.",
                    gender = VoiceGender.MALE
                ),
                SubtitleDubLine(
                    startTimeSec = 4.5f,
                    endTimeSec = 9.5f,
                    speaker = "Speaker 2",
                    sourceText = "The real-time AI voice synthesizer synchronizes audio seamlessly.",
                    translatedText = "El sintetizador de voz con IA en tiempo real sincroniza el audio a la perfección.",
                    gender = VoiceGender.FEMALE
                )
            )
        )
        _videoProjects.value = listOf(newProj) + _videoProjects.value
        selectVideoProject(newProj)
    }

    fun uploadSubtitleFile(content: String) {
        val lines = content.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return

        val newDubLines = mutableListOf<SubtitleDubLine>()
        var curStart = 0f
        lines.take(15).forEachIndexed { idx, lineText ->
            val clean = lineText.trim()
            if (!clean.all { it.isDigit() } && !clean.contains("-->")) {
                val end = curStart + 3.5f
                newDubLines.add(
                    SubtitleDubLine(
                        startTimeSec = curStart,
                        endTimeSec = end,
                        speaker = if (idx % 2 == 0) "Speaker 1" else "Speaker 2",
                        sourceText = clean,
                        translatedText = clean,
                        gender = if (idx % 2 == 0) VoiceGender.MALE else VoiceGender.FEMALE
                    )
                )
                curStart = end + 0.5f
            }
        }

        val project = _currentVideoProject.value
        if (newDubLines.isNotEmpty()) {
            _currentVideoProject.value = project.copy(
                subtitleLines = newDubLines,
                durationSeconds = (curStart + 2f).coerceAtLeast(project.durationSeconds)
            )
            translateAllVideoSubtitles(_dubbingTargetLang.value)
        }
    }

    fun toggleVideoPlayback(enableDubbing: Boolean = true) {
        if (_isVideoPlaying.value) {
            pauseVideoPlayback()
        } else {
            startVideoPlayback(enableDubbing)
        }
    }

    private fun startVideoPlayback(enableDubbing: Boolean) {
        _isVideoPlaying.value = true
        _isRealTimeDubbing.value = enableDubbing
        videoPlaybackJob?.cancel()

        videoPlaybackJob = viewModelScope.launch {
            val project = _currentVideoProject.value
            var currentTime = _videoCurrentSec.value
            val targetLang = _dubbingTargetLang.value
            var lastSpokenLineId: String? = null

            while (_isVideoPlaying.value && currentTime <= project.durationSeconds) {
                _videoCurrentSec.value = currentTime

                val activeLine = project.subtitleLines.find {
                    currentTime >= it.startTimeSec && currentTime <= it.endTimeSec
                }
                _activeSubtitleLine.value = activeLine

                if (enableDubbing && activeLine != null && activeLine.id != lastSpokenLineId && activeLine.translatedText.isNotBlank()) {
                    lastSpokenLineId = activeLine.id
                    ttsManager.speak(
                        text = activeLine.translatedText,
                        language = targetLang,
                        gender = activeLine.gender,
                        pitch = activeLine.pitch * _voicePitch.value,
                        speed = activeLine.speed * _voiceSpeed.value,
                        utteranceId = "dub_${activeLine.id}"
                    )
                }

                delay(100)
                currentTime += 0.1f
            }

            if (currentTime >= project.durationSeconds) {
                _videoCurrentSec.value = 0f
                _isVideoPlaying.value = false
                _isRealTimeDubbing.value = false
            }
        }
    }

    fun pauseVideoPlayback() {
        _isVideoPlaying.value = false
        _isRealTimeDubbing.value = false
        videoPlaybackJob?.cancel()
        ttsManager.stop()
    }

    fun seekVideo(timeSec: Float) {
        _videoCurrentSec.value = timeSec.coerceIn(0f, _currentVideoProject.value.durationSeconds)
        _activeSubtitleLine.value = _currentVideoProject.value.subtitleLines.find {
            timeSec >= it.startTimeSec && timeSec <= it.endTimeSec
        }
    }

    // --- History Loading ---
    fun loadFromHistory(entity: TranslationEntity) {
        _sourceText.value = entity.sourceText
        _translatedText.value = entity.translatedText
        _pronunciation.value = entity.pronunciation ?: ""
        _sourceLang.value = Languages.findByCode(entity.sourceLangCode)
        _targetLang.value = Languages.findByCode(entity.targetLangCode)
        _currentTranslationId.value = entity.id
        _isCurrentFavorite.value = entity.isFavorite
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteTranslation(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    override fun onCleared() {
        super.onCleared()
        videoPlaybackJob?.cancel()
        ttsManager.shutdown()
        speechHelper.stopListening()
    }
}
