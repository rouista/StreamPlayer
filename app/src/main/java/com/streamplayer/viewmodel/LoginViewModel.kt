package com.streamplayer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamplayer.StreamPlayerApp
import com.streamplayer.data.local.entity.ProfileEntity
import com.streamplayer.data.model.*
import com.streamplayer.data.remote.M3uParser
import com.streamplayer.data.remote.StalkerClient
import com.streamplayer.data.remote.XtreamApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.Request

class LoginViewModel : ViewModel() {
    private val db = StreamPlayerApp.instance.database
    private val network = StreamPlayerApp.instance.network

    val profiles = db.profileDao().getAll().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state

    fun loginXtream(name: String, user: String, pass: String, server: String) = viewModelScope.launch {
        _state.value = LoginState.Loading
        try {
            val base = server.trimEnd('/') + "/"
            val api = network.buildRetrofit(base).create(XtreamApi::class.java)
            val auth = api.auth(user, pass)
            val exp = auth.user_info?.expDate?.toLongOrNull()
            val pid = db.profileDao().insert(
                ProfileEntity(name = name, type = ProfileType.XTREAM,
                    username = user, password = pass, serverUrl = base, expDate = exp)
            )
            loadXtream(pid, user, pass, base)
            db.profileDao().clearActive(); db.profileDao().setActive(pid)
            _state.value = LoginState.Success
        } catch (e: Exception) {
            _state.value = LoginState.Error(e.message ?: "Erreur de connexion")
        }
    }

    private suspend fun loadXtream(pid: Long, u: String, p: String, base: String) {
        val api = network.buildRetrofit(base).create(XtreamApi::class.java)
        val liveCats = api.getLiveCategories(u, p).associateBy { it.category_id.toLong() }
        val lives = api.getLiveStreams(u, p).map { s ->
            com.streamplayer.data.local.entity.ChannelEntity(
                id = "xt_live_${s.stream_id}", profileId = pid, name = s.name,
                streamUrl = "${base}live/$u/$p/${s.stream_id}.m3u8",
                logoUrl = s.streamIcon,
                categoryName = s.categoryIds.firstOrNull()?.let { liveCats[it]?.category_name } ?: "Live",
                tvgId = s.epgChannelId
            )
        }
        db.channelDao().deleteForProfile(pid); db.channelDao().insertAll(lives)

        val vodCats = api.getVodCategories(u, p).associateBy { it.category_id.toLong() }
        val vods = api.getVodStreams(u, p).map { s ->
            val ext = s.container_extension ?: "mp4"
            com.streamplayer.data.local.entity.VodEntity(
                id = "xt_vod_${s.stream_id}", profileId = pid, name = s.name,
                streamUrl = "${base}movie/$u/$p/${s.stream_id}.$ext",
                logoUrl = s.streamIcon,
                categoryName = s.categoryIds.firstOrNull()?.let { vodCats[it]?.category_name } ?: "Films",
                plot = s.plot, rating = s.rating?.toFloatOrNull()
            )
        }
        db.vodDao().deleteForProfile(pid); db.vodDao().insertAll(vods)

        val serCats = api.getSeriesCategories(u, p).associateBy { it.category_id }
        val series = api.getSeries(u, p).flatMap { s ->
            val info = try { api.getSeriesInfo(u, p, s.series_id) } catch (_: Exception) { null }
            info?.episodes?.flatMap { (season, eps) ->
                eps.map { ep ->
                    com.streamplayer.data.local.entity.SeriesEntity(
                        id = "xt_ep_${s.series_id}_${season}_${ep.id}",
                        profileId = pid, seriesId = s.series_id.toString(),
                        name = "${s.name} - ${ep.title}",
                        streamUrl = "${base}series/$u/$p/${ep.id}.${ep.container_extension}",
                        logoUrl = s.cover,
                        categoryName = serCats[s.categoryId]?.category_name ?: "Séries",
                        seasonNumber = season.toIntOrNull() ?: 1,
                        episodeNumber = ep.id.toIntOrNull() ?: 0,
                        plot = ep.info?.plot ?: s.plot
                    )
                }
            } ?: emptyList()
        }
        db.seriesDao().deleteForProfile(pid); db.seriesDao().insertAll(series)
    }

