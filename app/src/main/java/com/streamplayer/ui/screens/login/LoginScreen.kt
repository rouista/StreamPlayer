package com.streamplayer.ui.screens.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.streamplayer.data.local.entity.ProfileEntity
import com.streamplayer.viewmodel.LoginState
import com.streamplayer.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(vm: LoginViewModel, onLoginSuccess: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val state by vm.state.collectAsState()
    val profiles by vm.profiles.collectAsState()

    LaunchedEffect(state) { if (state is LoginState.Success) onLoginSuccess() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("StreamPlayer — Connexion") }) }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
            TabRow(selectedTabIndex = tab) {
                listOf("Xtream Codes", "Lien M3U", "Portail Stalker").forEachIndexed { i, t ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
                }
            }
            Spacer(Modifier.height(16.dp))

            when (tab) {
                0 -> XtreamForm(vm)
                1 -> M3uForm(vm)
                2 -> StalkerForm(vm)
            }

            if (state is LoginState.Loading) {
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            (state as? LoginState.Error)?.let {
                Spacer(Modifier.height(8.dp))
                Text(it.msg, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))
            Text("Profils enregistrés", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            profiles.forEach { p ->
                ProfileRow(p,
                    onActivate = { vm.activateProfile(p); onLoginSuccess() },
                    onDelete = { vm.deleteProfile(p) }
                )
            }
        }
    }
}

@Composable
private fun XtreamForm(vm: LoginViewModel) {
    var name by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    Column {
        OutlinedTextField(name, { name = it }, label = { Text("Nom du profil") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(user, { user = it }, label = { Text("Utilisateur") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pass, { pass = it }, label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(url, { url = it }, label = { Text("URL serveur (http://...)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Button(onClick = { vm.loginXtream(name, user, pass, url) }, modifier = Modifier.fillMaxWidth()) {
            Text("Se connecter et charger")
        }
    }
}

@Composable
private fun M3uForm(vm: LoginViewModel) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    Column {
        OutlinedTextField(name, { name = it }, label = { Text("Nom du profil") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(url, { url = it }, label = { Text("URL M3U ou fichier local") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Button(onClick = { vm.loginM3u(name, url) }, modifier = Modifier.fillMaxWidth()) {
            Text("Charger la playlist")
        }
    }
}

@Composable
private fun StalkerForm(vm: LoginViewModel) {
    var name by remember { mutableStateOf("") }
    var portal by remember { mutableStateOf("") }
    var mac by remember { mutableStateOf("00:1A:79:") }
    Column {
        OutlinedTextField(name, { name = it }, label = { Text("Nom du profil") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(portal, { portal = it }, label = { Text("URL portail") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(mac, { mac = it }, label = { Text("Adresse MAC") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Button(onClick = { vm.loginStalker(name, portal, mac) }, modifier = Modifier.fillMaxWidth()) {
            Text("Handshake & charger")
        }
    }
}

@Composable
private fun ProfileRow(p: ProfileEntity, onActivate: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Person, null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(p.name, style = MaterialTheme.typography.titleSmall)
                Text(p.type.name, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onActivate) { Icon(Icons.Default.PlayArrow, "Activer") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Supprimer") }
        }
    }
}
