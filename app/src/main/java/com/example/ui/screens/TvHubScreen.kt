package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BookmarkItem
import com.example.data.QuickCategory
import com.example.data.ServerPreset
import com.example.data.TvStorage
import com.example.ui.components.TvFocusableCard
import com.example.ui.theme.TvAmber
import com.example.ui.theme.TvBackground
import com.example.ui.theme.TvCyan
import com.example.ui.theme.TvEmerald
import com.example.ui.theme.TvFocusBorder
import com.example.ui.theme.TvNeonBlue
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

@Composable
fun TvHubScreen(
    activeServerUrl: String,
    onLaunchUrl: (String) -> Unit,
    onSwitchServer: (ServerPreset) -> Unit,
    bookmarks: List<BookmarkItem>,
    onOpenBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val quickSearches = remember {
        listOf("4K UHD", "Hollywood 2024", "Bangla Natok", "South Dubbed", "Anime", "Action", "Horror", "Series")
    }

    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(TvBackground)
    ) {
        val isCompact = maxWidth < 640.dp
        val horizontalPad = if (isCompact) 14.dp else 24.dp
        val verticalPad = if (isCompact) 10.dp else 16.dp
        val bannerHeight = if (isCompact) 150.dp else 200.dp
        val bannerTitleSize = if (isCompact) 18.sp else 24.sp
        val bannerPadding = if (isCompact) 14.dp else 24.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = horizontalPad, vertical = verticalPad),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 14.dp else 20.dp)
        ) {
            // Hero Streaming Banner
            item {
                TvFocusableCard(
                    onClick = { onLaunchUrl(activeServerUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight),
                    shape = RoundedCornerShape(14.dp),
                    focusedBorderWidth = 3.dp
                ) { isFocused ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        // TV Banner Artwork
                        Image(
                            painter = painterResource(id = R.drawable.tv_banner),
                            contentDescription = "CircleFTP Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Dark Gradient Overlay for legibility
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            TvBackground.copy(alpha = 0.95f),
                                            TvBackground.copy(alpha = 0.75f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        // Hero Content
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bannerPadding),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TvCyan)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "BDIX HIGH SPEED",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "TV Remote Optimized",
                                    fontSize = 12.sp,
                                    color = TvTextSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Browse CircleFTP Media Server",
                                fontSize = bannerTitleSize,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )

                            Text(
                                text = "Currently streaming from: $activeServerUrl",
                                fontSize = 12.sp,
                                color = TvCyan,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isFocused) TvCyan else TvSurfaceElevated)
                                .border(1.dp, if (isFocused) Color.White else TvCyan, RoundedCornerShape(8.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = if (isFocused) Color.Black else TvCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "OPEN STREAMING SITE",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isFocused) Color.Black else Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = if (isFocused) Color.Black else TvCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // TV Search Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TvSurface)
                    .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Quick Search on CircleFTP",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Enter movie, series or actor name...", color = TvTextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = TvCyan)
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TvFocusBorder,
                            unfocusedBorderColor = TvSurfaceBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = TvSurfaceElevated,
                            unfocusedContainerColor = TvSurfaceElevated
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (searchQuery.isNotBlank()) {
                                    val searchUrl = "${activeServerUrl.trimEnd('/')}/search?q=${searchQuery.trim()}"
                                    onLaunchUrl(searchUrl)
                                }
                            }
                        )
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    TvFocusableCard(
                        onClick = {
                            if (searchQuery.isNotBlank()) {
                                val searchUrl = "${activeServerUrl.trimEnd('/')}/search?q=${searchQuery.trim()}"
                                onLaunchUrl(searchUrl)
                            } else {
                                onLaunchUrl(activeServerUrl)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        focusedColor = TvCyan,
                        defaultColor = TvSurfaceElevated
                    ) { isFocused ->
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = if (isFocused) Color.Black else TvCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Search",
                                fontWeight = FontWeight.Bold,
                                color = if (isFocused) Color.Black else Color.White
                            )
                        }
                    }
                }

                // Quick tags
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickSearches) { tag ->
                        TvFocusableCard(
                            onClick = {
                                searchQuery = tag
                                val searchUrl = "${activeServerUrl.trimEnd('/')}/search?q=$tag"
                                onLaunchUrl(searchUrl)
                            },
                            shape = RoundedCornerShape(16.dp),
                            defaultColor = TvSurfaceElevated,
                            focusedColor = TvCyan
                        ) { isFocused ->
                            Text(
                                text = tag,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isFocused) Color.Black else TvTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Categories Row
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Browse Categories",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Press OK on remote to explore",
                        fontSize = 12.sp,
                        color = TvTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(TvStorage.CATEGORIES) { category ->
                        CategoryCard(
                            category = category,
                            onClick = {
                                val targetUrl = "${activeServerUrl.trimEnd('/')}/${category.id}"
                                onLaunchUrl(targetUrl)
                            }
                        )
                    }
                }
            }
        }

        // Fast Server Mirrors Selector
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = TvCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CircleFTP Mirrors & Direct BDIX IPs",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Switch if primary is slow",
                        fontSize = 12.sp,
                        color = TvTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(TvStorage.DEFAULT_SERVERS) { server ->
                        val isSelected = server.url.trimEnd('/') == activeServerUrl.trimEnd('/')
                        ServerMirrorCard(
                            server = server,
                            isSelected = isSelected,
                            onSelect = { onSwitchServer(server) },
                            onLaunch = { onLaunchUrl(server.url) }
                        )
                    }
                }
            }
        }

        // Saved Bookmarks / Quick Links
        if (bookmarks.isNotEmpty()) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = TvAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Favorite Bookmarks",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bookmarks) { bookmark ->
                            TvFocusableCard(
                                onClick = { onOpenBookmark(bookmark.url) },
                                modifier = Modifier
                                    .width(220.dp)
                                    .height(80.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) { isFocused ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = bookmark.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isFocused) TvCyan else Color.White,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bookmark.url,
                                        fontSize = 11.sp,
                                        color = TvTextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // TV Remote Navigation Legend Guide
        item {
            TvRemoteLegendFooter()
        }
    }
    }
}

