package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.network.ServerConfig
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CinemaVermilion
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MintSignal
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SlateSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataSourceInfoSheet(
    onDismiss: () -> Unit,
    onReload: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Server Info",
                    style = MaterialTheme.typography.headlineMedium
                )
                Surface(
                    color = MintSignal.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MintSignal.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "LIVE API",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintSignal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "CircleFTP connects directly to the CircleFTP REST API using only the documented GET endpoints and sends the required Referer header on video requests.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSteel
            )

            Surface(
                color = SlateSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "ENDPOINTS & SECURITY",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = "API: ${ServerConfig.API_BASE_URL}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "Posters: ${ServerConfig.POSTER_BASE_URL}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "Referer: ${ServerConfig.VIDEO_REFERER}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                    Text(
                        text = "Cleartext HTTP allowed only for circleftp.net and its subdomains.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                }
            }

            Button(
                onClick = {
                    onReload()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CinemaVermilion,
                    contentColor = Obsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("apply_data_source_button")
            ) {
                Text("Reload Home")
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
