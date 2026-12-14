package com.lectortotal.util

import com.lectortotal.data.entity.Book
import com.lectortotal.data.entity.Chapter

/**
 * Result of loading a document into chapters.
 * For PDF/EPUB we keep a reference to the original file and create
 * lightweight chapter metadata (KitePDF handles rendering).
 * For TXT/DOCX we extract plain text into Chapter entities.
 */
data class LoadedDocument(
    val book: Book,
    val chapters: List<Chapter>
)

expect class DocumentLoader {
    /**
     * Loads a local file (PDF, EPUB, TXT, DOCX) and returns a Book + Chapters.
     * The actual file is expected to be already copied into app storage.
     */
    suspend fun loadFromPath(
        path: String,
        fileName: String,
        mimeType: String?
    ): Result<LoadedDocument>
}
