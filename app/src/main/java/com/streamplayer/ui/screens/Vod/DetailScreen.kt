package com.streamplayer.ui.screens.vod

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    vm: VodViewModel,
    vod: VodEntity?,
    series: List<SeriesEntity>,
    onBack: () -> Unit,
    onPlay: (String) -> Unit
) {
    val title = vod?.name ?: series.firstOrNull()?.name ?: ""
    val logo = vod?.logoUrl ?: series.firstOrNull()?.logoUrl
    val plot = vod?.plot ?: series.firstOrNull()?.plot
    val seasons = series.groupBy { it.seasonNumber }.toSortedMap()

    Scaffold(topBar = {
        TopAppBar(title = { Text(title) }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Retour") }
        })
    }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
            AsyncImage(logo, title, Modifier.fillMaxWidth().aspectRatio(16f/9f))
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.headlineSmall)
            plot?.let { Spacer(Modifier.height(8.dp)); Text(it) }
            Spacer(Modifier.height(16.dp))
            Row {
                Button(onClick = { onPlay(vod?.streamUrl ?: series.first().streamUrl) }) {
                    Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(4.dp)); Text("Regarder")
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = {
                    vod?.let { vm.toggleVodFavorite(it) } ?: series.firstOrNull()?.let { vm.toggleSeriesFavorite(it) }
                }) { Text("Favori") }
            }

            if (seasons.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("Saisons", style = MaterialTheme.typography.titleMedium)
                seasons.forEach { (season, eps) ->
                    Text("Saison $season", style = MaterialTheme.typography.titleSmall)
                    LazyRow {
                        items(eps.sortedBy { it.episodeNumber }) { ep ->
                            Card(Modifier.padding(4.dp).width(180.dp)) {
                                Column(Modifier.padding(8.dp)) {
                                    Text("E${ep.episodeNumber} — ${ep.name}", maxLines = 2)
                                    TextButton(onClick = { onPlay(ep.streamUrl) }) { Text("Lire") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
