package com.example.model

enum class VoiceGender(val displayName: String) {
    MALE("Male Voice"),
    FEMALE("Female Voice"),
    CLONED("AI Cloned Voice")
}

data class ClonedVoiceProfile(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val gender: VoiceGender,
    val pitch: Float = 1.0f,
    val speed: Float = 1.0f,
    val timbreDescription: String = "AI Neural Timbre Model",
    val sampleAudioPath: String = "",
    val iconEmoji: String = "🎙️",
    val isCustomUserClone: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

object PresetClonedVoices {
    val PRESETS = listOf(
        ClonedVoiceProfile(
            id = "clone_preset_1",
            name = "My Voice (Sample Clone)",
            gender = VoiceGender.CLONED,
            pitch = 1.02f,
            speed = 1.0f,
            timbreDescription = "Natural User Voice Signature (98.4% match)",
            iconEmoji = "✨",
            isCustomUserClone = true
        ),
        ClonedVoiceProfile(
            id = "clone_preset_2",
            name = "Alex (Studio Pro)",
            gender = VoiceGender.MALE,
            pitch = 0.88f,
            speed = 1.02f,
            timbreDescription = "Deep cinematic narrator timbre",
            iconEmoji = "🎙️",
            isCustomUserClone = false
        ),
        ClonedVoiceProfile(
            id = "clone_preset_3",
            name = "Elena (Expressive)",
            gender = VoiceGender.FEMALE,
            pitch = 1.22f,
            speed = 1.05f,
            timbreDescription = "Clear dynamic broadcaster timbre",
            iconEmoji = "🌟",
            isCustomUserClone = false
        ),
        ClonedVoiceProfile(
            id = "clone_preset_4",
            name = "Marcus (Podcast Host)",
            gender = VoiceGender.MALE,
            pitch = 0.94f,
            speed = 0.98f,
            timbreDescription = "Warm conversational tone",
            iconEmoji = "🎧",
            isCustomUserClone = false
        )
    )
}

enum class VoiceStyle(val displayName: String, val pitch: Float, val speechRate: Float) {
    NATURAL_MALE("Natural Male", 0.9f, 1.0f),
    DEEP_MALE("Deep Male", 0.7f, 0.95f),
    NATURAL_FEMALE("Natural Female", 1.25f, 1.0f),
    SOFT_FEMALE("Soft Female", 1.35f, 0.9f),
    FAST_SPEECH("Energetic", 1.1f, 1.25f),
    SLOW_LEARNER("Study Pace", 1.0f, 0.75f)
}

enum class TranslationTone(val title: String, val promptModifier: String) {
    STANDARD("Standard", "accurate, natural"),
    CASUAL("Casual", "conversational, everyday slang-friendly"),
    FORMAL("Formal", "polite, respectful, business appropriate"),
    TRAVEL("Traveler", "concise, practical for asking directions/food")
}

data class QuickPhrase(
    val category: String,
    val sourceText: String,
    val iconEmoji: String
)

object DefaultQuickPhrases {
    val LIST = listOf(
        QuickPhrase("Greeting", "Hello! How are you doing today?", "👋"),
        QuickPhrase("Greeting", "Nice to meet you! Where are you from?", "🤝"),
        QuickPhrase("Travel", "Excuse me, how much does this cost?", "🏷️"),
        QuickPhrase("Travel", "Where is the nearest subway station or airport?", "🚇"),
        QuickPhrase("Dining", "Could I please have the menu and a glass of water?", "🍽️"),
        QuickPhrase("Emergency", "I need urgent help, please contact the embassy.", "🚨"),
        QuickPhrase("Shopping", "Can I pay by credit card or mobile pay?", "💳"),
        QuickPhrase("Work", "Thank you for the productive meeting. Let's stay in touch.", "💼")
    )
}

data class SubtitleDubLine(
    val id: String = java.util.UUID.randomUUID().toString(),
    val startTimeSec: Float,
    val endTimeSec: Float,
    val speaker: String,
    var sourceText: String,
    var translatedText: String,
    val gender: VoiceGender = VoiceGender.MALE,
    val pitch: Float = 1.0f,
    val speed: Float = 1.0f
)

data class VideoDubProject(
    val id: String,
    val title: String,
    val description: String,
    val videoType: VideoType,
    val videoUrlOrUri: String,
    val durationSeconds: Float,
    val defaultSourceLang: String,
    val defaultTargetLang: String,
    val subtitleLines: List<SubtitleDubLine>
)

enum class VideoType {
    PRESET_SAMPLE,
    CUSTOM_DEVICE
}

object SampleVideoProjects {
    val SAMPLES = listOf(
        VideoDubProject(
            id = "sample_travel",
            title = "Tokyo & Kyoto Travel Guide",
            description = "Experience ancient temples, bullet trains, and delicious ramen in Japan.",
            videoType = VideoType.PRESET_SAMPLE,
            videoUrlOrUri = "sample_travel",
            durationSeconds = 18f,
            defaultSourceLang = "en",
            defaultTargetLang = "es",
            subtitleLines = listOf(
                SubtitleDubLine(
                    startTimeSec = 0f,
                    endTimeSec = 4.5f,
                    speaker = "Host (Male)",
                    sourceText = "Welcome to our Tokyo journey! Today we are exploring the historic Asakusa district.",
                    translatedText = "¡Bienvenidos a nuestro viaje por Tokio! Hoy exploramos el histórico distrito de Asakusa.",
                    gender = VoiceGender.MALE,
                    pitch = 0.95f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 4.8f,
                    endTimeSec = 9.2f,
                    speaker = "Guide (Female)",
                    sourceText = "Look at this incredible Senso-ji temple gate and the vibrant street market around it.",
                    translatedText = "Miren esta increíble puerta del templo Senso-ji y el vibrante mercado callejero.",
                    gender = VoiceGender.FEMALE,
                    pitch = 1.25f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 9.5f,
                    endTimeSec = 14.0f,
                    speaker = "Host (Male)",
                    sourceText = "You can taste authentic matcha sweets and freshly steamed dumplings everywhere here.",
                    translatedText = "Puedes probar auténticos dulces de matcha y empanadillas al vapor recién hechas.",
                    gender = VoiceGender.MALE,
                    pitch = 0.95f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 14.3f,
                    endTimeSec = 18.0f,
                    speaker = "Guide (Female)",
                    sourceText = "Don't forget to like, subscribe, and share with your fellow travel companions!",
                    translatedText = "¡No olvides darle me gusta, suscribirte y compartirlo con tus compañeros de viaje!",
                    gender = VoiceGender.FEMALE,
                    pitch = 1.25f,
                    speed = 1.05f
                )
            )
        ),
        VideoDubProject(
            id = "sample_ai_keynote",
            title = "Next-Gen AI & Tech Keynote",
            description = "Announcing next-generation multimodal neural translation and voice dubbing.",
            videoType = VideoType.PRESET_SAMPLE,
            videoUrlOrUri = "sample_tech",
            durationSeconds = 16f,
            defaultSourceLang = "en",
            defaultTargetLang = "fr",
            subtitleLines = listOf(
                SubtitleDubLine(
                    startTimeSec = 0f,
                    endTimeSec = 4.0f,
                    speaker = "Presenter (Male)",
                    sourceText = "Good morning everyone. Today we are breaking down all language barriers globally.",
                    translatedText = "Bonjour à tous. Aujourd'hui, nous éliminons toutes les barrières linguistiques dans le monde.",
                    gender = VoiceGender.MALE,
                    pitch = 0.9f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 4.2f,
                    endTimeSec = 8.5f,
                    speaker = "Lead Engineer (Female)",
                    sourceText = "Our real-time neural pipeline translates video audio and dubs voices in over fifty languages.",
                    translatedText = "Notre pipeline neuronal en temps réel traduit l'audio vidéo et double les voix dans plus de 50 langues.",
                    gender = VoiceGender.FEMALE,
                    pitch = 1.2f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 8.8f,
                    endTimeSec = 12.8f,
                    speaker = "Presenter (Male)",
                    sourceText = "You can switch between male and female expressive voices instantly with pitch control.",
                    translatedText = "Vous pouvez basculer instantanément entre des voix expressives masculines et féminines.",
                    gender = VoiceGender.MALE,
                    pitch = 0.9f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 13.0f,
                    endTimeSec = 16.0f,
                    speaker = "Lead Engineer (Female)",
                    sourceText = "Enjoy universal real-time dubbing and seamless transcript export.",
                    translatedText = "Profitez d'un doublage universel en temps réel et d'une exportation transparente.",
                    gender = VoiceGender.FEMALE,
                    pitch = 1.2f,
                    speed = 1.0f
                )
            )
        ),
        VideoDubProject(
            id = "sample_cooking",
            title = "Italian Pasta Masterclass",
            description = "Chef secrets to making authentic handmade tagliatelle and creamy carbonara.",
            videoType = VideoType.PRESET_SAMPLE,
            videoUrlOrUri = "sample_cooking",
            durationSeconds = 15f,
            defaultSourceLang = "it",
            defaultTargetLang = "en",
            subtitleLines = listOf(
                SubtitleDubLine(
                    startTimeSec = 0f,
                    endTimeSec = 4.5f,
                    speaker = "Chef (Male)",
                    sourceText = "Benvenuti in cucina! Oggi prepariamo la vera carbonara tradizionale romana.",
                    translatedText = "Welcome to the kitchen! Today we are preparing authentic traditional Roman carbonara.",
                    gender = VoiceGender.MALE,
                    pitch = 0.95f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 4.8f,
                    endTimeSec = 9.5f,
                    speaker = "Sous Chef (Female)",
                    sourceText = "Usiamo solo guanciale croccante, uova fresche e tanto pecorino romano grattugiato.",
                    translatedText = "We use only crispy guanciale, fresh eggs, and plenty of grated pecorino romano.",
                    gender = VoiceGender.FEMALE,
                    pitch = 1.25f,
                    speed = 1.0f
                ),
                SubtitleDubLine(
                    startTimeSec = 9.8f,
                    endTimeSec = 15.0f,
                    speaker = "Chef (Male)",
                    sourceText = "Niente panna, solo passione e la giusta mantecatura con acqua di cottura!",
                    translatedText = "No heavy cream, just pure passion and emulsifying with hot pasta cooking water!",
                    gender = VoiceGender.MALE,
                    pitch = 0.95f,
                    speed = 1.0f
                )
            )
        )
    )
}
