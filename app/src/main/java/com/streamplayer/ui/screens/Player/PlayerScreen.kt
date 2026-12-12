package com.streamplayer.ui.screens.player

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.streamplayer.data.model.StreamType
import com.streamplayer.player.ExoPlayerComposeView
import com.streamplayer.viewmodel.PlayerViewModel

@Composable
fun PlayerScreen(
    vm: PlayerViewModel,
    url: String,
    type: StreamType,
    portalUrl: String? = null,
    mac: String? = null,
    token: String? = null,
    onBack: () -> Unit
) {
    LaunchedEffect(url) { vm.play(url, type, portalUrl, mac, token) }
    DisposableEffect(Unit) { onDispose { vm.release() } }

    var showControls by remember { mutableStateOf(true) }
    val player = vm.getPlayer()

    LaunchedEffect(showControls) {
        if (showControls) {
            kotlinx.coroutines.delay(4000)
            showControls = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        ExoPlayerComposeView(player = player, showControls = false, modifier = Modifier.fillMaxSize())

        if (showControls) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Retour", tint = androidx.compose.ui.graphics.Color.White) }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    IconButton(onClick = { player?.seekTo((player.currentPosition - 10_000).coerceAtLeast(0)) }) {
                        Icon(Icons.Default.FastRewind, null, tint = androidx.compose.ui.graphics.Color.White)
                    }
                    IconButton(onClick = { if (player?.isPlaying == true) player.pause() else player?.play() }) {
                        Icon(if (player?.isPlaying == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                            null, tint = androidx.compose.ui.graphics.Color.White)
                    }
                    IconButton(onClick = { player?.seekTo(player.duration) }) {
                        Icon(Icons.Default.FastForward, null, tint = androidx.compose.ui.graphics.Color.White)
                    }
                }
            }
        }
    }
}
