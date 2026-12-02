package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import com.example.util.ExternalPlayerUtil
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.SoundEffectConstants
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.BrowserControlMode
import com.example.data.DetectedStream
import com.example.data.TvStorage
import com.example.ui.components.TvFocusableCard
import com.example.ui.theme.TvAmber
import com.example.ui.theme.TvBackground
import com.example.ui.theme.TvCyan
import com.example.ui.theme.TvEmerald
import com.example.ui.theme.TvFocusBorder
import com.example.ui.theme.TvNeonBlue
import com.example.ui.theme.TvRed
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TvBrowserScreen(
    initialUrl: String,
    onPlayStream: (DetectedStream) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storage = remember { TvStorage(context) }
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var pageTitle by remember { mutableStateOf("CircleFTP") }
    var isLoading by remember { mutableStateOf(true) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var detectedStream by remember { mutableStateOf<DetectedStream?>(null) }
    var isBookmarked by remember { mutableStateOf(false) }

    // Native TV Search Dialog State
    var showSearchDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // YouTube TV Navigation System Mode
    var controlMode by remember { mutableStateOf(storage.defaultBrowserMode) }
    var cursorSpeedMultiplier by remember { mutableFloatStateOf(storage.cursorSpeedMultiplier) }
    // TV Zoom Scale (75% default is ideal for 55" TV)
    var tvZoomPercent by remember { mutableIntStateOf(storage.tvZoomPercent) }

    // Virtual Cursor coordinates (for Pointer mode)
    var cursorX by remember { mutableFloatStateOf(600f) }
    var cursorY by remember { mutableFloatStateOf(400f) }
    var isCursorClicking by remember { mutableStateOf(false) }

    val browserFocusRequester = remember { FocusRequester() }

    // Upper Option Panel Remote Focus State
    var isToolbarFocused by remember { mutableStateOf(false) }
    var focusedToolbarIndex by remember { mutableIntStateOf(0) }

    // Multi-Back Shortcut State (1x = previous page, 2x = exit app)
    var lastBackPressTime by remember { mutableStateOf(0L) }
    var backPressCount by remember { mutableIntStateOf(0) }
    var backToastMessage by remember { mutableStateOf<String?>(null) }

    // Auto-dismiss toast feedback
    LaunchedEffect(backToastMessage) {
        if (backToastMessage != null) {
            delay(2200)
            backToastMessage = null
        }
    }

    val handleBackPress: () -> Unit = {
        if (showSearchDialog) {
            showSearchDialog = false
        } else if (isToolbarFocused) {
            isToolbarFocused = false
            backPressCount = 0
            webViewInstance?.evaluateJavascript("window.__tvRestoreFocus && window.__tvRestoreFocus();", null)
        } else {
            val now = System.currentTimeMillis()
            val elapsed = now - lastBackPressTime
            val count = if (elapsed < 2000L) backPressCount + 1 else 1
            lastBackPressTime = now
            backPressCount = count

            when (count) {
                1 -> {
                    if (webViewInstance?.canGoBack() == true) {
                        webViewInstance?.goBack()
                        backToastMessage = "◀ Previous Page | Back again: Exit App"
                    } else {
                        backToastMessage = "First page reached | Back again: Exit App"
                    }
                }
                else -> {
                    backToastMessage = "Exiting CircleFTP TV..."
                    (context as? Activity)?.finish()
                }
            }
        }
    }

    BackHandler(enabled = true, onBack = handleBackPress)

    val triggerToolbarAction: (Int) -> Unit = { idx ->
        when (idx) {
            0 -> {
                showSearchDialog = true
            }
            1 -> {
                if (webViewInstance?.canGoBack() == true) {
                    webViewInstance?.goBack()
                } else {
                    backToastMessage = "Already at first page"
                }
            }
            2 -> {
                if (webViewInstance?.canGoForward() == true) {
                    webViewInstance?.goForward()
                }
            }
            3 -> {
                hasError = false
                webViewInstance?.reload()
            }
            4 -> {
                tvZoomPercent = when (tvZoomPercent) {
                    60 -> 75
                    75 -> 90
                    90 -> 100
                    100 -> 125
                    else -> 60
                }
                webViewInstance?.setInitialScale(tvZoomPercent)
                webViewInstance?.settings?.textZoom = tvZoomPercent
                storage.tvZoomPercent = tvZoomPercent
                backToastMessage = "Zoom: $tvZoomPercent% (55\" TV Optimized)"
            }
            5 -> {
                controlMode = when (controlMode) {
                    BrowserControlMode.YOUTUBE_TV -> BrowserControlMode.SMOOTH_SCROLL
                    BrowserControlMode.SMOOTH_SCROLL -> BrowserControlMode.VIRTUAL_CURSOR
                    BrowserControlMode.VIRTUAL_CURSOR -> BrowserControlMode.YOUTUBE_TV
                }
                storage.defaultBrowserMode = controlMode
                backToastMessage = "Mode: ${controlMode.displayName}"
            }
            6 -> {
                if (isBookmarked) {
                    storage.removeBookmark(currentUrl)
                    isBookmarked = false
                    backToastMessage = "Removed bookmark"
                } else {
                    storage.addBookmark(pageTitle, currentUrl)
                    isBookmarked = true
                    backToastMessage = "Saved bookmark"
                }
            }
            7 -> {
                detectedStream?.let { onPlayStream(it) }
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(300)
        browserFocusRequester.requestFocus()
    }

    // Auto-update zoom scale on webView when zoom changes
    LaunchedEffect(tvZoomPercent, webViewInstance) {
        webViewInstance?.let { wv ->
            wv.setInitialScale(tvZoomPercent)
            wv.settings.textZoom = tvZoomPercent
            storage.tvZoomPercent = tvZoomPercent
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(TvBackground)
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }

        LaunchedEffect(maxWidth, maxHeight) {
            cursorX = (screenWidthPx / 2f)
            cursorY = (screenHeightPx / 2f)
        }

        // TV Remote D-Pad Navigation & YouTube TV Spatial Focus Handler
        Box(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(browserFocusRequester)
                .focusable()
                .onKeyEvent { keyEvent ->
                    val action = keyEvent.nativeKeyEvent.action
                    val keyCode = keyEvent.nativeKeyEvent.keyCode

                    if (action == KeyEvent.ACTION_DOWN) {
                        when (keyCode) {
                            KeyEvent.KEYCODE_BACK -> {
                                handleBackPress()
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_UP -> {
                                if (isToolbarFocused) {
                                    true
                                } else {
                                    when (controlMode) {
                                        BrowserControlMode.YOUTUBE_TV -> {
                                            injectSpatialNav(webViewInstance, "up") { result ->
                                                if (result == "AT_TOP") {
                                                    isToolbarFocused = true
                                                    focusedToolbarIndex = 0
                                                    webViewInstance?.evaluateJavascript("window.__tvHideFocus && window.__tvHideFocus();", null)
                                                    try { view.playSoundEffect(SoundEffectConstants.NAVIGATION_UP) } catch (_: Exception) {}
                                                }
                                            }
                                        }
                                        BrowserControlMode.SMOOTH_SCROLL -> {
                                            checkIfAtTop(webViewInstance) { atTop ->
                                                if (atTop) {
                                                    isToolbarFocused = true
                                                    focusedToolbarIndex = 0
                                                    try { view.playSoundEffect(SoundEffectConstants.NAVIGATION_UP) } catch (_: Exception) {}
                                                } else {
                                                    scrollPage(webViewInstance, -360)
                                                }
                                            }
                                        }
                                        BrowserControlMode.VIRTUAL_CURSOR -> {
                                            if (cursorY <= 65f) {
                                                isToolbarFocused = true
                                                focusedToolbarIndex = 0
                                                try { view.playSoundEffect(SoundEffectConstants.NAVIGATION_UP) } catch (_: Exception) {}
                                            } else {
                                                val step = 32f * cursorSpeedMultiplier
                                                cursorY = (cursorY - step).coerceAtLeast(60f)
                                            }
                                        }
                                    }
                                    true
                                }
                            }
                            KeyEvent.KEYCODE_DPAD_DOWN -> {
                                if (isToolbarFocused) {
                                    isToolbarFocused = false
                                    try { view.playSoundEffect(SoundEffectConstants.NAVIGATION_DOWN) } catch (_: Exception) {}
                                    webViewInstance?.evaluateJavascript("window.__tvRestoreFocus && window.__tvRestoreFocus();", null)
                                } else {
                                    when (controlMode) {
                                        BrowserControlMode.YOUTUBE_TV -> {
                                            injectSpatialNav(webViewInstance, "down")
                                        }
                                        BrowserControlMode.SMOOTH_SCROLL -> {
                                            scrollPage(webViewInstance, 360)
                                        }
                                        BrowserControlMode.VIRTUAL_CURSOR -> {
                                            val step = 32f * cursorSpeedMultiplier
                                            cursorY = (cursorY + step).coerceAtMost(screenHeightPx - 30f)
                                        }
                                    }
                                }
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_LEFT -> {
                                if (isToolbarFocused) {
                                    focusedToolbarIndex = (focusedToolbarIndex - 1).coerceAtLeast(0)
                                    try { view.playSoundEffect(SoundEffectConstants.NAVIGATION_LEFT) } catch (_: Exception) {}
                                } else {
                                    when (controlMode) {
                                        BrowserControlMode.YOUTUBE_TV -> {
                                            injectSpatialNav(webViewInstance, "left")
                                        }
                                        BrowserControlMode.SMOOTH_SCROLL -> {
                                            scrollPageHorizontal(webViewInstance, -240)
                                        }
                                        BrowserControlMode.VIRTUAL_CURSOR -> {
                                            val step = 32f * cursorSpeedMultiplier
                                            cursorX = (cursorX - step).coerceAtLeast(30f)
                                        }
                                    }
                                }
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                if (isToolbarFocused) {
                                    val maxIdx = if (detectedStream != null) 7 else 6
                                    focusedToolbarIndex = (focusedToolbarIndex + 1).coerceAtMost(maxIdx)
                                    try { view.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT) } catch (_: Exception) {}
                                } else {
                                    when (controlMode) {
                                        BrowserControlMode.YOUTUBE_TV -> {
                                            injectSpatialNav(webViewInstance, "right")
                                        }
                                        BrowserControlMode.SMOOTH_SCROLL -> {
                                            scrollPageHorizontal(webViewInstance, 240)
                                        }
                                        BrowserControlMode.VIRTUAL_CURSOR -> {
                                            val step = 32f * cursorSpeedMultiplier
                                            cursorX = (cursorX + step).coerceAtMost(screenWidthPx - 30f)
                                        }
                                    }
                                }
                                true
                            }
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER,
                            KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                                if (isToolbarFocused) {
                                    try { view.playSoundEffect(SoundEffectConstants.CLICK) } catch (_: Exception) {}
                                    triggerToolbarAction(focusedToolbarIndex)
                                } else {
                                    when (controlMode) {
                                        BrowserControlMode.YOUTUBE_TV -> {
                                            clickSpatialFocusedItem(webViewInstance)
                                            try { view.playSoundEffect(SoundEffectConstants.CLICK) } catch (_: Exception) {}
                                        }
                                        BrowserControlMode.SMOOTH_SCROLL -> {
                                            scrollPage(webViewInstance, 360)
                                        }
                                        BrowserControlMode.VIRTUAL_CURSOR -> {
                                            isCursorClicking = true
                                            dispatchClickAt(webViewInstance, cursorX, cursorY)
                                            try { view.playSoundEffect(SoundEffectConstants.CLICK) } catch (_: Exception) {}
                                            scope.launch {
                                                delay(150)
                                                isCursorClicking = false
                                            }
                                        }
                                    }
                                }
                                true
                            }
                            KeyEvent.KEYCODE_MENU -> {
                                isToolbarFocused = !isToolbarFocused
                                true
                            }
                            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                            KeyEvent.KEYCODE_MEDIA_PLAY -> {
                                detectedStream?.let { onPlayStream(it) }
                                true
                            }
                            KeyEvent.KEYCODE_PAGE_DOWN -> {
                                scrollPage(webViewInstance, 600)
                                true
                            }
                            KeyEvent.KEYCODE_PAGE_UP -> {
                                scrollPage(webViewInstance, -600)
                                true
                            }
                            else -> false
                        }
                    } else if (action == KeyEvent.ACTION_UP) {
                        when (keyCode) {
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER -> {
                                isCursorClicking = false
                                true
                            }
                            else -> false
                        }
                    } else false
                }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // TV Browser Upper Option Panel
                TvBrowserHeaderBar(
                    currentUrl = currentUrl,
                    pageTitle = pageTitle,
                    controlMode = controlMode,
                    isLoading = isLoading,
                    tvZoomPercent = tvZoomPercent,
                    hasDetectedStream = detectedStream != null,
                    isBookmarked = isBookmarked,
                    isToolbarFocused = isToolbarFocused,
                    focusedToolbarIndex = focusedToolbarIndex,
                    onSelectToolbarItem = { idx ->
                        isToolbarFocused = true
                        focusedToolbarIndex = idx
                        triggerToolbarAction(idx)
                    }
                )

                // Loading progress bar
                if (isLoading) {
                    LinearProgressIndicator(
                        progress = { loadProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = TvCyan,
                        trackColor = TvSurfaceElevated
                    )
                }

                // Main Web Content & Overlays
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                webViewInstance = this
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    databaseEnabled = true
                                    cacheMode = WebSettings.LOAD_DEFAULT
                                    loadWithOverviewMode = true
                                    useWideViewPort = true
                                    setSupportZoom(true)
                                    builtInZoomControls = true
                                    displayZoomControls = false
                                    mediaPlaybackRequiresUserGesture = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                    // 55" TV Optimization
                                    textZoom = tvZoomPercent
                                    userAgentString = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36 CircleFTP-AndroidTV/2.0"
                                }

                                setInitialScale(tvZoomPercent)
                                isFocusable = true
                                isFocusableInTouchMode = true

                                // Bridge for JavaScript interactions (external players and TV keyboard / search)
                                addJavascriptInterface(object {
                                    @android.webkit.JavascriptInterface
                                    fun openExternalPlayer(url: String, title: String) {
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            ExternalPlayerUtil.launchExternalPlayer(ctx, url, title)
                                        }
                                    }

                                    @android.webkit.JavascriptInterface
                                    fun openKeyboard() {
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            this@apply.requestFocus()
                                            val imm = ctx.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
                                            imm?.showSoftInput(this@apply, android.view.inputmethod.InputMethodManager.SHOW_FORCED)
                                        }
                                    }

                                    @android.webkit.JavascriptInterface
                                    fun onSearchFieldSelected(currentText: String) {
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            searchQuery = currentText
                                            showSearchDialog = true
                                        }
                                    }
                                }, "AndroidBridge")

                                // Native download listener: when download button is pressed, open in external TV player
                                setDownloadListener { url, _, _, _, _ ->
                                    val title = ExternalPlayerUtil.extractTitleFromUrl(url)
                                    ExternalPlayerUtil.launchExternalPlayer(ctx, url, title)
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        loadProgress = newProgress
                                        if (newProgress >= 100) {
                                            isLoading = false
                                        }
                                    }

                                    override fun onReceivedTitle(view: WebView?, title: String?) {
                                        if (!title.isNullOrBlank()) {
                                            pageTitle = title
                                            storage.addHistory(title, currentUrl)
                                        }
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        isLoading = true
                                        hasError = false
                                        url?.let {
                                            currentUrl = it
                                            storage.lastVisitedUrl = it
                                            isBookmarked = storage.getBookmarks().any { b -> b.url == it }
                                            sniffDirectMediaUrl(it, pageTitle) { stream ->
                                                detectedStream = stream
                                            }
                                        }
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                        url?.let {
                                            currentUrl = it
                                            storage.lastVisitedUrl = it
                                        }
                                        // Inject YouTube TV Spatial Navigation & TV CSS
                                        injectTvNavigationEngine(view, tvZoomPercent)
                                        // Restore previous scroll and focus position if returning via Back button
                                        view?.evaluateJavascript("window.__tvRestorePagePosition ? window.__tvRestorePagePosition() : false;") { result ->
                                            val restored = result?.trim()?.toBoolean() ?: false
                                            if (!restored) {
                                                // Fresh page visit: auto-focus first item with delay for AJAX movie cards
                                                scope.launch {
                                                    delay(500)
                                                    view.evaluateJavascript("window.__tvAutoInitFocus && window.__tvAutoInitFocus();", null)
                                                    delay(1200)
                                                    view.evaluateJavascript("window.__tvAutoInitFocus && window.__tvAutoInitFocus();", null)
                                                }
                                            }
                                        }
                                        // Inject media stream sniffer (quietly detects stream for toolbar play button)
                                        injectStreamSniffer(view) { stream ->
                                            detectedStream = stream
                                        }
                                    }

                                    override fun shouldInterceptRequest(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): WebResourceResponse? {
                                        val url = request?.url?.toString()?.lowercase() ?: return null
                                        // Block Parle 50% discount ad popup, banners, and popup modal scripts
                                        if (url.contains("parle") || url.contains("16237") ||
                                            url.contains("09611411211") || url.contains("circlebns") ||
                                            url.contains("popup_banner") || url.contains("ad_modal")) {
                                            return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                                        }
                                        return super.shouldInterceptRequest(view, request)
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                             isLoading = false
                                             hasError = true
                                             errorMessage = error?.description?.toString() ?: "Network error"
                                        }
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val url = request?.url?.toString() ?: return false
                                        // ONLY intercept if strictly a direct video media stream (e.g. .mp4, .mkv, .m3u8, .avi)
                                        // NEVER intercept HTML navigation pages (like details.php, view.php, etc.)
                                        if (ExternalPlayerUtil.isDirectMediaUrl(url)) {
                                            val title = ExternalPlayerUtil.extractTitleFromUrl(url)
                                            ExternalPlayerUtil.launchExternalPlayer(ctx, url, title)
                                            return true
                                        }
                                        // Save current page position before navigating forward
                                        view?.evaluateJavascript("window.__tvRecordPosition && window.__tvRecordPosition();", null)
                                        return false
                                    }
                                }

                                loadUrl(initialUrl)
                            }
                        },
                        update = { webView ->
                            // Update when needed
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Error overlay when BDIX network is unreachable
                    if (hasError) {
                        BDIXErrorCard(
                            targetUrl = currentUrl,
                            errorMessage = errorMessage,
                            onRetry = {
                                hasError = false
                                webViewInstance?.reload()
                            },
                            onBack = {
                                hasError = false
                                if (webViewInstance?.canGoBack() == true) {
                                    webViewInstance?.goBack()
                                } else {
                                    webViewInstance?.loadUrl("http://new.circleftp.net/")
                                }
                            }
                        )
                    }

                    // Floating Virtual Cursor Pointer (only when in Virtual Pointer mode)
                    if (controlMode == BrowserControlMode.VIRTUAL_CURSOR && !hasError) {
                        VirtualCursorPointer(
                            x = cursorX,
                            y = cursorY,
                            isClicking = isCursorClicking
                        )
                    }

                    // Multi-Back Shortcut Feedback Toast (Unobtrusive floating toast)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = backToastMessage != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp)
                    ) {
                        backToastMessage?.let { msg ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(TvSurfaceElevated.copy(alpha = 0.95f))
                                    .border(1.5.dp, TvCyan, RoundedCornerShape(24.dp))
                                    .shadow(12.dp, ambientColor = TvCyan, spotColor = TvCyan)
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(TvCyan)
                                    )
                                    Text(
                                        text = msg,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Native Android TV Search Dialog (Accessible via Remote Keyboard & Search Toolbar Button)
                    if (showSearchDialog) {
                        val searchFocusRequester = remember { FocusRequester() }
                        LaunchedEffect(Unit) {
                            delay(120)
                            searchFocusRequester.requestFocus()
                        }

                        AlertDialog(
                            onDismissRequest = { showSearchDialog = false },
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = TvCyan,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Search CircleFTP",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                            },
                            text = {
                                Column {
                                    Text(
                                        text = "Type movie, show, or actor name with remote / keyboard:",
                                        color = TvTextSecondary,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(searchFocusRequester),
                                        placeholder = { Text("Search title (e.g. Punisher, WWE...)", color = TvTextSecondary) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = TvCyan,
                                            unfocusedBorderColor = TvSurfaceBorder,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            cursorColor = TvCyan
                                        )
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        val q = searchQuery.trim()
                                        if (q.isNotBlank()) {
                                            val jsEscaped = q.replace("'", "\\'")
                                            val encoded = java.net.URLEncoder.encode(q, "UTF-8")
                                            val js = "if (window.__tvPerformSearch) { window.__tvPerformSearch('$jsEscaped'); } else { window.location.href = 'http://new.circleftp.net/search.php?q=$encoded'; }"
                                            webViewInstance?.evaluateJavascript(js, null)
                                        }
                                        showSearchDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TvCyan,
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text("Search", fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                Button(
                                    onClick = { showSearchDialog = false },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TvSurfaceElevated,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Cancel")
                                }
                            },
                            containerColor = TvSurface,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewInstance?.destroy()
        }
    }
}

// Injects the YouTube TV Spatial Navigation Engine & TV 55-inch Layout Enhancements
fun injectTvNavigationEngine(webView: WebView?, zoomPercent: Int) {
    if (webView == null) return
    val script = """
        (function() {
            // Apply TV viewport & font scaling
            var meta = document.querySelector('meta[name="viewport"]');
            if (!meta) {
                meta = document.createElement('meta');
                meta.name = 'viewport';
                document.head.appendChild(meta);
            }
            meta.content = 'width=1920, initial-scale=0.75, user-scalable=yes';

            // High visibility Android TV Leanback & Streaming App CSS
            var style = document.getElementById('__tv_nav_styles');
            if (!style) {
                style = document.createElement('style');
                style.id = '__tv_nav_styles';
                style.innerHTML = `
                    /* --- 1. POPUP & AD BLOCKER (Eliminates Parle Discount & Overlay Modals) --- */
                    .modal, .modal-backdrop, [class*="modal-backdrop"], #myModal, #popup, #adModal, #offerModal,
                    [id*="popup" i], [id*="notice" i], [class*="popup" i], [class*="backdrop" i],
                    [class*="announcement" i], [class*="advertisement" i], [id*="advertisement" i],
                    img[src*="parle" i], img[src*="16237" i], img[src*="09611411211" i], img[src*="discount" i],
                    div[style*="z-index: 9999"], div[style*="z-index: 99999"], div[style*="z-index:9999"], div[style*="z-index:99999"] {
                        display: none !important;
                        visibility: hidden !important;
                        opacity: 0 !important;
                        pointer-events: none !important;
                        height: 0 !important;
                        width: 0 !important;
                        position: absolute !important;
                        top: -9999px !important;
                        left: -9999px !important;
                    }

                    body.modal-open {
                        overflow: auto !important;
                        position: static !important;
                    }

                    /* --- 2. CINEMATIC DARK THEME (Android TV 10-Foot UI) --- */
                    html, body {
                        background-color: #070A11 !important;
                        color: #F1F5F9 !important;
                        font-family: 'Roboto', 'Inter', system-ui, -apple-system, sans-serif !important;
                        scroll-behavior: smooth !important;
                        overflow-x: hidden !important;
                    }

                    .container, .container-fluid, .row, .main, #content, .content, .wrapper {
                        background: transparent !important;
                        color: #F1F5F9 !important;
                    }

                    /* Category Shelf Headers ("Latest Upload", "English Movies", etc.) */
                    .container > h3, .container > h4, .container > h2,
                    .container-fluid > h3, .container-fluid > h4,
                    [class*="category"], [class*="section-header"], .page-header {
                        display: flex !important;
                        align-items: center !important;
                        font-size: 22px !important;
                        font-weight: 800 !important;
                        color: #FFFFFF !important;
                        text-transform: uppercase !important;
                        letter-spacing: 1px !important;
                        margin: 28px 0 14px 0 !important;
                        padding-left: 14px !important;
                        border-left: 5px solid #00E5FF !important;
                        text-shadow: 0 2px 8px rgba(0,0,0,0.8) !important;
                    }

                    /* Poster Cards (Home page & category shelves) */
                    .col-md-2, .col-sm-3, .col-xs-6, .col-lg-2, .movie-box, .film-box, .card, .thumbnail {
                        transition: transform 0.18s cubic-bezier(0.16, 1, 0.3, 1), box-shadow 0.18s ease-out !important;
                        border-radius: 14px !important;
                        border: none !important;
                        background: transparent !important;
                        padding: 6px !important;
                    }

                    .col-md-2 img, .col-sm-3 img, .col-xs-6 img, .movie-box img, .film-box img, .thumbnail img {
                        border-radius: 12px !important;
                        box-shadow: 0 6px 20px rgba(0,0,0,0.6) !important;
                        transition: transform 0.18s cubic-bezier(0.16, 1, 0.3, 1) !important;
                        object-fit: cover !important;
                    }

                    /* Movie card container alignment for title badges */
                    .col-md-2 a, .col-sm-3 a, .col-xs-6 a, .thumbnail a, .movie-box a, .card a {
                        display: flex !important;
                        flex-direction: column !important;
                        align-items: center !important;
                        text-decoration: none !important;
                    }

                    /* Sleek TV Movie Title Badge below Poster Art */
                    .__tv_injected_title {
                        display: block !important;
                        width: 100% !important;
                        box-sizing: border-box !important;
                        background: rgba(12, 18, 30, 0.95) !important;
                        color: #FFFFFF !important;
                        font-size: 13px !important;
                        font-weight: 700 !important;
                        text-align: center !important;
                        padding: 5px 6px !important;
                        border-bottom-left-radius: 8px !important;
                        border-bottom-right-radius: 8px !important;
                        border: 1px solid rgba(0, 229, 255, 0.4) !important;
                        border-top: none !important;
                        overflow: hidden !important;
                        text-overflow: ellipsis !important;
                        white-space: nowrap !important;
                        margin-top: 2px !important;
                        letter-spacing: 0.3px !important;
                    }

                    /* --- 3. MOVIE / SERIES DETAIL PAGE REFORMATTING (Compact TV Poster) --- */
                    /* Constrain the giant poster image to a compact TV size so episode tables are immediately visible */
                    .col-md-4 img, .col-sm-4 img, .col-md-5 img, .col-md-6 img, .poster img, .movie-poster img,
                    div[align="center"] > img, center > img, div[align="center"] img, .img-responsive {
                        max-height: 180px !important;
                        max-width: 140px !important;
                        width: auto !important;
                        height: auto !important;
                        border-radius: 12px !important;
                        box-shadow: 0 10px 30px rgba(0,0,0,0.9), 0 0 0 2px rgba(0, 229, 255, 0.5) !important;
                        margin: 10px auto !important;
                        display: block !important;
                        object-fit: contain !important;
                    }

                    /* Transform ugly white table into sleek Android TV episode cards */
                    table, .table, .table-striped, .table-bordered, .table-hover {
                        background-color: transparent !important;
                        color: #FFFFFF !important;
                        border: none !important;
                        width: 100% !important;
                        max-width: 1100px !important;
                        margin: 20px auto !important;
                    }

                    table thead th, .table thead th {
                        background-color: #101624 !important;
                        color: #00E5FF !important;
                        font-size: 15px !important;
                        font-weight: 800 !important;
                        text-transform: uppercase !important;
                        letter-spacing: 1px !important;
                        padding: 12px 18px !important;
                        border: none !important;
                        border-bottom: 2px solid #1E293B !important;
                    }

                    table tbody tr, .table tbody tr {
                        background-color: #121824 !important;
                        border-bottom: 6px solid #070A11 !important;
                        border-radius: 10px !important;
                        transition: background-color 0.15s ease, transform 0.15s ease !important;
                    }

                    table tbody tr:hover, table tbody tr:focus-within {
                        background-color: #1A2438 !important;
                    }

                    table tbody td, .table tbody td {
                        padding: 12px 18px !important;
                        vertical-align: middle !important;
                        border: none !important;
                        color: #F8FAFC !important;
                        font-size: 16px !important;
                        font-weight: 600 !important;
                    }

                    /* Premium TV Action Buttons for Episodes */
                    a.btn-success, button.btn-success, .btn-download, [class*="download" i].btn {
                        background: linear-gradient(135deg, #00E676 0%, #00B248 100%) !important;
                        color: #000000 !important;
                        font-weight: 800 !important;
                        font-size: 13px !important;
                        padding: 9px 20px !important;
                        border-radius: 20px !important;
                        border: none !important;
                        box-shadow: 0 4px 12px rgba(0, 230, 118, 0.4) !important;
                        display: inline-flex !important;
                        align-items: center !important;
                        justify-content: center !important;
                        min-width: 100px !important;
                        text-transform: uppercase !important;
                        letter-spacing: 0.5px !important;
                        margin: 3px 6px !important;
                        cursor: pointer !important;
                    }

                    a.btn-danger, button.btn-danger, .btn-play, [class*="play" i].btn {
                        background: linear-gradient(135deg, #FF3366 0%, #CC0033 100%) !important;
                        color: #FFFFFF !important;
                        font-weight: 800 !important;
                        font-size: 13px !important;
                        padding: 9px 20px !important;
                        border-radius: 20px !important;
                        border: none !important;
                        box-shadow: 0 4px 12px rgba(255, 51, 102, 0.4) !important;
                        display: inline-flex !important;
                        align-items: center !important;
                        justify-content: center !important;
                        min-width: 100px !important;
                        text-transform: uppercase !important;
                        letter-spacing: 0.5px !important;
                        margin: 3px 6px !important;
                        cursor: pointer !important;
                    }

                    /* Dedicated Hero Action Bar for Detail Pages */
                    .__tv_detail_hero_bar {
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        gap: 16px;
                        margin: 18px auto;
                        padding: 12px;
                        max-width: 700px;
                        background: rgba(18, 24, 36, 0.8);
                        border-radius: 16px;
                        border: 1px solid rgba(0, 229, 255, 0.25);
                        box-shadow: 0 8px 30px rgba(0,0,0,0.6);
                    }

                    .__tv_hero_play_btn {
                        background: linear-gradient(135deg, #00E5FF 0%, #0077FF 100%) !important;
                        color: #000000 !important;
                        font-weight: 900 !important;
                        font-size: 15px !important;
                        padding: 12px 28px !important;
                        border-radius: 25px !important;
                        border: none !important;
                        box-shadow: 0 4px 20px rgba(0, 229, 255, 0.5) !important;
                        cursor: pointer !important;
                        letter-spacing: 0.5px !important;
                    }

                    .__tv_hero_dl_btn {
                        background: linear-gradient(135deg, #00E676 0%, #00B248 100%) !important;
                        color: #000000 !important;
                        font-weight: 900 !important;
                        font-size: 15px !important;
                        padding: 12px 28px !important;
                        border-radius: 25px !important;
                        border: none !important;
                        box-shadow: 0 4px 20px rgba(0, 230, 118, 0.4) !important;
                        cursor: pointer !important;
                        letter-spacing: 0.5px !important;
                    }

                    /* --- 4. D-PAD FOCUS HIGHLIGHTING (YouTube TV / Android TV Style) --- */
                    #__tv_focus_ring {
                        position: fixed !important;
                        pointer-events: none !important;
                        z-index: 2147483647 !important;
                        border: 4px solid #00E5FF !important;
                        border-radius: 10px !important;
                        box-shadow: 0 0 24px #00E5FF, 0 0 50px rgba(0, 229, 255, 0.85), inset 0 0 12px rgba(0, 229, 255, 0.45) !important;
                        box-sizing: border-box !important;
                        transition: top 0.12s cubic-bezier(0.16, 1, 0.3, 1), left 0.12s cubic-bezier(0.16, 1, 0.3, 1), width 0.1s ease-out, height 0.1s ease-out !important;
                        display: none;
                    }

                    #__tv_focus_badge {
                        position: absolute !important;
                        top: -24px !important;
                        left: -4px !important;
                        background: #00E5FF !important;
                        color: #000000 !important;
                        font-size: 11px !important;
                        font-weight: 900 !important;
                        font-family: system-ui, -apple-system, sans-serif !important;
                        padding: 2px 8px !important;
                        border-radius: 4px !important;
                        box-shadow: 0 2px 10px rgba(0,0,0,0.9) !important;
                        letter-spacing: 0.5px !important;
                        white-space: nowrap !important;
                    }

                    .__tv_focused_elem {
                        outline: 3.5px solid #00E5FF !important;
                        outline-offset: 3px !important;
                        transform: scale(1.08) !important;
                        z-index: 999 !important;
                        box-shadow: 0 0 26px rgba(0, 229, 255, 0.95), 0 10px 30px rgba(0,0,0,0.8) !important;
                        transition: transform 0.15s cubic-bezier(0.16, 1, 0.3, 1), box-shadow 0.15s ease-out !important;
                    }

                    /* Button focus overrides */
                    a.btn-success.__tv_focused_elem, button.btn-success.__tv_focused_elem, .__tv_hero_dl_btn.__tv_focused_elem {
                        outline: 3.5px solid #FFFFFF !important;
                        box-shadow: 0 0 30px #00E676, 0 0 50px rgba(0, 230, 118, 0.8) !important;
                        transform: scale(1.12) !important;
                    }

                    a.btn-danger.__tv_focused_elem, button.btn-danger.__tv_focused_elem, .__tv_hero_play_btn.__tv_focused_elem {
                        outline: 3.5px solid #FFFFFF !important;
                        box-shadow: 0 0 30px #FF3366, 0 0 50px rgba(255, 51, 102, 0.8) !important;
                        transform: scale(1.12) !important;
                    }
                `;
                document.head.appendChild(style);
            }

            // Create focus ring overlay if missing
            var ring = document.getElementById('__tv_focus_ring');
            if (!ring) {
                ring = document.createElement('div');
                ring.id = '__tv_focus_ring';
                var badge = document.createElement('div');
                badge.id = '__tv_focus_badge';
                badge.textContent = '▶ SELECTED';
                ring.appendChild(badge);
                document.body.appendChild(ring);
            }

            // --- POPUP & AD PURGE ENGINE ---
            function purgePopupsAndAds() {
                try {
                    // Remove all Bootstrap/custom modals and backdrops
                    var modals = document.querySelectorAll('.modal, .modal-backdrop, [class*="modal-backdrop"], #myModal, #popup, #adModal, #offerModal, [id*="popup" i], [id*="notice" i], [class*="popup" i]');
                    modals.forEach(function(m) { m.remove(); });

                    // Target Parle 50% discount ad popup (Woman with biscuits)
                    var images = document.querySelectorAll('img');
                    images.forEach(function(img) {
                        var src = (img.src || '').toLowerCase();
                        var alt = (img.alt || '').toLowerCase();
                        if (src.indexOf('parle') !== -1 || src.indexOf('16237') !== -1 || src.indexOf('09611411211') !== -1 ||
                            src.indexOf('discount') !== -1 || src.indexOf('circlebns') !== -1 || alt.indexOf('parle') !== -1) {
                            var parent = img.closest('.modal') || img.closest('[style*="fixed"]') || img.closest('[style*="absolute"]') || img.parentElement;
                            if (parent && parent !== document.body && parent !== document.documentElement) {
                                parent.remove();
                            } else {
                                img.remove();
                            }
                        }
                    });

                    // Ensure body scrolling is not locked by modals
                    if (document.body) {
                        document.body.classList.remove('modal-open');
                        document.body.style.overflow = 'auto';
                    }
                    if (document.documentElement) {
                        document.documentElement.style.overflow = 'auto';
                    }
                } catch(e) {}
            }

            // --- MOVIE POSTER TITLE INJECTION & DETAIL POSTER SCALING ---
            function attachTitlesBelowPosters() {
                try {
                    var posterImgs = document.querySelectorAll('.col-md-2 img, .col-sm-3 img, .col-xs-6 img, .thumbnail img, .movie-box img, .film-box img, a > img');
                    posterImgs.forEach(function(img) {
                        if (img.closest('table') || img.closest('.modal')) return;
                        var link = img.closest('a');
                        if (!link) return;
                        if (link.querySelector('.__tv_injected_title') || (link.parentElement && link.parentElement.querySelector('.__tv_injected_title'))) {
                            return;
                        }
                        var titleText = img.getAttribute('alt') || img.getAttribute('title') || link.getAttribute('title') || link.getAttribute('data-original-title') || '';
                        titleText = titleText.trim();
                        if (titleText.length > 1) {
                            var badge = document.createElement('div');
                            badge.className = '__tv_injected_title';
                            badge.textContent = titleText;
                            link.appendChild(badge);
                        }
                    });
                } catch(e) {}
            }

            function constrainDetailPagePoster() {
                try {
                    var isDetail = window.location.href.toLowerCase().includes('details.php') ||
                                   window.location.href.toLowerCase().includes('view.php') ||
                                   !!document.querySelector('table button, table a.btn-danger, table a.btn-success');
                    if (isDetail) {
                        var imgs = document.querySelectorAll('img');
                        imgs.forEach(function(img) {
                            if (img.closest('table')) return;
                            img.style.setProperty('max-height', '180px', 'important');
                            img.style.setProperty('max-width', '140px', 'important');
                            img.style.setProperty('width', 'auto', 'important');
                            img.style.setProperty('height', 'auto', 'important');
                            img.style.setProperty('border-radius', '12px', 'important');
                            img.style.setProperty('margin', '10px auto', 'important');
                            img.style.setProperty('display', 'block', 'important');
                            if (img.parentElement) {
                                img.parentElement.style.setProperty('text-align', 'center', 'important');
                            }
                        });
                    }
                } catch(e) {}
            }

            window.__tvPerformSearch = function(query) {
                try {
                    var inputs = document.querySelectorAll('input[type="text"], input[type="search"], input[name*="search" i], input[name*="q" i], input.form-control, input');
                    var targetInput = null;
                    for (var i = 0; i < inputs.length; i++) {
                        var inp = inputs[i];
                        if (inp.type !== 'hidden' && inp.type !== 'submit' && inp.type !== 'button') {
                            targetInput = inp;
                            break;
                        }
                    }
                    if (targetInput) {
                        targetInput.value = query;
                        var form = targetInput.form || targetInput.closest('form');
                        if (form) {
                            form.submit();
                            return;
                        }
                    }
                    window.location.href = 'http://new.circleftp.net/search.php?q=' + encodeURIComponent(query);
                } catch(e) {
                    window.location.href = 'http://new.circleftp.net/search.php?q=' + encodeURIComponent(query);
                }
            };

            // Listen for focusin on inputs to open TV keyboard & search modal
            document.addEventListener('focusin', function(e) {
                if (e.target && (e.target.tagName === 'INPUT' || e.target.tagName === 'TEXTAREA')) {
                    if (window.AndroidBridge) {
                        window.AndroidBridge.openKeyboard();
                        window.AndroidBridge.onSearchFieldSelected(e.target.value || '');
                    }
                }
            }, true);

            purgePopupsAndAds();
            attachTitlesBelowPosters();
            constrainDetailPagePoster();

            var adObserver = new MutationObserver(function() {
                purgePopupsAndAds();
                attachTitlesBelowPosters();
                constrainDetailPagePoster();
            });
            adObserver.observe(document.documentElement || document.body, { childList: true, subtree: true });

            // --- DETAIL PAGE HERO ACTION BAR INJECTION ---
            function injectDetailHeroBar() {
                try {
                    if (document.getElementById('__tv_hero_bar')) return;
                    var table = document.querySelector('table');
                    if (!table) return;

                    var playBtn = table.querySelector('a.btn-danger, button.btn-danger, a[href*="play"], [class*="play" i].btn');
                    var dlBtn = table.querySelector('a.btn-success, button.btn-success, a[href*="download"], [class*="download" i].btn');

                    if (playBtn || dlBtn) {
                        var bar = document.createElement('div');
                        bar.id = '__tv_hero_bar';
                        bar.className = '__tv_detail_hero_bar';

                        if (playBtn) {
                            var hPlay = document.createElement('button');
                            hPlay.className = '__tv_hero_play_btn';
                            hPlay.textContent = '▶ PLAY (VLC / TV Player)';
                            hPlay.onclick = function() { playBtn.click(); };
                            bar.appendChild(hPlay);
                        }
                        if (dlBtn) {
                            var hDl = document.createElement('button');
                            hDl.className = '__tv_hero_dl_btn';
                            hDl.textContent = '⬇ DOWNLOAD (TV Player)';
                            hDl.onclick = function() { dlBtn.click(); };
                            bar.appendChild(hDl);
                        }

                        // Insert hero bar above the table or below poster
                        table.parentNode.insertBefore(bar, table);
                    }
                } catch(e) {}
            }
            injectDetailHeroBar();
            setTimeout(injectDetailHeroBar, 600);

            // --- FOCUS & SPATIAL NAVIGATION ---
            window.__tvCurrentIndex = -1;
            window.__tvElements = [];

            window.__tvFindFocusables = function() {
                // Focusable targets: movie cards, explicit play/download buttons, hero buttons, search
                var selector = '.__tv_hero_play_btn, .__tv_hero_dl_btn, a.btn-danger, button.btn-danger, a.btn-success, button.btn-success, .col-md-2 a, .col-sm-3 a, .col-xs-6 a, .movie-box a, .card a, a, button, input';
                var all = Array.from(document.querySelectorAll(selector));
                window.__tvElements = all.filter(function(el) {
                    if (el.id === '__tv_focus_ring' || el.id === '__tv_focus_badge') return false;
                    var r = el.getBoundingClientRect();
                    var style = window.getComputedStyle(el);
                    return r.width > 12 && r.height > 12 &&
                           style.display !== 'none' && style.visibility !== 'hidden' && style.opacity !== '0';
                });
                return window.__tvElements;
            };

            window.__tvUpdateRing = function(el) {
                var rEl = document.getElementById('__tv_focus_ring');
                if (!rEl) return;
                if (!el) {
                    rEl.style.display = 'none';
                    return;
                }
                var rect = el.getBoundingClientRect();
                if (rect.width <= 2 || rect.height <= 2) {
                    rEl.style.display = 'none';
                    return;
                }
                var pad = 4;
                rEl.style.top = Math.max(0, rect.top - pad) + 'px';
                rEl.style.left = Math.max(0, rect.left - pad) + 'px';
                rEl.style.width = (rect.width + pad * 2) + 'px';
                rEl.style.height = (rect.height + pad * 2) + 'px';
                rEl.style.display = 'block';
            };

            window.__tvSetFocus = function(index) {
                if (window.__tvCurrentIndex >= 0 && window.__tvElements[window.__tvCurrentIndex]) {
                    try {
                        window.__tvElements[window.__tvCurrentIndex].classList.remove('__tv_focused_elem');
                    } catch(e) {}
                }
                window.__tvCurrentIndex = index;
                if (index >= 0 && window.__tvElements[index]) {
                    var target = window.__tvElements[index];
                    try {
                        target.classList.add('__tv_focused_elem');
                        target.focus();
                    } catch(e) {}
                    target.scrollIntoView({ behavior: 'smooth', block: 'center', inline: 'nearest' });
                    setTimeout(function() {
                        window.__tvUpdateRing(target);
                    }, 80);
                } else {
                    window.__tvHideFocus();
                }
            };

            window.__tvHideFocus = function() {
                var rEl = document.getElementById('__tv_focus_ring');
                if (rEl) rEl.style.display = 'none';
            };

            window.__tvRestoreFocus = function() {
                if (window.__tvCurrentIndex >= 0 && window.__tvElements[window.__tvCurrentIndex]) {
                    window.__tvSetFocus(window.__tvCurrentIndex);
                } else {
                    window.__tvAutoInitFocus();
                }
            };

            window.__tvHasRestored = false;
            if ('scrollRestoration' in history) {
                try { history.scrollRestoration = 'manual'; } catch(e) {}
            }

            window.__tvAutoInitFocus = function() {
                // If position was already restored by Back navigation, do NOT override with element 0!
                if (window.__tvHasRestored) return true;
                if (window.__tvRestorePagePosition()) return true;

                var elems = window.__tvFindFocusables();
                if (elems.length === 0) return false;
                var first = elems.find(function(el) {
                    var r = el.getBoundingClientRect();
                    return r.top >= 20 && r.top <= window.innerHeight * 0.85 && r.left >= 0 && r.left <= window.innerWidth;
                }) || elems[0];
                if (first) {
                    window.__tvSetFocus(elems.indexOf(first));
                    return true;
                }
                return false;
            };

            window.__tvMoveFocus = function(direction) {
                var elems = window.__tvFindFocusables();
                if (elems.length === 0) {
                    if (direction === 'up' && window.scrollY <= 25) return 'AT_TOP';
                    window.__tvScroll(direction === 'down' ? 420 : direction === 'up' ? -420 : 0);
                    return 'SCROLLED';
                }

                var current = window.__tvCurrentIndex >= 0 && window.__tvCurrentIndex < elems.length ? elems[window.__tvCurrentIndex] : null;

                if (!current) {
                    window.__tvAutoInitFocus();
                    return 'INITIALIZED';
                }

                var cRect = current.getBoundingClientRect();
                var cCenter = { x: cRect.left + cRect.width / 2, y: cRect.top + cRect.height / 2 };

                // If moving UP and already at top row of elements and scroll near top
                if (direction === 'up' && cRect.top <= 95 && window.scrollY <= 25) {
                    return 'AT_TOP';
                }

                var bestElem = null;
                var bestScore = Infinity;

                for (var i = 0; i < elems.length; i++) {
                    var el = elems[i];
                    if (el === current) continue;
                    var r = el.getBoundingClientRect();
                    var targetCenter = { x: r.left + r.width / 2, y: r.top + r.height / 2 };

                    var dx = targetCenter.x - cCenter.x;
                    var dy = targetCenter.y - cCenter.y;

                    var inDirection = false;
                    var mainDist = 0;
                    var crossDist = 0;

                    if (direction === 'down') {
                        if (dy > 10) { inDirection = true; mainDist = dy; crossDist = Math.abs(dx); }
                    } else if (direction === 'up') {
                        if (dy < -10) { inDirection = true; mainDist = -dy; crossDist = Math.abs(dx); }
                    } else if (direction === 'right') {
                        if (dx > 10) { inDirection = true; mainDist = dx; crossDist = Math.abs(dy); }
                    } else if (direction === 'left') {
                        if (dx < -10) { inDirection = true; mainDist = -dx; crossDist = Math.abs(dy); }
                    }

                    if (inDirection) {
                        var score = mainDist + crossDist * 2.0;
                        if (score < bestScore) {
                            bestScore = score;
                            bestElem = el;
                        }
                    }
                }

                if (bestElem) {
                    window.__tvSetFocus(elems.indexOf(bestElem));
                    return 'MOVED';
                } else {
                    if (direction === 'up') {
                        if (window.scrollY <= 25) {
                            return 'AT_TOP';
                        } else {
                            window.__tvScroll(-400);
                            return 'SCROLLED_UP';
                        }
                    } else if (direction === 'down') {
                        window.__tvScroll(400);
                        return 'SCROLLED_DOWN';
                    } else if (direction === 'right') {
                        window.scrollBy({ left: 300, behavior: 'smooth' });
                        return 'SCROLLED_RIGHT';
                    } else if (direction === 'left') {
                        window.scrollBy({ left: -300, behavior: 'smooth' });
                        return 'SCROLLED_LEFT';
                    }
                }
                return 'NOOP';
            };

            window.__tvClickCurrent = function() {
                if (window.__tvCurrentIndex >= 0 && window.__tvElements[window.__tvCurrentIndex]) {
                    var target = window.__tvElements[window.__tvCurrentIndex];
                    
                    // Input / Search field selection: invoke Android TV keyboard and search dialog
                    if (target.tagName === 'INPUT' || target.tagName === 'TEXTAREA') {
                        target.focus();
                        if (window.AndroidBridge) {
                            window.AndroidBridge.openKeyboard();
                            window.AndroidBridge.onSearchFieldSelected(target.value || '');
                        }
                        return;
                    }
                    
                    // Check if target is or contains a movie poster / page link
                    var anchor = target.tagName === 'A' ? target : (target.closest ? target.closest('a') : (target.querySelector ? target.querySelector('a') : null));
                    if (anchor && anchor.href && !anchor.href.startsWith('javascript:')) {
                        var hrefLower = anchor.href.toLowerCase();
                        var cleanUrl = hrefLower.split('?')[0];
                        var isDirectVideo = cleanUrl.endsWith('.mp4') || cleanUrl.endsWith('.mkv') ||
                                            cleanUrl.endsWith('.m3u8') || cleanUrl.endsWith('.avi') ||
                                            cleanUrl.endsWith('.ts') || cleanUrl.endsWith('.webm') ||
                                            cleanUrl.endsWith('.flv') || cleanUrl.endsWith('.wmv');
                        
                        var btnText = (target.innerText || anchor.innerText || '').trim().toLowerCase();
                        var isExplicitPlayDl = btnText === 'play' || btnText === 'download' ||
                                               btnText.startsWith('play ') || btnText.startsWith('download ') ||
                                               btnText.indexOf('play (vlc') !== -1 || btnText.indexOf('download (tv') !== -1;

                        // If it's a movie poster or category link:
                        if (!isDirectVideo && !isExplicitPlayDl) {
                            // 1. Save scroll position and card index for this catalog page
                            window.__tvRecordPosition();
                            // 2. Direct browser navigation guarantees it goes to its page immediately!
                            window.location.href = anchor.href;
                            return;
                        }
                    }

                    target.click();
                    var event = new MouseEvent('click', { view: window, bubbles: true, cancelable: true });
                    target.dispatchEvent(event);
                }
            };

            window.__tvScroll = function(amount) {
                window.scrollBy({ top: amount, behavior: 'smooth' });
                document.documentElement.scrollBy({ top: amount, behavior: 'smooth' });
                document.body.scrollBy({ top: amount, behavior: 'smooth' });
                var scrollables = document.querySelectorAll('.scrollable, [style*="overflow"], main, #content, .container, body > div');
                for (var i = 0; i < scrollables.length; i++) {
                    scrollables[i].scrollBy({ top: amount, behavior: 'smooth' });
                }
            };

            // Record exact scroll position and focused card for seamless Back navigation
            window.__tvRecordPosition = function() {
                try {
                    var sY = window.scrollY || document.documentElement.scrollTop || document.body.scrollTop || 0;
                    var sX = window.scrollX || document.documentElement.scrollLeft || 0;
                    var pos = {
                        scrollY: sY,
                        scrollX: sX,
                        index: window.__tvCurrentIndex,
                        url: window.location.href,
                        pathname: window.location.pathname,
                        time: Date.now()
                    };
                    var json = JSON.stringify(pos);
                    // Save for specific URL
                    sessionStorage.setItem('__tv_pos_' + encodeURIComponent(window.location.href), json);
                    sessionStorage.setItem('__tv_pos_' + encodeURIComponent(window.location.pathname + window.location.search), json);
                    sessionStorage.setItem('__tv_pos_' + encodeURIComponent(window.location.origin + window.location.pathname), json);
                    // Also save global catalog position if this page is a catalog/shelf page
                    if (!window.location.href.toLowerCase().includes('details.php')) {
                        sessionStorage.setItem('__tv_catalog_pos', json);
                        localStorage.setItem('__tv_catalog_pos', json);
                    }
                    return true;
                } catch(e) {
                    return false;
                }
            };

            // Restore scroll and focus when returning back
            window.__tvRestorePagePosition = function() {
                try {
                    // Do not attempt to restore on details.php (only restore on catalog/home)
                    if (window.location.href.toLowerCase().includes('details.php')) {
                        return false;
                    }

                    var raw = sessionStorage.getItem('__tv_pos_' + encodeURIComponent(window.location.href)) ||
                              sessionStorage.getItem('__tv_pos_' + encodeURIComponent(window.location.pathname + window.location.search)) ||
                              sessionStorage.getItem('__tv_pos_' + encodeURIComponent(window.location.origin + window.location.pathname)) ||
                              sessionStorage.getItem('__tv_catalog_pos') ||
                              localStorage.getItem('__tv_catalog_pos');

                    if (raw) {
                        var pos = JSON.parse(raw);
                        if (pos && typeof pos.scrollY === 'number' && pos.scrollY > 15) {
                            window.__tvHasRestored = true;
                            
                            function applyScrollAndFocus() {
                                window.scrollTo({ top: pos.scrollY, left: pos.scrollX || 0, behavior: 'instant' });
                                document.documentElement.scrollTop = pos.scrollY;
                                document.body.scrollTop = pos.scrollY;
                                
                                window.__tvFindFocusables();
                                if (pos.index >= 0 && window.__tvElements && pos.index < window.__tvElements.length) {
                                    window.__tvSetFocus(pos.index);
                                }
                            }

                            // Multi-stage restoration to counteract async poster loading shifts
                            applyScrollAndFocus();
                            setTimeout(applyScrollAndFocus, 60);
                            setTimeout(applyScrollAndFocus, 180);
                            setTimeout(applyScrollAndFocus, 380);
                            setTimeout(applyScrollAndFocus, 700);
                            return true;
                        }
                    }
                    return false;
                } catch(e) {
                    return false;
                }
            };

            // --- CLICK INTERCEPTION: PREVENT POSTER FROM OPENING PLAYER, ONLY LAUNCH FOR PLAY/DOWNLOAD ---
            document.addEventListener('click', function(e) {
                try {
                    var target = e.target;
                    if (!target) return;
                    var anchor = target.closest ? target.closest('a') : null;
                    var button = target.closest ? (target.closest('button') || anchor) : anchor;
                    var href = anchor ? anchor.href : (target.href || '');
                    var hrefLower = href.toLowerCase();

                    // Check if it's a direct video media stream (e.g. .mp4, .mkv, .m3u8, .avi, .ts, etc.)
                    var cleanUrl = hrefLower.split('?')[0];
                    var isDirectVideo = cleanUrl.endsWith('.mp4') || cleanUrl.endsWith('.mkv') ||
                                        cleanUrl.endsWith('.m3u8') || cleanUrl.endsWith('.avi') ||
                                        cleanUrl.endsWith('.ts') || cleanUrl.endsWith('.webm') ||
                                        cleanUrl.endsWith('.flv') || cleanUrl.endsWith('.wmv') ||
                                        cleanUrl.endsWith('.mov') || cleanUrl.endsWith('.vob');

                    // Check if clicked element is an EXPLICIT Play or Download button
                    var text = (button ? (button.innerText || button.textContent || '') : (target.innerText || '')).trim().toLowerCase();
                    var isPlayButton = text === 'play' || text === '▶ play' || text.startsWith('play ') ||
                                       text.indexOf('play (vlc') !== -1 || text === 'watch now';
                    var isDownloadButton = text === 'download' || text === '⬇ download' || text.startsWith('download ') ||
                                           text.indexOf('download (tv') !== -1;

                    // Check if clicked element is a movie poster / card link
                    var isPosterOrCard = !!(target.closest && (target.closest('.card') || target.closest('.movie-box') ||
                                            target.closest('.thumbnail') || target.closest('.col-md-2') ||
                                            target.closest('.col-sm-3') || target.closest('.col-xs-6') ||
                                            target.querySelector('img') || target.tagName === 'IMG'));

                    // If it is a movie poster or card on home page and NOT an explicit play/download button:
                    // ALLOW NORMAL IN-BROWSER NAVIGATION to details.php! NEVER OPEN EXTERNAL PLAYER!
                    if (isPosterOrCard && !isPlayButton && !isDownloadButton && !isDirectVideo) {
                        window.__tvRecordPosition();
                        if (anchor && anchor.href && !anchor.href.startsWith('javascript:')) {
                            window.location.href = anchor.href;
                            e.preventDefault();
                            return false;
                        }
                        return; // Normal link navigation to movie detail page
                    }

                    // ONLY launch external TV player if:
                    // 1) The URL is directly a video file stream
                    // 2) OR the user clicked an explicit Play or Download button
                    if ((isDirectVideo || (href && (isPlayButton || isDownloadButton))) &&
                        window.AndroidBridge && window.AndroidBridge.openExternalPlayer) {

                        // Exclude regular HTML detail/view/category pages from opening in external player
                        if (!hrefLower.includes('details.php') && !hrefLower.includes('view.php') && !hrefLower.includes('category.php')) {
                            e.preventDefault();
                            e.stopPropagation();
                            var title = (button ? (button.innerText || button.title) : document.title) || document.title || 'Video Stream';
                            if (title.toLowerCase().includes('play') || title.toLowerCase().includes('download')) {
                                var row = target.closest ? target.closest('tr') : null;
                                var epName = row ? (row.querySelector('td') ? row.querySelector('td').innerText : '') : '';
                                title = (epName || document.title || 'CircleFTP Media').trim();
                            }
                            window.AndroidBridge.openExternalPlayer(href, title);
                            return false;
                        }
                    }
                } catch(err) {}
            }, true);

            // Keep focus ring updated on scroll and continuously record scroll position
            var recordTimeout = null;
            window.addEventListener('scroll', function() {
                if (window.__tvCurrentIndex >= 0 && window.__tvElements[window.__tvCurrentIndex]) {
                    window.__tvUpdateRing(window.__tvElements[window.__tvCurrentIndex]);
                }
                if (recordTimeout) clearTimeout(recordTimeout);
                recordTimeout = setTimeout(function() {
                    window.__tvRecordPosition();
                }, 250);
            }, { passive: true });

            window.addEventListener('beforeunload', function() {
                window.__tvRecordPosition();
            });

            // Initial highlight or restore
            if (!window.__tvRestorePagePosition()) {
                window.__tvAutoInitFocus();
            }
        })();
    """.trimIndent()
    webView.evaluateJavascript(script, null)
}

fun injectSpatialNav(webView: WebView?, direction: String, onResult: (String) -> Unit = {}) {
    if (webView == null) {
        onResult("NO_WEBVIEW")
        return
    }
    val js = "window.__tvMoveFocus ? window.__tvMoveFocus('$direction') : 'NO_ENGINE';"
    webView.evaluateJavascript(js) { res ->
        val clean = res?.trim('"') ?: ""
        onResult(clean)
    }
}

fun checkIfAtTop(webView: WebView?, onResult: (Boolean) -> Unit) {
    if (webView == null) {
        onResult(true)
        return
    }
    webView.evaluateJavascript("window.scrollY <= 25;") { res ->
        val atTop = res?.trim() == "true"
        onResult(atTop)
    }
}

fun clickSpatialFocusedItem(webView: WebView?) {
    if (webView == null) return
    val js = "window.__tvClickCurrent && window.__tvClickCurrent();"
    webView.evaluateJavascript(js, null)
}

// Guaranteed Multi-Level Page Scroll (solves page stuck / not scrolling downward)
fun scrollPage(webView: WebView?, deltaY: Int) {
    if (webView == null) return
    val js = """
        (function() {
            var amt = $deltaY;
            window.scrollBy({ top: amt, behavior: 'smooth' });
            document.documentElement.scrollBy({ top: amt, behavior: 'smooth' });
            document.body.scrollBy({ top: amt, behavior: 'smooth' });
            var scrollables = document.querySelectorAll('.scrollable, [style*="overflow"], main, #content, .container, body > div');
            for (var i = 0; i < scrollables.length; i++) {
                scrollables[i].scrollBy({ top: amt, behavior: 'smooth' });
            }
        })();
    """.trimIndent()
    webView.evaluateJavascript(js, null)
    webView.scrollBy(0, deltaY)
}

fun scrollPageHorizontal(webView: WebView?, deltaX: Int) {
    if (webView == null) return
    val js = "window.scrollBy({ left: $deltaX, behavior: 'smooth' });"
    webView.evaluateJavascript(js, null)
}

@Composable
fun TvBrowserHeaderBar(
    currentUrl: String,
    pageTitle: String,
    controlMode: BrowserControlMode,
    isLoading: Boolean,
    tvZoomPercent: Int,
    hasDetectedStream: Boolean,
    isBookmarked: Boolean,
    isToolbarFocused: Boolean,
    focusedToolbarIndex: Int,
    onSelectToolbarItem: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TvSurface)
            .border(
                width = if (isToolbarFocused) 2.dp else 1.dp,
                color = if (isToolbarFocused) TvCyan else TvSurfaceBorder
            )
    ) {
        // If Upper Toolbar is currently active via remote D-Pad, show a prominent indicator
        if (isToolbarFocused) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TvCyan.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "▲ UPPER OPTION PANEL ACTIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = TvCyan
                    )
                    Text(
                        text = "[◀ ▶] Navigate Options | [OK] Select | [▼ Down] Return to Web Cards",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Group: Search, Back, Forward, Reload
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Index 0: Search
                HeaderToolbarItem(
                    icon = Icons.Default.Search,
                    label = "Search",
                    isFocused = isToolbarFocused && focusedToolbarIndex == 0,
                    accent = true,
                    onClick = { onSelectToolbarItem(0) }
                )

                // Index 1: Back
                HeaderToolbarItem(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    label = "Back",
                    isFocused = isToolbarFocused && focusedToolbarIndex == 1,
                    accent = false,
                    onClick = { onSelectToolbarItem(1) }
                )

                // Index 2: Fwd
                HeaderToolbarItem(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    label = "Fwd",
                    isFocused = isToolbarFocused && focusedToolbarIndex == 2,
                    accent = false,
                    onClick = { onSelectToolbarItem(2) }
                )

                // Index 3: Reload
                HeaderToolbarItem(
                    icon = Icons.Default.Refresh,
                    label = "Reload",
                    isFocused = isToolbarFocused && focusedToolbarIndex == 3,
                    accent = false,
                    onClick = { onSelectToolbarItem(3) }
                )
            }

            // Center: Compact URL and Title indicator
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(TvSurfaceElevated)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(10.dp),
                        color = TvCyan,
                        strokeWidth = 1.5.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(TvEmerald)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Text(
                    text = if (pageTitle.isNotBlank()) pageTitle else "CircleFTP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }

            // Right Group: Zoom, Mode, Bookmark, Play Stream
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Index 4: Zoom
                HeaderToolbarItem(
                    icon = Icons.Default.ZoomIn,
                    label = "Zoom ${tvZoomPercent}%",
                    isFocused = isToolbarFocused && focusedToolbarIndex == 4,
                    accent = false,
                    onClick = { onSelectToolbarItem(4) }
                )

                // Index 5: Mode
                HeaderToolbarItem(
                    icon = when (controlMode) {
                        BrowserControlMode.YOUTUBE_TV -> Icons.Default.Tv
                        BrowserControlMode.SMOOTH_SCROLL -> Icons.Default.OpenWith
                        BrowserControlMode.VIRTUAL_CURSOR -> Icons.Default.Mouse
                    },
                    label = when (controlMode) {
                        BrowserControlMode.YOUTUBE_TV -> "Focus"
                        BrowserControlMode.SMOOTH_SCROLL -> "Scroll"
                        BrowserControlMode.VIRTUAL_CURSOR -> "Pointer"
                    },
                    isFocused = isToolbarFocused && focusedToolbarIndex == 5,
                    accent = controlMode == BrowserControlMode.YOUTUBE_TV,
                    onClick = { onSelectToolbarItem(5) }
                )

                // Index 6: Bookmark
                HeaderToolbarItem(
                    icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    label = if (isBookmarked) "Saved" else "Save",
                    isFocused = isToolbarFocused && focusedToolbarIndex == 6,
                    accent = isBookmarked,
                    onClick = { onSelectToolbarItem(6) }
                )

                // Index 7: Play Stream (if detected)
                if (hasDetectedStream) {
                    HeaderToolbarItem(
                        icon = Icons.Default.PlayCircle,
                        label = "Play Stream",
                        isFocused = isToolbarFocused && focusedToolbarIndex == 7,
                        accent = true,
                        onClick = { onSelectToolbarItem(7) }
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderToolbarItem(
    icon: ImageVector,
    label: String,
    isFocused: Boolean,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                when {
                    isFocused -> TvCyan
                    accent -> TvCyan.copy(alpha = 0.25f)
                    else -> TvSurfaceElevated
                }
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = when {
                    isFocused -> Color.White
                    accent -> TvCyan
                    else -> TvSurfaceBorder
                },
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) Color.Black else if (accent) TvCyan else Color.White,
                modifier = Modifier.size(15.dp)
            )
            if (label.isNotBlank()) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (isFocused) FontWeight.Black else FontWeight.Bold,
                    color = if (isFocused) Color.Black else if (accent) TvCyan else Color.White
                )
            }
        }
    }
}

