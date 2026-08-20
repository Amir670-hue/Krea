package com.example.model

import java.util.Locale

data class Language(
    val code: String,          // e.g. "en", "es", "fr", "zh-CN"
    val name: String,          // English name: "English", "Spanish"
    val nativeName: String,    // Native name: "English", "Español"
    val flag: String,          // Flag emoji: "🇺🇸", "🇪🇸"
    val bcp47: String,         // BCP47 tag for TTS / STT: "en-US", "es-ES"
    val isPopular: Boolean = false
) {
    fun toLocale(): Locale {
        return try {
            val parts = bcp47.split("-")
            if (parts.size >= 2) Locale(parts[0], parts[1]) else Locale(code)
        } catch (e: Exception) {
            Locale.ENGLISH
        }
    }
}

object Languages {
    val AUTO_DETECT = Language(
        code = "auto",
        name = "Auto Detect",
        nativeName = "Detect Language",
        flag = "🌐",
        bcp47 = "en-US",
        isPopular = true
    )

    val ALL: List<Language> = listOf(
        Language("en", "English", "English", "🇺🇸", "en-US", isPopular = true),
        Language("es", "Spanish", "Español", "🇪🇸", "es-ES", isPopular = true),
        Language("fr", "French", "Français", "🇫🇷", "fr-FR", isPopular = true),
        Language("de", "German", "Deutsch", "🇩🇪", "de-DE", isPopular = true),
        Language("zh", "Chinese (Simplified)", "简体中文", "🇨🇳", "zh-CN", isPopular = true),
        Language("zh-TW", "Chinese (Traditional)", "繁體中文", "🇹🇼", "zh-TW", isPopular = false),
        Language("ja", "Japanese", "日本語", "🇯🇵", "ja-JP", isPopular = true),
        Language("ko", "Korean", "한국어", "🇰🇷", "ko-KR", isPopular = true),
        Language("ar", "Arabic", "العربية", "🇸🇦", "ar-SA", isPopular = true),
        Language("hi", "Hindi", "हिन्दी", "🇮🇳", "hi-IN", isPopular = true),
        Language("bn", "Bengali", "বাংলা", "🇧🇩", "bn-BD", isPopular = true),
        Language("pt", "Portuguese", "Português", "🇧🇷", "pt-BR", isPopular = true),
        Language("ru", "Russian", "Русский", "🇷🇺", "ru-RU", isPopular = true),
        Language("it", "Italian", "Italiano", "🇮🇹", "it-IT", isPopular = true),
        Language("tr", "Turkish", "Türkçe", "🇹🇷", "tr-TR", isPopular = true),
        Language("vi", "Vietnamese", "Tiếng Việt", "🇻🇳", "vi-VN", isPopular = true),
        Language("th", "Thai", "ไทย", "🇹🇭", "th-TH", isPopular = true),
        Language("id", "Indonesian", "Bahasa Indonesia", "🇮🇩", "id-ID", isPopular = true),
        Language("nl", "Dutch", "Nederlands", "🇳🇱", "nl-NL", isPopular = false),
        Language("pl", "Polish", "Polski", "🇵🇱", "pl-PL", isPopular = false),
        Language("sv", "Swedish", "Svenska", "🇸🇪", "sv-SE", isPopular = false),
        Language("el", "Greek", "Ελληνικά", "🇬🇷", "el-GR", isPopular = false),
        Language("he", "Hebrew", "עברית", "🇮🇱", "he-IL", isPopular = false),
        Language("tl", "Tagalog (Filipino)", "Tagalog", "🇵🇭", "fil-PH", isPopular = false),
        Language("uk", "Ukrainian", "Українська", "🇺🇦", "uk-UA", isPopular = false),
        Language("cs", "Czech", "Čeština", "🇨🇿", "cs-CZ", isPopular = false),
        Language("da", "Danish", "Dansk", "🇩🇰", "da-DK", isPopular = false),
        Language("fi", "Finnish", "Suomi", "🇫🇮", "fi-FI", isPopular = false),
        Language("hu", "Hungarian", "Magyar", "🇭🇺", "hu-HU", isPopular = false),
        Language("no", "Norwegian", "Norsk", "🇳🇴", "no-NO", isPopular = false),
        Language("ro", "Romanian", "Română", "🇷🇴", "ro-RO", isPopular = false),
        Language("sw", "Swahili", "Kiswahili", "🇰🇪", "sw-KE", isPopular = false),
        Language("ta", "Tamil", "தமிழ்", "🇮🇳", "ta-IN", isPopular = false),
        Language("te", "Telugu", "తెలుగు", "🇮🇳", "te-IN", isPopular = false),
        Language("ur", "Urdu", "اردو", "🇵🇰", "ur-PK", isPopular = false),
        Language("fa", "Persian (Farsi)", "فارسی", "🇮🇷", "fa-IR", isPopular = false),
        Language("mr", "Marathi", "मराठी", "🇮🇳", "mr-IN", isPopular = false),
        Language("pa", "Punjabi", "ਪੰਜਾਬੀ", "🇮🇳", "pa-IN", isPopular = false),
        Language("gu", "Gujarati", "ગુજરાતી", "🇮🇳", "gu-IN", isPopular = false),
        Language("ml", "Malayalam", "മലയാളം", "🇮🇳", "ml-IN", isPopular = false),
        Language("kn", "Kannada", "ಕನ್ನಡ", "🇮🇳", "kn-IN", isPopular = false),
        Language("my", "Burmese", "မြန်မာဘာသာ", "🇲🇲", "my-MM", isPopular = false),
        Language("ms", "Malay", "Bahasa Melayu", "🇲🇾", "ms-MY", isPopular = false),
        Language("ne", "Nepali", "नेपाली", "🇳🇵", "ne-NP", isPopular = false),
        Language("si", "Sinhala", "සිංහල", "🇱🇰", "si-LK", isPopular = false),
        Language("km", "Khmer", "ខ្មែរ", "🇰🇭", "km-KH", isPopular = false),
        Language("lo", "Lao", "ລາວ", "🇱🇦", "lo-LA", isPopular = false),
        Language("am", "Amharic", "አማርኛ", "🇪🇹", "am-ET", isPopular = false),
        Language("so", "Somali", "Soomaali", "🇸🇴", "so-SO", isPopular = false),
        Language("yo", "Yoruba", "Èdè Yorùbá", "🇳🇬", "yo-NG", isPopular = false),
        Language("zu", "Zulu", "isiZulu", "🇿🇦", "zu-ZA", isPopular = false),
        Language("af", "Afrikaans", "Afrikaans", "🇿🇦", "af-ZA", isPopular = false),
        Language("bg", "Bulgarian", "Български", "🇧🇬", "bg-BG", isPopular = false),
        Language("hr", "Croatian", "Hrvatski", "🇭🇷", "hr-HR", isPopular = false),
        Language("sr", "Serbian", "Српски", "🇷🇸", "sr-RS", isPopular = false),
        Language("sk", "Slovak", "Slovenčina", "🇸🇰", "sk-SK", isPopular = false),
        Language("sl", "Slovenian", "Slovenščina", "🇸🇮", "sl-SI", isPopular = false),
        Language("lt", "Lithuanian", "Lietuvių", "🇱🇹", "lt-LT", isPopular = false),
        Language("lv", "Latvian", "Latviešu", "🇱🇻", "lv-LV", isPopular = false),
        Language("et", "Estonian", "Eesti", "🇪🇪", "et-EE", isPopular = false),
        Language("is", "Icelandic", "Íslenska", "🇮🇸", "is-IS", isPopular = false)
    )

    fun findByCode(code: String): Language {
        if (code == "auto") return AUTO_DETECT
        return ALL.find { it.code.equals(code, ignoreCase = true) }
            ?: ALL.first { it.code == "en" }
    }
}
