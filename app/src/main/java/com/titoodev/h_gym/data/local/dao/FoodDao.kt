package com.titoodev.h_gym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.titoodev.h_gym.data.local.entities.FoodLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_logs WHERE uid = :uid AND deletedAt IS NULL ORDER BY timestamp DESC")
    fun getAllFoodLogsByUid(uid: String): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE deletedAt IS NULL ORDER BY timestamp DESC")
    fun getAllFoodLogs(): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE uid = :uid AND deletedAt IS NULL AND timestamp BETWEEN :startTimestamp AND :endTimestamp ORDER BY timestamp DESC")
    fun getFoodLogsForDateRangeByUid(uid: String, startTimestamp: Long, endTimestamp: Long): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE deletedAt IS NULL AND timestamp BETWEEN :startTimestamp AND :endTimestamp ORDER BY timestamp DESC")
    fun getFoodLogsForDateRange(startTimestamp: Long, endTimestamp: Long): Flow<List<FoodLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(foodLog: FoodLogEntity)

    @Query("UPDATE food_logs SET deletedAt = :timestamp WHERE id = :id")
    suspend fun deleteFoodLog(id: Long, timestamp: Long = System.currentTimeMillis())
}
