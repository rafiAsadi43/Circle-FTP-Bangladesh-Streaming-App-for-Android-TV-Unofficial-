package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkItem
import com.example.data.HistoryItem
import com.example.data.TvStorage
import com.example.ui.components.TvFocusableCard
import com.example.ui.theme.TvAmber
import com.example.ui.theme.TvBackground
import com.example.ui.theme.TvCyan
import com.example.ui.theme.TvRed
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TvBookmarksScreen(
    storage: TvStorage,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var bookmarks by remember { mutableStateOf(storage.getBookmarks()) }
    var history by remember { mutableStateOf(storage.getHistory()) }
    var activeTab by remember { mutableStateOf(0) } // 0: Bookmarks, 1: History

    val dateFormat = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TvBackground)
            .padding(24.dp)
    ) {
        // Tab Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvFocusableCard(
                    onClick = { activeTab = 0 },
                    shape = RoundedCornerShape(8.dp),
                    defaultColor = if (activeTab == 0) TvCyan.copy(alpha = 0.2f) else TvSurfaceElevated,
                    focusedColor = TvCyan,
                    borderColor = if (activeTab == 0) TvCyan else TvSurfaceBorder
                ) { isFocused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = if (isFocused) Color.Black else if (activeTab == 0) TvCyan else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Saved Bookmarks (${bookmarks.size})",
                            fontWeight = FontWeight.Bold,
                            color = if (isFocused) Color.Black else if (activeTab == 0) TvCyan else Color.White
                        )
                    }
                }

                TvFocusableCard(
                    onClick = { activeTab = 1 },
                    shape = RoundedCornerShape(8.dp),
                    defaultColor = if (activeTab == 1) TvCyan.copy(alpha = 0.2f) else TvSurfaceElevated,
                    focusedColor = TvCyan,
                    borderColor = if (activeTab == 1) TvCyan else TvSurfaceBorder
                ) { isFocused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = if (isFocused) Color.Black else if (activeTab == 1) TvCyan else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Watch & Page History (${history.size})",
                            fontWeight = FontWeight.Bold,
                            color = if (isFocused) Color.Black else if (activeTab == 1) TvCyan else Color.White
                        )
                    }
                }
            }

            if (activeTab == 1 && history.isNotEmpty()) {
                TvFocusableCard(
                    onClick = {
                        storage.clearHistory()
                        history = emptyList()
                    },
                    shape = RoundedCornerShape(8.dp),
                    defaultColor = TvSurfaceElevated,
                    focusedColor = TvRed
                ) { isFocused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear History",
                            tint = if (isFocused) Color.White else TvTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Clear History",
                            fontSize = 12.sp,
                            color = if (isFocused) Color.White else TvTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // List Content
        if (activeTab == 0) {
            if (bookmarks.isEmpty()) {
                EmptyStateCard(
                    message = "No bookmarks yet. Click the 'Save' button in the TV browser while visiting your favorite movies on CircleFTP."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(bookmarks) { item ->
                        BookmarkRowCard(
                            item = item,
                            dateStr = dateFormat.format(Date(item.timestamp)),
                            onOpen = { onOpenUrl(item.url) },
                            onDelete = {
                                storage.removeBookmark(item.url)
                                bookmarks = storage.getBookmarks()
                            }
                        )
                    }
                }
            }
        } else {
            if (history.isEmpty()) {
                EmptyStateCard(
                    message = "History is empty. Pages and streams you open will be recorded here for fast access."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(history) { item ->
                        HistoryRowCard(
                            item = item,
                            dateStr = dateFormat.format(Date(item.timestamp)),
                            onOpen = { onOpenUrl(item.url) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarkRowCard(
    item: BookmarkItem,
    dateStr: String,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    TvFocusableCard(
        onClick = onOpen,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isFocused) TvCyan else TvSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = if (isFocused) Color.Black else TvAmber,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (isFocused) TvCyan else Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = item.url,
                        fontSize = 12.sp,
                        color = TvTextSecondary,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = dateStr,
                    fontSize = 11.sp,
                    color = TvTextSecondary
                )
                Spacer(modifier = Modifier.width(16.dp))
                TvFocusableCard(
                    onClick = onDelete,
                    shape = RoundedCornerShape(6.dp),
                    defaultColor = TvSurfaceBorder,
                    focusedColor = TvRed
                ) { isDelFocused ->
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = if (isDelFocused) Color.White else TvTextSecondary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryRowCard(
    item: HistoryItem,
    dateStr: String,
    onOpen: () -> Unit
) {
    TvFocusableCard(
        onClick = onOpen,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isFocused) TvCyan else TvSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = if (isFocused) Color.Black else TvCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (isFocused) TvCyan else Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = item.url,
                        fontSize = 12.sp,
                        color = TvTextSecondary,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = dateStr,
                fontSize = 11.sp,
                color = TvTextSecondary
            )
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(TvSurface)
            .border(1.dp, TvSurfaceBorder, RoundedCornerShape(12.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 14.sp,
            color = TvTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
