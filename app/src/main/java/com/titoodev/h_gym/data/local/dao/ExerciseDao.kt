package com.titoodev.h_gym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.titoodev.h_gym.data.local.entities.ExerciseEntity
import com.titoodev.h_gym.data.local.entities.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE deletedAt IS NULL AND (uid IS NULL OR uid = :uid) ORDER BY muscleGroup ASC, name ASC")
    fun getAllExercisesByUid(uid: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE deletedAt IS NULL ORDER BY muscleGroup ASC, name ASC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE muscleGroup = :muscleGroup AND deletedAt IS NULL ORDER BY name ASC")
    fun getExercisesByMuscleGroup(muscleGroup: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :exerciseId LIMIT 1")
    suspend fun getExerciseById(exerciseId: Long): ExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(exercises: List<ExerciseEntity>)

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY id DESC")
    fun getSetsHistoryForExercise(exerciseId: Long): Flow<List<WorkoutSetEntity>>

    @Query("UPDATE exercises SET deletedAt = :timestamp, syncState = 'PENDING_DELETE' WHERE id = :exerciseId")
    suspend fun archiveExercise(exerciseId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM exercises WHERE id = :exerciseId")
    suspend fun deleteExercise(exerciseId: Long)

    @Query("SELECT COUNT(*) FROM routine_items WHERE exerciseId = :exerciseId")
    suspend fun getRoutinesCountForExercise(exerciseId: Long): Int
}
