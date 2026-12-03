package com.titoodev.h_gym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.titoodev.h_gym.data.local.entities.CommunityGroupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityGroupDao {
    @Query("SELECT * FROM community_groups WHERE isJoined = 1 ORDER BY createdAt DESC")
    fun getJoinedGroups(): Flow<List<CommunityGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: CommunityGroupEntity)

    @Query("DELETE FROM community_groups WHERE id = :id")
    suspend fun deleteGroup(id: String)
}
