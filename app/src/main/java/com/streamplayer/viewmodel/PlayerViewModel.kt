package com.streamplayer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamplayer.StreamPlayerApp
import com.streamplayer.data.model.StreamType
import com.streamplayer.data.remote.StalkerClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PlayerViewModel : ViewModel() {
    private val pm = StreamPlayerApp.instance.playerManager
    private val network = StreamPlayerApp.instance.network

    private val _url = MutableStateFlow<String?>(null)
    val url: StateFlow<String?> = _url

    fun play(url: String, type: StreamType, portalUrl: String? = null, mac: String? = null, token: String? = null) {
        viewModelScope.launch {
            val realUrl = if (type == StreamType.LIVE && portalUrl != null && mac != null && token != null) {
                try { StalkerClient(network).createLink(portalUrl, mac, token, url) } catch (_: Exception) { url }
            } else url
            _url.value = realUrl
            pm.play(realUrl)
        }
    }

    fun getPlayer() = pm.getOrCreate()
    fun release() { pm.release() }
}
