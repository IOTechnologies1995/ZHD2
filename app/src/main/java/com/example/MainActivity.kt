package com.example

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.ZuneUiStyle
import com.example.ui.components.ZuneMiniPlayerBar
import com.example.ui.components.ZuneScreensaverOverlay
import com.example.ui.components.ZuneStartupSplash
import com.example.ui.components.zuneNavigationGestures
import kotlinx.coroutines.delay
import com.example.ui.screens.HomePanoramaScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PandoraScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpotifyScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.Zhd2Theme
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneTile
import com.example.ui.theme.ZuneWhite
import com.example.viewmodel.ZhdViewModel

object ZhdRoutes {
    const val HOME = "home"
    const val MUSIC = "music"
    const val VIDEOS = "videos"
    const val VIDEO_PLAYER = "video_player"
    const val SPOTIFY = "spotify"
    const val PANDORA = "pandora"
    const val NOW_PLAYING = "now_playing"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private val viewModel: ZhdViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        handleIncomingIntent(intent)

        setContent {
            val accent by viewModel.accent.collectAsStateWithLifecycle()
            val fontStyle by viewModel.fontStyle.collectAsStateWithLifecycle()
            val uiStyle by viewModel.uiStyle.collectAsStateWithLifecycle()
            val backgroundConfig by viewModel.backgroundConfig.collectAsStateWithLifecycle()
            val themePlayback by viewModel.playbackState.collectAsStateWithLifecycle()
            val themeItem = themePlayback.currentItem
            var showStartupSplash by rememberSaveable { mutableStateOf(true) }

            Zhd2Theme(
                accent = accent,
                fontStyle = fontStyle,
                uiStyle = uiStyle,
                backgroundConfig = backgroundConfig,
                albumArt = themeItem?.artworkUri?.takeIf { it.isNotBlank() } ?: themeItem?.artworkResId
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ZhdAppShell(
                        viewModel = viewModel,
                        isStartupSplashVisible = showStartupSplash
                    )
                    AnimatedVisibility(
                        visible = showStartupSplash,
                        enter = fadeIn(tween(120)),
                        exit = fadeOut(tween(420))
                    ) {
                        ZuneStartupSplash(
                            onFinished = { showStartupSplash = false }
                        )
                    }
                }
            }
        }
    }

    private val audioPermission: String
        get() = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE

    private val audioPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.refreshDeviceMusic()
    }

    override fun onResume() {
        super.onResume()
        if (ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED) {
            viewModel.refreshDeviceMusic()
        } else {
            val prefs = getPreferences(Context.MODE_PRIVATE)
            if (!prefs.getBoolean("audio_permission_requested", false)) {
                prefs.edit().putBoolean("audio_permission_requested", true).apply()
                audioPermissionLauncher.launch(audioPermission)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val dataUri = intent?.data ?: return
        if (dataUri.scheme == "zhd2" && dataUri.host == "spotify-callback") {
            viewModel.handleSpotifyCallback(dataUri)
        } else if (intent.action == Intent.ACTION_VIEW) {
            viewModel.handleIncomingMediaUri(dataUri)
        }
    }
}

@Composable
private fun ZhdAppShell(
    viewModel: ZhdViewModel,
    isStartupSplashVisible: Boolean
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ZhdRoutes.HOME

    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val activePlayer by viewModel.activePlayer.collectAsStateWithLifecycle()
    val accent by viewModel.accent.collectAsStateWithLifecycle()
    val fontStyle by viewModel.fontStyle.collectAsStateWithLifecycle()
    val uiStyle by viewModel.uiStyle.collectAsStateWithLifecycle()
    val screensaverConfig by viewModel.screensaverConfig.collectAsStateWithLifecycle()
    val backgroundConfig by viewModel.backgroundConfig.collectAsStateWithLifecycle()
    val eqPreset by viewModel.equalizerPreset.collectAsStateWithLifecycle()
    val audioLibrary by viewModel.audioLibrary.collectAsStateWithLifecycle()
    val videoLibrary by viewModel.videoLibrary.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val pinnedIds by viewModel.pinnedIds.collectAsStateWithLifecycle()
    val pinnedItems by viewModel.pinnedItems.collectAsStateWithLifecycle()
    val recentItems by viewModel.recentItems.collectAsStateWithLifecycle()
    val spotifyState by viewModel.spotifyState.collectAsStateWithLifecycle()
    val pandoraState by viewModel.pandoraState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val metadataProgress by viewModel.metadataProgress.collectAsStateWithLifecycle()
    val isFetchingWebInfo by viewModel.isFetchingWebInfo.collectAsStateWithLifecycle()
    val autoFetchWebInfo by viewModel.autoFetchWebInfo.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    var isScreensaverActive by remember { mutableStateOf(false) }
    var isScreensaverPreview by remember { mutableStateOf(false) }
    var userInteractionTick by remember { mutableIntStateOf(0) }

    val isExclusivelyAudioPlaying = playbackState.isPlaying &&
        playbackState.currentItem != null &&
        !playbackState.currentItem!!.isVideo

    LaunchedEffect(
        isExclusivelyAudioPlaying,
        screensaverConfig.enabled,
        screensaverConfig.timeout,
        userInteractionTick,
        isStartupSplashVisible,
        isScreensaverPreview
    ) {
        if (isScreensaverPreview) {
            isScreensaverActive = true
        } else if (!isExclusivelyAudioPlaying || !screensaverConfig.enabled || isStartupSplashVisible) {
            isScreensaverActive = false
        } else {
            isScreensaverActive = false
            delay(screensaverConfig.timeout.delayMs)
            isScreensaverActive = true
        }
    }

    // Prevent device screen from dimming or locking while the Zune screensaver is active
    val keepScreenAwake = isScreensaverActive && screensaverConfig.keepScreenAwake
    DisposableEffect(keepScreenAwake) {
        val window = context.findActivity()?.window
        if (keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val pickBackgroundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.importCustomBackground(it) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val openAudioFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        viewModel.importFiles(uris)
    }

    val openVideoFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        viewModel.importFiles(uris)
    }

    val openFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { viewModel.importFolder(it) }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(playbackState.playbackError) {
        playbackState.playbackError?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.clearPlaybackError()
        }
    }

    val showMiniPlayer = playbackState.currentItem != null &&
        currentRoute != ZhdRoutes.NOW_PLAYING &&
        currentRoute != ZhdRoutes.VIDEO_PLAYER

    val tokens = LocalZuneThemeTokens.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial)
                        if (!isScreensaverActive) {
                            userInteractionTick++
                        }
                    }
                }
            }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.canvas),
            containerColor = tokens.canvas,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val accentColors = LocalZuneAccent.current
                Snackbar(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .border(1.dp, accentColors.primary),
                    containerColor = ZuneTile,
                    contentColor = ZuneWhite
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        bottomBar = {
            if (showMiniPlayer) {
                ZuneMiniPlayerBar(
                    playbackState = playbackState,
                    onBarClick = {
                        if (playbackState.currentItem?.isVideo == true) {
                            navController.navigate(ZhdRoutes.VIDEO_PLAYER)
                        } else {
                            navController.navigate(ZhdRoutes.NOW_PLAYING)
                        }
                    },
                    onTogglePlayPause = {
                        ensureNotificationPermission()
                        viewModel.togglePlayPause()
                    },
                    onNext = { viewModel.next() }
                )
            }
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            fun openNowPlayingOrVideo() {
                if (playbackState.currentItem == null && audioLibrary.isNotEmpty()) {
                    ensureNotificationPermission()
                    viewModel.playItem(audioLibrary.first(), audioLibrary)
                }
                if (playbackState.currentItem?.isVideo == true) {
                    navController.navigate(ZhdRoutes.VIDEO_PLAYER) { launchSingleTop = true }
                } else {
                    navController.navigate(ZhdRoutes.NOW_PLAYING) { launchSingleTop = true }
                }
            }

            fun navigateToNextMenu(fromRoute: String) {
                val menuOrder = listOf(
                    ZhdRoutes.HOME,
                    ZhdRoutes.MUSIC,
                    ZhdRoutes.VIDEOS,
                    ZhdRoutes.SETTINGS
                )
                val idx = menuOrder.indexOf(fromRoute)
                val nextRoute = if (idx >= 0) menuOrder[(idx + 1) % menuOrder.size] else ZhdRoutes.MUSIC
                if (nextRoute == ZhdRoutes.HOME) {
                    navController.popBackStack(ZhdRoutes.HOME, inclusive = false)
                } else {
                    navController.navigate(nextRoute) {
                        launchSingleTop = true
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = ZhdRoutes.HOME,
                enterTransition = {
                    if (targetState.destination.route == ZhdRoutes.NOW_PLAYING) {
                        slideInVertically(tween(260)) { it } + fadeIn(tween(220))
                    } else {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(240)
                        ) + fadeIn(tween(180))
                    }
                },
                exitTransition = {
                    fadeOut(tween(180))
                },
                popEnterTransition = {
                    fadeIn(tween(180))
                },
                popExitTransition = {
                    if (initialState.destination.route == ZhdRoutes.NOW_PLAYING) {
                        slideOutVertically(tween(240)) { it } + fadeOut(tween(180))
                    } else {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(220)
                        ) + fadeOut(tween(180))
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                composable(ZhdRoutes.HOME) {
                    HomePanoramaScreen(
                        playbackState = playbackState,
                        audioCount = audioLibrary.size,
                        videoCount = videoLibrary.size,
                        pinnedItems = pinnedItems,
                        recentItems = recentItems,
                        spotifyState = spotifyState,
                        pandoraState = pandoraState,
                        onOpenMusic = { navController.navigate(ZhdRoutes.MUSIC) },
                        onOpenVideos = { navController.navigate(ZhdRoutes.VIDEOS) },
                        onOpenSpotify = { navController.navigate(ZhdRoutes.SPOTIFY) },
                        onOpenPandora = { navController.navigate(ZhdRoutes.PANDORA) },
                        onOpenSettings = { navController.navigate(ZhdRoutes.SETTINGS) },
                        onOpenNowPlaying = { openNowPlayingOrVideo() },
                        onPlayTile = { item ->
                            ensureNotificationPermission()
                            if (item.isVideo) {
                                viewModel.playItem(item, videoLibrary)
                                navController.navigate(ZhdRoutes.VIDEO_PLAYER)
                            } else {
                                viewModel.playItem(item, audioLibrary)
                                navController.navigate(ZhdRoutes.NOW_PLAYING)
                            }
                        },
                        onLaunchPandoraStation = { station ->
                            viewModel.launchPandoraStation(context, station.stationUrl)
                        },
                        onImportFiles = {
                            openAudioFilesLauncher.launch(arrayOf("audio/*", "video/*"))
                        },
                        onImportFolder = {
                            openFolderLauncher.launch(null)
                        },
                        modifier = Modifier.zuneNavigationGestures(
                            handleHorizontal = uiStyle != ZuneUiStyle.ZUNE_HD,
                            handleSwipeUp = true,
                            onSwipeRight = { navigateToNextMenu(ZhdRoutes.HOME) },
                            onSwipeUp = { openNowPlayingOrVideo() }
                        )
                    )
                }

                composable(ZhdRoutes.MUSIC) {
                    MusicScreen(
                        tracks = audioLibrary,
                        currentlyPlayingId = playbackState.currentItem?.id,
                        isPlaying = playbackState.isPlaying,
                        favorites = favorites,
                        pinnedIds = pinnedIds,
                        isFetchingWebInfo = isFetchingWebInfo,
                        onBack = { navController.popBackStack() },
                        onPlayTrack = { item, list ->
                            ensureNotificationPermission()
                            viewModel.playItem(item, list)
                        },
                        onAddToQueue = { viewModel.addToQueue(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onTogglePin = { viewModel.togglePin(it) },
                        onFetchWebInfo = { viewModel.fetchWebInfoForItem(it) },
                        onRemoveImported = { viewModel.removeImportedItem(it) },
                        onImportFiles = {
                            openAudioFilesLauncher.launch(arrayOf("audio/*"))
                        },
                        onImportFolder = {
                            openFolderLauncher.launch(null)
                        },
                        modifier = Modifier.zuneNavigationGestures(
                            handleHorizontal = uiStyle != ZuneUiStyle.ZUNE_HD,
                            onSwipeRight = { navigateToNextMenu(ZhdRoutes.MUSIC) },
                            onSwipeLeft = { navController.popBackStack() },
                            onSwipeUp = { openNowPlayingOrVideo() }
                        )
                    )
                }

                composable(ZhdRoutes.VIDEOS) {
                    VideosScreen(
                        videos = videoLibrary,
                        onBack = { navController.popBackStack() },
                        onPlayVideo = { video ->
                            ensureNotificationPermission()
                            viewModel.playItem(video, videoLibrary)
                            navController.navigate(ZhdRoutes.VIDEO_PLAYER)
                        },
                        onRemoveVideo = { viewModel.removeImportedItem(it) },
                        onImportVideos = {
                            openVideoFilesLauncher.launch(arrayOf("video/*"))
                        },
                        modifier = Modifier.zuneNavigationGestures(
                            onSwipeRight = { navigateToNextMenu(ZhdRoutes.VIDEOS) },
                            onSwipeLeft = { navController.popBackStack() },
                            onSwipeUp = { openNowPlayingOrVideo() }
                        )
                    )
                }

                composable(ZhdRoutes.VIDEO_PLAYER) {
                    VideoPlayerScreen(
                        player = activePlayer,
                        playbackState = playbackState,
                        onSetSpeed = { viewModel.setPlaybackSpeed(it) },
                        onBack = { navController.popBackStack() },
                        modifier = Modifier.zuneNavigationGestures(
                            handleSwipeUp = false,
                            onSwipeLeft = { navController.popBackStack() }
                        )
                    )
                }

                composable(ZhdRoutes.SPOTIFY) {
                    SpotifyScreen(
                        state = spotifyState,
                        currentlyPlayingId = playbackState.currentItem?.id,
                        onBack = { navController.popBackStack() },
                        onConnectSpotify = { viewModel.connectSpotify(context) },
                        onRefresh = { viewModel.refreshSpotifyData() },
                        onDisconnect = { viewModel.disconnectSpotify() },
                        onSelectPlaylist = { viewModel.openSpotifyPlaylist(it) },
                        onClearPlaylist = { viewModel.clearSelectedSpotifyPlaylist() },
                        onSearch = { viewModel.searchSpotify(it) },
                        onPlayOrOpenTrack = { item, list ->
                            ensureNotificationPermission()
                            viewModel.playItem(item, list)
                            navController.navigate(ZhdRoutes.NOW_PLAYING)
                        },
                        onOpenSpotifyExternal = { url ->
                            viewModel.openSpotifyExternal(context, url)
                        },
                        modifier = Modifier.zuneNavigationGestures(
                            onSwipeRight = { navigateToNextMenu(ZhdRoutes.SPOTIFY) },
                            onSwipeLeft = {
                                if (spotifyState.selectedPlaylist != null) {
                                    viewModel.clearSelectedSpotifyPlaylist()
                                } else {
                                    navController.popBackStack()
                                }
                            },
                            onSwipeUp = { openNowPlayingOrVideo() }
                        )
                    )
                }

                composable(ZhdRoutes.PANDORA) {
                    PandoraScreen(
                        state = pandoraState,
                        onBack = { navController.popBackStack() },
                        onLaunchStation = { url -> viewModel.launchPandoraStation(context, url) },
                        onSearchPandora = { query -> viewModel.searchPandora(context, query) },
                        onAddCustomStation = { name, genre, url ->
                            viewModel.addCustomPandoraStation(name, genre, url)
                        },
                        onRemoveCustomStation = { viewModel.removeCustomPandoraStation(it) },
                        onAddAndPlayStream = { name, desc, url ->
                            ensureNotificationPermission()
                            viewModel.addAndPlayRadioStream(name, desc, url)
                            navController.navigate(ZhdRoutes.NOW_PLAYING)
                        },
                        onPlayStream = { stream ->
                            ensureNotificationPermission()
                            viewModel.playRadioStream(stream)
                            navController.navigate(ZhdRoutes.NOW_PLAYING)
                        },
                        onRemoveStream = { viewModel.removeCustomRadioStream(it) },
                        modifier = Modifier.zuneNavigationGestures(
                            onSwipeRight = { navigateToNextMenu(ZhdRoutes.PANDORA) },
                            onSwipeLeft = { navController.popBackStack() },
                            onSwipeUp = { openNowPlayingOrVideo() }
                        )
                    )
                }

                composable(ZhdRoutes.NOW_PLAYING) {
                    NowPlayingScreen(
                        playbackState = playbackState,
                        favorites = favorites,
                        pinnedIds = pinnedIds,
                        onBack = { navController.popBackStack() },
                        onTogglePlayPause = {
                            ensureNotificationPermission()
                            if (playbackState.currentItem == null && audioLibrary.isNotEmpty()) {
                                viewModel.playItem(audioLibrary.first(), audioLibrary)
                            } else {
                                viewModel.togglePlayPause()
                            }
                        },
                        onSeekTo = { viewModel.seekTo(it) },
                        onNext = { viewModel.next() },
                        onPrevious = { viewModel.previous() },
                        onToggleShuffle = { viewModel.toggleShuffle() },
                        onCycleRepeat = { viewModel.cycleRepeat() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onTogglePin = { viewModel.togglePin(it) },
                        onSelectQueueIndex = { viewModel.playQueueIndex(it) },
                        onOpenExternalLink = { url -> viewModel.openSpotifyExternal(context, url) },
                        onLaunchScreensaver = { isScreensaverPreview = true }
                    )
                }

                composable(ZhdRoutes.SETTINGS) {
                    SettingsScreen(
                        currentAccent = accent,
                        currentFontStyle = fontStyle,
                        currentUiStyle = uiStyle,
                        currentEqPreset = eqPreset,
                        screensaverConfig = screensaverConfig,
                        backgroundConfig = backgroundConfig,
                        spotifyState = spotifyState,
                        pandoraState = pandoraState,
                        autoFetchWebInfo = autoFetchWebInfo,
                        isFetchingWebInfo = isFetchingWebInfo,
                        onSelectAccent = { viewModel.setAccent(it) },
                        onSelectFontStyle = { viewModel.setFontStyle(it) },
                        onSelectUiStyle = { viewModel.setUiStyle(it) },
                        onSelectEqPreset = { viewModel.setEqualizerPreset(it) },
                        onUpdateScreensaver = { transform -> viewModel.updateScreensaverConfig(transform) },
                        onPreviewScreensaver = { isScreensaverPreview = true },
                        onPickCustomBackground = {
                            pickBackgroundLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onSelectBackgroundPreset = { viewModel.selectBackgroundPreset(it) },
                        onSetBackgroundOpacity = { viewModel.setBackgroundOpacity(it) },
                        onResetCustomBackground = { viewModel.clearCustomBackground() },
                        onToggleAutoFetchWebInfo = { viewModel.setAutoFetchWebInfo(it) },
                        metadataProgress = metadataProgress,
                        onRefreshAllWebInfo = { viewModel.fetchWebInfoForAllImported() },
                        onOpenSpotify = { navController.navigate(ZhdRoutes.SPOTIFY) },
                        onOpenPandora = { navController.navigate(ZhdRoutes.PANDORA) },
                        onBack = { navController.popBackStack() },
                        modifier = Modifier.zuneNavigationGestures(
                            handleHorizontal = uiStyle != ZuneUiStyle.ZUNE_HD,
                            onSwipeRight = { navigateToNextMenu(ZhdRoutes.SETTINGS) },
                            onSwipeLeft = { navController.popBackStack() },
                            onSwipeUp = { openNowPlayingOrVideo() }
                        )
                    )
                }
            }
        }
        }

        AnimatedVisibility(
            visible = isScreensaverActive,
            enter = fadeIn(tween(550)),
            exit = fadeOut(tween(260))
        ) {
            ZuneScreensaverOverlay(
                library = audioLibrary,
                playbackState = playbackState,
                fallbackItem = audioLibrary.firstOrNull(),
                config = screensaverConfig,
                onDismiss = {
                    isScreensaverActive = false
                    isScreensaverPreview = false
                    userInteractionTick++
                }
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
