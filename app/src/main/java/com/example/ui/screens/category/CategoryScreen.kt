package com.example.ui.screens.category

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GridLoadingSkeleton
import com.example.ui.components.MediaPosterCard
import com.example.ui.theme.Alabaster
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinemaVermilion
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SlateSurface

@Composable
fun CategoryScreen(
    categoryId: Int,
    viewModel: CategoryViewModel,
    onBack: () -> Unit,
    onOpenDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()

    val progressByContentId = remember(history) {
        history.groupBy { it.contentId }
            .mapValues { (_, list) -> list.maxOf { it.progressFraction } }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val total = gridState.layoutInfo.totalItemsCount
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 4
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.loadNextPage()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
    ) {
        val headerTitle = (uiState as? UiState.Success)?.data?.category?.name ?: "Category #$categoryId"

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("category_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Alabaster
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Alabaster,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "/category/$categoryId",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSteel
                )
            }
        }

        when (val state = uiState) {
            is UiState.Loading -> GridLoadingSkeleton()

            is UiState.Empty -> EmptyStateView(
                title = "Empty Category",
                message = state.message,
                actionLabel = "Reload",
                onAction = { viewModel.loadFirstPage() },
                modifier = Modifier.weight(1f)
            )

            is UiState.Error -> ErrorStateView(
                title = "Couldn't load category",
                message = state.message,
                onRetry = { viewModel.loadFirstPage() },
                modifier = Modifier.weight(1f)
            )

            is UiState.Success -> {
                val payload = state.data
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("category_grid")
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Surface(
                            color = SlateSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${payload.totalItems} sample titles",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Alabaster
                                )
                                Text(
                                    text = "Page ${payload.currentPage} of ${payload.totalPages}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                    }

                    items(
                        items = payload.items,
                        key = { it.id }
                    ) { item ->
                        MediaPosterCard(
                            item = item,
                            progressFraction = progressByContentId[item.id],
                            onClick = { onOpenDetails(item.id) }
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                payload.isLoadingMore -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = CinemaVermilion,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Loading page ${payload.currentPage + 1}…",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedSteel
                                        )
                                    }
                                }
                                payload.loadMoreError != null -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = payload.loadMoreError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AlertCrimson
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.loadNextPage() },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Retry Page")
                                        }
                                    }
                                }
                                payload.hasMore -> {
                                    OutlinedButton(
                                        onClick = { viewModel.loadNextPage() },
                                        border = BorderStroke(1.dp, HairlineBorder),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("category_load_more_button")
                                    ) {
                                        Text(
                                            text = "Load More (Page ${payload.currentPage + 1}/${payload.totalPages})",
                                            color = Alabaster
                                        )
                                    }
                                }
                                else -> {
                                    Text(
                                        text = "End of sample category list",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSteel.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
