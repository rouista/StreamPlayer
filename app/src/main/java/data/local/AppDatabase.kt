package com.streamplayer.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.streamplayer.data.local.dao.*
import com.streamplayer.data.local.entity.*

@Database(
    entities = [
        ProfileEntity::class,
        ChannelEntity::class,
        VodEntity::class,
        SeriesEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun channelDao(): ChannelDao
    abstract fun vodDao(): VodDao
    abstract fun seriesDao(): SeriesDao

    companion object {
        fun build(ctx: Context): AppDatabase =
            Room.databaseBuilder(ctx, AppDatabase::class.java, "streamplayer.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
