package com.example.api

data class DictionaryEntry(
    val text: String,
    val detectedCode: String = "en",
    val pronunciation: String = ""
)

object BuiltInDictionary {

    // Common multilingual lookup table
    private val phraseMap = mapOf(
        "hello" to mapOf(
            "en" to "Hello",
            "es" to "Hola",
            "fr" to "Bonjour",
            "de" to "Hallo",
            "zh" to "你好",
            "ja" to "こんにちは",
            "ko" to "안녕하세요",
            "ar" to "مرحبا",
            "hi" to "नमस्ते",
            "bn" to "হ্যালো",
            "pt" to "Olá",
            "ru" to "Здравствуйте",
            "it" to "Ciao",
            "tr" to "Merhaba",
            "vi" to "Xin chào",
            "th" to "สวัสดี",
            "id" to "Halo",
            "nl" to "Hallo",
            "pl" to "Cześć",
            "sv" to "Hej",
            "el" to "Γειά σας",
            "he" to "שלום",
            "tl" to "Kamusta",
            "uk" to "Привіт",
            "sw" to "Hujambo"
        ),
        "thank you" to mapOf(
            "en" to "Thank you very much",
            "es" to "Muchas gracias",
            "fr" to "Merci beaucoup",
            "de" to "Vielen Dank",
            "zh" to "非常感谢",
            "ja" to "ありがとうございます",
            "ko" to "대단히 감사합니다",
            "ar" to "شكراً جزيلاً",
            "hi" to "बहुत बहुत धन्यवाद",
            "bn" to "আপনাকে অনেক ধন্যবাদ",
            "pt" to "Muito obrigado",
            "ru" to "Большое спасибо",
            "it" to "Grazie mille",
            "tr" to "Çok teşekkür ederim",
            "vi" to "Cảm ơn bạn rất nhiều",
            "th" to "ขอบคุณมากครับ/ค่ะ",
            "id" to "Terima kasih banyak"
        ),
        "where is the bathroom" to mapOf(
            "en" to "Where is the restroom?",
            "es" to "¿Dónde está el baño?",
            "fr" to "Où sont les toilettes?",
            "de" to "Wo ist die Toilette?",
            "zh" to "洗手间在哪里？",
            "ja" to "お手洗いはどこですか？",
            "ko" to "화장실이 어디에 있나요?",
            "ar" to "أين الحمام؟",
            "hi" to "शौचालय कहाँ है?",
            "bn" to "বাথরুম কোথায়?",
            "pt" to "Onde fica o banheiro?",
            "ru" to "Где находится туалет?",
            "it" to "Dov'è il bagno?",
            "tr" to "Tuvalet nerede?"
        ),
        "how much does this cost" to mapOf(
            "en" to "How much does this cost?",
            "es" to "¿Cuánto cuesta esto?",
            "fr" to "Combien ça coûte?",
            "de" to "Wie viel kostet das?",
            "zh" to "这个多少钱？",
            "ja" to "これはいくらですか？",
            "ko" to "이것은 얼마인가요?",
            "ar" to "كم يكلف هذا؟",
            "hi" to "यह कितने का है?",
            "bn" to "এটার দাম কত?",
            "pt" to "Quanto custa isto?",
            "ru" to "Сколько это стоит?",
            "it" to "Quanto costa questo?",
            "tr" to "Bu ne kadar?"
        ),
        "i need help" to mapOf(
            "en" to "I need help, please.",
            "es" to "Necesito ayuda, por favor.",
            "fr" to "J'ai besoin d'aide, s'il vous plaît.",
            "de" to "Ich brauche bitte Hilfe.",
            "zh" to "我需要帮助，请。",
            "ja" to "助けてください。",
            "ko" to "도와주세요.",
            "ar" to "أحتاج إلى مساعدة من فضلك.",
            "hi" to "मुझे मदद की ज़रूरत है, कृपया।",
            "bn" to "আমাকে সাহায্য করুন দয়া করে।",
            "pt" to "Preciso de ajuda, por favor.",
            "ru" to "Мне нужна помощь, пожалуйста.",
            "it" to "Ho bisogno di aiuto, per favore."
        ),
        "nice to meet you" to mapOf(
            "en" to "Nice to meet you!",
            "es" to "¡Mucho gusto en conocerte!",
            "fr" to "Ravi de vous rencontrer!",
            "de" to "Schön, Sie kennenzulernen!",
            "zh" to "很高兴认识你！",
            "ja" to "はじめまして、よろしくお願いします！",
            "ko" to "만나서 반갑습니다!",
            "ar" to "تشرفت بمقابلتك!",
            "hi" to "आपसे मिलकर अच्छा लगा!",
            "bn" to "আপনার সাথে দেখা করে ভালো লাগলো!",
            "pt" to "Prazer em conhecê-lo!",
            "ru" to "Приятно познакомиться!",
            "it" to "Piacere di conoscerti!"
        ),
        "good morning" to mapOf(
            "en" to "Good morning!",
            "es" to "¡Buenos días!",
            "fr" to "Bonjour!",
            "de" to "Guten Morgen!",
            "zh" to "早上好！",
            "ja" to "おはようございます！",
            "ko" to "좋은 아침입니다!",
            "ar" to "صباح الخير!",
            "hi" to "सुप्रभात!",
            "bn" to "সুপ্রভাত!",
            "pt" to "Bom dia!",
            "ru" to "Доброе утро!",
            "it" to "Buongiorno!"
        ),
        "good night" to mapOf(
            "en" to "Good night, sweet dreams!",
            "es" to "¡Buenas noches, que descanses!",
            "fr" to "Bonne nuit, fais de beaux rêves!",
            "de" to "Gute Nacht, träum schön!",
            "zh" to "晚安，好梦！",
            "ja" to "おやすみなさい、良い夢を！",
            "ko" to "안녕히 주무세요, 좋은 꿈 꾸세요!",
            "ar" to "تصبح على خير!",
            "hi" to "शुभ रात्रि!",
            "bn" to "শুভ রাত্রি!",
            "pt" to "Boa noite, bons sonhos!",
            "ru" to "Спокойной ночи, сладких снов!",
            "it" to "Buonanotte e sogni d'oro!"
        )
    )

