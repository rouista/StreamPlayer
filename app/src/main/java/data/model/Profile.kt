package com.streamplayer.data.model

enum class ProfileType { XTREAM, M3U, STALKER }

data class Profile(
    val id: Long = 0,
    val name: String,
    val type: ProfileType,
    // Xtream
    val username: String? = null,
    val password: String? = null,
    val serverUrl: String? = null,
    val expDate: Long? = null,
    // M3U
    val m3uUrl: String? = null,
    val epgUrl: String? = null,
    // Stalker
    val portalUrl: String? = null,
    val macAddress: String? = null,
    val token: String? = null,
    val isActive: Boolean = false
)
