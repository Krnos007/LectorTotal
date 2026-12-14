package com.lectortotal.data.repository

import com.lectortotal.data.dao.BookDao
import com.lectortotal.data.dao.ChapterDao
import com.lectortotal.data.entity.Book
import com.lectortotal.data.entity.Chapter
import kotlinx.coroutines.flow.Flow

class BookRepository(
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao
) {
    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()

    fun observeBook(id: Long): Flow<Book?> = bookDao.observeBook(id)

    suspend fun getBook(id: Long): Book? = bookDao.getBookById(id)

    suspend fun insertBook(book: Book): Long = bookDao.insert(book)

    suspend fun updateBook(book: Book) = bookDao.update(book)

    suspend fun deleteBook(id: Long) {
        chapterDao.deleteForBook(id)
        bookDao.deleteById(id)
    }

    suspend fun updateProgress(bookId: Long, chapter: Int, position: Int) {
        bookDao.updateProgress(bookId, chapter, position)
    }

    fun getChapters(bookId: Long): Flow<List<Chapter>> = chapterDao.getChaptersForBook(bookId)

    suspend fun getChaptersOnce(bookId: Long): List<Chapter> = chapterDao.getChaptersForBookOnce(bookId)

    suspend fun getChapter(id: Long): Chapter? = chapterDao.getChapterById(id)

    suspend fun getChapterByIndex(bookId: Long, index: Int): Chapter? =
        chapterDao.getChapterByIndex(bookId, index)

    suspend fun insertChapter(chapter: Chapter): Long = chapterDao.insert(chapter)

    suspend fun insertChapters(chapters: List<Chapter>) = chapterDao.insertAll(chapters)

    suspend fun updateChapterTranslation(chapterId: Long, translated: String) {
        chapterDao.updateTranslation(chapterId, translated)
    }
}
