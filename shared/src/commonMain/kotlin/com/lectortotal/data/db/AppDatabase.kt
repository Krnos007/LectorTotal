package com.lectortotal.data.db

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.lectortotal.data.dao.BookDao
import com.lectortotal.data.dao.ChapterDao
import com.lectortotal.data.dao.ScrapingSourceDao
import com.lectortotal.data.dao.TranslationCacheDao
import com.lectortotal.data.entity.Book
import com.lectortotal.data.entity.Chapter
import com.lectortotal.data.entity.ScrapingSource
import com.lectortotal.data.entity.TranslationCache

@Database(
    entities = [
        Book::class,
        Chapter::class,
        ScrapingSource::class,
        TranslationCache::class
    ],
    version = 1,
    exportSchema = true
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao
    abstract fun scrapingSourceDao(): ScrapingSourceDao
    abstract fun translationCacheDao(): TranslationCacheDao
}

// Room generates the actual constructor
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
