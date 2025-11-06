package com.mitch.streamio.videocall.ui.destination

import kotlinx.serialization.Serializable

sealed interface Destination {

    @Serializable
    data object Login : Destination

    @Serializable
    data object VideocallLobby : Destination

    @Serializable
    data class Videocall(val callId: String) : Destination
}
