package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.example.R
import com.example.model.MediaSourceType
import com.example.model.PandoraStation
import com.example.model.RadioStream
import com.example.model.ZuneMediaItem

class PandoraRepository(private val context: Context) {

    fun isPandoraAppInstalled(): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo("com.pandora.android", 0)
            true
        }.getOrDefault(false)
    }

    fun getDefaultStations(): List<PandoraStation> = listOf(
        PandoraStation(
            id = "pandora_indie_elec",
            name = "indie electronic radio",
            subtitle = "pandora • synth, chillwave & dream pop",
            genre = "electronic",
            stationUrl = "https://www.pandora.com/genre/indie-electronic"
        ),
        PandoraStation(
            id = "pandora_90s_alt",
            name = "90s alternative radio",
            subtitle = "pandora • grunge, shoegaze & alt rock",
            genre = "alternative",
            stationUrl = "https://www.pandora.com/genre/90s-alternative"
        ),
        PandoraStation(
            id = "pandora_chill_lofi",
            name = "chill beats radio",
            subtitle = "pandora • downtempo & instrumental",
            genre = "downtempo",
            stationUrl = "https://www.pandora.com/genre/chill-electronic"
        ),
        PandoraStation(
            id = "pandora_classic_rock",
            name = "classic rock radio",
            subtitle = "pandora • 70s & 80s essentials",
            genre = "rock",
            stationUrl = "https://www.pandora.com/genre/classic-rock"
        )
    )

    fun launchPandoraStation(activityContext: Context, url: String) {
        val uri = Uri.parse(url)
        if (isPandoraAppInstalled()) {
            val appIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.pandora.android")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val openedInApp = runCatching {
                activityContext.startActivity(appIntent)
                true
            }.getOrDefault(false)
            if (openedInApp) return
        }

        runCatching {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
                .launchUrl(activityContext, uri)
        }.onFailure {
            runCatching {
                activityContext.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        }
    }

    fun searchPandora(activityContext: Context, query: String) {
        val encoded = Uri.encode(query.trim())
        val searchUrl = "https://www.pandora.com/search/$encoded/all"
        launchPandoraStation(activityContext, searchUrl)
    }

    fun radioStreamToMediaItem(stream: RadioStream): ZuneMediaItem {
        return ZuneMediaItem(
            id = "stream_${stream.id}",
            title = stream.name,
            artist = "internet radio",
            album = stream.description.ifBlank { "live stream" },
            genre = "radio",
            durationMs = 0L,
            uriString = stream.streamUrl,
            isVideo = false,
            formatLabel = stream.formatLabel,
            sourceType = MediaSourceType.STREAM_URL,
            artworkResId = R.drawable.img_album_radio,
            dateAdded = System.currentTimeMillis()
        )
    }
}
