package com.streamplayer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val profileId: Long,
    val name: String,
    val streamUrl: String,
    val logoUrl: String?,
    val categoryName: String,
    val tvgId: String?,
    val isFavorite: Boolean = false,
    val sortOrder: Int = 0
)
