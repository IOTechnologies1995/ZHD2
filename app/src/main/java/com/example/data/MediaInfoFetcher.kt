package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.ZuneMediaItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class FetchedTrackInfo(
    val title: String?,
    val artist: String?,
    val album: String?,
    val genre: String?,
    val artworkUrl: String?,
    val durationMs: Long?
)

class MediaInfoFetcher(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val itunesApi: ITunesSearchApi = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ITunesSearchApi::class.java)

    private val musicBrainzApi: MusicBrainzApi = Retrofit.Builder()
        .baseUrl("https://musicbrainz.org/ws/2/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(MusicBrainzApi::class.java)

    suspend fun enrichItem(item: ZuneMediaItem, forceRefresh: Boolean = false): ZuneMediaItem =
        withContext(Dispatchers.IO) {
            val needsMetadata = forceRefresh ||
                item.artist.equals("unknown artist", ignoreCase = true) ||
                item.album.equals("local library", ignoreCase = true) ||
                item.album.equals("local videos", ignoreCase = true) ||
                item.artworkUri.isNullOrBlank()

            if (!needsMetadata) return@withContext item

            val (parsedArtist, parsedTitle) = parseQueryParts(item)
            val searchQuery = if (parsedArtist.isNotBlank()) {
                "$parsedArtist $parsedTitle"
            } else {
                parsedTitle
            }.trim()

            if (searchQuery.isBlank()) return@withContext item

            val fetched = queryITunes(searchQuery, item.isVideo, parsedArtist, parsedTitle)
                ?: (if (!item.isVideo && parsedArtist.isNotBlank()) queryMusicBrainz(parsedArtist, parsedTitle) else null)
                ?: return@withContext item

            var resolvedArtUri = item.artworkUri
            if (forceRefresh || resolvedArtUri.isNullOrBlank()) {
                val remoteArt = fetched.artworkUrl
                if (!remoteArt.isNullOrBlank()) {
                    resolvedArtUri = downloadArtworkToCache(item.id, remoteArt) ?: resolvedArtUri
                }
            }

            val updatedTitle = if (forceRefresh || looksLikeRawFilename(item.title)) {
                fetched.title?.takeIf { it.isNotBlank() } ?: item.title
            } else {
                item.title
            }

            val updatedArtist = if (forceRefresh || item.artist.equals("unknown artist", ignoreCase = true)) {
                fetched.artist?.takeIf { it.isNotBlank() } ?: item.artist
            } else {
                item.artist
            }

            val updatedAlbum = if (
                forceRefresh ||
                item.album.equals("local library", ignoreCase = true) ||
                item.album.equals("local videos", ignoreCase = true)
            ) {
                fetched.album?.takeIf { it.isNotBlank() } ?: item.album
            } else {
                item.album
            }

            val updatedGenre = if (
                forceRefresh ||
                item.genre.equals("music", ignoreCase = true) ||
                item.genre.equals("video", ignoreCase = true)
            ) {
                fetched.genre?.takeIf { it.isNotBlank() } ?: item.genre
            } else {
                item.genre
            }

            val updatedDuration = if (item.durationMs <= 0L) {
                fetched.durationMs ?: item.durationMs
            } else {
                item.durationMs
            }

            item.copy(
                title = updatedTitle,
                artist = updatedArtist,
                album = updatedAlbum,
                genre = updatedGenre,
                durationMs = updatedDuration,
                artworkUri = resolvedArtUri,
                artworkResId = if (!resolvedArtUri.isNullOrBlank()) null else item.artworkResId
            )
        }

    private suspend fun queryITunes(query: String, isVideo: Boolean, artist: String, title: String): FetchedTrackInfo? {
        return runCatching {
            val media = if (isVideo) "musicVideo" else "music"
            val entity = if (isVideo) "musicVideo" else "song"
            val response = itunesApi.search(term = query, media = media, entity = entity, limit = 5)
            val best = response.results.firstOrNull { cleanTrackString(it.trackName.orEmpty()).equals(cleanTrackString(title), true) && artist.isNotBlank() && cleanTrackString(it.artistName.orEmpty()).equals(cleanTrackString(artist), true) }
                ?: return@runCatching null

            val hiResArt = best.artworkUrl100
                ?.replace("100x100bb", "600x600bb")
                ?.replace("100x100", "600x600")

            FetchedTrackInfo(
                title = best.trackName,
                artist = best.artistName,
                album = best.collectionName,
                genre = best.primaryGenreName,
                artworkUrl = hiResArt,
                durationMs = best.trackTimeMillis
            )
        }.getOrNull()
    }

    private suspend fun queryMusicBrainz(artist: String, title: String): FetchedTrackInfo? {
        return runCatching {
            val luceneQuery = buildString {
                append("recording:\"")
                append(title.replace("\"", ""))
                append("\"")
                if (artist.isNotBlank()) {
                    append(" AND artist:\"")
                    append(artist.replace("\"", ""))
                    append("\"")
                }
            }
            val resp = musicBrainzApi.searchRecordings(query = luceneQuery)
            val rec = resp.recordings.firstOrNull { cleanTrackString(it.title.orEmpty()).equals(cleanTrackString(title), true) && it.artistCredit.any { credit -> cleanTrackString(credit.name.orEmpty()).equals(cleanTrackString(artist), true) } } ?: return@runCatching null
            val release = rec.releases.firstOrNull()
            val artUrl = release?.id?.takeIf { it.isNotBlank() }?.let { mbid ->
                "https://coverartarchive.org/release/$mbid/front-500"
            }

            FetchedTrackInfo(
                title = rec.title,
                artist = rec.artistCredit.joinToString(", ") { it.name.orEmpty() }.ifBlank { null },
                album = release?.title,
                genre = rec.tags.firstOrNull()?.name,
                artworkUrl = artUrl,
                durationMs = rec.length
            )
        }.getOrNull()
    }

    private fun downloadArtworkToCache(itemId: String, imageUrl: String): String? {
        return runCatching {
            val req = Request.Builder()
                .url(imageUrl)
                .header("User-Agent", "ZHD2MediaPlayer/1.0")
                .build()
            okHttp.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val bytes = resp.body?.bytes() ?: return@runCatching null
                if (bytes.isEmpty()) return@runCatching null
                val outFile = File(context.filesDir, "web_art_${itemId.hashCode()}.jpg")
                FileOutputStream(outFile).use { it.write(bytes) }
                Uri.fromFile(outFile).toString()
            }
        }.getOrNull()
    }

    private fun parseQueryParts(item: ZuneMediaItem): Pair<String, String> {
        val rawTitle = cleanTrackString(item.title)
        val hasKnownArtist = !item.artist.equals("unknown artist", ignoreCase = true) &&
            item.artist.isNotBlank()

        if (hasKnownArtist) {
            return cleanTrackString(item.artist) to rawTitle
        }

        val dashSplit = rawTitle.split(" - ", limit = 2)
        return if (dashSplit.size == 2) {
            dashSplit[0].trim() to dashSplit[1].trim()
        } else {
            "" to rawTitle
        }
    }

    private fun cleanTrackString(raw: String): String {
        return raw
            .replace('_', ' ')
            .replace(Regex("^\\d{1,3}\\s*[.\\-)]\\s*"), "")
            .replace(Regex("\\[[^\\]]*]"), "")
            .replace(Regex("\\((official|audio|video|lyric|lyrics|remaster|remastered|hd|hq|320kbps)[^)]*\\)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun looksLikeRawFilename(title: String): Boolean {
        return title.contains('_') ||
            title.contains('[') ||
            Regex("^\\d{1,3}\\s*[.\\-)]").containsMatchIn(title) ||
            title.contains(" - ")
    }
}
