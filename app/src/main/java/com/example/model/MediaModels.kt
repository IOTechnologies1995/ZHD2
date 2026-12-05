package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ZuneCobalt
import com.example.ui.theme.ZuneCyan
import com.example.ui.theme.ZuneLime
import com.example.ui.theme.ZuneMagenta
import com.example.ui.theme.ZuneOrange
import com.squareup.moshi.JsonClass

enum class MediaSourceType {
    BUNDLED_AUDIO,
    LOCAL_FILE,
    SPOTIFY,
    PANDORA,
    STREAM_URL
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class ZuneAccent(
    val displayName: String,
    val primaryColor: Color,
    val secondaryColor: Color
) {
    MAGENTA("zune magenta", ZuneMagenta, ZuneOrange),
    ORANGE("zune orange", ZuneOrange, ZuneMagenta),
    CYAN("metro cyan", ZuneCyan, ZuneCobalt),
    LIME("metro lime", ZuneLime, ZuneCyan),
    COBALT("metro cobalt", ZuneCobalt, ZuneMagenta)
}

enum class ZuneFontStyle(val displayName: String, val subtitle: String) {
    METRO_LIGHT("metro light", "Clean geometric Zune HD & WP7 look"),
    ZUNE_TECH("zune tech", "Sharp architectural Space Grotesk"),
    HUMANIST_SOFT("humanist classic", "Warm Zune Desktop Plus Jakarta Sans"),
    DIGITAL_MONO("digital mono", "Retro hardware JetBrains Mono")
}

enum class ZuneUiStyle(val displayName: String, val subtitle: String) {
    ZUNE_CLASSIC("original zune os", "2007 Zune 30/80 twist list & warm espresso"),
    ZUNE_HD("zune hd os", "2009 OLED panorama & mega lowercase type"),
    WINDOWS_8_METRO("windows 8 metro", "2012 Start Screen solid Live Tile grid")
}

enum class ScreensaverStyle(val displayName: String, val subtitle: String) {
    HERITAGE_DESKTOP("heritage desktop", "Rotating album wall and featured track"),
    HERITAGE_HD("heritage hd", "Oversized kinetic artist typography"),
    ZUNE_MARQUEE("zune hd marquee", "Gliding giant artist & track kinetic typography"),
    ALBUM_DRIFT("album drift", "Floating album cover across pitch-black OLED"),
    AURORA_SPECTRUM("aurora wave", "Animated Zune ribbon waves & centered title")
}

enum class ScreensaverIdleTimeout(val displayName: String, val delayMs: Long) {
    SEC_5("5 sec", 5_000L),
    SEC_10("10 sec", 10_000L),
    SEC_20("20 sec", 20_000L),
    SEC_30("30 sec", 30_000L),
    SEC_60("1 min", 60_000L)
}

data class ScreensaverConfig(
    val enabled: Boolean = true,
    val style: ScreensaverStyle = ScreensaverStyle.ZUNE_MARQUEE,
    val timeout: ScreensaverIdleTimeout = ScreensaverIdleTimeout.SEC_10,
    val showClock: Boolean = true,
    val showAlbumArtBackdrop: Boolean = true,
    val showProgressStrip: Boolean = true,
    val dimMode: Boolean = false,
    val keepScreenAwake: Boolean = true
)

enum class ZuneBackgroundPreset(val displayName: String, val subtitle: String) {
    DEFAULT_ZUNE("zune silhouette", "Classic dark Zune HD monochrome stage"),
    PURE_BLACK("oled black", "Pure pitch-black high-contrast canvas"),
    NEON_SYNTH("neon horizon", "Warm magenta & sunset synth backdrop"),
    INDIE_WASH("indie dusk", "Moody atmospheric dusk tones"),
    RADIO_GRID("metro wave", "Deep teal & electric cyan glow"),
    ALBUM_ART("album artwork", "Artwork from the current track"),
    CUSTOM_PHOTO("custom photo", "Your chosen device wallpaper")
}

data class ZuneBackgroundConfig(
    val preset: ZuneBackgroundPreset = ZuneBackgroundPreset.DEFAULT_ZUNE,
    val customImagePath: String? = null,
    val opacity: Float = 0.34f
)

enum class EqualizerPreset(val displayName: String, val bandLevelsMb: List<Short>) {
    FLAT("flat", listOf(0, 0, 0, 0, 0)),
    ACOUSTIC("acoustic", listOf(250, 150, 50, 200, 300)),
    ELECTRONIC("electronic", listOf(400, 200, -100, 250, 450)),
    ROCK("rock", listOf(350, 150, -50, 200, 350)),
    BASS_BOOST("bass boost", listOf(600, 350, 50, 0, 0)),
    VOCAL("vocal", listOf(-150, 100, 350, 300, 100))
}

@JsonClass(generateAdapter = true)
data class ZuneMediaItem(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "Single",
    val genre: String = "Audio",
    val durationMs: Long = 0L,
    val uriString: String,
    val isVideo: Boolean = false,
    val formatLabel: String = "AUDIO",
    val sourceType: MediaSourceType = MediaSourceType.LOCAL_FILE,
    val artworkResId: Int? = null,
    val artworkUri: String? = null,
    val externalDeepLink: String? = null,
    val dateAdded: Long = 0L
)

@JsonClass(generateAdapter = true)
data class PandoraStation(
    val id: String,
    val name: String,
    val subtitle: String,
    val genre: String,
    val stationUrl: String,
    val isCustom: Boolean = false
)

@JsonClass(generateAdapter = true)
data class RadioStream(
    val id: String,
    val name: String,
    val description: String,
    val streamUrl: String,
    val formatLabel: String = "STREAM"
)

data class SpotifyPlaylistSummary(
    val id: String,
    val name: String,
    val ownerName: String,
    val trackCount: Int,
    val imageUrl: String?,
    val externalUrl: String?
)

data class SpotifyProfile(
    val id: String,
    val displayName: String,
    val product: String,
    val imageUrl: String?
)

data class PlaybackUiState(
    val currentItem: ZuneMediaItem? = null,
    val queue: List<ZuneMediaItem> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val audioSessionId: Int = 0,
    val playbackError: String? = null
)
