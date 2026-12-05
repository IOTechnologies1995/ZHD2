package com.example.data

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.example.R
import com.example.model.MediaSourceType
import com.example.model.ZuneMediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class LocalMediaRepository(private val context: Context) {

    suspend fun discoverMusic(previous: List<ZuneMediaItem>): List<ZuneMediaItem>? = withContext(Dispatchers.IO) {
        val collection = android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val idColumn = android.provider.MediaStore.Audio.Media._ID
        val known = previous.associateBy { it.uriString }
        try {
            val found = mutableListOf<ZuneMediaItem>()
            context.contentResolver.query(collection, arrayOf(idColumn),
                "${android.provider.MediaStore.Audio.Media.IS_MUSIC} != 0", null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    val uri = android.content.ContentUris.withAppendedId(collection, cursor.getLong(0))
                    (known[uri.toString()] ?: runCatching { extractMediaItem(uri) }.getOrNull())?.let { found.add(it) }
                }
            } ?: return@withContext null
            found
        } catch (_: SecurityException) { null }
    }

    fun getBundledTracks(): List<ZuneMediaItem> = listOf(
        ZuneMediaItem(
            id = "bundled_aurora",
            title = "aurora drift",
            artist = "glass prism",
            album = "zune sessions '09",
            genre = "ambient synth",
            durationMs = 16000L,
            uriString = "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.zune_aurora_drift}",
            isVideo = false,
            formatLabel = "WAV",
            sourceType = MediaSourceType.BUNDLED_AUDIO,
            artworkResId = R.drawable.img_album_neon,
            dateAdded = 1L
        ),
        ZuneMediaItem(
            id = "bundled_neon",
            title = "neon pulse",
            artist = "analog boulevard",
            album = "redmond nights",
            genre = "synthwave",
            durationMs = 16000L,
            uriString = "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.zune_neon_pulse}",
            isVideo = false,
            formatLabel = "WAV",
            sourceType = MediaSourceType.BUNDLED_AUDIO,
            artworkResId = R.drawable.img_album_indie,
            dateAdded = 2L
        ),
        ZuneMediaItem(
            id = "bundled_midnight",
            title = "midnight static",
            artist = "velvet telemetry",
            album = "signal & noise",
            genre = "electronic",
            durationMs = 16000L,
            uriString = "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.zune_midnight_lofi}",
            isVideo = false,
            formatLabel = "WAV",
            sourceType = MediaSourceType.BUNDLED_AUDIO,
            artworkResId = R.drawable.img_album_radio,
            dateAdded = 3L
        )
    )

    suspend fun importDocumentUris(uris: List<Uri>): List<ZuneMediaItem> = withContext(Dispatchers.IO) {
        val results = mutableListOf<ZuneMediaItem>()
        for (uri in uris) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            extractMediaItem(uri)?.let { results.add(it) }
        }
        results
    }

    suspend fun importFolderTree(treeUri: Uri): List<ZuneMediaItem> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val rootDoc = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext emptyList()
        val discovered = mutableListOf<ZuneMediaItem>()
        scanDirectory(rootDoc, discovered, depth = 0)
        discovered
    }

    private fun scanDirectory(dir: DocumentFile, out: MutableList<ZuneMediaItem>, depth: Int) {
        if (depth > 3 || out.size >= 150) return
        val files = dir.listFiles()
        for (file in files) {
            if (file.isDirectory) {
                scanDirectory(file, out, depth + 1)
            } else if (file.isFile) {
                val mime = file.type.orEmpty()
                val name = file.name.orEmpty().lowercase()
                if (isSupportedMedia(mime, name)) {
                    extractMediaItem(file.uri, file.name)?.let { out.add(it) }
                }
            }
        }
    }

    fun extractMediaItem(uri: Uri, fallbackName: String? = null): ZuneMediaItem? {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri).orEmpty()
        val displayName = fallbackName ?: queryDisplayName(uri) ?: uri.lastPathSegment ?: "Untitled Media"
        val ext = displayName.substringAfterLast('.', "").lowercase()

        if (!isSupportedMedia(mime, displayName.lowercase())) return null

        val isVideo = mime.startsWith("video/") || ext in VIDEO_EXTENSIONS
        val formatLabel = when {
            ext.isNotBlank() -> ext.uppercase()
            mime.contains("flac") -> "FLAC"
            mime.contains("mpeg") -> "MP3"
            mime.contains("mp4") -> if (isVideo) "MP4" else "M4A"
            mime.contains("ogg") -> "OGG"
            mime.contains("wav") -> "WAV"
            mime.contains("aac") -> "AAC"
            mime.contains("opus") -> "OPUS"
            mime.contains("webm") -> "WEBM"
            mime.contains("matroska") -> "MKV"
            else -> if (isVideo) "VIDEO" else "AUDIO"
        }

        val retriever = MediaMetadataRetriever()
        var title = displayName.substringBeforeLast('.')
        var artist = "unknown artist"
        var album = if (isVideo) "local videos" else "local library"
        var genre = if (isVideo) "video" else "music"
        var durationMs = 0L
        var artworkUri: String? = null

        runCatching {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() }?.let { title = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() }?.let { artist = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.takeIf { it.isNotBlank() }?.let { album = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                ?.takeIf { it.isNotBlank() }?.let { genre = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.let { durationMs = it }

            val embeddedPic = retriever.embeddedPicture
            if (embeddedPic != null && embeddedPic.isNotEmpty()) {
                val artFile = File(context.cacheDir, "art_${uri.toString().hashCode()}.jpg")
                if (!artFile.exists()) {
                    FileOutputStream(artFile).use { it.write(embeddedPic) }
                }
                artworkUri = Uri.fromFile(artFile).toString()
            }
        }
        runCatching { retriever.release() }

        val defaultArt = if (isVideo) R.drawable.img_zune_artist_backdrop else R.drawable.img_album_neon
        return ZuneMediaItem(
            id = "local_${uri.toString().hashCode()}",
            title = title,
            artist = artist,
            album = album,
            genre = genre,
            durationMs = durationMs,
            uriString = uri.toString(),
            isVideo = isVideo,
            formatLabel = formatLabel,
            sourceType = MediaSourceType.LOCAL_FILE,
            artworkResId = if (artworkUri == null) defaultArt else null,
            artworkUri = artworkUri,
            dateAdded = System.currentTimeMillis()
        )
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }

    private fun isSupportedMedia(mime: String, lowerName: String): Boolean {
        if (mime.startsWith("audio/") || mime.startsWith("video/")) return true
        val ext = lowerName.substringAfterLast('.', "")
        return ext in AUDIO_EXTENSIONS || ext in VIDEO_EXTENSIONS
    }

    companion object {
        val AUDIO_EXTENSIONS = setOf(
            "mp3", "flac", "wav", "aac", "m4a", "ogg", "oga", "opus", "wma", "alac", "aiff", "amr"
        )
        val VIDEO_EXTENSIONS = setOf(
            "mp4", "m4v", "mkv", "webm", "3gp", "mov", "avi", "ts", "flv"
        )
    }
}
