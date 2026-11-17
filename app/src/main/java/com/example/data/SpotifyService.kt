package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SpotifyAccountsApi {
    @FormUrlEncoded
    @POST("api/token")
    suspend fun exchangeCode(
        @Field("client_id") clientId: String,
        @Field("grant_type") grantType: String = "authorization_code",
        @Field("code") code: String,
        @Field("redirect_uri") redirectUri: String,
        @Field("code_verifier") codeVerifier: String
    ): SpotifyTokenResponse

    @FormUrlEncoded
    @POST("api/token")
    suspend fun refreshToken(
        @Field("client_id") clientId: String,
        @Field("grant_type") grantType: String = "refresh_token",
        @Field("refresh_token") refreshToken: String
    ): SpotifyTokenResponse
}

interface SpotifyWebApi {
    @GET("v1/me")
    suspend fun getMe(@Header("Authorization") bearer: String): SpotifyUserDto

    @GET("v1/me/playlists")
    suspend fun getMyPlaylists(
        @Header("Authorization") bearer: String,
        @Query("limit") limit: Int = 20
    ): SpotifyPlaylistsPageDto

    @GET("v1/me/tracks")
    suspend fun getSavedTracks(
        @Header("Authorization") bearer: String,
        @Query("limit") limit: Int = 30
    ): SpotifySavedTracksPageDto

    @GET("v1/playlists/{playlist_id}/tracks")
    suspend fun getPlaylistTracks(
        @Header("Authorization") bearer: String,
        @Path("playlist_id") playlistId: String,
        @Query("limit") limit: Int = 40
    ): SpotifyPlaylistTracksPageDto

    @GET("v1/search")
    suspend fun searchTracks(
        @Header("Authorization") bearer: String,
        @Query("q") query: String,
        @Query("type") type: String = "track",
        @Query("limit") limit: Int = 25
    ): SpotifySearchResponseDto
}

@JsonClass(generateAdapter = true)
data class SpotifyTokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String? = null,
    @Json(name = "expires_in") val expiresIn: Long = 3600L,
    @Json(name = "refresh_token") val refreshToken: String? = null
)

@JsonClass(generateAdapter = true)
data class SpotifyImageDto(
    val url: String? = null
)

@JsonClass(generateAdapter = true)
data class SpotifyUserDto(
    val id: String = "",
    @Json(name = "display_name") val displayName: String? = null,
    val product: String? = null,
    val images: List<SpotifyImageDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyPlaylistsPageDto(
    val items: List<SpotifyPlaylistDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyPlaylistDto(
    val id: String = "",
    val name: String = "",
    val owner: SpotifyOwnerDto? = null,
    val tracks: SpotifyTracksMetaDto? = null,
    val images: List<SpotifyImageDto> = emptyList(),
    @Json(name = "external_urls") val externalUrls: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class SpotifyOwnerDto(
    @Json(name = "display_name") val displayName: String? = null
)

@JsonClass(generateAdapter = true)
data class SpotifyTracksMetaDto(
    val total: Int = 0
)

@JsonClass(generateAdapter = true)
data class SpotifySavedTracksPageDto(
    val items: List<SpotifySavedTrackWrapperDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifySavedTrackWrapperDto(
    val track: SpotifyTrackDto? = null
)

@JsonClass(generateAdapter = true)
data class SpotifyPlaylistTracksPageDto(
    val items: List<SpotifyPlaylistTrackWrapperDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyPlaylistTrackWrapperDto(
    val track: SpotifyTrackDto? = null
)

@JsonClass(generateAdapter = true)
data class SpotifySearchResponseDto(
    val tracks: SpotifyTrackPageDto? = null
)

@JsonClass(generateAdapter = true)
data class SpotifyTrackPageDto(
    val items: List<SpotifyTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyTrackDto(
    val id: String = "",
    val name: String = "",
    @Json(name = "duration_ms") val durationMs: Long = 0L,
    @Json(name = "preview_url") val previewUrl: String? = null,
    val artists: List<SpotifyArtistDto> = emptyList(),
    val album: SpotifyAlbumDto? = null,
    @Json(name = "external_urls") val externalUrls: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class SpotifyArtistDto(
    val name: String = ""
)

@JsonClass(generateAdapter = true)
data class SpotifyAlbumDto(
    val name: String = "",
    val images: List<SpotifyImageDto> = emptyList()
)