@Composable
fun CategoryCard(
    category: QuickCategory,
    onClick: () -> Unit
) {
    val icon: ImageVector = when (category.iconKey) {
        "movie" -> Icons.Default.Movie
        "theater" -> Icons.Default.Theaters
        "stars" -> Icons.Default.Stars
        "tv" -> Icons.Default.Tv
        "animation" -> Icons.Default.Animation
        else -> Icons.Default.CloudDownload
    }

    TvFocusableCard(
        onClick = onClick,
        modifier = Modifier
            .width(180.dp)
            .height(130.dp),
        shape = RoundedCornerShape(12.dp)
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isFocused) TvCyan.copy(alpha = 0.25f) else TvSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isFocused) TvCyan else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                category.badge?.let { badge ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(TvNeonBlue.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TvNeonBlue
                        )
                    }
                }
            }

            Column {
                Text(
                    text = category.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isFocused) TvCyan else Color.White,
                    maxLines = 1
                )
                Text(
                    text = category.subtitle,
                    fontSize = 11.sp,
                    color = TvTextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ServerMirrorCard(
    server: ServerPreset,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onLaunch: () -> Unit
) {
    TvFocusableCard(
        onClick = {
            onSelect()
            onLaunch()
        },
        modifier = Modifier
            .width(220.dp)
            .height(110.dp),
        shape = RoundedCornerShape(12.dp),
        borderColor = if (isSelected) TvCyan else TvSurfaceBorder,
        borderWidth = if (isSelected) 2.dp else 1.dp
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = server.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isFocused || isSelected) TvCyan else Color.White,
                    maxLines = 1
                )

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Active",
                        tint = TvEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = server.url,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) TvEmerald else TvTextSecondary,
                maxLines = 1
            )

            Text(
                text = server.description,
                fontSize = 10.sp,
                color = TvTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TvRemoteLegendFooter() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(TvSurface)
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendPill(key = "▲ ▼ ◀ ▶", desc = "Navigate")
        LegendPill(key = "OK / CENTER", desc = "Open / Select")
        LegendPill(key = "BACK", desc = "Previous Screen")
        LegendPill(key = "PLAY / PAUSE", desc = "Media Controls")
    }
}

@Composable
fun LegendPill(key: String, desc: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(TvSurfaceElevated)
                .border(1.dp, TvCyan.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Text(
                text = key,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TvCyan
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = desc,
            fontSize = 11.sp,
            color = TvTextSecondary
        )
    }
}