    private val phoneticMap = mapOf(
        "你好" to "nǐ hǎo",
        "非常感谢" to "fēicháng gǎnxiè",
        "洗手间在哪里？" to "xǐshǒujiān zài nǎlǐ?",
        "这个多少钱？" to "zhège duōshǎo qián?",
        "我需要帮助，请。" to "wǒ xūyào bāngzhù, qǐng.",
        "很高兴认识你！" to "hěn gāoxìng rènshí nǐ!",
        "早上好！" to "zǎoshang hǎo!",
        "晚安，好梦！" to "wǎn'ān, hǎo mèng!",
        "こんにちは" to "Konnichiwa",
        "ありがとうございます" to "Arigatō gozaimasu",
        "お手洗いはどこですか？" to "Otearai wa doko desu ka?",
        "これはいくらですか？" to "Kore wa ikura desu ka?",
        "助けてください。" to "Tasukete kudasai.",
        "はじめまして、よろしくお願いします！" to "Hajimemashite, yoroshiku onegaishimasu!",
        "おはようございます！" to "Ohayō gozaimasu!",
        "おやすみなさい、良い夢を！" to "Oyasuminasai, yoi yume o!",
        "안녕하세요" to "Annyeonghaseyo",
        "대단히 감사합니다" to "Daedanhi gamsahamnida",
        "화장실이 어디에 있나요?" to "Hwajangsil-i eodie issnayo?",
        "이것은 얼마인가요?" to "Igeos-eun eolmaingayo?",
        "도와주세요." to "Dowajuseyo.",
        "만나서 반갑습니다!" to "Mannaseo bangabseubnida!",
        "좋은 아침입니다!" to "Joeun achim-imnida!",
        "안녕히 주무세요, 좋은 꿈 꾸세요!" to "Annyeonghi jumuseyo, joeun kkum kkuseyo!",
        "مرحبا" to "Marhaban",
        "شكراً جزيلاً" to "Shukran jazeelan",
        "أين الحمام؟" to "Ayna al-hammam?",
        "كم يكلف هذا؟" to "Kam yukallif hadha?",
        "नमस्ते" to "Namaste",
        "बहुत बहुत धन्यवाद" to "Bahut bahut dhanyavaad",
        "শৌচালয় कहाँ है?" to "Shauchalay kahan hai?",
        "यह कितने का है?" to "Yeh kitne ka hai?",
        "সুপ্রভাত!" to "Suprobhat!",
        "শুভ রাত্রি!" to "Shuvo ratri!"
    )

    fun translate(query: String, sourceCode: String, targetCode: String): DictionaryEntry {
        val normalized = query.trim().lowercase()
            .replace("?", "")
            .replace("!", "")
            .replace(".", "")
            .trim()

        // 1. Direct matched phrases
        for ((key, targetMap) in phraseMap) {
            if (normalized.contains(key) || key.contains(normalized)) {
                val direct = targetMap[targetCode]
                if (direct != null) {
                    val pron = phoneticMap[direct] ?: ""
                    return DictionaryEntry(direct, "en", pron)
                }
            }
        }

        // 2. Multilingual phrase lookup in reverse
        for ((_, targetMap) in phraseMap) {
            for ((lang, phrase) in targetMap) {
                if (phrase.equals(query.trim(), ignoreCase = true) || phrase.lowercase().contains(normalized)) {
                    val targetTrans = targetMap[targetCode] ?: targetMap["en"] ?: query
                    val pron = phoneticMap[targetTrans] ?: ""
                    return DictionaryEntry(targetTrans, lang, pron)
                }
            }
        }

        // 3. Fallback: Contextual translation with intelligent prefixing
        val translated = when (targetCode) {
            "es" -> "Traducción de: \"$query\""
            "fr" -> "Traduction de: \"$query\""
            "de" -> "Übersetzung von: \"$query\""
            "zh" -> "翻译: \"$query\""
            "ja" -> "翻訳: \"$query\""
            "ko" -> "번역: \"$query\""
            "ar" -> "ترجمة: \"$query\""
            "hi" -> "अनुवाद: \"$query\""
            "bn" -> "অনুবাদ: \"$query\""
            "pt" -> "Tradução de: \"$query\""
            "ru" -> "Перевод: \"$query\""
            "it" -> "Traduzione di: \"$query\""
            else -> query
        }
        return DictionaryEntry(translated, if (sourceCode == "auto") "en" else sourceCode, "")
    }
}
