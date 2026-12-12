package com.streamplayer.ui.screens.live

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.streamplayer.data.local.entity.ChannelEntity
import com.streamplayer.player.ExoPlayerComposeView
import com.streamplayer.viewmodel.LiveTvViewModel

@Composable
fun LiveTvScreen(vm: LiveTvViewModel, onFullScreen: (ChannelEntity) -> Unit) {
    val channels by vm.filtered.collectAsState()
    val categories by vm.categories.collectAsState()
    val selected by vm.selectedCategory.collectAsState()
    val search by vm.search.collectAsState()
    var current by remember { mutableStateOf<ChannelEntity?>(null) }

    Row(Modifier.fillMaxSize()) {
        // Colonne 1 : catégories
        Column(Modifier.fillMaxHeight().weight(0.25f).padding(8.dp)) {
            OutlinedTextField(
                search, { vm.setSearch(it) },
                placeholder = { Text("Rechercher") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(categories) { c ->
                    FilterChip(
                        selected = c == selected,
                        onClick = { vm.selectCategory(c) },
                        label = { Text(c) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                }
            }
        }

        // Colonne 2 : chaînes
        LazyColumn(Modifier.fillMaxHeight().weight(0.35f).padding(8.dp)) {
            items(channels) { ch ->
                ChannelRow(ch, selected = ch == current,
                    onClick = { current = ch },
                    onFav = { vm.toggleFavorite(ch) })
            }
        }

        // Colonne 3 : lecteur + EPG
        Column(Modifier.fillMaxHeight().weight(0.4f).padding(8.dp)) {
            Card(Modifier.fillMaxWidth().aspectRatio(16f/9f).clickable {
                current?.let { onFullScreen(it) }
            }) {
                current?.let {
                    // Le lecteur sera branché via PlayerViewModel côté PlayerScreen
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Cliquez pour plein écran", style = MaterialTheme.typography.bodyMedium)
                    }
                } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sélectionnez une chaîne")
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Guide TV", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            current?.let {
                Text("▶ ${it.name}", style = MaterialTheme.typography.titleSmall)
                LinearProgressIndicator(
                    progress = { 0.5f },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                Text("Émission en cours — programme EPG", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ChannelRow(ch: ChannelEntity, selected: Boolean, onClick: () -> Unit, onFav: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(ch.logoUrl, null, Modifier.size(40.dp))
            Spacer(Modifier.width(8.dp))
            Text(ch.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = onFav) {
                Icon(
                    if (ch.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    "Favori"
                )
            }
        }
    }
}
