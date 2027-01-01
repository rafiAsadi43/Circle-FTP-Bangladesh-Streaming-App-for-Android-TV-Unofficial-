package com.example.ui.screens.search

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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateView
import com.example.ui.components.GridLoadingSkeleton
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.amberHighlight
import com.example.ui.theme.Alabaster
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SlateSurface
import androidx.compose.ui.text.font.FontWeight

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onOpenDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    val amber = MaterialTheme.colorScheme.secondary
    val onAmber = MaterialTheme.colorScheme.onSecondary

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Search",
                style = MaterialTheme.typography.headlineLarge,
                color = Alabaster
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("search_input"),
            placeholder = {
                Text(
                    text = "Title, year, quality, or genre…",
                    color = MutedSteel
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = amber
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.onQueryChange("") },
                        modifier = Modifier.testTag("search_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = MutedSteel
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = amber,
                unfocusedBorderColor = HairlineBorder,
                focusedContainerColor = SlateSurface,
                unfocusedContainerColor = SlateSurface,
                focusedTextColor = Alabaster,
                unfocusedTextColor = Alabaster,
                cursorColor = amber
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Suggested search chips when query is blank
        if (query.isBlank()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.suggestedQueries) { chipText ->
                    val chipInteraction = remember { MutableInteractionSource() }
                    FilterChip(
                        selected = false,
                        onClick = { viewModel.onQueryChange(chipText) },
                        interactionSource = chipInteraction,
                        label = { Text(chipText, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SlateSurface,
                            labelColor = MutedSteel
                        ),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .amberHighlight(chipInteraction, RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        // Category filter chips
        if (categories.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories, key = { it.id }) { category ->
                    val selected = selectedCategoryId == category.id
                    val chipInteraction = remember { MutableInteractionSource() }
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectCategory(category.id) },
                        interactionSource = chipInteraction,
                        label = {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SlateSurface,
                            labelColor = MutedSteel,
                            selectedContainerColor = amber,
                            selectedLabelColor = onAmber
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = amber
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .amberHighlight(chipInteraction, RoundedCornerShape(8.dp), isSelected = selected)
                            .testTag("search_cat_chip_${category.id}")
                    )
                }
            }
        }

        when (val state = uiState) {
            is UiState.Loading -> GridLoadingSkeleton()

            is UiState.Empty -> EmptyStateView(
                title = "No matches found",
                message = state.message,
                icon = Icons.Outlined.SearchOff,
                actionLabel = "Reset Filters",
                onAction = { viewModel.clearFilters() },
                modifier = Modifier.weight(1f)
            )

            is UiState.Error -> ErrorStateView(
                title = "Search failed",
                message = state.message,
                onRetry = { viewModel.retry() },
                modifier = Modifier.weight(1f)
            )

            is UiState.Success -> {
                val payload = state.data
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("search_results_grid")
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "${payload.totalItems} sample results",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSteel
                        )
                    }

                    items(payload.items, key = { it.id }) { item ->
                        MediaPosterCard(
                            item = item,
                            onClick = { onOpenDetails(item.id) }
                        )
                    }

                    if (payload.hasMore || payload.isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (payload.isLoadingMore) {
                                    CircularProgressIndicator(
                                        color = amber,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    val loadMoreInteraction = remember { MutableInteractionSource() }
                                    OutlinedButton(
                                        onClick = { viewModel.loadMore() },
                                        interactionSource = loadMoreInteraction,
                                        border = BorderStroke(1.dp, HairlineBorder),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .amberHighlight(loadMoreInteraction, RoundedCornerShape(12.dp))
                                    ) {
                                        Text("Load More", color = Alabaster)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
