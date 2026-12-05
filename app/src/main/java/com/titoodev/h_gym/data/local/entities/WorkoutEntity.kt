package com.titoodev.h_gym.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String = "local_guest",
    val title: String,
    val date: Long,
    val durationSeconds: Long,
    val notes: String? = null,
    val routineId: Long? = null,
    val status: String = "COMPLETED",
    val actualExerciseOrderJson: String? = null,
    val syncId: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val version: Long = 1L,
    val deletedAt: Long? = null,
    val syncState: String = "SYNCED"
)
