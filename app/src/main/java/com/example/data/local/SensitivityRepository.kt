package com.example.data.local

import com.example.data.model.GeneratedSensitivity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SensitivityRepository(private val dao: SensitivityDao) {
    val allSensitivities: Flow<List<GeneratedSensitivity>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun save(item: GeneratedSensitivity): Long {
        return dao.insert(item.toEntity())
    }

    suspend fun toggleFavorite(id: Long, currentFavorite: Boolean) {
        dao.updateFavorite(id, !currentFavorite)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