    fun loginM3u(name: String, url: String) = viewModelScope.launch {
        _state.value = LoginState.Loading
        try {
            val pid = db.profileDao().insert(
                ProfileEntity(name = name, type = ProfileType.M3U, m3uUrl = url)
            )
            val req = Request.Builder().url(url).build()
            val resp = network.okHttp.newCall(req).execute()
            val body = resp.body?.byteStream() ?: throw Exception("Fichier vide")
            val items = M3uParser.parse(body)
            db.channelDao().deleteForProfile(pid)
            db.channelDao().insertAll(items.filter { it.type == StreamType.LIVE }.mapIndexed { i, s ->
                com.streamplayer.data.local.entity.ChannelEntity(
                    id = s.id, profileId = pid, name = s.name, streamUrl = s.streamUrl,
                    logoUrl = s.logoUrl, categoryName = s.categoryName, tvgId = s.tvgId, sortOrder = i
                )
            })
            db.vodDao().deleteForProfile(pid)
            db.vodDao().insertAll(items.filter { it.type == StreamType.VOD }.map { s ->
                com.streamplayer.data.local.entity.VodEntity(
                    id = s.id, profileId = pid, name = s.name, streamUrl = s.streamUrl,
                    logoUrl = s.logoUrl, categoryName = s.categoryName, plot = null, rating = null
                )
            })
            db.seriesDao().deleteForProfile(pid)
            db.seriesDao().insertAll(items.filter { it.type == StreamType.SERIES }.map { s ->
                com.streamplayer.data.local.entity.SeriesEntity(
                    id = s.id, profileId = pid, seriesId = s.id, name = s.name,
                    streamUrl = s.streamUrl, logoUrl = s.logoUrl, categoryName = s.categoryName,
                    seasonNumber = 1, episodeNumber = 1, plot = null
                )
            })
            db.profileDao().clearActive(); db.profileDao().setActive(pid)
            _state.value = LoginState.Success
        } catch (e: Exception) {
            _state.value = LoginState.Error(e.message ?: "Erreur M3U")
        }
    }

    fun loginStalker(name: String, portal: String, mac: String) = viewModelScope.launch {
        _state.value = LoginState.Loading
        try {
            val client = StalkerClient(network)
            val token = client.handshake(portal, mac)
            val pid = db.profileDao().insert(
                ProfileEntity(name = name, type = ProfileType.STALKER,
                    portalUrl = portal, macAddress = mac, token = token)
            )
            val channels = client.loadChannels(portal, mac, token)
            db.channelDao().deleteForProfile(pid)
            db.channelDao().insertAll(channels.mapIndexed { i, s ->
                com.streamplayer.data.local.entity.ChannelEntity(
                    id = s.id, profileId = pid, name = s.name, streamUrl = s.streamUrl,
                    logoUrl = s.logoUrl, categoryName = s.categoryName, tvgId = s.tvgId, sortOrder = i
                )
            })
            db.profileDao().clearActive(); db.profileDao().setActive(pid)
            _state.value = LoginState.Success
        } catch (e: Exception) {
            _state.value = LoginState.Error(e.message ?: "Erreur Stalker")
        }
    }

    fun deleteProfile(p: ProfileEntity) = viewModelScope.launch {
        db.profileDao().delete(p)
        db.channelDao().deleteForProfile(p.id)
        db.vodDao().deleteForProfile(p.id)
        db.seriesDao().deleteForProfile(p.id)
    }

    fun activateProfile(p: ProfileEntity) = viewModelScope.launch {
        db.profileDao().clearActive(); db.profileDao().setActive(p.id)
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val msg: String) : LoginState()
}
