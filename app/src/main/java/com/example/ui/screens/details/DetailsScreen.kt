package com.example.ui.screens.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.Episode
import com.example.data.model.MediaDetails
import com.example.data.model.MediaLink
import com.example.data.model.MediaType
import com.example.data.model.UiState
import com.example.data.repository.buildPlaybackKey
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.PosterArtwork
import com.example.ui.components.QualityBadge
import com.example.ui.components.amberHighlight
import com.example.ui.components.rememberShimmerBrush
import com.example.ui.theme.Alabaster
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MintSignal
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SlateSurface
import com.example.util.ExternalPlayerIconButton
import com.example.util.FormatUtils
import com.example.util.openWithExternalPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(
    contentId: String,
    viewModel: DetailsViewModel,
    onBack: () -> Unit,
    onPlayMedia: (
        details: MediaDetails,
        episode: Episode?,
        resumePositionMs: Long,
        localFilePath: String?
    ) -> Unit,
    onPlayMediaLink: (
        details: MediaDetails,
        mediaLink: MediaLink,
        resumePositionMs: Long,
        localFilePath: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedSeason by viewModel.selectedSeasonNumber.collectAsStateWithLifecycle()
    val watchEntries by viewModel.watchEntries.collectAsStateWithLifecycle()
    val downloadEntries by viewModel.downloadEntries.collectAsStateWithLifecycle()

    val watchMap = watchEntries.associateBy { it.playbackKey }
    val downloadMap = downloadEntries.associateBy { it.downloadId }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = remember(snackbarHostState, scope) {
        { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
    }

    var selectedEpisodeId by rememberSaveable(contentId) { mutableStateOf<String?>(null) }
    val lastWatchedEpisodeId = remember(watchEntries) {
        watchEntries.maxByOrNull { it.lastWatchedAt }?.episodeId
    }
    val currentEpisodeId = selectedEpisodeId ?: lastWatchedEpisodeId

    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (val state = uiState) {
            is UiState.Loading -> {
                val shimmer = rememberShimmerBrush()
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(shimmer)
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(shimmer)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(shimmer)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(shimmer)
                        )
                    }
                }
            }

            is UiState.Empty -> Column {
                BackHeader(onBack = onBack)
                EmptyStateView(
                    title = "Content not found",
                    message = state.message,
                    actionLabel = "Go Back",
                    onAction = onBack,
                    modifier = Modifier.weight(1f)
                )
            }

            is UiState.Error -> Column {
                BackHeader(onBack = onBack)
                ErrorStateView(
                    title = "Couldn't load details",
                    message = state.message,
                    onRetry = { viewModel.loadDetails() },
                    modifier = Modifier.weight(1f)
                )
            }

            is UiState.Success -> {
                val context = LocalContext.current
                val details = state.data
                val mediaType = details.item.type
                val activeSeason = details.seasons.find { it.number == selectedSeason }
                    ?: details.seasons.firstOrNull()
                var dialogEpisode by remember(contentId) { mutableStateOf<Episode?>(null) }

                val singleKey = buildPlaybackKey(details.item.id, null)
                val singleWatch = watchMap[singleKey]
                val singleDownload = downloadMap[singleKey]

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("details_list"),
                    contentPadding = PaddingValues(bottom = 36.dp)
                ) {
                    item(key = "header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        ) {
                            PosterArtwork(
                                title = details.item.title,
                                year = details.item.year,
                                posterFilename = details.item.posterFilename,
                                sampleArtKey = details.item.sampleArtKey,
                                showProceduralTitle = false,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Obsidian.copy(alpha = 0.65f),
                                                0.45f to Obsidian.copy(alpha = 0.25f),
                                                1.0f to Obsidian
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val backInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = onBack,
                                    color = Obsidian.copy(alpha = 0.78f),
                                    shape = CircleShape,
                                    interactionSource = backInteraction,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .amberHighlight(backInteraction, CircleShape)
                                        .testTag("details_back_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = Alabaster
                                        )
                                    }
                                }
                                if (details.item.rawType.isNotBlank()) {
                                    Surface(
                                        color = Obsidian.copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, HairlineBorder),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = details.item.rawType,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "main_info") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HairlineBorder),
                                color = SlateSurface,
                                modifier = Modifier
                                    .width(114.dp)
                                    .aspectRatio(2f / 3f)
                            ) {
                                PosterArtwork(
                                    title = details.item.title,
                                    year = details.item.year,
                                    posterFilename = details.item.posterFilename,
                                    sampleArtKey = details.item.sampleArtKey,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = details.item.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Alabaster
                                )
                                if (details.item.quality.isNotBlank() || details.item.year > 0 || details.item.ratingLabel.isNotBlank()) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (details.item.quality.isNotBlank()) {
                                            QualityBadge(quality = details.item.quality)
                                        }
                                        if (details.item.year > 0) {
                                            Text(
                                                text = details.item.year.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MutedSteel
                                            )
                                        }
                                        if (details.item.ratingLabel.isNotBlank()) {
                                            Text(
                                                text = "★ ${details.item.ratingLabel}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ChampagneGold
                                            )
                                        }
                                    }
                                }
                                val subMeta = listOfNotNull(
                                    details.item.durationLabel.takeIf { it.isNotBlank() },
                                    details.fileSizeLabel.takeIf { it.isNotBlank() }
                                ).joinToString(" · ")
                                if (subMeta.isNotBlank()) {
                                    Text(
                                        text = subMeta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSteel
                                    )
                                }
                            }
                        }
                    }

                    // Primary actions tailored by CircleFTP post "type"
                    item(key = "actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when (mediaType) {
                                MediaType.SINGLE_VIDEO -> {
                                    val resumePos = if (singleWatch != null && !singleWatch.completed && singleWatch.positionMs > 1000L) {
                                        singleWatch.positionMs
                                    } else 0L
                                    val localFile = if (singleDownload?.status == DownloadStatus.COMPLETED) {
                                        singleDownload.localFilePath
                                    } else null
                                    val playInteraction = remember { MutableInteractionSource() }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = { onPlayMedia(details, null, resumePos, localFile) },
                                            interactionSource = playInteraction,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = amber,
                                                contentColor = onAmber
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .amberHighlight(playInteraction, RoundedCornerShape(12.dp))
                                                .testTag("details_play_button")
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = when {
                                                    resumePos > 0L -> "Resume ${FormatUtils.formatDuration(resumePos)}"
                                                    localFile != null -> "Play Offline"
                                                    else -> "Play"
                                                },
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        details.videoUrl?.let { url ->
                                            ExternalPlayerIconButton(
                                                videoUrl = url,
                                                title = details.item.title,
                                                onMessage = showMessage,
                                                testTag = "details_external_player_button"
                                            )
                                        }

                                        DownloadActionButton(
                                            download = singleDownload,
                                            onStart = { viewModel.enqueueDownload(details, null) },
                                            onCancel = { singleDownload?.let { viewModel.cancelDownload(it.downloadId) } },
                                            onDelete = { singleDownload?.let { viewModel.deleteDownload(it.downloadId) } }
                                        )
                                    }
                                    if (singleWatch != null && singleWatch.progressFraction > 0.02f) {
                                        LinearProgressIndicator(
                                            progress = { singleWatch.progressFraction },
                                            color = amber,
                                            trackColor = SlateSurface,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                        )
                                    }
                                }

                                MediaType.SINGLE_FILE -> {
                                    val localFile = if (singleDownload?.status == DownloadStatus.COMPLETED) {
                                        singleDownload.localFilePath
                                    } else null
                                    val downloadInteraction = remember { MutableInteractionSource() }
                                    val streamInteraction = remember { MutableInteractionSource() }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = {
                                                if (localFile != null) {
                                                    onPlayMedia(details, null, 0L, localFile)
                                                } else {
                                                    viewModel.enqueueDownload(details, null)
                                                }
                                            },
                                            interactionSource = downloadInteraction,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = amber,
                                                contentColor = onAmber
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .amberHighlight(downloadInteraction, RoundedCornerShape(12.dp))
                                                .testTag("details_download_primary_button")
                                        ) {
                                            Icon(
                                                imageVector = if (localFile != null) Icons.Filled.PlayArrow else Icons.Outlined.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (localFile != null) "Play Offline" else "Download File",
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { onPlayMedia(details, null, 0L, localFile) },
                                            interactionSource = streamInteraction,
                                            border = BorderStroke(1.dp, HairlineBorder),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .amberHighlight(streamInteraction, RoundedCornerShape(12.dp))
                                                .testTag("details_stream_file_button")
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Stream file", tint = Alabaster, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Stream", color = Alabaster)
                                        }

                                        details.downloadUrl?.let { url ->
                                            ExternalPlayerIconButton(
                                                videoUrl = url,
                                                title = details.item.title,
                                                onMessage = showMessage,
                                                testTag = "details_file_external_player_button"
                                            )
                                        }
                                    }
                                    if (singleDownload?.status == DownloadStatus.DOWNLOADING || singleDownload?.status == DownloadStatus.QUEUED) {
                                        LinearProgressIndicator(
                                            progress = { (singleDownload.progressPercent / 100f).coerceIn(0.05f, 1f) },
                                            color = amber,
                                            trackColor = SlateSurface,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                        )
                                    }
                                }

                                MediaType.SERIES -> {
                                    val targetEp = activeSeason?.episodes?.find { it.id == currentEpisodeId }
                                        ?: activeSeason?.episodes?.firstOrNull()
                                    if (targetEp != null && activeSeason != null) {
                                        val epWatch = watchMap[buildPlaybackKey(details.item.id, targetEp.id)]
                                        val resumePos = if (epWatch != null && !epWatch.completed) epWatch.positionMs else 0L
                                        val playInteraction = remember { MutableInteractionSource() }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = {
                                                    selectedEpisodeId = targetEp.id
                                                    onPlayMedia(details, targetEp, resumePos, null)
                                                },
                                                interactionSource = playInteraction,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = amber,
                                                    contentColor = onAmber
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .amberHighlight(playInteraction, RoundedCornerShape(12.dp))
                                                    .testTag("details_play_series_button")
                                            ) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Play ${activeSeason.title} · E${targetEp.episodeNumber}",
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            ExternalPlayerIconButton(
                                                videoUrl = targetEp.videoUrl,
                                                title = "${details.item.title} - ${targetEp.title}",
                                                onMessage = showMessage,
                                                testTag = "details_series_external_player_button"
                                            )
                                        }
                                    }
                                }

                                MediaType.MULTI_VIDEO -> {
                                    val firstLink = details.links.find { it.id == currentEpisodeId }
                                        ?: details.links.firstOrNull()
                                    if (firstLink != null) {
                                        val linkKey = buildPlaybackKey(details.item.id, firstLink.id)
                                        val linkWatch = watchMap[linkKey]
                                        val linkDownload = downloadMap[linkKey]
                                        val resumePos = if (linkWatch != null && !linkWatch.completed) linkWatch.positionMs else 0L
                                        val localPath = if (linkDownload?.status == DownloadStatus.COMPLETED) linkDownload.localFilePath else null
                                        val playInteraction = remember { MutableInteractionSource() }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = {
                                                    selectedEpisodeId = firstLink.id
                                                    onPlayMediaLink(details, firstLink, resumePos, localPath)
                                                },
                                                interactionSource = playInteraction,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = amber,
                                                    contentColor = onAmber
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .amberHighlight(playInteraction, RoundedCornerShape(12.dp))
                                                    .testTag("details_play_first_link_button")
                                            ) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Play ${firstLink.title}",
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            ExternalPlayerIconButton(
                                                videoUrl = firstLink.link,
                                                title = "${details.item.title} - ${firstLink.title}",
                                                onMessage = showMessage,
                                                testTag = "details_first_link_external_player_button"
                                            )
                                        }
                                    }
                                }

                                MediaType.MULTI_FILE, MediaType.UNKNOWN -> Unit
                            }
                        }
                    }

                    if (details.synopsis.isNotBlank() || details.genres.isNotEmpty() || details.audioLanguages.isNotEmpty() || details.subtitleLanguages.isNotEmpty()) {
                        item(key = "synopsis") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (details.synopsis.isNotBlank()) {
                                    Text(
                                        text = details.synopsis,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Alabaster.copy(alpha = 0.88f)
                                    )
                                }

                                if (details.genres.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        details.genres.forEach { genre ->
                                            Surface(
                                                color = SlateSurface,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, HairlineBorder)
                                            ) {
                                                Text(
                                                    text = genre,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Alabaster,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (details.audioLanguages.isNotEmpty() || details.subtitleLanguages.isNotEmpty()) {
                                    Surface(
                                        color = SlateSurface,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, HairlineBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            if (details.audioLanguages.isNotEmpty()) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("AUDIO", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = details.audioLanguages.joinToString(", "),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Alabaster
                                                    )
                                                }
                                            }
                                            if (details.subtitleLanguages.isNotEmpty()) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("SUBTITLES", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = details.subtitleLanguages.joinToString(", "),
                                                        style = MaterialTheme.typography.bodySmall,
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

                    // Multi-video / Multi-file link list
                    if ((mediaType == MediaType.MULTI_VIDEO || mediaType == MediaType.MULTI_FILE) && details.links.isNotEmpty()) {
                        item(key = "links_header") {
                            Text(
                                text = if (mediaType == MediaType.MULTI_FILE) "Files" else "Videos",
                                style = MaterialTheme.typography.titleLarge,
                                color = Alabaster,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
                            )
                        }
                        items(
                            items = details.links,
                            key = { it.id }
                        ) { link ->
                            val linkKey = buildPlaybackKey(details.item.id, link.id)
                            val linkWatch = watchMap[linkKey]
                            val linkDownload = downloadMap[linkKey]
                            val isCurrent = link.id == currentEpisodeId
                            MediaLinkRowCard(
                                index = details.links.indexOf(link) + 1,
                                parentTitle = details.item.title,
                                mediaLink = link,
                                isCurrent = isCurrent,
                                watchEntry = linkWatch,
                                downloadEntry = linkDownload,
                                onPlay = {
                                    selectedEpisodeId = link.id
                                    val resumePos = if (linkWatch != null && !linkWatch.completed) linkWatch.positionMs else 0L
                                    val localPath = if (linkDownload?.status == DownloadStatus.COMPLETED) linkDownload.localFilePath else null
                                    onPlayMediaLink(details, link, resumePos, localPath)
                                },
                                onDownload = { viewModel.enqueueLinkDownload(details, link) },
                                onCancelDownload = { linkDownload?.let { viewModel.cancelDownload(it.downloadId) } },
                                onDeleteDownload = { linkDownload?.let { viewModel.deleteDownload(it.downloadId) } },
                                onMessage = showMessage
                            )
                        }
                    }

                    // Seasons & Episodes (for Series)
                    if (mediaType == MediaType.SERIES && activeSeason != null) {
                        item(key = "seasons_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp)
                            ) {
                                Text(
                                    text = "Episodes",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Alabaster,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(details.seasons, key = { it.number }) { season ->
                                        val selected = season.number == activeSeason.number
                                        val chipInteraction = remember { MutableInteractionSource() }
                                        val chipShape = RoundedCornerShape(10.dp)
                                        Surface(
                                            onClick = { viewModel.selectSeason(season.number) },
                                            shape = chipShape,
                                            color = if (selected) amber else SlateSurface,
                                            border = if (selected) null else BorderStroke(1.dp, HairlineBorder),
                                            interactionSource = chipInteraction,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .amberHighlight(
                                                    interactionSource = chipInteraction,
                                                    shape = chipShape,
                                                    isSelected = selected
                                                )
                                                .testTag("season_chip_${season.number}")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 16.dp)
                                            ) {
                                                Text(
                                                    text = season.title,
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    color = if (selected) onAmber else MutedSteel
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }

                        items(
                            items = activeSeason.episodes,
                            key = { it.id }
                        ) { episode ->
                            val epKey = buildPlaybackKey(details.item.id, episode.id)
                            val epWatch = watchMap[epKey]
                            val epDownload = downloadMap[epKey]
                            val isCurrent = episode.id == currentEpisodeId
                            EpisodeRowCard(
                                episode = episode,
                                isCurrent = isCurrent,
                                watchEntry = epWatch,
                                downloadEntry = epDownload,
                                onOpenActions = { dialogEpisode = episode }
                            )
                        }
                    }
                }

                // Series episode action popup (Play here / Open with external app / Download)
                dialogEpisode?.let { episode ->
                    val epKey = buildPlaybackKey(details.item.id, episode.id)
                    val epWatch = watchMap[epKey]
                    val epDownload = downloadMap[epKey]
                    EpisodeActionDialog(
                        episode = episode,
                        downloadEntry = epDownload,
                        onDismiss = { dialogEpisode = null },
                        onPlayHere = {
                            dialogEpisode = null
                            selectedEpisodeId = episode.id
                            val resumePos = if (epWatch != null && !epWatch.completed) epWatch.positionMs else 0L
                            val localPath = if (epDownload?.status == DownloadStatus.COMPLETED) epDownload.localFilePath else null
                            onPlayMedia(details, episode, resumePos, localPath)
                        },
                        onOpenExternal = {
                            dialogEpisode = null
                            openWithExternalPlayer(
                                context = context,
                                videoUrl = episode.videoUrl,
                                title = "${details.item.title} - ${episode.title}",
                                onNoPlayerInstalled = showMessage
                            )
                        },
                        onDownload = {
                            dialogEpisode = null
                            viewModel.enqueueDownload(details, episode)
                        },
                        onCancelDownload = {
                            dialogEpisode = null
                            epDownload?.let { viewModel.cancelDownload(it.downloadId) }
                        },
                        onDeleteDownload = {
                            dialogEpisode = null
                            epDownload?.let { viewModel.deleteDownload(it.downloadId) }
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun BackHeader(onBack: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            interactionSource = interactionSource,
            modifier = Modifier.amberHighlight(interactionSource, CircleShape)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Alabaster
            )
        }
    }
}

@Composable
private fun DownloadActionButton(
    download: DownloadEntity?,
    onStart: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(12.dp)
    val amber = MaterialTheme.colorScheme.secondary

    when (download?.status) {
        DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING -> {
            OutlinedButton(
                onClick = onCancel,
                interactionSource = interaction,
                border = BorderStroke(1.dp, amber),
                shape = shape,
                modifier = Modifier
                    .height(48.dp)
                    .amberHighlight(interaction, shape)
                    .testTag("details_cancel_download_button")
            ) {
                CircularProgressIndicator(
                    progress = { (download.progressPercent / 100f).coerceIn(0.05f, 1f) },
                    color = amber,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("${download.progressPercent}%", color = Alabaster)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Outlined.Close, contentDescription = "Cancel", modifier = Modifier.size(16.dp), tint = MutedSteel)
            }
        }

        DownloadStatus.COMPLETED -> {
            OutlinedButton(
                onClick = onDelete,
                interactionSource = interaction,
                border = BorderStroke(1.dp, MintSignal.copy(alpha = 0.6f)),
                shape = shape,
                modifier = Modifier
                    .height(48.dp)
                    .amberHighlight(interaction, shape)
                    .testTag("details_delete_download_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Downloaded", tint = MintSignal, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Saved", color = MintSignal)
            }
        }

        DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
            OutlinedButton(
                onClick = onStart,
                interactionSource = interaction,
                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                shape = shape,
                modifier = Modifier
                    .height(48.dp)
                    .amberHighlight(interaction, shape)
            ) {
                Icon(Icons.Outlined.Replay, contentDescription = "Retry download", tint = AlertCrimson, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry", color = AlertCrimson)
            }
        }

        else -> {
            OutlinedButton(
                onClick = onStart,
                interactionSource = interaction,
                border = BorderStroke(1.dp, HairlineBorder),
                shape = shape,
                modifier = Modifier
                    .height(48.dp)
                    .amberHighlight(interaction, shape)
                    .testTag("details_download_button")
            ) {
                Icon(Icons.Outlined.Download, contentDescription = "Download", tint = Alabaster, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save", color = Alabaster)
            }
        }
    }
}

@Composable
private fun MediaLinkRowCard(
    index: Int,
    parentTitle: String,
    mediaLink: MediaLink,
    isCurrent: Boolean,
    watchEntry: WatchHistoryEntity?,
    downloadEntry: DownloadEntity?,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteDownload: () -> Unit,
    onMessage: (String) -> Unit
) {
    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(14.dp)

    val bgColor = if (isCurrent) amber else SlateSurface
    val titleColor = if (isCurrent) onAmber else Alabaster
    val subtitleColor = if (isCurrent) onAmber.copy(alpha = 0.78f) else MutedSteel
    val badgeBg = if (isCurrent) onAmber.copy(alpha = 0.14f) else amber.copy(alpha = 0.14f)
    val badgeFg = if (isCurrent) onAmber else amber

    Surface(
        shape = shape,
        color = bgColor,
        border = if (isCurrent) null else BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .amberHighlight(
                interactionSource = interaction,
                shape = shape,
                idleBorderColor = HairlineBorder,
                idleBorderWidthDp = if (isCurrent) 0f else 1f,
                isSelected = isCurrent
            )
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = if (mediaLink.isDownloadOnly) onDownload else onPlay
            )
            .testTag("link_row_${mediaLink.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (mediaLink.isDownloadOnly) {
                            Icon(
                                imageVector = Icons.Outlined.InsertDriveFile,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = index.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = badgeFg
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mediaLink.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (mediaLink.isDownloadOnly) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "File link · Tap to download",
                            style = MaterialTheme.typography.labelSmall,
                            color = subtitleColor
                        )
                    }
                }

                IconButton(onClick = onPlay) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play ${mediaLink.title}",
                        tint = if (isCurrent) onAmber else amber,
                        modifier = Modifier.size(22.dp)
                    )
                }

                ExternalPlayerIconButton(
                    videoUrl = mediaLink.link,
                    title = "$parentTitle - ${mediaLink.title}",
                    containerColor = if (isCurrent) onAmber.copy(alpha = 0.14f) else Obsidian.copy(alpha = 0.55f),
                    iconTint = if (isCurrent) onAmber else Alabaster,
                    onMessage = onMessage,
                    testTag = "link_external_player_${mediaLink.id}"
                )

                RowDownloadControl(
                    label = mediaLink.title,
                    downloadEntry = downloadEntry,
                    iconTint = titleColor,
                    onDownload = onDownload,
                    onCancelDownload = onCancelDownload,
                    onDeleteDownload = onDeleteDownload
                )
            }

            if (watchEntry != null && watchEntry.progressFraction > 0.02f) {
                LinearProgressIndicator(
                    progress = { watchEntry.progressFraction },
                    color = if (isCurrent) onAmber else if (watchEntry.completed) MintSignal else amber,
                    trackColor = if (isCurrent) onAmber.copy(alpha = 0.25f) else Obsidian,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: Episode,
    isCurrent: Boolean,
    watchEntry: WatchHistoryEntity?,
    downloadEntry: DownloadEntity?,
    onOpenActions: () -> Unit
) {
    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(14.dp)

    val bgColor = if (isCurrent) amber else SlateSurface
    val titleColor = if (isCurrent) onAmber else Alabaster
    val subtitleColor = if (isCurrent) onAmber.copy(alpha = 0.78f) else MutedSteel
    val badgeBg = if (isCurrent) onAmber.copy(alpha = 0.14f) else amber.copy(alpha = 0.14f)
    val badgeFg = if (isCurrent) onAmber else amber

    Surface(
        onClick = onOpenActions,
        interactionSource = interaction,
        shape = shape,
        color = bgColor,
        border = if (isCurrent) null else BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .amberHighlight(
                interactionSource = interaction,
                shape = shape,
                idleBorderColor = HairlineBorder,
                idleBorderWidthDp = if (isCurrent) 0f else 1f,
                isSelected = isCurrent
            )
            .testTag("episode_row_${episode.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = episode.episodeNumber.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = badgeFg
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = episode.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val epMeta = listOfNotNull(
                        episode.durationLabel.takeIf { it.isNotBlank() },
                        episode.fileSizeLabel.takeIf { it.isNotBlank() },
                        episode.quality.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    if (epMeta.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = epMeta,
                            style = MaterialTheme.typography.labelSmall,
                            color = subtitleColor
                        )
                    }
                }

                // Non-interactive status indicators so clicking anywhere on the row opens the popup
                when (downloadEntry?.status) {
                    DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                        CircularProgressIndicator(
                            progress = { (downloadEntry.progressPercent / 100f).coerceIn(0.05f, 1f) },
                            color = titleColor,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DownloadStatus.COMPLETED -> {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Downloaded",
                            tint = if (isCurrent) onAmber else MintSignal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    else -> Unit
                }

                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "Options for ${episode.title}",
                    tint = titleColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp)
                )
            }

            if (watchEntry != null && watchEntry.progressFraction > 0.02f) {
                LinearProgressIndicator(
                    progress = { watchEntry.progressFraction },
                    color = if (isCurrent) onAmber else if (watchEntry.completed) MintSignal else amber,
                    trackColor = if (isCurrent) onAmber.copy(alpha = 0.25f) else Obsidian,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun EpisodeActionDialog(
    episode: Episode,
    downloadEntry: DownloadEntity?,
    onDismiss: () -> Unit,
    onPlayHere: () -> Unit,
    onOpenExternal: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteDownload: () -> Unit
) {
    val playHereFR = remember { FocusRequester() }
    val externalFR = remember { FocusRequester() }
    val downloadFR = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(50L)
        runCatching { playHereFR.requestFocus() }
    }

    val downloadLabel: String
    val downloadIcon: ImageVector
    val downloadAction: () -> Unit
    when (downloadEntry?.status) {
        DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING -> {
            downloadLabel = "Cancel download (${downloadEntry.progressPercent}%)"
            downloadIcon = Icons.Outlined.Close
            downloadAction = onCancelDownload
        }
        DownloadStatus.COMPLETED -> {
            downloadLabel = "Delete download"
            downloadIcon = Icons.Outlined.DeleteOutline
            downloadAction = onDeleteDownload
        }
        DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
            downloadLabel = "Retry download"
            downloadIcon = Icons.Outlined.Replay
            downloadAction = onDownload
        }
        else -> {
            downloadLabel = "Download"
            downloadIcon = Icons.Outlined.Download
            downloadAction = onDownload
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateSurface,
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("episode_action_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = episode.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Alabaster,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val epMeta = listOfNotNull(
                    "E${episode.episodeNumber.toString().padStart(2, '0')}",
                    episode.durationLabel.takeIf { it.isNotBlank() },
                    episode.fileSizeLabel.takeIf { it.isNotBlank() },
                    episode.quality.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                Text(
                    text = epMeta,
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSteel
                )

                Spacer(modifier = Modifier.height(2.dp))

                EpisodeDialogOptionButton(
                    label = "Play here",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onPlayHere,
                    modifier = Modifier
                        .focusRequester(playHereFR)
                        .focusProperties {
                            up = FocusRequester.Cancel
                            down = externalFR
                        }
                        .testTag("episode_dialog_play_here")
                )

                EpisodeDialogOptionButton(
                    label = "Open with external app",
                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                    onClick = onOpenExternal,
                    modifier = Modifier
                        .focusRequester(externalFR)
                        .focusProperties {
                            up = playHereFR
                            down = downloadFR
                        }
                        .testTag("episode_dialog_external")
                )

                EpisodeDialogOptionButton(
                    label = downloadLabel,
                    icon = downloadIcon,
                    onClick = downloadAction,
                    modifier = Modifier
                        .focusRequester(downloadFR)
                        .focusProperties {
                            up = externalFR
                            down = FocusRequester.Cancel
                        }
                        .testTag("episode_dialog_download")
                )
            }
        }
    }
}

@Composable
private fun EpisodeDialogOptionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val isFocused by interaction.collectIsFocusedAsState()
    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary
    val shape = RoundedCornerShape(12.dp)

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = shape,
        color = if (isFocused) amber else Obsidian,
        border = if (isFocused) null else BorderStroke(1.dp, HairlineBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .amberHighlight(
                interactionSource = interaction,
                shape = shape,
                idleBorderColor = HairlineBorder,
                idleBorderWidthDp = 1f
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isFocused) onAmber else Alabaster,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isFocused) onAmber else Alabaster,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RowDownloadControl(
    label: String,
    downloadEntry: DownloadEntity?,
    iconTint: androidx.compose.ui.graphics.Color,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteDownload: () -> Unit
) {
    when (downloadEntry?.status) {
        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
            IconButton(onClick = onCancelDownload) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { (downloadEntry.progressPercent / 100f).coerceIn(0.05f, 1f) },
                        color = iconTint,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Cancel download $label",
                        tint = iconTint,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        DownloadStatus.COMPLETED -> {
            IconButton(onClick = onDeleteDownload) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete downloaded $label",
                    tint = MintSignal,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        else -> {
            IconButton(onClick = onDownload) {
                Icon(
                    Icons.Outlined.Download,
                    contentDescription = "Download $label",
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
