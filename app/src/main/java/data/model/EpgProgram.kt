package com.streamplayer.data.model

data class EpgProgram(
    val channelId: String,
    val title: String,
    val description: String?,
    val start: Long,
    val stop: Long
)
