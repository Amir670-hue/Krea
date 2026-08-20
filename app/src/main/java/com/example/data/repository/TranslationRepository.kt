package com.example.data.repository

import com.example.data.local.ConversationMessageEntity
import com.example.data.local.ConversationSessionEntity
import com.example.data.local.TranslationDao
import com.example.data.local.TranslationEntity
import kotlinx.coroutines.flow.Flow

class TranslationRepository(private val dao: TranslationDao) {
    val history: Flow<List<TranslationEntity>> = dao.getAllHistory()
    val favorites: Flow<List<TranslationEntity>> = dao.getFavorites()
    val sessions: Flow<List<ConversationSessionEntity>> = dao.getAllSessions()

    fun searchHistory(query: String): Flow<List<TranslationEntity>> = dao.searchHistory(query)

    suspend fun saveTranslation(
        sourceText: String,
        translatedText: String,
        sourceLangCode: String,
        targetLangCode: String,
        pronunciation: String = "",
        category: String = "General"
    ): Long {
        val entity = TranslationEntity(
            sourceText = sourceText.trim(),
            translatedText = translatedText.trim(),
            sourceLangCode = sourceLangCode,
            targetLangCode = targetLangCode,
            pronunciation = pronunciation,
            timestamp = System.currentTimeMillis(),
            isFavorite = false,
            category = category
        )
        return dao.insertTranslation(entity)
    }

    suspend fun toggleFavorite(id: Long, currentStatus: Boolean) {
        dao.setFavorite(id, !currentStatus)
    }

    suspend fun updateTranslation(item: TranslationEntity) {
        dao.updateTranslation(item)
    }

    suspend fun deleteTranslation(id: Long) {
        dao.deleteTranslation(id)
    }

    suspend fun clearHistory() {
        dao.clearAllHistory()
    }

    // Sessions & Messages
    fun getMessagesForSession(sessionId: Long): Flow<List<ConversationMessageEntity>> {
        return dao.getMessagesForSession(sessionId)
    }

    suspend fun createSession(
        title: String,
        speakerALangCode: String,
        speakerBLangCode: String
    ): Long {
        val session = ConversationSessionEntity(
            title = title,
            speakerALangCode = speakerALangCode,
            speakerBLangCode = speakerBLangCode,
            createdAt = System.currentTimeMillis(),
            messageCount = 0
        )
        return dao.insertSession(session)
    }

    suspend fun addMessage(
        sessionId: Long,
        speaker: String,
        originalText: String,
        translatedText: String,
        fromLangCode: String,
        toLangCode: String,
        voiceGender: String = "MALE"
    ): Long {
        val message = ConversationMessageEntity(
            sessionId = sessionId,
            speaker = speaker,
            originalText = originalText,
            translatedText = translatedText,
            fromLangCode = fromLangCode,
            toLangCode = toLangCode,
            timestamp = System.currentTimeMillis(),
            voiceGender = voiceGender
        )
        return dao.insertMessage(message)
    }

    suspend fun deleteSession(sessionId: Long) {
        dao.deleteMessagesForSession(sessionId)
        dao.deleteSession(sessionId)
    }

    suspend fun deleteMessage(messageId: Long) {
        dao.deleteMessage(messageId)
    }

    suspend fun editMessage(messageId: Long, original: String, translated: String) {
        dao.editMessage(messageId, original, translated)
    }
}
