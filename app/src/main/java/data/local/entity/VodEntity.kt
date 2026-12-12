package com.streamplayer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vods")
data class VodEntity(
    @PrimaryKey val id: String,
    val profileId: Long,
    val name: String,
    val streamUrl: String,
    val logoUrl: String?,
    val categoryName: String,
    val plot: String?,
    val rating: Float?,
    val isFavorite: Boolean = false
)
