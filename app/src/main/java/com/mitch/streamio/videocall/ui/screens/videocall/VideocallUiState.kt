package com.mitch.streamio.videocall.ui.screens.videocall

import androidx.compose.runtime.Stable
import io.getstream.video.android.core.Call

@Stable
sealed interface VideocallUiState {
    data object Loading : VideocallUiState
    data class Success(val call: Call) : VideocallUiState
    data object Error : VideocallUiState
}
