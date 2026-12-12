package com.streamplayer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamplayer.StreamPlayerApp
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeData(
    val profileName: String = "",
    val expDate: Long? = null,
    val liveCount: Int = 0,
    val vodCount: Int = 0,
    val seriesCount: Int = 0
)

class HomeViewModel : ViewModel() {
    private val db = StreamPlayerApp.instance.database
    val data = db.profileDao().getActive().let { flow ->
        flow?.let { active ->
            combine(
                db.channelDao().getAllForProfile(active.id),
                db.vodDao().getAllForProfile(active.id),
                db.seriesDao().getAllForProfile(active.id)
            ) { c, v, s ->
                HomeData(
                    profileName = active.name,
                    expDate = active.expDate,
                    liveCount = c.size, vodCount = v.size, seriesCount = s.size
                )
            }
        } ?: flowOf(HomeData())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HomeData())

    fun refresh() {
        // Déclencherait une re-synchronisation réseau selon le profil actif
    }
}
