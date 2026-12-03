package com.titoodev.h_gym.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "community_groups")
data class CommunityGroupEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val inviteCode: String,
    val adminUid: String,
    val userRole: String = "MEMBER",
    val isJoined: Boolean = true,
    val membersCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
