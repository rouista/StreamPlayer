package com.streamplayer.data.model

enum class StreamType { LIVE, VOD, SERIES }

data class StreamItem(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String?,
    val categoryName: String,
    val type: StreamType,
    val tvgId: String?,
    val seriesId: String? = null,      // pour SERIES
    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,
    val plot: String? = null,
    val rating: Float? = null
)
