package com.streamplayer.ui.screens.vod

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.streamplayer.data.local.entity.SeriesEntity
import com.streamplayer.data.local.entity.VodEntity
import com.streamplayer.viewmodel.VodViewModel

@Composable
fun VodScreen(vm: VodViewModel, onOpenDetail: (VodEntity?, SeriesEntity?) -> Unit) {
    val vods by vm.filteredVods.collectAsState()
    val cats by vm.vodCategories.collectAsState()
    val cat by vm.category.collectAsState()
    val search by vm.search.collectAsState()

    Row(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(0.25f).padding(8.dp)) {
            items(cats) { c ->
                FilterChip(
                    selected = c == cat,
                    onClick = { vm.setCategory(c) },
                    label = { Text(c) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                )
            }
        }
        Column(Modifier.weight(0.75f).padding(8.dp)) {
            OutlinedTextField(
                search, { vm.setSearch(it) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                placeholder = { Text("Rechercher") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(GridCells.Adaptive(140.dp)) {
                items(vods) { v ->
                    VodPoster(v, onClick = { onOpenDetail(v, null) },
                              onFav = { vm.toggleVodFavorite(v) })
                }
            }
        }
    }
}

@Composable
private fun VodPoster(v: VodEntity, onClick: () -> Unit, onFav: () -> Unit) {
    Card(Modifier.padding(4.dp).clickable(onClick = onClick)) {
        Column {
            AsyncImage(v.logoUrl, v.name, Modifier.aspectRatio(2f/3f).fillMaxWidth())
            Row(Modifier.padding(4.dp)) {
                Text(v.name, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, maxLines = 1)
                IconButton(onClick = onFav, Modifier.size(24.dp)) {
                    Icon(if (v.isFavorite) Icons.Default.Star else Icons.Default.StarBorder, null, Modifier.size(16.dp))
                }
            }
        }
    }
}
