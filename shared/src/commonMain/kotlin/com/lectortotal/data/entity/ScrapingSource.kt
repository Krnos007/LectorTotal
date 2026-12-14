package com.lectortotal.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "scraping_sources")
@Serializable
data class ScrapingSource(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val baseUrl: String,
    val titleSelector: String,             // CSS selector for chapter title
    val contentSelector: String,           // CSS selector for chapter body
    val nextChapterSelector: String,       // CSS selector for next link
    val chapterListSelector: String? = null,
    val novelTitleSelector: String? = null,
    val isEnabled: Boolean = true,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
