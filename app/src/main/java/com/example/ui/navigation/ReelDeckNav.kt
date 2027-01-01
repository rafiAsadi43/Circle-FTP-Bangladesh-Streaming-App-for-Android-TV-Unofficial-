package com.example.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.local.DownloadEntity
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.Episode
import com.example.data.model.MediaDetails
import com.example.data.model.MediaLink
import com.example.di.AppContainer
import com.example.ui.screens.category.CategoryScreen
import com.example.ui.screens.category.CategoryViewModel
import com.example.ui.screens.details.DetailsScreen
import com.example.ui.screens.details.DetailsViewModel
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.home.HomeViewModel
import com.example.ui.screens.library.LibraryScreen
import com.example.ui.screens.library.LibraryViewModel
import com.example.ui.screens.player.PlayerMetadata
import com.example.ui.screens.player.PlayerScreen
import com.example.ui.screens.player.PlayerViewModel
import com.example.ui.screens.search.SearchScreen
import com.example.ui.screens.search.SearchViewModel
import com.example.ui.components.amberHighlight
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SlateSurface
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object SearchRoute

@Serializable
object LibraryRoute

@Serializable
data class CategoryRoute(val categoryId: Int)

@Serializable
data class DetailsRoute(val contentId: String)

@Serializable
data class PlayerRoute(
    val contentId: String,
    val episodeId: String? = null,
    val title: String,
    val episodeTitle: String? = null,
    val year: Int,
    val quality: String,
    val sampleArtKey: String,
    val posterFilename: String? = null,
    val mediaType: String,
    val videoUrl: String,
    val localFilePath: String? = null,
    val resumePositionMs: Long = 0L
)

