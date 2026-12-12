package com.streamplayer.player

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.dash.DashMediaSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PlayerManager(private val ctx: Context) {

    private val httpFactory = DefaultHttpDataSource.Factory()
        .setUserAgent("VLC/3.0.18")
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(15_000)
        .setReadTimeoutMs(30_000)

    private var player: ExoPlayer? = null
    private var retryCount = 0
    private var currentUrl: String? = null

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun getOrCreate(): ExoPlayer {
        return player ?: ExoPlayer.Builder(ctx).build().also { p ->
            p.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            p.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    _error.value = error.localizedMessage
                    // Reconnexion automatique pour les flux live
                    currentUrl?.let { url ->
                        if (retryCount < 5) {
                            retryCount++
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                play(url)
                            }, 2000)
                        }
                    }
                }
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) retryCount = 0
                }
            })
            player = p
        }
    }

    fun play(url: String) {
        currentUrl = url
        retryCount = 0
        _error.value = null
        val p = getOrCreate()
        val source: MediaSource = when {
            url.contains(".m3u8", true) -> HlsMediaSource.Factory(httpFactory)
                .createMediaSource(MediaItem.fromUri(url))
            url.contains(".mpd", true) -> DashMediaSource.Factory(httpFactory)
                .createMediaSource(MediaItem.fromUri(url))
            else -> ProgressiveMediaSource.Factory(httpFactory)
                .createMediaSource(MediaItem.fromUri(url))
        }
        p.setMediaSource(source)
        p.prepare()
        p.play()
    }

    fun release() {
        player?.release()
        player = null
    }

    fun getPlayer(): ExoPlayer? = player
}