@Composable
fun TvToolbarButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    highlight: Boolean = false
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        defaultColor = if (highlight) TvCyan.copy(alpha = 0.2f) else TvSurfaceElevated,
        focusedColor = TvCyan,
        borderColor = if (highlight) TvCyan else TvSurfaceBorder,
        borderWidth = 1.dp
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) Color.Black else if (highlight) TvCyan else Color.White,
                modifier = Modifier.size(15.dp)
            )
            if (label.isNotBlank()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isFocused) Color.Black else if (highlight) TvCyan else TvTextSecondary
                )
            }
        }
    }
}

@Composable
fun VirtualCursorPointer(
    x: Float,
    y: Float,
    isClicking: Boolean
) {
    val density = LocalDensity.current
    val xDp = with(density) { x.toDp() }
    val yDp = with(density) { y.toDp() }

    Box(
        modifier = Modifier
            .offset { IntOffset(x.roundToInt() - 18, y.roundToInt() - 18) }
            .size(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val outerRadius = if (isClicking) 14.dp.toPx() else 16.dp.toPx()
            val innerRadius = if (isClicking) 4.dp.toPx() else 3.dp.toPx()

            // Outer glowing ring
            drawCircle(
                color = if (isClicking) TvEmerald else TvCyan,
                radius = outerRadius,
                style = Stroke(width = if (isClicking) 3.5.dp.toPx() else 2.5.dp.toPx())
            )

            // Inner center targeting dot
            drawCircle(
                color = if (isClicking) Color.White else TvCyan,
                radius = innerRadius
            )

            // Crosshair lines
            val lineLen = 6.dp.toPx()
            drawLine(
                color = TvCyan,
                start = Offset(center.x, center.y - outerRadius - 2),
                end = Offset(center.x, center.y - outerRadius - 2 - lineLen),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = TvCyan,
                start = Offset(center.x, center.y + outerRadius + 2),
                end = Offset(center.x, center.y + outerRadius + 2 + lineLen),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = TvCyan,
                start = Offset(center.x - outerRadius - 2, center.y),
                end = Offset(center.x - outerRadius - 2 - lineLen, center.y),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = TvCyan,
                start = Offset(center.x + outerRadius + 2, center.y),
                end = Offset(center.x + outerRadius + 2 + lineLen, center.y),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

@Composable
fun StreamDetectedBanner(
    stream: DetectedStream,
    onPlay: () -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TvSurfaceElevated)
            .border(2.dp, TvCyan, RoundedCornerShape(12.dp))
            .shadow(16.dp, ambientColor = TvCyan, spotColor = TvCyan)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(TvCyan),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayCircle,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }

        Column {
            Text(
                text = "Stream Ready to Play",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TvCyan
            )
            Text(
                text = stream.title,
                fontSize = 11.sp,
                color = Color.White,
                maxLines = 1
            )
        }

        TvFocusableCard(
            onClick = onPlay,
            shape = RoundedCornerShape(8.dp),
            defaultColor = TvCyan,
            focusedColor = Color.White
        ) { isFocused ->
            Text(
                text = "PLAY FULLSCREEN",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        TvFocusableCard(
            onClick = onDismiss,
            shape = RoundedCornerShape(8.dp),
            defaultColor = TvSurfaceBorder
        ) {
            Text(
                text = "Dismiss",
                fontSize = 11.sp,
                color = TvTextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun BDIXErrorCard(
    targetUrl: String,
    errorMessage: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvBackground.copy(alpha = 0.95f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(520.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(TvSurface)
                .border(1.5.dp, TvSurfaceBorder, RoundedCornerShape(16.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(TvAmber.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = TvAmber,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "BDIX Connection Required",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "CircleFTP ($targetUrl) is an internal Bangladeshi BDIX media server. If your broadband ISP does not route to Circle Network, ensure your TV is connected to a BDIX-supported network.",
                fontSize = 12.sp,
                color = TvTextSecondary,
                lineHeight = 18.sp
            )

            if (errorMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "System note: $errorMessage",
                    fontSize = 11.sp,
                    color = TvRed
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TV Remote Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TvFocusableCard(
                    onClick = onRetry,
                    shape = RoundedCornerShape(8.dp),
                    defaultColor = TvCyan,
                    focusedColor = Color.White
                ) { isFocused ->
                    Text(
                        text = "Retry Connecting",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                TvFocusableCard(
                    onClick = onBack,
                    shape = RoundedCornerShape(8.dp),
                    defaultColor = TvSurfaceElevated
                ) { isFocused ->
                    Text(
                        text = "Go Back",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isFocused) TvCyan else Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

// Dispatches a synthesized MotionEvent click onto the WebView
fun dispatchClickAt(webView: WebView?, x: Float, y: Float) {
    if (webView == null) return
    val downTime = SystemClock.uptimeMillis()
    val eventTime = SystemClock.uptimeMillis()

    val downEvent = MotionEvent.obtain(
        downTime, eventTime, MotionEvent.ACTION_DOWN, x, y, 0
    )
    val upEvent = MotionEvent.obtain(
        downTime, eventTime + 50, MotionEvent.ACTION_UP, x, y, 0
    )

    webView.dispatchTouchEvent(downEvent)
    webView.dispatchTouchEvent(upEvent)

    downEvent.recycle()
    upEvent.recycle()
}

// Check if a URL is direct media stream
fun isMediaStreamUrl(url: String): Boolean {
    val clean = url.lowercase().split("?").first()
    return clean.endsWith(".mp4") || clean.endsWith(".mkv") ||
           clean.endsWith(".m3u8") || clean.endsWith(".avi") ||
           clean.endsWith(".webm") || clean.endsWith(".mov") ||
           clean.endsWith(".ts")
}

fun extractTitleFromUrl(url: String): String {
    return try {
        val path = url.split("?").first()
        val name = path.substringAfterLast("/")
        java.net.URLDecoder.decode(name, "UTF-8")
    } catch (_: Exception) {
        "CircleFTP Video Stream"
    }
}

fun sniffDirectMediaUrl(url: String, title: String, onStream: (DetectedStream) -> Unit) {
    if (isMediaStreamUrl(url)) {
        onStream(
            DetectedStream(
                title = if (title.isNotBlank()) title else extractTitleFromUrl(url),
                streamUrl = url,
                pageUrl = url
            )
        )
    }
}

fun injectStreamSniffer(webView: WebView?, onStream: (DetectedStream) -> Unit) {
    if (webView == null) return
    val js = """
        (function() {
            var v = document.querySelector('video');
            if (v) {
                var src = v.currentSrc || v.src;
                if (!src) {
                    var s = v.querySelector('source');
                    if (s) src = s.src;
                }
                if (src) return src;
            }
            var links = document.querySelectorAll('a[href$=".mp4"], a[href$=".mkv"], a[href$=".m3u8"]');
            if (links.length > 0) return links[0].href;
            return '';
        })();
    """.trimIndent()

    webView.evaluateJavascript(js) { result ->
        val raw = result?.trim('"')?.trim()
        if (!raw.isNullOrBlank() && raw != "null" && isMediaStreamUrl(raw)) {
            onStream(
                DetectedStream(
                    title = "CircleFTP Stream: " + extractTitleFromUrl(raw),
                    streamUrl = raw,
                    pageUrl = webView.url ?: ""
                )
            )
        }
    }
}

