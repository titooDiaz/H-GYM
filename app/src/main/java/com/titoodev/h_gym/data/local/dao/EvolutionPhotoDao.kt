package com.titoodev.h_gym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.titoodev.h_gym.data.local.entities.EvolutionPhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvolutionPhotoDao {
    @Query("SELECT * FROM evolution_photos ORDER BY timestamp DESC")
    fun getAllEvolutionPhotos(): Flow<List<EvolutionPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvolutionPhoto(photo: EvolutionPhotoEntity): Long

    @Query("DELETE FROM evolution_photos WHERE id = :id")
    suspend fun deleteEvolutionPhoto(id: Long)
}
