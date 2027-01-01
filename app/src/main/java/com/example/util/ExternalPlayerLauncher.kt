package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.amberHighlight
import com.example.ui.theme.Alabaster
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SlateSurface

private const val VIDEO_REFERER = "http://new.circleftp.net/"

/**
 * Opens [videoUrl] in an external video player using ACTION_VIEW with the video MIME type,
 * passing the title extra and Referer header array {"Referer", url}.
 * Shows a clear message if no video player app is installed.
 */
fun openWithExternalPlayer(
    context: Context,
    videoUrl: String,
    title: String,
    onNoPlayerInstalled: ((String) -> Unit)? = null
) {
    val cleanUrl = videoUrl.trim()
    if (cleanUrl.isEmpty()) {
        val msg = "No video URL available to open."
        if (onNoPlayerInstalled != null) onNoPlayerInstalled(msg)
        else Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        return
    }

    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(Uri.parse(cleanUrl), "video/*")
        putExtra("title", title)
        putExtra("headers", arrayOf("Referer", VIDEO_REFERER))
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    val hasHandler = viewIntent.resolveActivity(context.packageManager) != null
    if (!hasHandler) {
        val msg = "No video player app is installed on this device."
        if (onNoPlayerInstalled != null) onNoPlayerInstalled(msg)
        else Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        return
    }

    val chooser = Intent.createChooser(viewIntent, "Open with external player").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        val msg = "No video player app is installed on this device."
        if (onNoPlayerInstalled != null) onNoPlayerInstalled(msg)
        else Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
    }
}

@Composable
fun ExternalPlayerIconButton(
    videoUrl: String,
    title: String,
    modifier: Modifier = Modifier,
    containerColor: Color = SlateSurface,
    iconTint: Color = Alabaster,
    onMessage: ((String) -> Unit)? = null,
    testTag: String = "open_external_player_button"
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(12.dp)

    Surface(
        onClick = {
            openWithExternalPlayer(
                context = context,
                videoUrl = videoUrl,
                title = title,
                onNoPlayerInstalled = onMessage
            )
        },
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, HairlineBorder),
        interactionSource = interactionSource,
        modifier = modifier
            .size(48.dp)
            .amberHighlight(
                interactionSource = interactionSource,
                shape = shape,
                idleBorderColor = HairlineBorder,
                idleBorderWidthDp = 1f
            )
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = "Open with external player",
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
