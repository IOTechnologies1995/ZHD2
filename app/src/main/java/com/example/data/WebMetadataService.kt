package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ITunesSearchApi {
    @GET("search")
    suspend fun search(
        @Query("term") term: String,
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 5
    ): ITunesSearchResponse
}

@JsonClass(generateAdapter = true)
data class ITunesSearchResponse(
    val resultCount: Int = 0,
    val results: List<ITunesTrackResult> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ITunesTrackResult(
    val trackName: String? = null,
    val artistName: String? = null,
    val collectionName: String? = null,
    val primaryGenreName: String? = null,
    val artworkUrl100: String? = null,
    val trackTimeMillis: Long? = null
)

interface MusicBrainzApi {
    @GET("recording")
    suspend fun searchRecordings(
        @Query("query") query: String,
        @Query("fmt") fmt: String = "json",
        @Query("limit") limit: Int = 3,
        @Header("User-Agent") userAgent: String = "ZHD2MediaPlayer/1.0 (android)"
    ): MusicBrainzRecordingSearchResponse
}

@JsonClass(generateAdapter = true)
data class MusicBrainzRecordingSearchResponse(
    val recordings: List<MusicBrainzRecording> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MusicBrainzRecording(
    val id: String = "",
    val title: String? = null,
    val length: Long? = null,
    @Json(name = "artist-credit") val artistCredit: List<MusicBrainzArtistCredit> = emptyList(),
    val releases: List<MusicBrainzRelease> = emptyList(),
    val tags: List<MusicBrainzTag> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MusicBrainzArtistCredit(
    val name: String? = null
)

@JsonClass(generateAdapter = true)
data class MusicBrainzRelease(
    val id: String = "",
    val title: String? = null
)

@JsonClass(generateAdapter = true)
data class MusicBrainzTag(
    val name: String? = null
)
