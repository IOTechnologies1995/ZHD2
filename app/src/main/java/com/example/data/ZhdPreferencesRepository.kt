package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.EqualizerPreset
import com.example.model.PandoraStation
import com.example.model.RadioStream
import com.example.model.ScreensaverConfig
import com.example.model.ScreensaverIdleTimeout
import com.example.model.ScreensaverStyle
import com.example.model.ZuneAccent
import com.example.model.ZuneBackgroundConfig
import com.example.model.ZuneBackgroundPreset
import com.example.model.ZuneFontStyle
import com.example.model.ZuneMediaItem
import com.example.model.ZuneUiStyle
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zhdDataStore: DataStore<Preferences> by preferencesDataStore(name = "zhd2_prefs")

data class SpotifyTokenBundle(
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtEpochSec: Long = 0L,
    val pkceVerifier: String = "",
    val pkceState: String = ""
)

class ZhdPreferencesRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val mediaListAdapter = moshi.adapter<List<ZuneMediaItem>>(
        Types.newParameterizedType(List::class.java, ZuneMediaItem::class.java)
    )
    private val pandoraListAdapter = moshi.adapter<List<PandoraStation>>(
        Types.newParameterizedType(List::class.java, PandoraStation::class.java)
    )
    private val streamListAdapter = moshi.adapter<List<RadioStream>>(
        Types.newParameterizedType(List::class.java, RadioStream::class.java)
    )

    private object Keys {
        val ACCENT = stringPreferencesKey("zune_accent")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val IMPORTED_MEDIA = stringPreferencesKey("imported_media_json")
        val FAVORITES = stringSetPreferencesKey("favorite_ids")
        val PINNED = stringSetPreferencesKey("pinned_ids")
        val RECENT_IDS = stringPreferencesKey("recent_ids_csv")
        val CUSTOM_PANDORA = stringPreferencesKey("custom_pandora_json")
        val CUSTOM_STREAMS = stringPreferencesKey("custom_streams_json")
        val SPOTIFY_ACCESS = stringPreferencesKey("spotify_access_token")
        val SPOTIFY_REFRESH = stringPreferencesKey("spotify_refresh_token")
        val SPOTIFY_EXPIRES = longPreferencesKey("spotify_expires_at")
        val SPOTIFY_VERIFIER = stringPreferencesKey("spotify_pkce_verifier")
        val SPOTIFY_STATE = stringPreferencesKey("spotify_pkce_state")
        val AUTO_FETCH_WEB_INFO = booleanPreferencesKey("auto_fetch_web_info")
        val FONT_STYLE = stringPreferencesKey("zune_font_style")
        val UI_STYLE = stringPreferencesKey("zune_ui_style")
        val SS_ENABLED = booleanPreferencesKey("ss_enabled")
        val SS_STYLE = stringPreferencesKey("ss_style")
        val SS_TIMEOUT = stringPreferencesKey("ss_timeout")
        val SS_CLOCK = booleanPreferencesKey("ss_clock")
        val SS_BACKDROP = booleanPreferencesKey("ss_backdrop")
        val SS_PROGRESS = booleanPreferencesKey("ss_progress")
        val SS_DIM = booleanPreferencesKey("ss_dim")
        val SS_KEEP_AWAKE = booleanPreferencesKey("ss_keep_awake")
        val BG_PRESET = stringPreferencesKey("zune_bg_preset")
        val BG_CUSTOM_PATH = stringPreferencesKey("zune_bg_custom_path")
        val BG_OPACITY = floatPreferencesKey("zune_bg_opacity")
    }

    val accentFlow: Flow<ZuneAccent> = context.zhdDataStore.data.map { prefs ->
        val raw = prefs[Keys.ACCENT]
        ZuneAccent.entries.firstOrNull { it.name == raw } ?: ZuneAccent.MAGENTA
    }

    val equalizerPresetFlow: Flow<EqualizerPreset> = context.zhdDataStore.data.map { prefs ->
        val raw = prefs[Keys.EQ_PRESET]
        EqualizerPreset.entries.firstOrNull { it.name == raw } ?: EqualizerPreset.FLAT
    }

    val importedMediaFlow: Flow<List<ZuneMediaItem>> = context.zhdDataStore.data.map { prefs ->
        val json = prefs[Keys.IMPORTED_MEDIA] ?: return@map emptyList()
        runCatching { mediaListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
    }

    val favoritesFlow: Flow<Set<String>> = context.zhdDataStore.data.map { prefs ->
        prefs[Keys.FAVORITES] ?: emptySet()
    }

    val pinnedIdsFlow: Flow<Set<String>> = context.zhdDataStore.data.map { prefs ->
        prefs[Keys.PINNED] ?: setOf("bundled_aurora", "bundled_neon")
    }

    val recentIdsFlow: Flow<List<String>> = context.zhdDataStore.data.map { prefs ->
        val csv = prefs[Keys.RECENT_IDS].orEmpty()
        if (csv.isBlank()) emptyList() else csv.split("|").filter { it.isNotBlank() }
    }

    val customPandoraStationsFlow: Flow<List<PandoraStation>> = context.zhdDataStore.data.map { prefs ->
        val json = prefs[Keys.CUSTOM_PANDORA] ?: return@map emptyList()
        runCatching { pandoraListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
    }

    val customRadioStreamsFlow: Flow<List<RadioStream>> = context.zhdDataStore.data.map { prefs ->
        val json = prefs[Keys.CUSTOM_STREAMS] ?: return@map emptyList()
        runCatching { streamListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
    }

    val spotifyTokenFlow: Flow<SpotifyTokenBundle> = context.zhdDataStore.data.map { prefs ->
        SpotifyTokenBundle(
            accessToken = prefs[Keys.SPOTIFY_ACCESS].orEmpty(),
            refreshToken = prefs[Keys.SPOTIFY_REFRESH].orEmpty(),
            expiresAtEpochSec = prefs[Keys.SPOTIFY_EXPIRES] ?: 0L,
            pkceVerifier = prefs[Keys.SPOTIFY_VERIFIER].orEmpty(),
            pkceState = prefs[Keys.SPOTIFY_STATE].orEmpty()
        )
    }

    val autoFetchWebInfoFlow: Flow<Boolean> = context.zhdDataStore.data.map { prefs ->
        prefs[Keys.AUTO_FETCH_WEB_INFO] ?: true
    }

    suspend fun setAutoFetchWebInfo(enabled: Boolean) {
        context.zhdDataStore.edit { it[Keys.AUTO_FETCH_WEB_INFO] = enabled }
    }

    val fontStyleFlow: Flow<ZuneFontStyle> = context.zhdDataStore.data.map { prefs ->
        val raw = prefs[Keys.FONT_STYLE]
        ZuneFontStyle.entries.firstOrNull { it.name == raw } ?: ZuneFontStyle.METRO_LIGHT
    }

    val uiStyleFlow: Flow<ZuneUiStyle> = context.zhdDataStore.data.map { prefs ->
        val raw = prefs[Keys.UI_STYLE]
        ZuneUiStyle.entries.firstOrNull { it.name == raw } ?: ZuneUiStyle.ZUNE_HD
    }

    suspend fun setFontStyle(style: ZuneFontStyle) {
        context.zhdDataStore.edit { it[Keys.FONT_STYLE] = style.name }
    }

    suspend fun setUiStyle(style: ZuneUiStyle) {
        context.zhdDataStore.edit { it[Keys.UI_STYLE] = style.name }
    }

    val screensaverConfigFlow: Flow<ScreensaverConfig> = context.zhdDataStore.data.map { prefs ->
        ScreensaverConfig(
            enabled = prefs[Keys.SS_ENABLED] ?: true,
            style = ScreensaverStyle.entries.firstOrNull { it.name == prefs[Keys.SS_STYLE] }
                ?: ScreensaverStyle.ZUNE_MARQUEE,
            timeout = ScreensaverIdleTimeout.entries.firstOrNull { it.name == prefs[Keys.SS_TIMEOUT] }
                ?: ScreensaverIdleTimeout.SEC_10,
            showClock = prefs[Keys.SS_CLOCK] ?: true,
            showAlbumArtBackdrop = prefs[Keys.SS_BACKDROP] ?: true,
            showProgressStrip = prefs[Keys.SS_PROGRESS] ?: true,
            dimMode = prefs[Keys.SS_DIM] ?: false,
            keepScreenAwake = prefs[Keys.SS_KEEP_AWAKE] ?: true
        )
    }

    suspend fun updateScreensaverConfig(transform: (ScreensaverConfig) -> ScreensaverConfig) {
        context.zhdDataStore.edit { prefs ->
            val current = ScreensaverConfig(
                enabled = prefs[Keys.SS_ENABLED] ?: true,
                style = ScreensaverStyle.entries.firstOrNull { it.name == prefs[Keys.SS_STYLE] }
                    ?: ScreensaverStyle.ZUNE_MARQUEE,
                timeout = ScreensaverIdleTimeout.entries.firstOrNull { it.name == prefs[Keys.SS_TIMEOUT] }
                    ?: ScreensaverIdleTimeout.SEC_10,
                showClock = prefs[Keys.SS_CLOCK] ?: true,
                showAlbumArtBackdrop = prefs[Keys.SS_BACKDROP] ?: true,
                showProgressStrip = prefs[Keys.SS_PROGRESS] ?: true,
                dimMode = prefs[Keys.SS_DIM] ?: false,
                keepScreenAwake = prefs[Keys.SS_KEEP_AWAKE] ?: true
            )
            val updated = transform(current)
            prefs[Keys.SS_ENABLED] = updated.enabled
            prefs[Keys.SS_STYLE] = updated.style.name
            prefs[Keys.SS_TIMEOUT] = updated.timeout.name
            prefs[Keys.SS_CLOCK] = updated.showClock
            prefs[Keys.SS_BACKDROP] = updated.showAlbumArtBackdrop
            prefs[Keys.SS_PROGRESS] = updated.showProgressStrip
            prefs[Keys.SS_DIM] = updated.dimMode
            prefs[Keys.SS_KEEP_AWAKE] = updated.keepScreenAwake
        }
    }

    val backgroundConfigFlow: Flow<ZuneBackgroundConfig> = context.zhdDataStore.data.map { prefs ->
        val rawPreset = prefs[Keys.BG_PRESET]
        val preset = ZuneBackgroundPreset.entries.firstOrNull { it.name == rawPreset }
            ?: ZuneBackgroundPreset.DEFAULT_ZUNE
        ZuneBackgroundConfig(
            preset = preset,
            customImagePath = prefs[Keys.BG_CUSTOM_PATH],
            opacity = (prefs[Keys.BG_OPACITY] ?: 0.34f).coerceIn(0.10f, 0.80f)
        )
    }

    suspend fun updateBackgroundConfig(transform: (ZuneBackgroundConfig) -> ZuneBackgroundConfig) {
        context.zhdDataStore.edit { prefs ->
            val rawPreset = prefs[Keys.BG_PRESET]
            val current = ZuneBackgroundConfig(
                preset = ZuneBackgroundPreset.entries.firstOrNull { it.name == rawPreset }
                    ?: ZuneBackgroundPreset.DEFAULT_ZUNE,
                customImagePath = prefs[Keys.BG_CUSTOM_PATH],
                opacity = (prefs[Keys.BG_OPACITY] ?: 0.34f).coerceIn(0.10f, 0.80f)
            )
            val updated = transform(current)
            prefs[Keys.BG_PRESET] = updated.preset.name
            if (updated.customImagePath.isNullOrBlank()) {
                prefs.remove(Keys.BG_CUSTOM_PATH)
            } else {
                prefs[Keys.BG_CUSTOM_PATH] = updated.customImagePath
            }
            prefs[Keys.BG_OPACITY] = updated.opacity.coerceIn(0.10f, 0.80f)
        }
    }

    suspend fun setAccent(accent: ZuneAccent) {
        context.zhdDataStore.edit { it[Keys.ACCENT] = accent.name }
    }

    suspend fun setEqualizerPreset(preset: EqualizerPreset) {
        context.zhdDataStore.edit { it[Keys.EQ_PRESET] = preset.name }
    }

    suspend fun saveImportedMedia(items: List<ZuneMediaItem>) {
        context.zhdDataStore.edit { prefs ->
            prefs[Keys.IMPORTED_MEDIA] = mediaListAdapter.toJson(items)
        }
    }

    suspend fun toggleFavorite(itemId: String) {
        context.zhdDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(itemId)) current.remove(itemId)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun togglePin(itemId: String) {
        context.zhdDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED]?.toMutableSet() ?: mutableSetOf("bundled_aurora", "bundled_neon")
            if (!current.add(itemId)) current.remove(itemId)
            prefs[Keys.PINNED] = current
        }
    }

    suspend fun recordRecent(itemId: String) {
        context.zhdDataStore.edit { prefs ->
            val existing = prefs[Keys.RECENT_IDS].orEmpty()
                .split("|")
                .filter { it.isNotBlank() && it != itemId }
            val updated = (listOf(itemId) + existing).take(16)
            prefs[Keys.RECENT_IDS] = updated.joinToString("|")
        }
    }

    suspend fun saveCustomPandoraStations(stations: List<PandoraStation>) {
        context.zhdDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_PANDORA] = pandoraListAdapter.toJson(stations)
        }
    }

    suspend fun saveCustomRadioStreams(streams: List<RadioStream>) {
        context.zhdDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_STREAMS] = streamListAdapter.toJson(streams)
        }
    }

    suspend fun savePkceChallenge(verifier: String, state: String) {
        context.zhdDataStore.edit { prefs ->
            prefs[Keys.SPOTIFY_VERIFIER] = verifier
            prefs[Keys.SPOTIFY_STATE] = state
        }
    }

    suspend fun saveSpotifyTokens(accessToken: String, refreshToken: String, expiresAtEpochSec: Long) {
        context.zhdDataStore.edit { prefs ->
            prefs[Keys.SPOTIFY_ACCESS] = accessToken
            if (refreshToken.isNotBlank()) prefs[Keys.SPOTIFY_REFRESH] = refreshToken
            prefs[Keys.SPOTIFY_EXPIRES] = expiresAtEpochSec
        }
    }

    suspend fun clearSpotifySession() {
        context.zhdDataStore.edit { prefs ->
            prefs.remove(Keys.SPOTIFY_ACCESS)
            prefs.remove(Keys.SPOTIFY_REFRESH)
            prefs.remove(Keys.SPOTIFY_EXPIRES)
            prefs.remove(Keys.SPOTIFY_VERIFIER)
            prefs.remove(Keys.SPOTIFY_STATE)
        }
    }
}
