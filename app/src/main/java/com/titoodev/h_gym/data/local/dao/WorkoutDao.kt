package com.titoodev.h_gym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.titoodev.h_gym.data.local.entities.RoutineEntity
import com.titoodev.h_gym.data.local.entities.RoutineItemEntity
import com.titoodev.h_gym.data.local.entities.RoutineWithItems
import com.titoodev.h_gym.data.local.entities.WorkoutEntity
import com.titoodev.h_gym.data.local.entities.WorkoutSetEntity
import com.titoodev.h_gym.data.local.entities.WorkoutWithSets
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts WHERE uid = :uid AND deletedAt IS NULL ORDER BY date DESC")
    fun getAllWorkoutsByUid(uid: String): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts ORDER BY date DESC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE uid = :uid AND deletedAt IS NULL ORDER BY date DESC")
    fun getAllWorkoutsWithSetsByUid(uid: String): Flow<List<WorkoutWithSets>>

    @Transaction
    @Query("SELECT * FROM workouts ORDER BY date DESC")
    fun getAllWorkoutsWithSets(): Flow<List<WorkoutWithSets>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE uid = :uid AND deletedAt IS NULL AND date BETWEEN :startTimestamp AND :endTimestamp ORDER BY date DESC")
    fun getWorkoutsForDateRangeByUid(uid: String, startTimestamp: Long, endTimestamp: Long): Flow<List<WorkoutWithSets>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE date BETWEEN :startTimestamp AND :endTimestamp ORDER BY date DESC")
    fun getWorkoutsForDateRange(startTimestamp: Long, endTimestamp: Long): Flow<List<WorkoutWithSets>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSet(set: WorkoutSetEntity)

    @Transaction
    suspend fun insertWorkoutSessionWithSets(workout: WorkoutEntity, sets: List<WorkoutSetEntity>): Long {
        val workoutId = insertWorkout(workout)
        sets.forEach { setItem ->
            insertWorkoutSet(setItem.copy(workoutId = workoutId))
        }
        return workoutId
    }

    @Query("SELECT * FROM workout_sets WHERE workoutId = :workoutId")
    fun getSetsForWorkout(workoutId: Long): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM routines WHERE uid = :uid AND deletedAt IS NULL ORDER BY name ASC")
    fun getAllRoutinesByUid(uid: String): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY name ASC")
    fun getAllRoutines(): Flow<List<RoutineEntity>>

    @Transaction
    @Query("SELECT * FROM routines WHERE uid = :uid AND deletedAt IS NULL ORDER BY name ASC")
    fun getAllRoutinesWithItemsByUid(uid: String): Flow<List<RoutineWithItems>>

    @Transaction
    @Query("SELECT * FROM routines ORDER BY name ASC")
    fun getAllRoutinesWithItems(): Flow<List<RoutineWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineItem(item: RoutineItemEntity)

    @Transaction
    suspend fun insertFullRoutineWithItems(routine: RoutineEntity, items: List<RoutineItemEntity>): Long {
        val routineId = insertRoutine(routine)
        items.forEach { item ->
            insertRoutineItem(item.copy(routineId = routineId))
        }
        return routineId
    }

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: Long)

    @Query("DELETE FROM routine_items WHERE routineId = :routineId")
    suspend fun deleteRoutineItems(routineId: Long)

    @Query("SELECT * FROM workouts WHERE status = 'INCOMPLETE' ORDER BY date DESC LIMIT 1")
    suspend fun getIncompleteWorkout(): WorkoutEntity?
}
