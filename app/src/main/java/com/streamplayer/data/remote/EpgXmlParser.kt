package com.streamplayer.data.remote

import com.streamplayer.data.model.EpgProgram
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

object EpgXmlParser {

    private val DATE_FMT = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US)

    suspend fun parse(input: InputStream): List<EpgProgram> = withContext(Dispatchers.IO) {
        val programs = mutableListOf<EpgProgram>()
        val factory = XmlPullParserFactory.newInstance().apply { isValidating = false }
        val parser = factory.newPullParser()
        parser.setInput(input, "UTF-8")

        var currentChannel: String? = null
        var currentStart: String? = null
        var currentStop: String? = null
        var currentTitle: String? = null
        var currentDesc: String? = null
        var inTitle = false
        var inDesc = false
        var inProgramme = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "programme" -> {
                            inProgramme = true
                            currentChannel = parser.getAttributeValue(null, "channel")
                            currentStart = parser.getAttributeValue(null, "start")
                            currentStop = parser.getAttributeValue(null, "stop")
                            currentTitle = null; currentDesc = null
                        }
                        "title" -> inTitle = true
                        "desc" -> inDesc = true
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inTitle) currentTitle = parser.text
                    if (inDesc) currentDesc = parser.text
                }
                XmlPullParser.END_TAG -> {
                    when (parser.name) {
                        "title" -> inTitle = false
                        "desc" -> inDesc = false
                        "programme" -> {
                            if (inProgramme && currentChannel != null) {
                                programs += EpgProgram(
                                    channelId = currentChannel!!,
                                    title = currentTitle ?: "",
                                    description = currentDesc,
                                    start = parseTime(currentStart),
                                    stop = parseTime(currentStop)
                                )
                            }
                            inProgramme = false
                        }
                    }
                }
            }
            event = parser.next()
        }
        programs
    }

    private fun parseTime(s: String?): Long {
        if (s.isNullOrBlank()) return 0L
        return try {
            val normalized = if (s.length >= 14) {
                "${s.substring(0,14)} +0000"
            } else s
            DATE_FMT.parse(normalized)?.time ?: 0L
        } catch (e: Exception) { 0L }
    }
}
