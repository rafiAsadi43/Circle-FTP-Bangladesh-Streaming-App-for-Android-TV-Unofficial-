package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.CategoryRow
import com.example.data.model.MediaItem
import com.example.data.model.UiState
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.DataSourceInfoSheet
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.HomeLoadingSkeleton
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.PosterArtwork
import com.example.ui.components.QualityBadge
import com.example.ui.components.amberHighlight
import com.example.ui.theme.Alabaster
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SlateSurface

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenDetails: (String) -> Unit,
    onOpenCategory: (Int) -> Unit,
    onResumeEntry: (WatchHistoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val continueWatching by viewModel.continueWatching.collectAsStateWithLifecycle()
    val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
    var showDataSourceSheet by remember { mutableStateOf(false) }

    val progressByContentId = remember(allHistory) {
        allHistory.groupBy { it.contentId }
            .mapValues { (_, list) -> list.maxOf { it.progressFraction } }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        when (val state = uiState) {
            is UiState.Loading -> {
                Column {
                    HomeHeaderBar(
                        onOpenInfo = { showDataSourceSheet = true },
                        onRefresh = { viewModel.loadHome() }
                    )
                    HomeLoadingSkeleton()
                }
            }

            is UiState.Empty -> {
                Column {
                    HomeHeaderBar(
                        onOpenInfo = { showDataSourceSheet = true },
                        onRefresh = { viewModel.loadHome() }
                    )
                    EmptyStateView(
                        title = "No posts available",
                        message = state.message,
                        actionLabel = "Reload Catalog",
                        onAction = { viewModel.loadHome() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            is UiState.Error -> {
                Column {
                    HomeHeaderBar(
                        onOpenInfo = { showDataSourceSheet = true },
                        onRefresh = { viewModel.loadHome() }
                    )
                    ErrorStateView(
                        title = "Couldn't load Home",
                        message = state.message,
                        onRetry = { viewModel.loadHome() },
                        secondaryLabel = "Server Info",
                        onSecondaryAction = { showDataSourceSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            is UiState.Success -> {
                val payload = state.data
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_list"),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    if (payload.featured != null) {
                        item(key = "hero") {
                            FeaturedHeroBanner(
                                item = payload.featured,
                                onOpenDetails = { onOpenDetails(payload.featured.id) },
                                onOpenInfo = { showDataSourceSheet = true },
                                onRefresh = { viewModel.loadHome() }
                            )
                        }
                    } else {
                        item(key = "header_only") {
                            HomeHeaderBar(
                                onOpenInfo = { showDataSourceSheet = true },
                                onRefresh = { viewModel.loadHome() }
                            )
                        }
                    }

                    if (continueWatching.isNotEmpty()) {
                        item(key = "continue_watching") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 22.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Continue Watching",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Alabaster
                                    )
                                    Text(
                                        text = "${continueWatching.size} active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSteel
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = continueWatching.take(10),
                                        key = { it.playbackKey }
                                    ) { entry ->
                                        ContinueWatchingCard(
                                            entry = entry,
                                            onResume = { onResumeEntry(entry) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(
                        items = payload.rows,
                        key = { "cat_${it.category.id}" }
                    ) { row ->
                        CategoryShelfRow(
                            row = row,
                            progressByContentId = progressByContentId,
                            onItemClick = onOpenDetails,
                            onViewMore = if (row.category.isBrowseable) {
                                { onOpenCategory(row.category.id) }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }

        if (showDataSourceSheet) {
            DataSourceInfoSheet(
                onDismiss = { showDataSourceSheet = false },
                onReload = { viewModel.loadHome() }
            )
        }
    }
}

@Composable
private fun HomeHeaderBar(
    onOpenInfo: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val amber = MaterialTheme.colorScheme.secondary
    val refreshInteraction = remember { MutableInteractionSource() }
    val infoInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(amber)
            )
            Text(
                text = "CircleFTP",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineMedium,
                color = Alabaster
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onRefresh,
                interactionSource = refreshInteraction,
                modifier = Modifier
                    .amberHighlight(refreshInteraction, RoundedCornerShape(12.dp))
                    .testTag("home_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh catalog",
                    tint = Alabaster,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onOpenInfo,
                interactionSource = infoInteraction,
                modifier = Modifier
                    .amberHighlight(infoInteraction, RoundedCornerShape(12.dp))
                    .testTag("home_info_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Server info",
                    tint = amber,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    item: MediaItem,
    onOpenDetails: () -> Unit,
    onOpenInfo: () -> Unit,
    onRefresh: () -> Unit
) {
    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary
    val playInteraction = remember { MutableInteractionSource() }
    val detailsInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
    ) {
        PosterArtwork(
            title = item.title,
            year = item.year,
            posterFilename = item.posterFilename,
            sampleArtKey = item.sampleArtKey,
            showProceduralTitle = false,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Obsidian.copy(alpha = 0.78f),
                            0.28f to Color.Transparent,
                            0.55f to Obsidian.copy(alpha = 0.45f),
                            1.0f to Obsidian
                        )
                    )
                )
        )

        HomeHeaderBar(
            onOpenInfo = onOpenInfo,
            onRefresh = onRefresh
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (item.quality.isNotBlank()) {
                    QualityBadge(quality = item.quality)
                }
                if (item.year > 0) {
                    Surface(
                        color = SlateSurface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            text = item.year.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Alabaster,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                if (item.durationLabel.isNotBlank()) {
                    Text(
                        text = item.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.displayLarge,
                color = Alabaster,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenDetails,
                    interactionSource = playInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = amber,
                        contentColor = onAmber
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .amberHighlight(playInteraction, RoundedCornerShape(12.dp))
                        .testTag("hero_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Watch Now", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenDetails,
                    interactionSource = detailsInteraction,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .amberHighlight(detailsInteraction, RoundedCornerShape(12.dp))
                        .testTag("hero_details_button")
                ) {
                    Text("Details", color = Alabaster)
                }
            }
        }
    }
}

@Composable
private fun CategoryShelfRow(
    row: CategoryRow,
    progressByContentId: Map<String, Float>,
    onItemClick: (String) -> Unit,
    onViewMore: (() -> Unit)?
) {
    val amber = MaterialTheme.colorScheme.secondary
    val viewMoreInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = row.category.name,
                style = MaterialTheme.typography.titleLarge,
                color = Alabaster,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (onViewMore != null) {
                TextButton(
                    onClick = onViewMore,
                    interactionSource = viewMoreInteraction,
                    modifier = Modifier
                        .height(48.dp)
                        .amberHighlight(viewMoreInteraction, RoundedCornerShape(10.dp))
                        .testTag("view_more_cat_${row.category.id}")
                ) {
                    Text(
                        text = "View More",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = amber
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "View more ${row.category.name}",
                        tint = amber,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = row.items,
                key = { "${row.category.id}_${it.id}" }
            ) { item ->
                MediaPosterCard(
                    item = item,
                    progressFraction = progressByContentId[item.id],
                    onClick = { onItemClick(item.id) },
                    modifier = Modifier.width(126.dp)
                )
            }
        }
    }
}
