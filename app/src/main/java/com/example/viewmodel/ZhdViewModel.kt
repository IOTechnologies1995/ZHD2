package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import com.example.data.LocalMediaRepository
import com.example.data.MediaInfoFetcher
import com.example.data.PandoraRepository
import com.example.data.SpotifyRepository
import com.example.data.ZhdPreferencesRepository
import com.example.model.EqualizerPreset
import com.example.model.PandoraStation
import com.example.model.PlaybackUiState
import com.example.model.RadioStream
import com.example.model.ScreensaverConfig
import com.example.model.SpotifyPlaylistSummary
import com.example.model.SpotifyProfile
import com.example.model.ZuneAccent
import com.example.model.ZuneBackgroundConfig
import com.example.model.ZuneBackgroundPreset
import com.example.model.ZuneFontStyle
import com.example.model.ZuneMediaItem
import com.example.model.ZuneUiStyle
import com.example.player.ZhdPlayerManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class SpotifyUiState(
    val isClientIdConfigured: Boolean = false,
    val isSpotifyAppInstalled: Boolean = false,
    val isConnected: Boolean = false,
    val isLoading: Boolean = false,
    val profile: SpotifyProfile? = null,
    val playlists: List<SpotifyPlaylistSummary> = emptyList(),
    val savedTracks: List<ZuneMediaItem> = emptyList(),
    val selectedPlaylist: SpotifyPlaylistSummary? = null,
    val playlistTracks: List<ZuneMediaItem> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<ZuneMediaItem> = emptyList(),
    val errorMessage: String? = null
)

data class PandoraUiState(
    val isPandoraAppInstalled: Boolean = false,
    val stations: List<PandoraStation> = emptyList(),
    val customStreams: List<RadioStream> = emptyList()
)

class ZhdViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = ZhdPreferencesRepository(application)
    private val localMediaRepo = LocalMediaRepository(application)
    private val mediaInfoFetcher = MediaInfoFetcher(application)
    private val spotifyRepo = SpotifyRepository(application, prefsRepo)
    private val pandoraRepo = PandoraRepository(application)
    private val playerManager = ZhdPlayerManager(application, viewModelScope)

    val playbackState: StateFlow<PlaybackUiState> = playerManager.state
    val activePlayer: StateFlow<Player?> = playerManager.activePlayer

    val accent: StateFlow<ZuneAccent> = prefsRepo.accentFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ZuneAccent.MAGENTA)

    val fontStyle: StateFlow<ZuneFontStyle> = prefsRepo.fontStyleFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ZuneFontStyle.METRO_LIGHT)

    val uiStyle: StateFlow<ZuneUiStyle> = prefsRepo.uiStyleFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ZuneUiStyle.ZUNE_HD)

    val screensaverConfig: StateFlow<ScreensaverConfig> = prefsRepo.screensaverConfigFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ScreensaverConfig())

    val backgroundConfig: StateFlow<ZuneBackgroundConfig> = prefsRepo.backgroundConfigFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ZuneBackgroundConfig())

    val equalizerPreset: StateFlow<EqualizerPreset> = prefsRepo.equalizerPresetFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, EqualizerPreset.FLAT)

    private val bundledTracks = localMediaRepo.getBundledTracks()

    val importedMedia: StateFlow<List<ZuneMediaItem>> = prefsRepo.importedMediaFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val discoveredMusic = MutableStateFlow<List<ZuneMediaItem>>(emptyList())
    private var discoveryJob: kotlinx.coroutines.Job? = null

    fun refreshDeviceMusic() {
        if (discoveryJob?.isActive == true) return
        discoveryJob = viewModelScope.launch {
            val cache = getApplication<Application>().getSharedPreferences("discovered_metadata", Context.MODE_PRIVATE)
            val adapter = com.squareup.moshi.Moshi.Builder().addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory()).build().adapter(ZuneMediaItem::class.java)
            val scanned = localMediaRepo.discoverMusic(discoveredMusic.value).orEmpty()
            discoveredMusic.value = scanned.map { item ->
                runCatching { cache.getString(item.id, null)?.let { adapter.fromJson(it) } }.getOrNull()?.takeIf { it.uriString == item.uriString } ?: item
            }
            if (prefsRepo.autoFetchWebInfoFlow.first()) {
                enrichImportedItems(discoveredMusic.value, forceRefresh = false)
            }
        }
    }

    val audioLibrary: StateFlow<List<ZuneMediaItem>> = combine(importedMedia, discoveredMusic) { imported, discovered ->
            (imported.filter { !it.isVideo } + discovered + bundledTracks)
                .distinctBy { listOf(it.title.lowercase(), it.artist.lowercase(), it.album.lowercase(), it.durationMs.toString(), it.formatLabel) }
                .sortedBy { it.title.lowercase() }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, bundledTracks)

    val videoLibrary: StateFlow<List<ZuneMediaItem>> = importedMedia
        .map { imported ->
            imported.filter { it.isVideo }.sortedBy { it.title.lowercase() }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favorites: StateFlow<Set<String>> = prefsRepo.favoritesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val pinnedIds: StateFlow<Set<String>> = prefsRepo.pinnedIdsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, setOf("bundled_aurora", "bundled_neon"))

    private val recentIds: StateFlow<List<String>> = prefsRepo.recentIdsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allKnownMedia: StateFlow<List<ZuneMediaItem>> = combine(
        audioLibrary,
        videoLibrary,
        prefsRepo.customRadioStreamsFlow
    ) { audio, video, streams ->
        val streamItems = streams.map { pandoraRepo.radioStreamToMediaItem(it) }
        (audio + video + streamItems).distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, bundledTracks)

    val pinnedItems: StateFlow<List<ZuneMediaItem>> = combine(allKnownMedia, pinnedIds) { all, pins ->
        all.filter { it.id in pins }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val recentItems: StateFlow<List<ZuneMediaItem>> = combine(allKnownMedia, recentIds) { all, recents ->
        val byId = all.associateBy { it.id }
        recents.mapNotNull { byId[it] }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _spotifyState = MutableStateFlow(
        SpotifyUiState(
            isClientIdConfigured = spotifyRepo.isClientIdConfigured(),
            isSpotifyAppInstalled = spotifyRepo.isSpotifyAppInstalled()
        )
    )
    val spotifyState: StateFlow<SpotifyUiState> = _spotifyState.asStateFlow()

    val pandoraState: StateFlow<PandoraUiState> = combine(
        prefsRepo.customPandoraStationsFlow,
        prefsRepo.customRadioStreamsFlow
    ) { customStations, customStreams ->
        PandoraUiState(
            isPandoraAppInstalled = pandoraRepo.isPandoraAppInstalled(),
            stations = customStations + pandoraRepo.getDefaultStations(),
            customStreams = customStreams
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        PandoraUiState(
            isPandoraAppInstalled = pandoraRepo.isPandoraAppInstalled(),
            stations = pandoraRepo.getDefaultStations()
        )
    )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _metadataProgress = MutableStateFlow("")
    val metadataProgress = _metadataProgress.asStateFlow()
    private val _isFetchingWebInfo = MutableStateFlow(false)
    val isFetchingWebInfo: StateFlow<Boolean> = _isFetchingWebInfo.asStateFlow()

    val autoFetchWebInfo: StateFlow<Boolean> = prefsRepo.autoFetchWebInfoFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        playerManager.connect()
        viewModelScope.launch {
            prefsRepo.equalizerPresetFlow.collect { preset ->
                playerManager.applyEqualizerPreset(preset)
            }
        }
    }

    override fun onCleared() {
        playerManager.disconnect()
        super.onCleared()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearPlaybackError() {
        playerManager.clearError()
    }

    fun importFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val extracted = localMediaRepo.importDocumentUris(uris)
            if (extracted.isEmpty()) {
                _statusMessage.value = "No supported audio or video files found."
                return@launch
            }
            val current = prefsRepo.importedMediaFlow.first()
            val merged = (extracted + current).distinctBy { it.id }
            prefsRepo.saveImportedMedia(merged)
            _statusMessage.value = "Imported ${extracted.size} media file${if (extracted.size == 1) "" else "s"}."
            if (autoFetchWebInfo.value) {
                enrichImportedItems(extracted, forceRefresh = false)
            }
        }
    }

    fun importFolder(treeUri: Uri) {
        viewModelScope.launch {
            val extracted = localMediaRepo.importFolderTree(treeUri)
            if (extracted.isEmpty()) {
                _statusMessage.value = "No supported media files found in selected folder."
                return@launch
            }
            val current = prefsRepo.importedMediaFlow.first()
            val merged = (extracted + current).distinctBy { it.id }
            prefsRepo.saveImportedMedia(merged)
            _statusMessage.value = "Added ${extracted.size} files from folder."
            if (autoFetchWebInfo.value) {
                enrichImportedItems(extracted, forceRefresh = false)
            }
        }
    }

    fun handleIncomingMediaUri(uri: Uri) {
        viewModelScope.launch {
            val item = localMediaRepo.extractMediaItem(uri)
            if (item != null) {
                val current = prefsRepo.importedMediaFlow.first()
                val merged = (listOf(item) + current).distinctBy { it.id }
                prefsRepo.saveImportedMedia(merged)
                playItem(item, listOf(item))
                if (autoFetchWebInfo.value) {
                    enrichImportedItems(listOf(item), forceRefresh = false)
                }
            } else {
                _statusMessage.value = "Could not open media URI."
            }
        }
    }

    fun setAutoFetchWebInfo(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAutoFetchWebInfo(enabled)
        }
    }

    fun fetchWebInfoForItem(item: ZuneMediaItem) {
        viewModelScope.launch {
            enrichImportedItems(listOf(item), forceRefresh = true)
        }
    }

    fun fetchWebInfoForAllImported() {
        viewModelScope.launch {
            discoveryJob?.join()
            val current = (prefsRepo.importedMediaFlow.first() + discoveredMusic.value).distinctBy { it.id }
            if (current.isEmpty()) {
                _statusMessage.value = "No local media files to update."
                return@launch
            }
            enrichImportedItems(current, forceRefresh = true)
        }
    }

    private suspend fun enrichImportedItems(targets: List<ZuneMediaItem>, forceRefresh: Boolean) {
        if (targets.isEmpty() || _isFetchingWebInfo.value) return
        _isFetchingWebInfo.value = true
        _metadataProgress.value = "0 / ${targets.size} scanned"
        var updatedCount = 0
        var scanned = 0
        val cache = getApplication<Application>().getSharedPreferences("discovered_metadata", Context.MODE_PRIVATE)
        val adapter = com.squareup.moshi.Moshi.Builder().addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory()).build().adapter(ZuneMediaItem::class.java)
        try {
            for (target in targets) {
                val enriched = mediaInfoFetcher.enrichItem(target, forceRefresh = forceRefresh)
                if (enriched != target) {
                    if (discoveredMusic.value.any { it.id == target.id && it.uriString == target.uriString }) {
                        cache.edit().putString(target.id, adapter.toJson(enriched)).apply()
                        discoveredMusic.update { list -> list.map { if (it.id == target.id && it.uriString == target.uriString) enriched else it } }
                    }
                    val latest = prefsRepo.importedMediaFlow.first()
                    if (latest.any { it.id == target.id && it.uriString == target.uriString }) {
                        prefsRepo.saveImportedMedia(latest.map { if (it.id == target.id && it.uriString == target.uriString) enriched else it })
                    }
                    updatedCount++
                }
                scanned++
                _metadataProgress.value = "$scanned / ${targets.size} scanned • $updatedCount updated"
                if (scanned < targets.size) kotlinx.coroutines.delay(1500L)
            }
            _statusMessage.value = "Scanned $scanned files: $updatedCount updated, ${scanned - updatedCount} unchanged or unmatched."
        } finally {
            _isFetchingWebInfo.value = false
        }
    }

    fun removeImportedItem(itemId: String) {
        viewModelScope.launch {
            val current = prefsRepo.importedMediaFlow.first()
            prefsRepo.saveImportedMedia(current.filterNot { it.id == itemId })
        }
    }

    fun playItem(item: ZuneMediaItem, contextList: List<ZuneMediaItem> = audioLibrary.value) {
        if (item.uriString.isBlank()) {
            _statusMessage.value = "No direct stream preview available — opening in ${item.sourceType.name.lowercase()}."
            return
        }
        val playableList = contextList.filter { it.uriString.isNotBlank() }.ifEmpty { listOf(item) }
        val idx = playableList.indexOfFirst { it.id == item.id }.takeIf { it >= 0 } ?: 0
        playerManager.playQueue(playableList, idx)
        viewModelScope.launch {
            prefsRepo.recordRecent(item.id)
        }
    }

    fun addToQueue(item: ZuneMediaItem) {
        if (item.uriString.isBlank()) {
            _statusMessage.value = "This track requires external playback in Spotify."
            return
        }
        playerManager.addToQueue(item)
        _statusMessage.value = "Added \"${item.title}\" to queue."
    }

    fun playQueueIndex(index: Int) = playerManager.seekToQueueIndex(index)
    fun togglePlayPause() = playerManager.togglePlayPause()
    fun seekTo(positionMs: Long) = playerManager.seekTo(positionMs)
    fun next() = playerManager.next()
    fun previous() = playerManager.previous()
    fun toggleShuffle() = playerManager.toggleShuffle()
    fun cycleRepeat() = playerManager.cycleRepeat()
    fun setPlaybackSpeed(speed: Float) = playerManager.setPlaybackSpeed(speed)

    fun toggleFavorite(itemId: String) {
        viewModelScope.launch { prefsRepo.toggleFavorite(itemId) }
    }

    fun togglePin(itemId: String) {
        viewModelScope.launch { prefsRepo.togglePin(itemId) }
    }

    fun setAccent(accent: ZuneAccent) {
        viewModelScope.launch { prefsRepo.setAccent(accent) }
    }

    fun setFontStyle(style: ZuneFontStyle) {
        viewModelScope.launch { prefsRepo.setFontStyle(style) }
    }

    fun setUiStyle(style: ZuneUiStyle) {
        viewModelScope.launch { prefsRepo.setUiStyle(style) }
    }

    fun updateScreensaverConfig(transform: (ScreensaverConfig) -> ScreensaverConfig) {
        viewModelScope.launch { prefsRepo.updateScreensaverConfig(transform) }
    }

    fun selectBackgroundPreset(preset: ZuneBackgroundPreset) {
        viewModelScope.launch {
            prefsRepo.updateBackgroundConfig { current ->
                if (preset == ZuneBackgroundPreset.CUSTOM_PHOTO && current.customImagePath.isNullOrBlank()) {
                    current
                } else {
                    current.copy(preset = preset)
                }
            }
        }
    }

    fun setBackgroundOpacity(opacity: Float) {
        viewModelScope.launch {
            prefsRepo.updateBackgroundConfig { it.copy(opacity = opacity.coerceIn(0.10f, 0.80f)) }
        }
    }

    fun importCustomBackground(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val app = getApplication<Application>()
                    val dir = File(app.filesDir, "zune_backgrounds").apply { mkdirs() }
                    dir.listFiles()?.forEach { it.delete() }
                    val destFile = File(dir, "bg_${System.currentTimeMillis()}.jpg")
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@runCatching null
                    destFile.absolutePath
                }.getOrNull()
            }

            if (savedPath != null) {
                prefsRepo.updateBackgroundConfig {
                    it.copy(
                        preset = ZuneBackgroundPreset.CUSTOM_PHOTO,
                        customImagePath = savedPath
                    )
                }
                _statusMessage.value = "Custom Zune background applied."
            } else {
                _statusMessage.value = "Could not load selected image."
            }
        }
    }

    fun clearCustomBackground() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(getApplication<Application>().filesDir, "zune_backgrounds")
                    dir.listFiles()?.forEach { it.delete() }
                }
            }
            prefsRepo.updateBackgroundConfig {
                it.copy(
                    preset = ZuneBackgroundPreset.DEFAULT_ZUNE,
                    customImagePath = null
                )
            }
            _statusMessage.value = "Background reset to default Zune silhouette."
        }
    }

    fun setEqualizerPreset(preset: EqualizerPreset) {
        viewModelScope.launch {
            prefsRepo.setEqualizerPreset(preset)
            playerManager.applyEqualizerPreset(preset)
        }
    }

    // --- Spotify Actions ---

    fun connectSpotify(activityContext: Context) {
        viewModelScope.launch {
            val launched = spotifyRepo.launchOAuthLogin(activityContext)
            if (!launched) {
                _spotifyState.update {
                    it.copy(
                        errorMessage = "Configure SPOTIFY_CLIENT_ID in the AI Studio Secrets panel to enable OAuth login, or tap Open Spotify below."
                    )
                }
            }
        }
    }

    fun handleSpotifyCallback(uri: Uri) {
        viewModelScope.launch {
            _spotifyState.update { it.copy(isLoading = true, errorMessage = null) }
            spotifyRepo.handleAuthCallback(uri)
                .onSuccess {
                    refreshSpotifyData()
                    _statusMessage.value = "Connected to Spotify."
                }
                .onFailure { err ->
                    _spotifyState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: "Spotify sign-in failed."
                        )
                    }
                }
        }
    }

    fun refreshSpotifyData() {
        viewModelScope.launch {
            _spotifyState.update { it.copy(isLoading = true, errorMessage = null) }
            val profileRes = spotifyRepo.fetchProfile()
            val playlistsRes = spotifyRepo.fetchPlaylists()
            val savedRes = spotifyRepo.fetchSavedTracks()

            _spotifyState.update { state ->
                state.copy(
                    isLoading = false,
                    profile = profileRes.getOrNull() ?: state.profile,
                    playlists = playlistsRes.getOrDefault(state.playlists),
                    savedTracks = savedRes.getOrDefault(state.savedTracks),
                    errorMessage = profileRes.exceptionOrNull()?.localizedMessage
                )
            }
        }
    }

    fun openSpotifyPlaylist(playlist: SpotifyPlaylistSummary) {
        viewModelScope.launch {
            _spotifyState.update {
                it.copy(isLoading = true, selectedPlaylist = playlist, errorMessage = null)
            }
            spotifyRepo.fetchPlaylistTracks(playlist.id)
                .onSuccess { tracks ->
                    _spotifyState.update { it.copy(isLoading = false, playlistTracks = tracks) }
                }
                .onFailure { err ->
                    _spotifyState.update {
                        it.copy(isLoading = false, errorMessage = err.localizedMessage)
                    }
                }
        }
    }

    fun clearSelectedSpotifyPlaylist() {
        _spotifyState.update { it.copy(selectedPlaylist = null, playlistTracks = emptyList()) }
    }

    fun searchSpotify(query: String) {
        _spotifyState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            _spotifyState.update { it.copy(searchResults = emptyList()) }
            return
        }
        viewModelScope.launch {
            _spotifyState.update { it.copy(isLoading = true, errorMessage = null) }
            spotifyRepo.searchTracks(query)
                .onSuccess { tracks ->
                    _spotifyState.update { it.copy(isLoading = false, searchResults = tracks) }
                }
                .onFailure { err ->
                    _spotifyState.update {
                        it.copy(isLoading = false, errorMessage = err.localizedMessage)
                    }
                }
        }
    }

    fun disconnectSpotify() {
        viewModelScope.launch {
            spotifyRepo.disconnect()
            _spotifyState.value = SpotifyUiState(
                isClientIdConfigured = spotifyRepo.isClientIdConfigured(),
                isSpotifyAppInstalled = spotifyRepo.isSpotifyAppInstalled(),
                isConnected = false
            )
            _statusMessage.value = "Disconnected Spotify."
        }
    }

    fun openSpotifyExternal(activityContext: Context, url: String = "https://open.spotify.com") {
        spotifyRepo.openInSpotifyOrBrowser(activityContext, url)
    }

    // --- Pandora & Direct Radio Streams ---

    fun launchPandoraStation(activityContext: Context, stationUrl: String) {
        pandoraRepo.launchPandoraStation(activityContext, stationUrl)
    }

    fun searchPandora(activityContext: Context, query: String) {
        if (query.isBlank()) return
        pandoraRepo.searchPandora(activityContext, query)
    }

    fun addCustomPandoraStation(name: String, genre: String, url: String) {
        if (name.isBlank() || url.isBlank()) return
        val normalizedUrl = if (url.startsWith("http://") || url.startsWith("https://")) url.trim()
        else "https://${url.trim()}"
        viewModelScope.launch {
            val current = prefsRepo.customPandoraStationsFlow.first()
            val newStation = PandoraStation(
                id = "custom_pandora_${UUID.randomUUID()}",
                name = name.trim().lowercase(),
                subtitle = "pinned pandora station • ${genre.ifBlank { "custom" }.lowercase()}",
                genre = genre.ifBlank { "custom" }.lowercase(),
                stationUrl = normalizedUrl,
                isCustom = true
            )
            prefsRepo.saveCustomPandoraStations(listOf(newStation) + current)
            _statusMessage.value = "Pinned Pandora station \"${newStation.name}\"."
        }
    }

    fun removeCustomPandoraStation(stationId: String) {
        viewModelScope.launch {
            val current = prefsRepo.customPandoraStationsFlow.first()
            prefsRepo.saveCustomPandoraStations(current.filterNot { it.id == stationId })
        }
    }

    fun addAndPlayRadioStream(name: String, description: String, url: String) {
        if (url.isBlank()) return
        val cleanUrl = url.trim()
        val cleanName = name.ifBlank { cleanUrl.substringAfterLast('/').ifBlank { "live radio stream" } }
        val ext = cleanUrl.substringBefore('?').substringAfterLast('.', "").uppercase()
        val formatLabel = if (ext in setOf("MP3", "AAC", "OGG", "FLAC", "M3U8", "OPUS", "WAV")) ext else "STREAM"

        val stream = RadioStream(
            id = UUID.randomUUID().toString(),
            name = cleanName.lowercase(),
            description = description.ifBlank { cleanUrl },
            streamUrl = cleanUrl,
            formatLabel = formatLabel
        )
        viewModelScope.launch {
            val current = prefsRepo.customRadioStreamsFlow.first()
            prefsRepo.saveCustomRadioStreams(listOf(stream) + current)
            val mediaItem = pandoraRepo.radioStreamToMediaItem(stream)
            playItem(mediaItem, listOf(mediaItem))
        }
    }

    fun playRadioStream(stream: RadioStream) {
        val item = pandoraRepo.radioStreamToMediaItem(stream)
        val allStreamItems = pandoraState.value.customStreams.map { pandoraRepo.radioStreamToMediaItem(it) }
        playItem(item, allStreamItems)
    }

    fun removeCustomRadioStream(streamId: String) {
        viewModelScope.launch {
            val current = prefsRepo.customRadioStreamsFlow.first()
            prefsRepo.saveCustomRadioStreams(current.filterNot { it.id == streamId })
        }
    }
}
