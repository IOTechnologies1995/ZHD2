package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import com.example.BuildConfig
import com.example.R
import com.example.model.MediaSourceType
import com.example.model.SpotifyPlaylistSummary
import com.example.model.SpotifyProfile
import com.example.model.ZuneMediaItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

class SpotifyRepository(
    private val context: Context,
    private val prefs: ZhdPreferencesRepository
) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val accountsApi: SpotifyAccountsApi = Retrofit.Builder()
        .baseUrl("https://accounts.spotify.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(SpotifyAccountsApi::class.java)

    private val webApi: SpotifyWebApi = Retrofit.Builder()
        .baseUrl("https://api.spotify.com/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(SpotifyWebApi::class.java)

    fun isClientIdConfigured(): Boolean {
        val id = BuildConfig.SPOTIFY_CLIENT_ID
        return id.isNotBlank() && id != "MY_SPOTIFY_CLIENT_ID"
    }

    fun isSpotifyAppInstalled(): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo("com.spotify.music", 0)
            true
        }.getOrDefault(false)
    }

    suspend fun launchOAuthLogin(activityContext: Context): Boolean {
        if (!isClientIdConfigured()) return false

        val verifier = generateCodeVerifier()
        val challenge = generateCodeChallenge(verifier)
        val state = UUID.randomUUID().toString()
        prefs.savePkceChallenge(verifier, state)

        val authUri = Uri.parse("https://accounts.spotify.com/authorize").buildUpon()
            .appendQueryParameter("client_id", BuildConfig.SPOTIFY_CLIENT_ID)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("state", state)
            .appendQueryParameter(
                "scope",
                "user-read-private user-library-read playlist-read-private user-read-recently-played"
            )
            .build()

        val customTabs = CustomTabsIntent.Builder().setShowTitle(true).build()
        customTabs.launchUrl(activityContext, authUri)
        return true
    }

    suspend fun handleAuthCallback(callbackUri: Uri): Result<Unit> = runCatching {
        val error = callbackUri.getQueryParameter("error")
        if (!error.isNullOrBlank()) {
            error("Spotify authorization declined: $error")
        }
        val code = callbackUri.getQueryParameter("code")
            ?: error("Missing authorization code from Spotify")
        val returnedState = callbackUri.getQueryParameter("state")
        val saved = prefs.spotifyTokenFlow.first()
        if (saved.pkceState.isNotBlank() && returnedState != saved.pkceState) {
            error("Spotify state verification mismatch")
        }

        val tokenResp = accountsApi.exchangeCode(
            clientId = BuildConfig.SPOTIFY_CLIENT_ID,
            code = code,
            redirectUri = REDIRECT_URI,
            codeVerifier = saved.pkceVerifier
        )
        val expiresAt = (System.currentTimeMillis() / 1000L) + tokenResp.expiresIn
        prefs.saveSpotifyTokens(
            accessToken = tokenResp.accessToken,
            refreshToken = tokenResp.refreshToken.orEmpty(),
            expiresAtEpochSec = expiresAt
        )
    }

    private suspend fun requireValidAccessToken(): String {
        val bundle = prefs.spotifyTokenFlow.first()
        if (bundle.accessToken.isBlank()) error("Spotify not connected")
        val nowSec = System.currentTimeMillis() / 1000L
        if (nowSec < bundle.expiresAtEpochSec - 60L) {
            return bundle.accessToken
        }
        if (bundle.refreshToken.isNotBlank() && isClientIdConfigured()) {
            val refreshed = accountsApi.refreshToken(
                clientId = BuildConfig.SPOTIFY_CLIENT_ID,
                refreshToken = bundle.refreshToken
            )
            val newExpiry = nowSec + refreshed.expiresIn
            prefs.saveSpotifyTokens(
                accessToken = refreshed.accessToken,
                refreshToken = refreshed.refreshToken ?: bundle.refreshToken,
                expiresAtEpochSec = newExpiry
            )
            return refreshed.accessToken
        }
        return bundle.accessToken
    }

    suspend fun fetchProfile(): Result<SpotifyProfile> = runCatching {
        val token = requireValidAccessToken()
        val dto = webApi.getMe("Bearer $token")
        SpotifyProfile(
            id = dto.id,
            displayName = dto.displayName ?: dto.id,
            product = dto.product ?: "free",
            imageUrl = dto.images.firstOrNull()?.url
        )
    }

    suspend fun fetchPlaylists(): Result<List<SpotifyPlaylistSummary>> = runCatching {
        val token = requireValidAccessToken()
        webApi.getMyPlaylists("Bearer $token").items.map { dto ->
            SpotifyPlaylistSummary(
                id = dto.id,
                name = dto.name,
                ownerName = dto.owner?.displayName ?: "Spotify",
                trackCount = dto.tracks?.total ?: 0,
                imageUrl = dto.images.firstOrNull()?.url,
                externalUrl = dto.externalUrls["spotify"]
            )
        }
    }

    suspend fun fetchSavedTracks(): Result<List<ZuneMediaItem>> = runCatching {
        val token = requireValidAccessToken()
        webApi.getSavedTracks("Bearer $token").items.mapNotNull { it.track?.toZuneMediaItem() }
    }

    suspend fun fetchPlaylistTracks(playlistId: String): Result<List<ZuneMediaItem>> = runCatching {
        val token = requireValidAccessToken()
        webApi.getPlaylistTracks("Bearer $token", playlistId).items.mapNotNull { it.track?.toZuneMediaItem() }
    }

    suspend fun searchTracks(query: String): Result<List<ZuneMediaItem>> = runCatching {
        val token = requireValidAccessToken()
        webApi.searchTracks("Bearer $token", query).tracks?.items.orEmpty().map { it.toZuneMediaItem() }
    }

    suspend fun disconnect() {
        prefs.clearSpotifySession()
    }

    fun openInSpotifyOrBrowser(activityContext: Context, url: String = "https://open.spotify.com") {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching {
            activityContext.startActivity(intent)
        }.onFailure {
            CustomTabsIntent.Builder().build().launchUrl(activityContext, Uri.parse(url))
        }
    }

    private fun SpotifyTrackDto.toZuneMediaItem(): ZuneMediaItem {
        val artistNames = artists.joinToString(", ") { it.name }.ifBlank { "Spotify Artist" }
        val artUrl = album?.images?.firstOrNull()?.url
        val spotifyUrl = externalUrls["spotify"] ?: "https://open.spotify.com/track/$id"
        return ZuneMediaItem(
            id = "spotify_$id",
            title = name,
            artist = artistNames,
            album = album?.name ?: "Spotify",
            genre = "spotify",
            durationMs = if (!previewUrl.isNullOrBlank()) 30_000L else durationMs,
            uriString = previewUrl.orEmpty(),
            isVideo = false,
            formatLabel = if (!previewUrl.isNullOrBlank()) "SPOTIFY PREVIEW" else "SPOTIFY LINK",
            sourceType = MediaSourceType.SPOTIFY,
            artworkResId = if (artUrl == null) R.drawable.img_album_neon else null,
            artworkUri = artUrl,
            externalDeepLink = spotifyUrl,
            dateAdded = System.currentTimeMillis()
        )
    }

    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(64)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun generateCodeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    companion object {
        const val REDIRECT_URI = "zhd2://spotify-callback"
    }
}
