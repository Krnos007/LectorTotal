package com.lectortotal.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.lectortotal.data.entity.TranslationCache

@Dao
interface TranslationCacheDao {
    @Query("SELECT * FROM translation_cache WHERE sourceHash = :hash AND sourceLang = :sourceLang AND targetLang = :targetLang LIMIT 1")
    suspend fun find(hash: String, sourceLang: String, targetLang: String): TranslationCache?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: TranslationCache): Long

    @Query("DELETE FROM translation_cache WHERE createdAt < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("SELECT COUNT(*) FROM translation_cache")
    suspend fun count(): Int
}
