// ChannelDao.kt
package com.streamplayer.data.local.dao

import androidx.room.*
import com.streamplayer.data.local.entity.ChannelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels WHERE profileId = :pid ORDER BY name")
    fun getAllForProfile(pid: Long): Flow<List<ChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<ChannelEntity>)

    @Query("DELETE FROM channels WHERE profileId = :pid")
    suspend fun deleteForProfile(pid: Long)

    @Query("UPDATE channels SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: String, fav: Boolean)

    @Query("SELECT * FROM channels WHERE profileId = :pid AND isFavorite = 1")
    fun getFavorites(pid: Long): Flow<List<ChannelEntity>>
}
