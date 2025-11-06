package com.mitch.streamio.videocall.startup

import android.content.Context
import android.util.Log
import androidx.startup.AppInitializer
import androidx.startup.Initializer
import com.mitch.streamio.videocall.data.user.UserDataSource
import com.mitch.streamio.videocall.userDataDataStore
import io.getstream.video.android.core.StreamVideo
import io.getstream.video.android.core.StreamVideoBuilder
import io.getstream.video.android.model.User
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class StreamVideoInitializer : Initializer<StreamVideo> {

    override fun create(context: Context): StreamVideo {
        val datastore = context.userDataDataStore
        val userDataSource = UserDataSource(datastore = datastore)
        val userData = runBlocking { userDataSource.userData.first() }

        Log.d(
            "StreamVideoInitializer",
            "Initializing getstream.io video with id: ${userData.id} and name: ${userData.name}"
        )

        return StreamVideoBuilder(
            context = context,
            apiKey = "skswq3wrzprt",
            user = User(
                id = userData.id,
                name = userData.name,
                image = "https://www.atptour.com/-/media/alias/player-headshot/s0ag"
            ),
            token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJodHRwczovL3Byb250by5nZXRzdHJlYW0uaW8iLCJzdWIiOiJ1c2VyL0dhaW5mdWxfRXBveHkiLCJ1c2VyX2lkIjoiR2FpbmZ1bF9FcG94eSIsInZhbGlkaXR5X2luX3NlY29uZHMiOjYwNDgwMCwiaWF0IjoxNzYyMzgzNDU2LCJleHAiOjE3NjI5ODgyNTZ9.9d74uK8a2SVdBJ1d3AcmMV4cJExVTBzw7AnPOYKTphs"
        ).build()
    }

    override fun dependencies(): List<Class<out Initializer<*>?>?> {
        return emptyList()
    }
}

class StreamVideoHelper(
    private val context: Context
) {

    fun initClient() {
        AppInitializer.getInstance(context)
            .initializeComponent(StreamVideoInitializer::class.java)
    }
}
