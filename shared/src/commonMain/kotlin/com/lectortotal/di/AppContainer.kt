package com.lectortotal.di

import com.lectortotal.data.db.AppDatabase
import com.lectortotal.data.repository.BookRepository
import com.lectortotal.data.repository.SourceRepository
import com.lectortotal.util.WebScraper

/**
 * Contenedor simple de dependencias.
 * En Android se crea en MainActivity con la base de datos real.
 */
class AppContainer(val database: AppDatabase) {
    val bookRepository = BookRepository(
        bookDao = database.bookDao(),
        chapterDao = database.chapterDao()
    )
    val sourceRepository = SourceRepository(
        sourceDao = database.scrapingSourceDao()
    )
    val webScraper = WebScraper()
    val translationCacheDao get() = database.translationCacheDao()
}

/** Holder global para acceso desde Compose sin Hilt */
object AppGlobals {
    var container: AppContainer? = null
}
