package com.example.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.Downloading
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.PosterArtwork
import com.example.ui.components.QualityBadge
import com.example.ui.components.amberHighlight
import com.example.ui.components.rememberShimmerBrush
import com.example.ui.theme.Alabaster
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintSignal
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SlateSurface
import com.example.util.ExternalPlayerIconButton
import com.example.util.FormatUtils
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onResumeEntry: (WatchHistoryEntity) -> Unit,
    onOpenDetails: (String) -> Unit,
    onPlayDownload: (DownloadEntity) -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showClearDialog by remember { mutableStateOf(false) }
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val downloadsState by viewModel.downloadsState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = remember(snackbarHostState, scope) {
        { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
    }

    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Alabaster,
                    modifier = Modifier.weight(1f)
                )
                if (selectedTab == 0 && historyState is UiState.Success) {
                    TextButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("library_clear_history_button")
                    ) {
                        Text("Clear", color = MutedSteel)
                    }
                }
            }

            // Prominent amber selected / dark unselected pill tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val tab0Interaction = remember { MutableInteractionSource() }
                val tab1Interaction = remember { MutableInteractionSource() }
                val shape = RoundedCornerShape(10.dp)

                Surface(
                    onClick = { selectedTab = 0 },
                    shape = shape,
                    color = if (selectedTab == 0) amber else SlateSurface,
                    border = if (selectedTab == 0) null else BorderStroke(1.dp, HairlineBorder),
                    interactionSource = tab0Interaction,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .amberHighlight(tab0Interaction, shape, isSelected = selectedTab == 0)
                        .testTag("library_tab_history")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Continue Watching",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selectedTab == 0) onAmber else MutedSteel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = { selectedTab = 1 },
                    shape = shape,
                    color = if (selectedTab == 1) amber else SlateSurface,
                    border = if (selectedTab == 1) null else BorderStroke(1.dp, HairlineBorder),
                    interactionSource = tab1Interaction,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .amberHighlight(tab1Interaction, shape, isSelected = selectedTab == 1)
                        .testTag("library_tab_downloads")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Downloads",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selectedTab == 1) onAmber else MutedSteel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (selectedTab) {
                0 -> ContinueWatchingTab(
                    uiState = historyState,
                    onResumeEntry = onResumeEntry,
                    onOpenDetails = onOpenDetails,
                    onRemoveEntry = viewModel::removeHistoryEntry,
                    onRetry = viewModel::refresh,
                    onExploreCatalog = onExploreCatalog,
                    onMessage = showMessage
                )
                1 -> DownloadsTab(
                    uiState = downloadsState,
                    onPlayDownload = onPlayDownload,
                    onOpenDetails = onOpenDetails,
                    onRetryDownload = viewModel::retryDownload,
                    onCancelDownload = viewModel::cancelDownload,
                    onDeleteDownload = viewModel::deleteDownload,
                    onRetryLoad = viewModel::refresh,
                    onExploreCatalog = onExploreCatalog,
                    onMessage = showMessage
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = SlateSurface,
            titleContentColor = Alabaster,
            textContentColor = MutedSteel,
            title = { Text("Clear watch history?") },
            text = {
                Text("This removes all saved resume positions from this device. Downloads are not affected.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlertCrimson,
                        contentColor = Alabaster
                    ),
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = Alabaster)
                }
            }
        )
    }
}

