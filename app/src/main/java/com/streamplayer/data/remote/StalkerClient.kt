package com.streamplayer.data.remote

import com.streamplayer.data.model.StreamItem
import com.streamplayer.data.model.StreamType
import kotlinx.serialization.json.*
import okhttp3.Request

class StalkerClient(private val network: NetworkModule) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun handshake(portalUrl: String, mac: String): String {
        val url = "${portalUrl.trimEnd('/')}/portal.php?type=stb&action=handshake&token=&JsHttpRequest=1-xml"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C)")
            .header("Cookie", "mac=${mac.replace(":","")}; stb_lang=fr; timezone=Africa/Tunis")
            .build()
        val resp = network.okHttp.newCall(req).await()
        val body = resp.body?.string() ?: throw Exception("Handshake vide")
        val obj = json.parseToJsonElement(body).jsonObject
        val js = obj["js"]?.jsonObject
        val token = js?.get("token")?.jsonPrimitive?.content
            ?: throw Exception("Token manquant")
        return token
    }

    suspend fun loadChannels(portalUrl: String, mac: String, token: String): List<StreamItem> {
        val url = "${portalUrl.trimEnd('/')}/portal.php?type=itv&action=get_all_channels&JsHttpRequest=1-xml"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C)")
            .header("Cookie", "mac=${mac.replace(":","")}; stb_lang=fr; timezone=Africa/Tunis")
            .header("Authorization", "Bearer $token")
            .build()
        val resp = network.okHttp.newCall(req).await()
        val body = resp.body?.string() ?: return emptyList()
        val obj = json.parseToJsonElement(body).jsonObject
        val js = obj["js"]?.jsonObject
        val data = js?.get("data")?.jsonArray ?: return emptyList()

        return data.mapNotNull { el ->
            val o = el.jsonObject
            val id = o["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val name = o["name"]?.jsonPrimitive?.content ?: "Sans nom"
            val logo = o["logo"]?.jsonPrimitive?.contentOrNull
            val cmd = o["cmds"]?.jsonArray?.firstOrNull()?.jsonObject?.get("url")?.jsonPrimitive?.contentOrNull
                ?: o["cmd"]?.jsonPrimitive?.contentOrNull
                ?: return@mapNotNull null
            val cat = o["tv_genre_id"]?.jsonPrimitive?.contentOrNull ?: "Général"
            StreamItem(
                id = "stalker_$id",
                name = name,
                streamUrl = cmd,
                logoUrl = logo,
                categoryName = cat,
                type = StreamType.LIVE,
                tvgId = o["tmp_id"]?.jsonPrimitive?.contentOrNull
            )
        }
    }

    suspend fun createLink(portalUrl: String, mac: String, token: String, cmd: String): String {
        val encoded = java.net.URLEncoder.encode(cmd, "UTF-8")
        val url = "${portalUrl.trimEnd('/')}/portal.php?type=itv&action=create_link&cmd=$encoded&JsHttpRequest=1-xml"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C)")
            .header("Cookie", "mac=${mac.replace(":","")}; stb_lang=fr; timezone=Africa/Tunis")
            .header("Authorization", "Bearer $token")
            .build()
        val resp = network.okHttp.newCall(req).await()
        val body = resp.body?.string() ?: return cmd
        val obj = json.parseToJsonElement(body).jsonObject
        return obj["js"]?.jsonPrimitive?.contentOrNull ?: cmd
    }

    private suspend fun okhttp3.Call.await(): okhttp3.Response =
        suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { cancel() }
            enqueue(object : okhttp3.Callback {
                override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                    if (cont.isActive) cont.resumeWith(Result.failure(e))
                }
                override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                    cont.resume(response)
                }
            })
        }
}

private fun kotlinx.coroutines.CancellableContinuation<*>.isActive() = this.isActive
