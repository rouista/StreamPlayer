package com.streamplayer.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.streamplayer.viewmodel.HomeData
import com.streamplayer.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HomeViewModel, onNav: (String) -> Unit, onChangeProfile: () -> Unit) {
    val data by vm.data.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StreamPlayer — ${data.profileName.ifBlank { "Aucun profil" }}") },
                actions = {
                    IconButton(onClick = vm::refresh) { Icon(Icons.Default.Refresh, "Actualiser") }
                    IconButton(onClick = onChangeProfile) { Icon(Icons.Default.SwapHoriz, "Changer de profil") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            HomeCard("TV EN DIRECT", data.liveCount, Icons.Default.LiveTv, onClick = { onNav("live") })
            Spacer(Modifier.height(16.dp))
            HomeCard("FILMS (VOD)", data.vodCount, Icons.Default.Movie, onClick = { onNav("vod") })
            Spacer(Modifier.height(16.dp))
            HomeCard("SÉRIES", data.seriesCount, Icons.Default.Tv, onClick = { onNav("vod") })
            Spacer(Modifier.weight(1f))
            data.expDate?.let {
                val d = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH).format(Date(it * 1000))
                Text("Expiration : $d", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun HomeCard(title: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().height(120.dp)) {
        Row(Modifier.fillMaxSize().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(48.dp))
            Spacer(Modifier.width(20.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text("$count éléments", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
