package com.streamplayer.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.streamplayer.data.local.entity.SeriesEntity
import com.streamplayer.data.local.entity.VodEntity
import com.streamplayer.data.model.StreamType
import com.streamplayer.ui.screens.home.HomeScreen
import com.streamplayer.ui.screens.live.LiveTvScreen
import com.streamplayer.ui.screens.login.LoginScreen
import com.streamplayer.ui.screens.player.PlayerScreen
import com.streamplayer.ui.screens.vod.DetailScreen
import com.streamplayer.ui.screens.vod.VodScreen
import com.streamplayer.viewmodel.*

@Composable
fun NavGraph() {
    val nav = rememberNavController()
    val loginVm: LoginViewModel = viewModel()
    val homeVm: HomeViewModel = viewModel()
    val liveVm: LiveTvViewModel = viewModel()
    val vodVm: VodViewModel = viewModel()
    val playerVm: PlayerViewModel = viewModel()

    NavHost(nav, startDestination = "login") {
        composable("login") {
            LoginScreen(loginVm, onLoginSuccess = { nav.navigate("home") { popUpTo("login") { inclusive = true } } })
        }
        composable("home") {
            HomeScreen(homeVm,
                onNav = { nav.navigate(it) },
                onChangeProfile = { nav.navigate("login") })
        }
        composable("live") {
            LiveTvScreen(liveVm, onFullScreen = { ch ->
                nav.navigate("player?url=${java.net.URLEncoder.encode(ch.streamUrl,"UTF-8")}&type=LIVE")
            })
        }
        composable("vod") {
            VodScreen(vodVm, onOpenDetail = { v, _ ->
                nav.navigate(if (v != null) "detail_vod/${v.id}" else "detail_series")
            })
        }
        composable("detail_vod/{id}") { back ->
            val id = back.arguments?.getString("id")
            val v = vodVm.vods.collectAsState().value.firstOrNull { it.id == id }
            DetailScreen(vodVm, v, emptyList(),
                onBack = { nav.popBackStack() },
                onPlay = { url -> nav.navigate("player?url=${java.net.URLEncoder.encode(url,"UTF-8")}&type=VOD") })
        }
        composable("detail_series") {
            val all = vodVm.series.collectAsState().value
            DetailScreen(vodVm, null, all,
                onBack = { nav.popBackStack() },
                onPlay = { url -> nav.navigate("player?url=${java.net.URLEncoder.encode(url,"UTF-8")}&type=SERIES") })
        }
        composable("player?url={url}&type={type}") { back ->
            val url = java.net.URLDecoder.decode(back.arguments?.getString("url") ?: "", "UTF-8")
            val type = StreamType.valueOf(back.arguments?.getString("type") ?: "LIVE")
            PlayerScreen(playerVm, url, type, onBack = { nav.popBackStack() })
        }
    }
}