private data class TopLevelDestination(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination(
        route = HomeRoute,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = SearchRoute,
        label = "Search",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    TopLevelDestination(
        route = LibraryRoute,
        label = "Library",
        selectedIcon = Icons.Filled.VideoLibrary,
        unselectedIcon = Icons.Outlined.VideoLibrary,
        testTag = "nav_library"
    )
)

@Composable
fun ReelDeckApp(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val showBottomBar = currentDestination?.let { dest ->
        dest.hasRoute<HomeRoute>() ||
            dest.hasRoute<SearchRoute>() ||
            dest.hasRoute<LibraryRoute>()
    } ?: true

    fun navigateToPlayerFromDetails(
        details: MediaDetails,
        episode: Episode?,
        resumePositionMs: Long,
        localFilePath: String?
    ) {
        val streamUrl = episode?.videoUrl ?: details.videoUrl ?: details.downloadUrl ?: ""
        val episodeLabel = episode?.let {
            "S${it.seasonNumber.toString().padStart(2, '0')}E${it.episodeNumber.toString().padStart(2, '0')} · ${it.title}"
        }
        navController.navigate(
            PlayerRoute(
                contentId = details.item.id,
                episodeId = episode?.id,
                title = details.item.title,
                episodeTitle = episodeLabel,
                year = details.item.year,
                quality = episode?.quality?.takeIf { it.isNotBlank() } ?: details.item.quality,
                sampleArtKey = details.item.sampleArtKey,
                posterFilename = details.item.posterFilename,
                mediaType = details.item.type.name,
                videoUrl = streamUrl,
                localFilePath = localFilePath,
                resumePositionMs = resumePositionMs
            )
        )
    }

    fun navigateToPlayerFromLink(
        details: MediaDetails,
        mediaLink: MediaLink,
        resumePositionMs: Long,
        localFilePath: String?
    ) {
        navController.navigate(
            PlayerRoute(
                contentId = details.item.id,
                episodeId = mediaLink.id,
                title = details.item.title,
                episodeTitle = mediaLink.title,
                year = details.item.year,
                quality = details.item.quality,
                sampleArtKey = details.item.sampleArtKey,
                posterFilename = details.item.posterFilename,
                mediaType = details.item.type.name,
                videoUrl = mediaLink.link,
                localFilePath = localFilePath,
                resumePositionMs = resumePositionMs
            )
        )
    }

    fun navigateToPlayerFromHistory(entry: WatchHistoryEntity) {
        navController.navigate(
            PlayerRoute(
                contentId = entry.contentId,
                episodeId = entry.episodeId,
                title = entry.title,
                episodeTitle = entry.episodeTitle,
                year = entry.year,
                quality = entry.quality,
                sampleArtKey = entry.sampleArtKey,
                posterFilename = entry.posterFilename,
                mediaType = entry.mediaType,
                videoUrl = entry.videoUrl,
                localFilePath = null,
                resumePositionMs = if (entry.completed) 0L else entry.positionMs
            )
        )
    }

    fun navigateToPlayerFromDownload(entity: DownloadEntity) {
        navController.navigate(
            PlayerRoute(
                contentId = entity.contentId,
                episodeId = entity.episodeId,
                title = entity.title,
                episodeTitle = entity.subtitle,
                year = entity.year,
                quality = entity.quality,
                sampleArtKey = entity.sampleArtKey,
                posterFilename = entity.posterFilename,
                mediaType = if (entity.episodeId != null) "SERIES" else "MOVIE",
                videoUrl = entity.videoUrl,
                localFilePath = entity.localFilePath,
                resumePositionMs = 0L
            )
        )
    }

    Scaffold(
        containerColor = Obsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (showBottomBar) {
                TopNavTabBar(
                    destinations = TOP_LEVEL_DESTINATIONS,
                    currentDestination = currentDestination,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
            modifier = Modifier
                .fillMaxSize()
                .background(Obsidian)
                .padding(innerPadding)
                .then(
                    if (currentDestination?.hasRoute<PlayerRoute>() == true) Modifier
                    else Modifier.navigationBarsPadding()
                )
        ) {
            composable<HomeRoute> {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = simpleFactory {
                        HomeViewModel(
                            mediaRepository = container.mediaRepository,
                            localLibrary = container.localLibraryRepository
                        )
                    }
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenDetails = { contentId -> navController.navigate(DetailsRoute(contentId)) },
                    onOpenCategory = { categoryId -> navController.navigate(CategoryRoute(categoryId)) },
                    onResumeEntry = { entry -> navigateToPlayerFromHistory(entry) }
                )
            }

            composable<SearchRoute> {
                val searchViewModel: SearchViewModel = viewModel(
                    factory = simpleFactory {
                        SearchViewModel(mediaRepository = container.mediaRepository)
                    }
                )
                SearchScreen(
                    viewModel = searchViewModel,
                    onOpenDetails = { contentId -> navController.navigate(DetailsRoute(contentId)) }
                )
            }

            composable<LibraryRoute> {
                val libraryViewModel: LibraryViewModel = viewModel(
                    factory = simpleFactory {
                        LibraryViewModel(
                            localLibrary = container.localLibraryRepository,
                            downloadRepository = container.downloadRepository
                        )
                    }
                )
                LibraryScreen(
                    viewModel = libraryViewModel,
                    onResumeEntry = { entry -> navigateToPlayerFromHistory(entry) },
                    onOpenDetails = { contentId -> navController.navigate(DetailsRoute(contentId)) },
                    onPlayDownload = { download -> navigateToPlayerFromDownload(download) },
                    onExploreCatalog = {
                        navController.navigate(HomeRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable<CategoryRoute> { entry ->
                val route = entry.toRoute<CategoryRoute>()
                val categoryViewModel: CategoryViewModel = viewModel(
                    key = "category_${route.categoryId}",
                    factory = simpleFactory {
                        CategoryViewModel(
                            categoryId = route.categoryId,
                            mediaRepository = container.mediaRepository,
                            localLibrary = container.localLibraryRepository
                        )
                    }
                )
                CategoryScreen(
                    categoryId = route.categoryId,
                    viewModel = categoryViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenDetails = { contentId -> navController.navigate(DetailsRoute(contentId)) }
                )
            }

            composable<DetailsRoute> { entry ->
                val route = entry.toRoute<DetailsRoute>()
                val detailsViewModel: DetailsViewModel = viewModel(
                    key = "details_${route.contentId}",
                    factory = simpleFactory {
                        DetailsViewModel(
                            contentId = route.contentId,
                            mediaRepository = container.mediaRepository,
                            localLibrary = container.localLibraryRepository,
                            downloadRepository = container.downloadRepository
                        )
                    }
                )
                DetailsScreen(
                    contentId = route.contentId,
                    viewModel = detailsViewModel,
                    onBack = { navController.popBackStack() },
                    onPlayMedia = { details, episode, resumePositionMs, localFilePath ->
                        navigateToPlayerFromDetails(
                            details = details,
                            episode = episode,
                            resumePositionMs = resumePositionMs,
                            localFilePath = localFilePath
                        )
                    },
                    onPlayMediaLink = { details, mediaLink, resumePositionMs, localFilePath ->
                        navigateToPlayerFromLink(
                            details = details,
                            mediaLink = mediaLink,
                            resumePositionMs = resumePositionMs,
                            localFilePath = localFilePath
                        )
                    }
                )
            }

            composable<PlayerRoute> { entry ->
                val route = entry.toRoute<PlayerRoute>()
                val playerViewModel: PlayerViewModel = viewModel(
                    key = "player_${route.contentId}_${route.episodeId.orEmpty()}",
                    factory = simpleFactory {
                        PlayerViewModel(
                            metadata = PlayerMetadata(
                                contentId = route.contentId,
                                episodeId = route.episodeId,
                                title = route.title,
                                episodeTitle = route.episodeTitle,
                                year = route.year,
                                quality = route.quality,
                                sampleArtKey = route.sampleArtKey,
                                posterFilename = route.posterFilename,
                                mediaType = route.mediaType,
                                videoUrl = route.videoUrl,
                                localFilePath = route.localFilePath,
                                initialResumeMs = route.resumePositionMs
                            ),
                            localLibrary = container.localLibraryRepository
                        )
                    }
                )
                PlayerScreen(
                    viewModel = playerViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun TopNavTabBar(
    destinations: List<TopLevelDestination>,
    currentDestination: androidx.navigation.NavDestination?,
    onSelect: (Any) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CharcoalSurface)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { destination ->
                val selected = currentDestination?.let { dest ->
                    when (destination.route) {
                        is HomeRoute -> dest.hasRoute<HomeRoute>()
                        is SearchRoute -> dest.hasRoute<SearchRoute>()
                        is LibraryRoute -> dest.hasRoute<LibraryRoute>()
                        else -> false
                    }
                } ?: (destination.route is HomeRoute)

                val interactionSource = remember { MutableInteractionSource() }
                val shape = RoundedCornerShape(12.dp)
                val bgColor = if (selected) MaterialTheme.colorScheme.secondary else SlateSurface
                val contentColor = if (selected) MaterialTheme.colorScheme.onSecondary else MutedSteel

                Surface(
                    onClick = { onSelect(destination.route) },
                    shape = shape,
                    color = bgColor,
                    border = if (selected) null else BorderStroke(1.dp, HairlineBorder),
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .amberHighlight(
                            interactionSource = interactionSource,
                            shape = shape,
                            isSelected = selected
                        )
                        .testTag(destination.testTag)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = destination.label,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HairlineBorder)
        )
    }
}

private inline fun <reified VM : ViewModel> simpleFactory(
    crossinline creator: () -> VM
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
