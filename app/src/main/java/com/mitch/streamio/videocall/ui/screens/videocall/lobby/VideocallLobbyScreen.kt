package com.mitch.streamio.videocall.ui.screens.videocall.lobby

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import java.util.UUID

@Composable
fun VideocallLobbyRoute(
    onNavigateToVideocall: (callId: String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = {
                val uuid = UUID.randomUUID()
                onNavigateToVideocall(uuid.toString())
            }
        ) {
            Text(text = "Generate random call")
        }
    }
}
