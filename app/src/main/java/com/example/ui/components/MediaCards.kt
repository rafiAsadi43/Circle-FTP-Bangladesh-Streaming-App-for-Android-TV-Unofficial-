package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinemaVermilion
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SlateSurface
import com.example.util.FormatUtils

@Composable
fun QualityBadge(
    quality: String,
    modifier: Modifier = Modifier
) {
    val isHighTier = quality.contains("4K", ignoreCase = true) ||
        quality.contains("HDR", ignoreCase = true) ||
        quality.contains("BluRay", ignoreCase = true)

    val bgColor = if (isHighTier) ChampagneGold else Obsidian.copy(alpha = 0.82f)
    val contentColor = if (isHighTier) Color(0xFF1A1506) else Color.White
    val border = if (isHighTier) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))

    Surface(
        modifier = modifier,
        color = bgColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(6.dp),
        border = border
    ) {
        Text(
            text = quality,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
            maxLines = 1
        )
    }
}

@Composable
fun MediaPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progressFraction: Float? = null
) {
    val cardInteraction = remember { MutableInteractionSource() }
    val cardShape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .amberHighlight(
                interactionSource = cardInteraction,
                shape = cardShape
            )
            .clip(cardShape)
            .clickable(
                interactionSource = cardInteraction,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("media_card_${item.id}")
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SlateSurface,
            border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
        ) {
            Box {
                PosterArtwork(
                    title = item.title,
                    year = item.year,
                    posterFilename = item.posterFilename,
                    sampleArtKey = item.sampleArtKey,
                    modifier = Modifier.matchParentSize()
                )

                // Top-left quality badge
                if (item.quality.isNotBlank()) {
                    QualityBadge(
                        quality = item.quality,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(7.dp)
                    )
                }

                // Type badge
                val typeBadge = when (item.type) {
                    MediaType.SERIES -> "SERIES"
                    MediaType.SINGLE_FILE, MediaType.MULTI_FILE -> "FILE"
                    MediaType.MULTI_VIDEO -> "MULTI"
                    else -> null
                }
                if (typeBadge != null) {
                    Surface(
                        color = CinemaVermilion.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(7.dp)
                    ) {
                        Text(
                            text = typeBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF0A0B0F),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                // Resume progress indicator at bottom of poster
                if (progressFraction != null && progressFraction > 0.02f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                                .height(3.5.dp)
                                .background(CinemaVermilion)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        val metaYear = item.year.takeIf { it > 0 }?.toString()
        val metaQuality = item.quality.takeIf { it.isNotBlank() }
        if (metaYear != null || metaQuality != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (metaYear != null) {
                    Text(
                        text = metaYear,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                }
                if (metaYear != null && metaQuality != null) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel.copy(alpha = 0.6f)
                    )
                }
                if (metaQuality != null) {
                    Text(
                        text = metaQuality,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    entry: WatchHistoryEntity,
    onResume: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingMs = (entry.durationMs - entry.positionMs).coerceAtLeast(0L)
    val cardInteraction = remember { MutableInteractionSource() }
    val cardShape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .width(236.dp)
            .amberHighlight(
                interactionSource = cardInteraction,
                shape = cardShape,
                idleBorderColor = HairlineBorder,
                idleBorderWidthDp = 1f
            )
            .clip(cardShape)
            .clickable(
                interactionSource = cardInteraction,
                indication = androidx.compose.material3.ripple(),
                onClick = onResume
            )
            .testTag("continue_card_${entry.playbackKey}"),
        shape = cardShape,
        color = SlateSurface,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                PosterArtwork(
                    title = entry.title,
                    year = entry.year,
                    posterFilename = entry.posterFilename,
                    sampleArtKey = entry.sampleArtKey,
                    showProceduralTitle = false,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.32f))
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CinemaVermilion,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Resume ${entry.title}",
                        tint = Obsidian,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                QualityBadge(
                    quality = entry.quality,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(entry.progressFraction.coerceIn(0.03f, 1f))
                            .height(4.dp)
                            .background(CinemaVermilion)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.episodeTitle?.let { "$it · ${FormatUtils.formatDuration(remainingMs)} left" }
                        ?: "${FormatUtils.formatDuration(entry.positionMs)} / ${FormatUtils.formatDuration(entry.durationMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSteel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
