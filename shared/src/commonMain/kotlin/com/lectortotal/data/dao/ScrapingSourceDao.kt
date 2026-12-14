package com.lectortotal.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.lectortotal.data.entity.ScrapingSource
import kotlinx.coroutines.flow.Flow

@Dao
interface ScrapingSourceDao {
    @Query("SELECT * FROM scraping_sources WHERE isEnabled = 1 ORDER BY name ASC")
    fun getEnabledSources(): Flow<List<ScrapingSource>>

    @Query("SELECT * FROM scraping_sources ORDER BY name ASC")
    fun getAllSources(): Flow<List<ScrapingSource>>

    @Query("SELECT * FROM scraping_sources WHERE id = :id")
    suspend fun getById(id: Long): ScrapingSource?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(source: ScrapingSource): Long

    @Update
    suspend fun update(source: ScrapingSource)

    @Delete
    suspend fun delete(source: ScrapingSource)
}