@Composable
private fun ContinueWatchingTab(
    uiState: UiState<List<WatchHistoryEntity>>,
    onResumeEntry: (WatchHistoryEntity) -> Unit,
    onOpenDetails: (String) -> Unit,
    onRemoveEntry: (String) -> Unit,
    onRetry: () -> Unit,
    onExploreCatalog: () -> Unit,
    onMessage: (String) -> Unit
) {
    when (uiState) {
        is UiState.Loading -> LibraryLoadingSkeleton()
        is UiState.Empty -> EmptyStateView(
            title = "Nothing watched yet",
            message = uiState.message,
            icon = Icons.Outlined.History,
            actionLabel = "Explore Catalog",
            onAction = onExploreCatalog
        )
        is UiState.Error -> ErrorStateView(
            title = "Couldn't load history",
            message = uiState.message,
            onRetry = onRetry
        )
        is UiState.Success -> {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("library_history_list")
            ) {
                items(uiState.data, key = { it.playbackKey }) { entry ->
                    HistoryItemCard(
                        entry = entry,
                        onResume = { onResumeEntry(entry) },
                        onOpenDetails = { onOpenDetails(entry.contentId) },
                        onRemove = { onRemoveEntry(entry.playbackKey) },
                        onMessage = onMessage
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    entry: WatchHistoryEntity,
    onResume: () -> Unit,
    onOpenDetails: () -> Unit,
    onRemove: () -> Unit,
    onMessage: (String) -> Unit
) {
    val amber = MaterialTheme.colorScheme.secondary
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)

    Surface(
        color = SlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .amberHighlight(interaction, shape, HairlineBorder, 1f)
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = onResume
            )
            .testTag("history_card_${entry.playbackKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenDetails)
            ) {
                PosterArtwork(
                    title = entry.title,
                    year = entry.year,
                    posterFilename = entry.posterFilename,
                    sampleArtKey = entry.sampleArtKey,
                    showProceduralTitle = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Alabaster,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!entry.episodeTitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entry.episodeTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSteel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (entry.quality.isNotBlank()) {
                        QualityBadge(quality = entry.quality)
                    }
                    if (entry.year > 0) {
                        Text(
                            text = entry.year.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSteel
                        )
                    }
                    if (entry.completed) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Completed",
                                tint = MintSignal,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Watched",
                                style = MaterialTheme.typography.labelSmall,
                                color = MintSignal
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { entry.progressFraction },
                    color = if (entry.completed) MintSignal else amber,
                    trackColor = ElevatedSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                val remainingMs = (entry.durationMs - entry.positionMs).coerceAtLeast(0L)
                Text(
                    text = if (entry.completed) {
                        "Completed · Tap to rewatch"
                    } else {
                        "${FormatUtils.formatDuration(entry.positionMs)} watched · ${FormatUtils.formatDuration(remainingMs)} left"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = MutedSteel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onResume,
                    modifier = Modifier.testTag("history_play_${entry.playbackKey}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = if (entry.completed) "Rewatch" else "Resume",
                        tint = amber
                    )
                }
                if (entry.videoUrl.isNotBlank()) {
                    ExternalPlayerIconButton(
                        videoUrl = entry.videoUrl,
                        title = listOfNotNull(entry.title, entry.episodeTitle).joinToString(" - "),
                        containerColor = Obsidian.copy(alpha = 0.5f),
                        onMessage = onMessage,
                        testTag = "history_external_player_${entry.playbackKey}"
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("history_remove_${entry.playbackKey}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove from history",
                        tint = MutedSteel,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadsTab(
    uiState: UiState<DownloadsSummary>,
    onPlayDownload: (DownloadEntity) -> Unit,
    onOpenDetails: (String) -> Unit,
    onRetryDownload: (DownloadEntity) -> Unit,
    onCancelDownload: (String) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onRetryLoad: () -> Unit,
    onExploreCatalog: () -> Unit,
    onMessage: (String) -> Unit
) {
    when (uiState) {
        is UiState.Loading -> LibraryLoadingSkeleton()
        is UiState.Empty -> EmptyStateView(
            title = "No offline downloads",
            message = uiState.message,
            icon = Icons.Outlined.DownloadDone,
            actionLabel = "Explore Catalog",
            onAction = onExploreCatalog
        )
        is UiState.Error -> ErrorStateView(
            title = "Couldn't load downloads",
            message = uiState.message,
            onRetry = onRetryLoad
        )
        is UiState.Success -> {
            val summary = uiState.data
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("library_downloads_list")
            ) {
                item(key = "storage_summary") {
                    Surface(
                        color = SlateSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OfflinePin,
                                contentDescription = "Storage summary",
                                tint = MintSignal,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${summary.completedCount} offline · ${summary.activeCount} active",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Alabaster
                                )
                                Text(
                                    text = "App storage used: ${FormatUtils.formatBytes(summary.totalCompletedBytes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = MutedSteel
                                )
                            }
                        }
                    }
                }

                items(summary.items, key = { it.downloadId }) { item ->
                    DownloadItemCard(
                        entity = item,
                        onPlay = { onPlayDownload(item) },
                        onOpenDetails = { onOpenDetails(item.contentId) },
                        onRetry = { onRetryDownload(item) },
                        onCancel = { onCancelDownload(item.downloadId) },
                        onDelete = { onDeleteDownload(item.downloadId) },
                        onMessage = onMessage
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadItemCard(
    entity: DownloadEntity,
    onPlay: () -> Unit,
    onOpenDetails: () -> Unit,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onMessage: (String) -> Unit
) {
    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)

    val (statusLabel, statusColor) = when (entity.status) {
        DownloadStatus.COMPLETED -> "Offline Ready" to MintSignal
        DownloadStatus.DOWNLOADING -> "Downloading ${entity.progressPercent}%" to ChampagneGold
        DownloadStatus.QUEUED -> "Queued" to ChampagneGold
        DownloadStatus.FAILED -> "Failed" to AlertCrimson
        DownloadStatus.CANCELLED -> "Cancelled" to MutedSteel
        else -> entity.status to MutedSteel
    }

    Surface(
        color = SlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .amberHighlight(interaction, shape, HairlineBorder, 1f)
            .clip(shape)
            .clickable(
                enabled = entity.status == DownloadStatus.COMPLETED,
                interactionSource = interaction,
                indication = ripple(),
                onClick = onPlay
            )
            .testTag("download_card_${entity.downloadId}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(98.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenDetails)
                ) {
                    PosterArtwork(
                        title = entity.title,
                        year = entity.year,
                        posterFilename = entity.posterFilename,
                        sampleArtKey = entity.sampleArtKey,
                        showProceduralTitle = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entity.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Alabaster,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!entity.subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = entity.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (entity.quality.isNotBlank()) {
                            QualityBadge(quality = entity.quality)
                        }
                        StatusChip(label = statusLabel, color = statusColor)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    when (entity.status) {
                        DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                            if (entity.status == DownloadStatus.DOWNLOADING && entity.progressPercent > 0) {
                                LinearProgressIndicator(
                                    progress = { (entity.progressPercent / 100f).coerceIn(0f, 1f) },
                                    color = amber,
                                    trackColor = ElevatedSlate,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                )
                            } else {
                                LinearProgressIndicator(
                                    color = amber,
                                    trackColor = ElevatedSlate,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            val sizeText = if (entity.totalBytes > 0L) {
                                "${FormatUtils.formatBytes(entity.bytesDownloaded)} / ${FormatUtils.formatBytes(entity.totalBytes)}"
                            } else {
                                FormatUtils.formatBytes(entity.bytesDownloaded)
                            }
                            Text(
                                text = sizeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MutedSteel
                            )
                        }
                        DownloadStatus.COMPLETED -> {
                            Text(
                                text = FormatUtils.formatBytes(
                                    if (entity.totalBytes > 0L) entity.totalBytes else entity.bytesDownloaded
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MutedSteel
                            )
                        }
                        DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
                            Text(
                                text = entity.errorMessage ?: "Tap retry to download again.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (entity.status == DownloadStatus.FAILED) AlertCrimson else MutedSteel,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (entity.status) {
                    DownloadStatus.COMPLETED -> {
                        val playInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onPlay,
                            interactionSource = playInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = amber,
                                contentColor = onAmber
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .amberHighlight(playInteraction, RoundedCornerShape(12.dp))
                                .testTag("download_play_${entity.downloadId}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play Offline", fontWeight = FontWeight.Bold)
                        }
                        ExternalPlayerIconButton(
                            videoUrl = entity.videoUrl,
                            title = listOfNotNull(entity.title, entity.subtitle).joinToString(" - "),
                            onMessage = onMessage,
                            testTag = "download_external_player_${entity.downloadId}"
                        )
                    }
                    DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING -> {
                        val cancelInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onCancel,
                            interactionSource = cancelInteraction,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .amberHighlight(cancelInteraction, RoundedCornerShape(12.dp))
                                .testTag("download_cancel_${entity.downloadId}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = null,
                                tint = Alabaster,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cancel", color = Alabaster)
                        }
                    }
                    DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
                        val retryInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onRetry,
                            interactionSource = retryInteraction,
                            border = BorderStroke(1.dp, amber.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .height(48.dp)
                                .amberHighlight(retryInteraction, RoundedCornerShape(12.dp))
                                .testTag("download_retry_${entity.downloadId}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = amber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", color = amber)
                        }
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("download_delete_${entity.downloadId}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete download",
                        tint = MutedSteel
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    color: Color
) {
    val icon = when (color) {
        MintSignal -> Icons.Filled.CheckCircle
        ChampagneGold -> Icons.Outlined.Downloading
        AlertCrimson -> Icons.Outlined.ErrorOutline
        else -> null
    }
    Surface(
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LibraryLoadingSkeleton() {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(4) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateSurface)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(104.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmer)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmer)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(shimmer)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(shimmer)
                    )
                }
            }
        }
    }
}
