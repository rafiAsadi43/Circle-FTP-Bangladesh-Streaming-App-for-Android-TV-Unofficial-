package com.example.ui.screens.player

import android.app.Activity
import android.net.Uri
import android.view.KeyEvent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.network.ServerConfig
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.QualityBadge
import com.example.ui.components.amberHighlight
import com.example.util.ExternalPlayerIconButton
import com.example.ui.theme.Alabaster
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinemaVermilion
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintSignal
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.util.FormatUtils
import kotlinx.coroutines.delay
import java.io.File

private val SPEED_OPTIONS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val metadata = viewModel.metadata
    val resumeReady by viewModel.resumeReady.collectAsStateWithLifecycle()
    val resolvedResumeMs by viewModel.resolvedResumeMs.collectAsStateWithLifecycle()

    // Check if an offline downloaded file exists locally
    val offlineFile = remember(metadata.localFilePath) {
        metadata.localFilePath?.let { path ->
            File(path).takeIf { it.exists() && it.length() > 0L }
        }
    }
    val isOffline = offlineFile != null
    val effectiveUri: Uri? = remember(offlineFile, metadata.videoUrl) {
        when {
            offlineFile != null -> Uri.fromFile(offlineFile)
            metadata.videoUrl.isNotBlank() -> Uri.parse(metadata.videoUrl)
            else -> null
        }
    }

    // Immersive fullscreen system bar handling
    DisposableEffect(view) {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            val restoreWindow = (context as? Activity)?.window
            if (restoreWindow != null) {
                val controller = WindowCompat.getInsetsController(restoreWindow, view)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    if (effectiveUri == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Obsidian)
                .safeDrawingPadding()
        ) {
            EmptyStateView(
                title = "No playable stream",
                message = "No stream URL or offline download was found for this title.",
                icon = Icons.Outlined.VideoLibrary,
                actionLabel = "Go Back",
                onAction = onBack,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableFloatStateOf(0f) }
    var speedIndex by remember { mutableIntStateOf(1) } // 1.0x
    var resizeModeIndex by remember { mutableIntStateOf(0) } // FIT
    var showResumedPill by remember { mutableStateOf(false) }
    var hasAppliedInitialSeek by remember { mutableStateOf(false) }
    val rootFocusRequester = remember { FocusRequester() }

    val resizeModes = remember {
        listOf(
            AspectRatioFrameLayout.RESIZE_MODE_FIT to "FIT",
            AspectRatioFrameLayout.RESIZE_MODE_FILL to "FILL",
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "ZOOM"
        )
    }

    val exoPlayer = remember(effectiveUri) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(
                mapOf("Referer" to ServerConfig.VIDEO_REFERER)
            )
        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(effectiveUri))
                playWhenReady = true
            }
    }

    // Apply resume seek once Room finishes checking existing progress
    LaunchedEffect(resumeReady, resolvedResumeMs, exoPlayer) {
        if (resumeReady && !hasAppliedInitialSeek) {
            hasAppliedInitialSeek = true
            if (resolvedResumeMs > 1_000L) {
                exoPlayer.seekTo(resolvedResumeMs)
                positionMs = resolvedResumeMs
                showResumedPill = true
            }
            exoPlayer.prepare()
        }
    }

    // Hide the "Resumed from" pill after 3 seconds
    LaunchedEffect(showResumedPill) {
        if (showResumedPill) {
            delay(3_200L)
            showResumedPill = false
        }
    }

    // Listen to ExoPlayer state changes
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    errorMessage = null
                } else if (playbackState == Player.STATE_ENDED) {
                    isPlaying = false
                    controlsVisible = true
                    val endDuration = exoPlayer.duration.coerceAtLeast(durationMs)
                    if (endDuration > 0L) {
                        viewModel.saveProgress(endDuration, endDuration)
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing && exoPlayer.duration > 0L) {
                    viewModel.saveProgress(exoPlayer.currentPosition, exoPlayer.duration)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                isPlaying = false
                controlsVisible = true
                errorMessage = error.localizedMessage
                    ?: "Playback failed. Check your connection or retry."
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (dur > 0L) {
                viewModel.saveProgress(pos, dur)
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Lifecycle pause/resume handling
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                    val dur = exoPlayer.duration.coerceAtLeast(0L)
                    if (dur > 0L) {
                        viewModel.saveProgress(pos, dur)
                    }
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Poll player position and periodically persist progress
    LaunchedEffect(exoPlayer) {
        var saveCounter = 0
        while (true) {
            if (!isScrubbing) {
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            }
            val currentDur = exoPlayer.duration.coerceAtLeast(0L)
            if (currentDur > 0L) durationMs = currentDur
            if (exoPlayer.isPlaying && currentDur > 0L) {
                saveCounter++
                if (saveCounter >= 10) { // every ~5 seconds
                    saveCounter = 0
                    viewModel.saveProgress(exoPlayer.currentPosition, currentDur)
                }
            }
            delay(500L)
        }
    }

    // Auto-hide controls after 4 seconds while playing
    LaunchedEffect(controlsVisible, isPlaying, isScrubbing, interactionTick, errorMessage) {
        if (controlsVisible && isPlaying && !isScrubbing && errorMessage == null) {
            delay(4_000L)
            controlsVisible = false
        }
    }

    LaunchedEffect(Unit) {
        runCatching { rootFocusRequester.requestFocus() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_SPACE,
                        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                        KeyEvent.KEYCODE_DPAD_CENTER -> {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            controlsVisible = true
                            interactionTick++
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                            exoPlayer.seekTo(target)
                            positionMs = target
                            controlsVisible = true
                            interactionTick++
                            true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                            val target = (exoPlayer.currentPosition + 10_000L).let {
                                if (maxDur > 0L) it.coerceAtMost(maxDur) else it
                            }
                            exoPlayer.seekTo(target)
                            positionMs = target
                            controlsVisible = true
                            interactionTick++
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                controlsVisible = !controlsVisible
                if (controlsVisible) interactionTick++
            }
            .testTag("player_root")
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = resizeModes[resizeModeIndex].first
                    keepScreenOn = true
                }
            },
            update = { playerView ->
                playerView.resizeMode = resizeModes[resizeModeIndex].first
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering spinner
        if (isBuffering && errorMessage == null) {
            CircularProgressIndicator(
                color = CinemaVermilion,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center)
                    .testTag("player_buffering")
            )
        }

        // Resumed from badge
        AnimatedVisibility(
            visible = showResumedPill && errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 64.dp)
        ) {
            Surface(
                color = Obsidian.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "Resumed from ${FormatUtils.formatDuration(resolvedResumeMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Error overlay
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Obsidian.copy(alpha = 0.92f))
                    .safeDrawingPadding(),
                contentAlignment = Alignment.Center
            ) {
                ErrorStateView(
                    title = "Playback error",
                    message = errorMessage ?: "Unable to play this video.",
                    onRetry = {
                        errorMessage = null
                        isBuffering = true
                        exoPlayer.prepare()
                        exoPlayer.play()
                    },
                    secondaryLabel = "Close",
                    onSecondaryAction = onBack
                )
            }
        }

        // Custom dark cinema controls overlay
        AnimatedVisibility(
            visible = controlsVisible && errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.78f),
                                0.30f to Color.Transparent,
                                0.65f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.86f)
                            )
                        )
                    )
                    .safeDrawingPadding()
            ) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val dur = exoPlayer.duration.coerceAtLeast(0L)
                            if (dur > 0L) viewModel.saveProgress(exoPlayer.currentPosition, dur)
                            onBack()
                        },
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Alabaster
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = metadata.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Alabaster,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = listOfNotNull(
                            metadata.episodeTitle,
                            metadata.year.takeIf { it > 0 }?.toString()
                        ).joinToString(" · ")
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSteel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (isOffline) {
                        Surface(
                            color = MintSignal.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MintSignal.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.OfflinePin,
                                    contentDescription = "Offline file",
                                    tint = MintSignal,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "OFFLINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MintSignal
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (metadata.quality.isNotBlank()) {
                        QualityBadge(quality = metadata.quality)
                    }
                    if (metadata.videoUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        ExternalPlayerIconButton(
                            videoUrl = metadata.videoUrl,
                            title = listOfNotNull(metadata.title, metadata.episodeTitle).joinToString(" - "),
                            containerColor = Obsidian.copy(alpha = 0.65f),
                            testTag = "player_external_player_button"
                        )
                    }
                }

                // Center transport controls
                val amber = MaterialTheme.colorScheme.secondary
                val onAmber = MaterialTheme.colorScheme.onSecondary
                val rewindInteraction = remember { MutableInteractionSource() }
                val playInteraction = remember { MutableInteractionSource() }
                val forwardInteraction = remember { MutableInteractionSource() }
                val speedInteraction = remember { MutableInteractionSource() }
                val aspectInteraction = remember { MutableInteractionSource() }

                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                            exoPlayer.seekTo(target)
                            positionMs = target
                            interactionTick++
                        },
                        interactionSource = rewindInteraction,
                        shape = CircleShape,
                        color = Obsidian.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .size(56.dp)
                            .amberHighlight(rewindInteraction, CircleShape, HairlineBorder, 1f)
                            .testTag("player_rewind_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                tint = Alabaster,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            if (exoPlayer.isPlaying) {
                                exoPlayer.pause()
                            } else {
                                if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                    exoPlayer.seekTo(0L)
                                }
                                exoPlayer.play()
                            }
                            interactionTick++
                        },
                        interactionSource = playInteraction,
                        shape = CircleShape,
                        color = amber,
                        modifier = Modifier
                            .size(72.dp)
                            .amberHighlight(playInteraction, CircleShape)
                            .testTag("player_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = onAmber,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                            val target = (exoPlayer.currentPosition + 10_000L).let {
                                if (maxDur > 0L) it.coerceAtMost(maxDur) else it
                            }
                            exoPlayer.seekTo(target)
                            positionMs = target
                            interactionTick++
                        },
                        interactionSource = forwardInteraction,
                        shape = CircleShape,
                        color = Obsidian.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .size(56.dp)
                            .amberHighlight(forwardInteraction, CircleShape, HairlineBorder, 1f)
                            .testTag("player_forward_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Forward10,
                                contentDescription = "Forward 10 seconds",
                                tint = Alabaster,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Bottom scrubber and utility actions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    val displayedPos = if (isScrubbing) scrubPositionMs.toLong() else positionMs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = FormatUtils.formatDuration(displayedPos),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Alabaster
                        )
                        Text(
                            text = FormatUtils.formatDuration(durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MutedSteel
                        )
                    }

                    Slider(
                        value = if (durationMs > 0L) {
                            (if (isScrubbing) scrubPositionMs else positionMs.toFloat())
                                .coerceIn(0f, durationMs.toFloat())
                        } else {
                            0f
                        },
                        onValueChange = { value ->
                            isScrubbing = true
                            scrubPositionMs = value
                            interactionTick++
                        },
                        onValueChangeFinished = {
                            val target = scrubPositionMs.toLong()
                            exoPlayer.seekTo(target)
                            positionMs = target
                            isScrubbing = false
                            interactionTick++
                        },
                        valueRange = 0f..(if (durationMs > 0L) durationMs.toFloat() else 1f),
                        colors = SliderDefaults.colors(
                            thumbColor = amber,
                            activeTrackColor = amber,
                            inactiveTrackColor = Alabaster.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_seek_slider")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val currentSpeed = SPEED_OPTIONS[speedIndex]
                        Surface(
                            onClick = {
                                val next = (speedIndex + 1) % SPEED_OPTIONS.size
                                speedIndex = next
                                exoPlayer.playbackParameters = PlaybackParameters(SPEED_OPTIONS[next])
                                interactionTick++
                            },
                            interactionSource = speedInteraction,
                            color = Obsidian.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, HairlineBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .amberHighlight(speedInteraction, RoundedCornerShape(10.dp), HairlineBorder, 1f)
                                .testTag("player_speed_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Speed,
                                    contentDescription = "Playback speed",
                                    tint = Alabaster,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${currentSpeed}x",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Alabaster
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        val currentModeLabel = resizeModes[resizeModeIndex].second
                        Surface(
                            onClick = {
                                resizeModeIndex = (resizeModeIndex + 1) % resizeModes.size
                                interactionTick++
                            },
                            interactionSource = aspectInteraction,
                            color = Obsidian.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, HairlineBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .amberHighlight(aspectInteraction, RoundedCornerShape(10.dp), HairlineBorder, 1f)
                                .testTag("player_aspect_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AspectRatio,
                                    contentDescription = "Aspect ratio",
                                    tint = Alabaster,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = currentModeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Alabaster
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
