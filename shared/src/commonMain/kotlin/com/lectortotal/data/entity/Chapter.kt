package com.lectortotal.data.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId"), Index("chapterIndex")]
)
@Serializable
data class Chapter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Long,
    val chapterIndex: Int,
    val title: String,
    val content: String,                   // Original content
    val translatedContent: String? = null, // Cached translation
    val sourceUrl: String? = null,
    val wordCount: Int = 0,
    val isDownloaded: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
