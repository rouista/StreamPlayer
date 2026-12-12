package com.streamplayer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.streamplayer.StreamPlayerApp
import com.streamplayer.data.local.entity.SeriesEntity
import com.streamplayer.data.local.entity.VodEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VodViewModel : ViewModel() {
    private val db = StreamPlayerApp.instance.database

    private val _vods = MutableStateFlow<List<VodEntity>>(emptyList())
    val vods: StateFlow<List<VodEntity>> = _vods

    private val _series = MutableStateFlow<List<SeriesEntity>>(emptyList())
    val series: StateFlow<List<SeriesEntity>> = _series

    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search

    private val _category = MutableStateFlow("Toutes")
    val category: StateFlow<String> = _category

    init { load() }

    private fun load() {
        viewModelScope.launch {
            val p = db.profileDao().getActive() ?: return@launch
            db.vodDao().getAllForProfile(p.id).collect { _vods.value = it }
            db.seriesDao().getAllForProfile(p.id).collect { _series.value = it }
        }
    }

    val vodCategories = _vods.map { listOf("Toutes") + it.map { v -> v.categoryName }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, listOf("Toutes"))

    val filteredVods = combine(_vods, _category, _search) { list, cat, q ->
        list.filter { (cat == "Toutes" || it.categoryName == cat) && (q.isBlank() || it.name.contains(q, true)) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setSearch(q: String) { _search.value = q }
    fun setCategory(c: String) { _category.value = c }
    fun toggleVodFavorite(v: VodEntity) = viewModelScope.launch { db.vodDao().setFavorite(v.id, !v.isFavorite) }
    fun toggleSeriesFavorite(s: SeriesEntity) = viewModelScope.launch { db.seriesDao().setFavorite(s.id, !s.isFavorite) }
}
