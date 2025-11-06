package com.mitch.streamio.videocall.ui.screens.videocall

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.getstream.video.android.compose.permission.LaunchCallPermissions
import io.getstream.video.android.compose.ui.components.call.activecall.CallContent
import io.getstream.video.android.core.call.state.LeaveCall

@Composable
fun VideocallRoute(
    onNavigateBack: () -> Unit,
    viewModel: VideocallViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VideocallScreen(
        onJoinCall = viewModel::onJoinCall,
        onQuitCall = {
            viewModel.onLeaveCall()
            onNavigateBack()
        },
        uiState = uiState
    )
}

@Composable
private fun VideocallScreen(
    onJoinCall: () -> Unit,
    onQuitCall: () -> Unit,
    uiState: VideocallUiState
) {
    when (uiState) {
        VideocallUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "error")
            }
        }

        VideocallUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is VideocallUiState.Success -> {
            LaunchCallPermissions(
                call = uiState.call,
                onAllPermissionsGranted = onJoinCall
            )

            Column(modifier = Modifier.fillMaxSize()) {
                CallContent(
                    call = uiState.call,
                    onCallAction = { action ->
                        if (action is LeaveCall) {
                            onQuitCall()
                        }
                    }
                )
            }
        }
    }
}
