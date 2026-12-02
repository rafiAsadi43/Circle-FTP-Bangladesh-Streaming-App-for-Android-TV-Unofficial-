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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BrowserControlMode
import com.example.data.ServerPreset
import com.example.data.TvStorage
import com.example.ui.components.TvFocusableCard
import com.example.ui.theme.TvAmber
import com.example.ui.theme.TvBackground
import com.example.ui.theme.TvCyan
import com.example.ui.theme.TvEmerald
import com.example.ui.theme.TvFocusBorder
import com.example.ui.theme.TvRed
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun TvSettingsScreen(
    storage: TvStorage,
    onServerChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var activeUrl by remember { mutableStateOf(storage.activeServerUrl) }
    var customUrlInput by remember { mutableStateOf("") }
    var currentMode by remember { mutableStateOf(storage.defaultBrowserMode) }
    var cursorSpeed by remember { mutableStateOf(storage.cursorSpeedMultiplier) }

    // Diagnostic state
    var isTestingConnection by remember { mutableStateOf(false) }
    var connectionTestResult by remember { mutableStateOf<String?>(null) }
    var isConnectionSuccess by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TvBackground),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Section: Active Streaming Server
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TvSurface)
                    .border(1.dp, TvSurfaceBorder, RoundedCornerShape(14.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Dns,
                        contentDescription = null,
                        tint = TvCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "CircleFTP Streaming Server & Mirrors",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Select the target server portal. new.circleftp.net is the updated streaming interface. If unreachable, switch to 15.1.1.1 or enter your local ISP mirror.",
                    fontSize = 12.sp,
                    color = TvTextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Presets list
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TvStorage.DEFAULT_SERVERS.forEach { server ->
                        val isSelected = server.url.trimEnd('/') == activeUrl.trimEnd('/')
                        TvFocusableCard(
                            onClick = {
                                activeUrl = server.url
                                storage.activeServerUrl = server.url
                                onServerChanged(server.url)
                            },
                            shape = RoundedCornerShape(8.dp),
                            defaultColor = if (isSelected) TvCyan.copy(alpha = 0.15f) else TvSurfaceElevated,
                            borderColor = if (isSelected) TvCyan else TvSurfaceBorder
                        ) { isFocused ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = server.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isFocused || isSelected) TvCyan else Color.White
                                    )
                                    Text(
                                        text = server.url,
                                        fontSize = 12.sp,
                                        color = TvTextSecondary
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Active",
                                        tint = TvEmerald,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Server Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customUrlInput,
                        onValueChange = { customUrlInput = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("http://custom-bdix-ip:port/", color = TvTextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TvFocusBorder,
                            unfocusedBorderColor = TvSurfaceBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = TvSurfaceElevated,
                            unfocusedContainerColor = TvSurfaceElevated
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (customUrlInput.isNotBlank()) {
                                    var formatted = customUrlInput.trim()
                                    if (!formatted.startsWith("http://") && !formatted.startsWith("https://")) {
                                        formatted = "http://$formatted"
                                    }
                                    activeUrl = formatted
                                    storage.activeServerUrl = formatted
                                    onServerChanged(formatted)
                                    customUrlInput = ""
                                }
                            }
                        )
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    TvFocusableCard(
                        onClick = {
                            if (customUrlInput.isNotBlank()) {
                                var formatted = customUrlInput.trim()
                                if (!formatted.startsWith("http://") && !formatted.startsWith("https://")) {
                                    formatted = "http://$formatted"
                                }
                                activeUrl = formatted
                                storage.activeServerUrl = formatted
                                onServerChanged(formatted)
                                customUrlInput = ""
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        defaultColor = TvCyan
                    ) {
                        Text(
                            text = "Set Custom",
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }

                // Connection Test Button
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TvFocusableCard(
                        onClick = {
                            isTestingConnection = true
                            connectionTestResult = null
                            scope.launch {
                                val result = testServerReachability(activeUrl)
                                isConnectionSuccess = result.first
                                connectionTestResult = result.second
                                isTestingConnection = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        defaultColor = TvSurfaceElevated
                    ) { isFocused ->
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isTestingConnection) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = TvCyan,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.NetworkCheck,
                                    contentDescription = null,
                                    tint = if (isFocused) TvCyan else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Test Connection to $activeUrl",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFocused) TvCyan else Color.White
                            )
                        }
                    }

                    connectionTestResult?.let { msg ->
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isConnectionSuccess) TvEmerald else TvAmber
                        )
                    }
                }
            }
        }

        // Section: TV Remote & Navigation Behavior
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TvSurface)
                    .border(1.dp, TvSurfaceBorder, RoundedCornerShape(14.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SettingsRemote,
                        contentDescription = null,
                        tint = TvCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "TV Remote Navigation Modes",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // YouTube TV Focus Mode Option
                    val isYtSelected = currentMode == BrowserControlMode.YOUTUBE_TV
                    TvFocusableCard(
                        onClick = {
                            currentMode = BrowserControlMode.YOUTUBE_TV
                            storage.defaultBrowserMode = BrowserControlMode.YOUTUBE_TV
                        },
                        shape = RoundedCornerShape(10.dp),
                        defaultColor = if (isYtSelected) TvCyan.copy(alpha = 0.2f) else TvSurfaceElevated,
                        borderColor = if (isYtSelected) TvCyan else TvSurfaceBorder
                    ) { isFocused ->
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "YouTube TV Smart Focus (Recommended)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isFocused || isYtSelected) TvCyan else Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(TvEmerald.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("NEW", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TvEmerald)
                                    }
                                }
                                if (isYtSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = TvCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Operates just like YouTube TV: D-pad arrows snap directly between movie cards with a glowing neon focus ring. Press OK to open. No tedious pointer required.",
                                fontSize = 11.sp,
                                color = TvTextSecondary
                            )
                        }
                    }

                    // Smooth Scroll Mode Option
                    val isScrollSelected = currentMode == BrowserControlMode.SMOOTH_SCROLL
                    TvFocusableCard(
                        onClick = {
                            currentMode = BrowserControlMode.SMOOTH_SCROLL
                            storage.defaultBrowserMode = BrowserControlMode.SMOOTH_SCROLL
                        },
                        shape = RoundedCornerShape(10.dp),
                        defaultColor = if (isScrollSelected) TvCyan.copy(alpha = 0.2f) else TvSurfaceElevated,
                        borderColor = if (isScrollSelected) TvCyan else TvSurfaceBorder
                    ) { isFocused ->
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Full Page Scroll Mode",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isFocused || isScrollSelected) TvCyan else Color.White
                                )
                                if (isScrollSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = TvCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "D-Pad Up/Down smoothly glides the webpage up and down across the whole document.",
                                fontSize = 11.sp,
                                color = TvTextSecondary
                            )
                        }
                    }

                    // Virtual Cursor Mode Option
                    val isCursorSelected = currentMode == BrowserControlMode.VIRTUAL_CURSOR
                    TvFocusableCard(
                        onClick = {
                            currentMode = BrowserControlMode.VIRTUAL_CURSOR
                            storage.defaultBrowserMode = BrowserControlMode.VIRTUAL_CURSOR
                        },
                        shape = RoundedCornerShape(10.dp),
                        defaultColor = if (isCursorSelected) TvCyan.copy(alpha = 0.2f) else TvSurfaceElevated,
                        borderColor = if (isCursorSelected) TvCyan else TvSurfaceBorder
                    ) { isFocused ->
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Virtual Pointer Mode",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isFocused || isCursorSelected) TvCyan else Color.White
                                )
                                if (isCursorSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = TvCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "D-Pad moves a floating precision circular pointer. Press OK to click.",
                                fontSize = 11.sp,
                                color = TvTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 55" TV Zoom Scaling Setting
                Text(
                    text = "Screen Zoom for 55\" TVs: ${storage.tvZoomPercent}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Controls how many movie tiles fit across the TV. 75% is optimized for 55-inch displays.",
                    fontSize = 11.sp,
                    color = TvTextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                var currentZoom by remember { mutableStateOf(storage.tvZoomPercent) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60 to "60%", 75 to "75% (55\" TV)", 90 to "90%", 100 to "100%").forEach { (zoom, label) ->
                        val isZoomSelected = currentZoom == zoom
                        TvFocusableCard(
                            onClick = {
                                currentZoom = zoom
                                storage.tvZoomPercent = zoom
                            },
                            shape = RoundedCornerShape(8.dp),
                            defaultColor = if (isZoomSelected) TvCyan else TvSurfaceElevated
                        ) { isFocused ->
                            Text(
                                text = label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isZoomSelected) Color.Black else if (isFocused) TvCyan else Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section: TV Remote Shortcuts Guide
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TvSurface)
                    .border(1.dp, TvSurfaceBorder, RoundedCornerShape(14.dp))
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = TvAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "TV Remote Shortcut Cheat-Sheet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RemoteShortcutRow("D-PAD ARROWS", "Navigate Hub, Move Virtual Pointer, or Scroll Webpage")
                    RemoteShortcutRow("DPAD_CENTER / OK", "Select item, Click link under cursor, or Play/Pause video")
                    RemoteShortcutRow("LEFT / RIGHT (in Player)", "Seek backward / forward 10 seconds")
                    RemoteShortcutRow("UP / DOWN (in Player)", "Show / Hide On-Screen Display (OSD)")
                    RemoteShortcutRow("MENU BUTTON", "Toggle between Cursor Pointer Mode & Scroll Mode")
                    RemoteShortcutRow("BACK BUTTON", "Go back one webpage or return to previous screen")
                }
            }
        }
    }
}

@Composable
fun RemoteShortcutRow(key: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(TvSurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(TvSurfaceBorder)
                .border(1.dp, TvCyan.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = key,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TvCyan
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = description,
            fontSize = 12.sp,
            color = TvTextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

suspend fun testServerReachability(urlStr: String): Pair<Boolean, String> {
    return withContext(Dispatchers.IO) {
        try {
            val url = URL(urlStr)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 4000
            connection.readTimeout = 4000
            connection.requestMethod = "HEAD"
            connection.instanceFollowRedirects = true
            val responseCode = connection.responseCode
            connection.disconnect()
            if (responseCode in 200..399) {
                Pair(true, "Connected! Server responded with HTTP $responseCode")
            } else {
                Pair(false, "Server reachable but returned HTTP $responseCode")
            }
        } catch (e: Exception) {
            Pair(false, "Unreachable: ${e.message ?: "Timeout"}. BDIX connection required.")
        }
    }
}
