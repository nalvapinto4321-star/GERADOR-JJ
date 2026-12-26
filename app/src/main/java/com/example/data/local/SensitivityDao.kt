package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SensitivityDao {
    @Query("SELECT * FROM saved_sensitivities ORDER BY isFavorite DESC, createdAt DESC")
    fun observeAll(): Flow<List<SensitivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SensitivityEntity): Long

    @Query("UPDATE saved_sensitivities SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM saved_sensitivities WHERE id = :id")
    suspend fun deleteById(id: Long)
}
