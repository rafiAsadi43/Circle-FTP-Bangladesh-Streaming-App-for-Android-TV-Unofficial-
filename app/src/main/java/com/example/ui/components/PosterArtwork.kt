package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.network.ServerConfig
import com.example.ui.theme.Alabaster
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinemaVermilion
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OutfitFontFamily

fun resolveSampleDrawableRes(sampleArtKey: String): Int? = when (sampleArtKey) {
    "hero_showcase" -> R.drawable.img_hero_showcase_1798810695998
    "poster_orbital" -> R.drawable.img_poster_orbital_1798810694733
    "poster_monsoon" -> R.drawable.img_poster_monsoon_1798810694411
    "poster_citadel" -> R.drawable.img_poster_citadel_1798810695569
    else -> null
}

@Composable
fun PosterArtwork(
    title: String,
    year: Int,
    posterFilename: String?,
    sampleArtKey: String,
    modifier: Modifier = Modifier,
    showProceduralTitle: Boolean = true
) {
    val localRes = resolveSampleDrawableRes(sampleArtKey)
    val model: Any? = when {
        !posterFilename.isNullOrBlank() -> ServerConfig.posterUrl(posterFilename)
        localRes != null -> localRes
        else -> null
    }

    Box(modifier = modifier.background(Obsidian)) {
        if (model != null) {
            val previewPainter = if (LocalInspectionMode.current && localRes != null) {
                painterResource(localRes)
            } else {
                null
            }
            AsyncImage(
                model = model,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom vignette for visual depth
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.62f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.58f)
                            )
                        )
                    )
            )
        } else {
            ProceduralCinemaPoster(
                title = title,
                year = year,
                artKey = sampleArtKey,
                showTitle = showProceduralTitle,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ProceduralCinemaPoster(
    title: String,
    year: Int,
    artKey: String,
    showTitle: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = when (artKey) {
        "procedural_1" -> listOf(Color(0xFF2E1418), Color(0xFF141826), CinemaVermilion.copy(alpha = 0.38f))
        "procedural_2" -> listOf(Color(0xFF10242E), Color(0xFF0C1018), Color(0xFF38BDF8).copy(alpha = 0.30f))
        "procedural_3" -> listOf(Color(0xFF2C2211), Color(0xFF111218), ChampagneGold.copy(alpha = 0.32f))
        "procedural_4" -> listOf(Color(0xFF162721), Color(0xFF0C1015), Color(0xFF34D399).copy(alpha = 0.28f))
        "procedural_5" -> listOf(Color(0xFF27172C), Color(0xFF0F111A), Color(0xFFF472B6).copy(alpha = 0.28f))
        else -> listOf(Color(0xFF1A2036), Color(0xFF0B0D14), Color(0xFF818CF8).copy(alpha = 0.30f))
    }

    val initials = title
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(palette[0], palette[1])
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft atmospheric light orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette[2], Color.Transparent),
                    center = Offset(size.width * 0.72f, size.height * 0.26f),
                    radius = size.maxDimension * 0.65f
                ),
                radius = size.maxDimension * 0.65f,
                center = Offset(size.width * 0.72f, size.height * 0.26f)
            )
            // Subtle architectural film-frame lines
            val inset = size.width * 0.08f
            drawLine(
                color = Color.White.copy(alpha = 0.10f),
                start = Offset(inset, size.height * 0.16f),
                end = Offset(size.width - inset, size.height * 0.16f),
                strokeWidth = 1.5f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(inset, size.height * 0.84f),
                end = Offset(size.width - inset, size.height * 0.84f),
                strokeWidth = 1.5f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = initials,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                color = Color.White.copy(alpha = 0.22f),
                letterSpacing = 2.sp
            )
            if (showTitle) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Alabaster.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = 0.8.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = year.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.45f)
            )
            Spacer(modifier = Modifier.weight(0.9f))
        }
    }
}
