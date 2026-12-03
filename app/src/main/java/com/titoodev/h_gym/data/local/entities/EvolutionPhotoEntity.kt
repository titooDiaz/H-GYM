package com.titoodev.h_gym.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evolution_photos")
data class EvolutionPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,
    val localPhotoPath: String,
    val notes: String? = null,
    val weightAtDate: Float? = null,
    val timestamp: Long = System.currentTimeMillis()
)
