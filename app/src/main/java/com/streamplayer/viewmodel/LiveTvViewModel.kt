package com.streamplayer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamplayer.StreamPlayerApp
import com.streamplayer.data.local.entity.ChannelEntity
import com.streamplayer.data.model.EpgProgram
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LiveTvViewModel : ViewModel() {
    private val db = StreamPlayerApp.instance.database
    private val active = db.profileDao().let { /* sync */ null }

    private val _channels = MutableStateFlow<List<ChannelEntity>>(emptyList())
    val channels: StateFlow<List<ChannelEntity>> = _channels

    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories

    private val _selectedCategory = MutableStateFlow("Toutes")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search

    private val _epg = MutableStateFlow<Map<String, List<EpgProgram>>>(emptyMap())
    val epg: StateFlow<Map<String, List<EpgProgram>>> = _epg

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val profile = db.profileDao().getActive() ?: return@launch
            db.channelDao().getAllForProfile(profile.id).collect { list ->
                _channels.value = list
                _categories.value = listOf("Favoris", "Toutes") +
                    list.map { it.categoryName }.distinct().sorted()
            }
        }
    }

    val filtered: StateFlow<List<ChannelEntity>> = combine(_channels, _selectedCategory, _search) { list, cat, q ->
        list.filter { ch ->
            (cat == "Toutes" || (cat == "Favoris" && ch.isFavorite) || ch.categoryName == cat) &&
            (q.isBlank() || ch.name.contains(q, true))
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun selectCategory(c: String) { _selectedCategory.value = c }
    fun setSearch(q: String) { _search.value = q }

    fun toggleFavorite(ch: ChannelEntity) = viewModelScope.launch {
        db.channelDao().setFavorite(ch.id, !ch.isFavorite)
    }
}
