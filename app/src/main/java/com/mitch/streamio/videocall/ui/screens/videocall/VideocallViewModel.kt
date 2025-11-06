package com.mitch.streamio.videocall.ui.screens.videocall

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mitch.streamio.videocall.ui.destination.Destination
import io.getstream.result.Error
import io.getstream.result.Result
import io.getstream.video.android.core.StreamVideo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VideocallViewModel(
    savedStateHandle: SavedStateHandle,
    streamClient: StreamVideo
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Destination.Videocall>()
    private val callId = savedStateHandle.getStateFlow(
        key = VideocallIdKey,
        initialValue = route.callId
    )
    private val call = callId.mapLatest {
        val streamCall = streamClient.call(type = "default", id = it)
        val result = streamCall.create()
        if (result.isFailure) {
            Log.d("VideocallViewModel", "a")
        }

        streamCall
    }

    val uiState = call
        .mapLatest { VideocallUiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = VideocallUiState.Loading
        )

    fun onJoinCall() {
        viewModelScope.launch {
            val result = call.firstOrNull()?.join() ?: Result.Failure(value = Error.GenericError("a"))
            Log.d("VideocallViewModel", "Result successful? ${result.isSuccess}")
        }
    }

    fun onLeaveCall() {
        viewModelScope.launch {
            call.firstOrNull()?.leave()
        }
    }
}

private const val VideocallIdKey = "videocall_id"
