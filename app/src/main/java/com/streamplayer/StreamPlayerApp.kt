package com.streamplayer

import android.app.Application
import com.streamplayer.data.local.AppDatabase
import com.streamplayer.data.remote.NetworkModule
import com.streamplayer.player.PlayerManager

class StreamPlayerApp : Application() {
    lateinit var database: AppDatabase
    lateinit var network: NetworkModule
    lateinit var playerManager: PlayerManager

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.build(this)
        network = NetworkModule()
        playerManager = PlayerManager(this)
    }

    companion object {
        lateinit var instance: StreamPlayerApp
            private set
    }
}
