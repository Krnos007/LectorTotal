package com.lectortotal.util

import android.content.Context
import com.lectortotal.data.entity.Book
import com.lectortotal.data.entity.Chapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipFile

actual class DocumentLoader(private val context: Context) {

    actual suspend fun loadFromPath(
        path: String,
        fileName: String,
        mimeType: String?
    ): Result<LoadedDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(path)
            require(file.exists()) { "Archivo no encontrado: $path" }

            val lower = fileName.lowercase()
            when {
                lower.endsWith(".txt") || mimeType == "text/plain" -> loadTxt(file, fileName)
                lower.endsWith(".docx") || mimeType?.contains("wordprocessingml") == true -> loadDocx(file, fileName)
                lower.endsWith(".pdf") || mimeType == "application/pdf" -> loadPdfOrEpub(file, fileName, "PDF")
                lower.endsWith(".epub") || mimeType == "application/epub+zip" -> loadPdfOrEpub(file, fileName, "EPUB")
                else -> error("Formato no soportado: $fileName")
            }
        }
    }

    private fun loadTxt(file: File, fileName: String): LoadedDocument {
        val text = file.readText(Charsets.UTF_8)
        val chapters = splitIntoChapters(text, fileName)
        val book = Book(
            title = fileName.removeSuffix(".txt"),
            filePath = file.absolutePath,
            format = "TXT",
            totalChapters = chapters.size
        )
        return LoadedDocument(book, chapters)
    }

    /**
     * Very simple DOCX → text extraction.
     * DOCX is a ZIP with word/document.xml. We extract plain text nodes.
     * For production you might want Apache POI, but this keeps the APK small and offline.
     */
    private fun loadDocx(file: File, fileName: String): LoadedDocument {
        val text = buildString {
            ZipFile(file).use { zip ->
                val entry = zip.getEntry("word/document.xml")
                    ?: error("DOCX inválido: no se encontró word/document.xml")
                zip.getInputStream(entry).bufferedReader().use { reader ->
                    val xml = reader.readText()
                    // Crude extraction of text between <w:t> tags
                    val regex = Regex("""<w:t[^>]*>(.*?)</w:t>""", RegexOption.DOT_MATCHES_ALL)
                    regex.findAll(xml).forEach { match ->
                        append(match.groupValues[1])
                        append(' ')
                    }
                }
            }
        }.trim()

        val chapters = splitIntoChapters(text, fileName)
        val book = Book(
            title = fileName.removeSuffix(".docx"),
            filePath = file.absolutePath,
            format = "DOCX",
            totalChapters = chapters.size
        )
        return LoadedDocument(book, chapters)
    }

    /**
     * For PDF/EPUB we store the file path and create a single "chapter"
     * representing the whole document. KitePDF will render pages directly.
     */
    private fun loadPdfOrEpub(file: File, fileName: String, format: String): LoadedDocument {
        val book = Book(
            title = fileName.substringBeforeLast('.'),
            filePath = file.absolutePath,
            format = format,
            totalChapters = 1
        )
        val chapter = Chapter(
            bookId = 0, // will be set after insert
            chapterIndex = 0,
            title = book.title,
            content = "", // content lives in the binary file
            wordCount = 0
        )
        return LoadedDocument(book, listOf(chapter))
    }

    private fun splitIntoChapters(text: String, fallbackTitle: String): List<Chapter> {
        // Simple heuristic: split on "Capítulo X" / "Chapter X" / double newlines
        val chapterRegex = Regex(
            """(?i)(?:^|\n\s*)((?:capítulo|chapter|cap\.?)\s+\d+[^\n]*)""",
            RegexOption.MULTILINE
        )
        val matches = chapterRegex.findAll(text).toList()

        if (matches.size < 2) {
            // Treat whole text as one chapter
            return listOf(
                Chapter(
                    bookId = 0,
                    chapterIndex = 0,
                    title = fallbackTitle,
                    content = text,
                    wordCount = text.split(Regex("\\s+")).size
                )
            )
        }

        val chapters = mutableListOf<Chapter>()
        matches.forEachIndexed { i, match ->
            val start = match.range.first
            val end = matches.getOrNull(i + 1)?.range?.first ?: text.length
            val body = text.substring(start, end).trim()
            val title = match.groupValues[1].trim()
            chapters += Chapter(
                bookId = 0,
                chapterIndex = i,
                title = title,
                content = body,
                wordCount = body.split(Regex("\\s+")).size
            )
        }
        return chapters
    }
}
