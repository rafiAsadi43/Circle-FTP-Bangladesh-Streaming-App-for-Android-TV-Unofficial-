package com.example.ui.components

import android.view.KeyEvent
import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TvNavScreen
import com.example.ui.theme.TvCyan
import com.example.ui.theme.TvEmerald
import com.example.ui.theme.TvFocusBorder
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TvTopBar(
    currentScreen: TvNavScreen,
    onNavigate: (TvNavScreen) -> Unit,
    activeServerName: String,
    hasActiveStream: Boolean = false,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val format = SimpleDateFormat("h:mm a", Locale.getDefault())
        while (true) {
            currentTime = format.format(Date())
            delay(10000)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(TvSurface)
    ) {
        val isCompact = maxWidth < 640.dp
        val tabsScrollState = rememberScrollState()

        if (isCompact) {
            // Compact Layout (Phone / Preview Portrait)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                // Top Row: Brand & Clock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TvCyan.copy(alpha = 0.15f))
                                .border(1.dp, TvCyan, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = null,
                                tint = TvCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "CIRCLE FTP",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = TvCyan
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(TvCyan.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "TV",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TvCyan
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(TvEmerald)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = activeServerName,
                                    fontSize = 11.sp,
                                    color = TvTextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Text(
                        text = currentTime,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable Nav Tabs Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(tabsScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvNavTab(
                        title = "TV Hub",
                        icon = Icons.Default.Home,
                        isSelected = currentScreen == TvNavScreen.HUB,
                        onClick = { onNavigate(TvNavScreen.HUB) }
                    )
                    TvNavTab(
                        title = "Browser",
                        icon = Icons.Default.Language,
                        isSelected = currentScreen == TvNavScreen.BROWSER,
                        onClick = { onNavigate(TvNavScreen.BROWSER) }
                    )
                    AnimatedVisibility(visible = hasActiveStream) {
                        TvNavTab(
                            title = "Now Playing",
                            icon = Icons.Default.PlayCircle,
                            isSelected = currentScreen == TvNavScreen.PLAYER,
                            highlightColor = TvCyan,
                            onClick = { onNavigate(TvNavScreen.PLAYER) }
                        )
                    }
                    TvNavTab(
                        title = "Bookmarks",
                        icon = Icons.Default.Bookmark,
                        isSelected = currentScreen == TvNavScreen.BOOKMARKS,
                        onClick = { onNavigate(TvNavScreen.BOOKMARKS) }
                    )
                    TvNavTab(
                        title = "Servers",
                        icon = Icons.Default.Settings,
                        isSelected = currentScreen == TvNavScreen.SETTINGS,
                        onClick = { onNavigate(TvNavScreen.SETTINGS) }
                    )
                }
            }
        } else {
            // Widescreen 16:9 TV Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Logo & TV indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TvCyan.copy(alpha = 0.15f))
                            .border(1.5.dp, TvCyan, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = "CircleFTP TV",
                            tint = TvCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CIRCLE",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = TvCyan,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "FTP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(TvCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "TV STREAM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TvCyan
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(TvEmerald)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = activeServerName,
                                fontSize = 12.sp,
                                color = TvTextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Navigation Tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvNavTab(
                        title = "TV Hub",
                        icon = Icons.Default.Home,
                        isSelected = currentScreen == TvNavScreen.HUB,
                        onClick = { onNavigate(TvNavScreen.HUB) }
                    )

                    TvNavTab(
                        title = "Web Browser",
                        icon = Icons.Default.Language,
                        isSelected = currentScreen == TvNavScreen.BROWSER,
                        onClick = { onNavigate(TvNavScreen.BROWSER) }
                    )

                    AnimatedVisibility(visible = hasActiveStream) {
                        TvNavTab(
                            title = "Now Playing",
                            icon = Icons.Default.PlayCircle,
                            isSelected = currentScreen == TvNavScreen.PLAYER,
                            highlightColor = TvCyan,
                            onClick = { onNavigate(TvNavScreen.PLAYER) }
                        )
                    }

                    TvNavTab(
                        title = "Bookmarks",
                        icon = Icons.Default.Bookmark,
                        isSelected = currentScreen == TvNavScreen.BOOKMARKS,
                        onClick = { onNavigate(TvNavScreen.BOOKMARKS) }
                    )

                    TvNavTab(
                        title = "Servers",
                        icon = Icons.Default.Settings,
                        isSelected = currentScreen == TvNavScreen.SETTINGS,
                        onClick = { onNavigate(TvNavScreen.SETTINGS) }
                    )
                }

                // TV Clock & Remote Legend
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = currentTime,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "D-PAD: Move | OK: Select",
                        fontSize = 10.sp,
                        color = TvTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun TvNavTab(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    highlightColor: Color = TvCyan
) {
    var isFocused by remember { mutableStateOf(false) }
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }

    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> TvCyan.copy(alpha = 0.25f)
            isSelected -> TvSurfaceElevated
            else -> Color.Transparent
        },
        animationSpec = tween(150),
        label = "nav_tab_bg"
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            isFocused -> TvCyan
            isSelected -> highlightColor
            else -> TvTextSecondary
        },
        animationSpec = tween(150),
        label = "nav_tab_content"
    )

    val borderColor = if (isFocused) TvFocusBorder else if (isSelected) TvSurfaceBorder else Color.Transparent

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .onFocusChanged {
                if (it.isFocused && !isFocused) {
                    try { view.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT) } catch (_: Exception) {}
                }
                isFocused = it.isFocused
            }
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_UP &&
                    (keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
                     keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ENTER)
                ) {
                    try { view.playSoundEffect(SoundEffectConstants.CLICK) } catch (_: Exception) {}
                    onClick()
                    true
                } else false
            }
            .clickable(interactionSource = interactionSource, indication = null) {
                try { view.playSoundEffect(SoundEffectConstants.CLICK) } catch (_: Exception) {}
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium,
            color = contentColor
        )
    }
}
