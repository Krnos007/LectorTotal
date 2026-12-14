package com.lectortotal.data.repository

import com.lectortotal.data.dao.ScrapingSourceDao
import com.lectortotal.data.entity.ScrapingSource
import kotlinx.coroutines.flow.Flow

class SourceRepository(
    private val sourceDao: ScrapingSourceDao
) {
    fun getEnabledSources(): Flow<List<ScrapingSource>> = sourceDao.getEnabledSources()

    fun getAllSources(): Flow<List<ScrapingSource>> = sourceDao.getAllSources()

    suspend fun getSource(id: Long): ScrapingSource? = sourceDao.getById(id)

    suspend fun insertSource(source: ScrapingSource): Long = sourceDao.insert(source)

    suspend fun updateSource(source: ScrapingSource) = sourceDao.update(source)

    suspend fun deleteSource(source: ScrapingSource) = sourceDao.delete(source)
}
