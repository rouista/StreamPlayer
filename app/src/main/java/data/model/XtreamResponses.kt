package com.streamplayer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class XtreamAuthResponse(
    val user_info: UserInfo? = null,
    val server_info: JsonElement? = null
)

@Serializable
data class UserInfo(
    val username: String? = null,
    val password: String? = null,
    val status: String? = null,
    @SerialName("exp_date") val expDate: String? = null
)

@Serializable
data class XtreamCategory(
    val category_id: String,
    val category_name: String,
    val parent_id: Int? = null
)

@Serializable
data class XtreamLiveStream(
    val stream_id: Long,
    val name: String,
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("epg_channel_id") val epgChannelId: String? = null,
    @SerialName("category_ids") val categoryIds: List<Long> = emptyList()
)

@Serializable
data class XtreamVodStream(
    val stream_id: Long,
    val name: String,
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("category_ids") val categoryIds: List<Long> = emptyList(),
    val plot: String? = null,
    val rating: String? = null,
    val container_extension: String? = null
)

@Serializable
data class XtreamSeries(
    val series_id: Long,
    val name: String,
    val cover: String? = null,
    val plot: String? = null,
    val rating: String? = null,
    @SerialName("category_id") val categoryId: String? = null
)

@Serializable
data class XtreamSeriesInfo(
    val episodes: Map<String, List<XtreamEpisode>> = emptyMap()
)

@Serializable
data class XtreamEpisode(
    val id: String,
    val title: String,
    val container_extension: String,
    val info: EpisodeInfo? = null
)

@Serializable
data class EpisodeInfo(val plot: String? = null, val duration: String? = null)

// Stalker responses
@Serializable
data class StalkerResponse(
    val js: JsonElement? = null,
    val token: String? = null
)
