package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.data.TvStorage
import com.example.ui.screens.TvBrowserScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TvBackground
import com.example.util.ExternalPlayerUtil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Prevent TV screen from sleeping while streaming
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            MyApplicationTheme {
                CircleFtpTvApp()
            }
        }
    }
}

@Composable
fun CircleFtpTvApp() {
    val context = LocalContext.current
    val storage = remember { TvStorage(context) }
    val startUrl = storage.activeServerUrl

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvBackground)
            .statusBarsPadding()
    ) {
        TvBrowserScreen(
            initialUrl = startUrl,
            onPlayStream = { stream ->
                ExternalPlayerUtil.launchExternalPlayer(context, stream.streamUrl, stream.title)
            }
        )
    }
}
