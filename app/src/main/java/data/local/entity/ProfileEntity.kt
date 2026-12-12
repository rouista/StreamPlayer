package com.streamplayer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.streamplayer.data.model.ProfileType

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: ProfileType,
    val username: String? = null,
    val password: String? = null,
    val serverUrl: String? = null,
    val expDate: Long? = null,
    val m3uUrl: String? = null,
    val epgUrl: String? = null,
    val portalUrl: String? = null,
    val macAddress: String? = null,
    val token: String? = null,
    val isActive: Boolean = false
)
