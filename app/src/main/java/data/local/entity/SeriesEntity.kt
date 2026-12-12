package com.streamplayer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "series")
data class SeriesEntity(
    @PrimaryKey val id: String,
    val profileId: Long,
    val seriesId: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String?,
    val categoryName: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val plot: String?,
    val isFavorite: Boolean = false
)
