// SeriesDao.kt
package com.streamplayer.data.local.dao

import androidx.room.*
import com.streamplayer.data.local.entity.SeriesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SeriesDao {
    @Query("SELECT * FROM series WHERE profileId = :pid ORDER BY name, seasonNumber, episodeNumber")
    fun getAllForProfile(pid: Long): Flow<List<SeriesEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<SeriesEntity>)

    @Query("DELETE FROM series WHERE profileId = :pid")
    suspend fun deleteForProfile(pid: Long)

    @Query("UPDATE series SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: String, fav: Boolean)
}
