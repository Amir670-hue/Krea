package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translation_history")
data class TranslationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sourceText: String,
    val translatedText: String,
    val sourceLangCode: String,
    val targetLangCode: String,
    val pronunciation: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val category: String = "General"
)

@Entity(tableName = "conversation_sessions")
data class ConversationSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val sessionId: Long = 0L,
    val title: String,
    val speakerALangCode: String,
    val speakerBLangCode: String,
    val createdAt: Long = System.currentTimeMillis(),
    val messageCount: Int = 0
)

@Entity(tableName = "conversation_messages")
data class ConversationMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val messageId: Long = 0L,
    val sessionId: Long,
    val speaker: String, // "Speaker A" or "Speaker B"
    val originalText: String,
    val translatedText: String,
    val fromLangCode: String,
    val toLangCode: String,
    val timestamp: Long = System.currentTimeMillis(),
    val voiceGender: String = "MALE"
)
