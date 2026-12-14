package com.lectortotal.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "books")
@Serializable
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String? = null,
    val filePath: String? = null,          // Local path for imported files
    val sourceUrl: String? = null,         // For scraped novels
    val sourceId: Long? = null,            // FK to ScrapingSource
    val coverPath: String? = null,
    val format: String,                    // PDF, EPUB, TXT, DOCX, NOVEL
    val language: String = "unknown",
    val totalChapters: Int = 0,
    val currentChapter: Int = 0,
    val lastReadPosition: Int = 0,         // Page or character offset
    val isTranslated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
