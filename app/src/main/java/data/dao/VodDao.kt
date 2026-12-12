// VodDao.kt
package com.streamplayer.data.local.dao

import androidx.room.*
import com.streamplayer.data.local.entity.VodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VodDao {
    @Query("SELECT * FROM vods WHERE profileId = :pid ORDER BY name")
    fun getAllForProfile(pid: Long): Flow<List<VodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<VodEntity>)

    @Query("DELETE FROM vods WHERE profileId = :pid")
    suspend fun deleteForProfile(pid: Long)

    @Query("UPDATE vods SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: String, fav: Boolean)
}
