package com.lectortotal.data.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "translation_cache",
    indices = [Index(value = ["sourceHash", "sourceLang", "targetLang"], unique = true)]
)
@Serializable
data class TranslationCache(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceHash: String,                // Hash of original text for cache lookup
    val sourceLang: String,
    val targetLang: String,
    val originalText: String,
    val translatedText: String,
    val createdAt: Long = System.currentTimeMillis()
)
