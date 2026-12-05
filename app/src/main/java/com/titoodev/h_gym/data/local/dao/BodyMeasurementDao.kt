package com.titoodev.h_gym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.titoodev.h_gym.data.local.entities.BodyMeasurementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyMeasurementDao {
    @Query("SELECT * FROM body_measurements WHERE uid = :uid AND deletedAt IS NULL ORDER BY timestamp DESC")
    fun getAllMeasurementsByUid(uid: String): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements WHERE uid = :uid AND deletedAt IS NULL ORDER BY timestamp DESC LIMIT 1")
    fun getLatestMeasurementByUid(uid: String): Flow<BodyMeasurementEntity?>

    @Query("SELECT * FROM body_measurements ORDER BY timestamp DESC LIMIT 1")
    fun getLatestMeasurement(): Flow<BodyMeasurementEntity?>

    @Query("SELECT * FROM body_measurements WHERE uid = :uid AND deletedAt IS NULL AND timestamp BETWEEN :startTimestamp AND :endTimestamp ORDER BY timestamp ASC")
    fun getMeasurementsForRangeByUid(uid: String, startTimestamp: Long, endTimestamp: Long): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements WHERE timestamp BETWEEN :startTimestamp AND :endTimestamp ORDER BY timestamp ASC")
    fun getMeasurementsForRange(startTimestamp: Long, endTimestamp: Long): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity)
}
