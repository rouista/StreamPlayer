package com.streamplayer.data.remote

import com.streamplayer.data.model.StreamItem
import com.streamplayer.data.model.StreamType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStream

object M3uParser {

    private val EXTINF_REGEX = Regex(
        """#EXTINF:(-?\d+)\s*(.*?),(.*)""",
        RegexOption.DOT_MATCHES_ALL
    )
    private val ATTR_REGEX = Regex("""([a-zA-Z0-9\-]+)="([^"]*)"""")

    private val VOD_EXT = setOf(".mp4", ".mkv", ".avi", ".mov", ".wmv", ".flv", ".webm")
    private val SERIES_REGEX = Regex("""S\d{1,2}E\d{1,2}|Saison\s?\d+|Season\s?\d+""", RegexOption.IGNORE_CASE)

    suspend fun parse(input: InputStream): List<StreamItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<StreamItem>()
        val reader = BufferedReader(input.reader(Charsets.UTF_8))
        var currentAttrs: Map<String, String>? = null
        var currentName: String? = null
        var currentId = 0

        reader.useLines { lines ->
            for (raw in lines) {
                val line = raw.trim()
                if (line.isEmpty()) continue
                if (line.startsWith("#EXTM3U")) continue

                if (line.startsWith("#EXTINF")) {
                    val match = EXTINF_REGEX.find(line)
                    if (match != null) {
                        val attrsPart = match.groupValues[2]
                        currentName = match.groupValues[3].trim()
                        val attrs = ATTR_REGEX.findAll(attrsPart)
                            .associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                        currentAttrs = attrs
                    }
                } else if (!line.startsWith("#")) {
                    val attrs = currentAttrs ?: emptyMap()
                    val name = currentName ?: "Stream ${++currentId}"
                    val tvgId = attrs["tvg-id"]
                    val tvgName = attrs["tvg-name"] ?: name
                    val logo = attrs["tvg-logo"]
                    val group = attrs["group-title"]?.ifBlank { "Autre" } ?: "Autre"
                    val url = line

                    val type = when {
                        VOD_EXT.any { url.lowercase().contains(it) } -> StreamType.VOD
                        SERIES_REGEX.containsMatchIn(name) -> StreamType.SERIES
                        else -> StreamType.LIVE
                    }

                    items += StreamItem(
                        id = "m3u_${++currentId}",
                        name = tvgName,
                        streamUrl = url,
                        logoUrl = logo,
                        categoryName = group,
                        type = type,
                        tvgId = tvgId
                    )
                    currentAttrs = null
                    currentName = null
                }
            }
        }
        items
    }
}
