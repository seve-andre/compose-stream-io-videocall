package com.mitch.streamio.videocall

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mitch.streamio.videocall.data.user.UserDataProtoSerializer
import com.mitch.streamio.videocall.data.user.UserDataSource
import com.mitch.streamio.videocall.proto.UserData
import com.mitch.streamio.videocall.startup.StreamVideoHelper
import com.mitch.streamio.videocall.ui.destination.Destination
import com.mitch.streamio.videocall.ui.screens.login.LoginRoute
import com.mitch.streamio.videocall.ui.screens.login.LoginViewModel
import com.mitch.streamio.videocall.ui.screens.videocall.VideocallRoute
import com.mitch.streamio.videocall.ui.screens.videocall.VideocallViewModel
import com.mitch.streamio.videocall.ui.screens.videocall.lobby.VideocallLobbyRoute
import com.mitch.streamio.videocall.ui.theme.GetStreamVideocallTheme
import com.mitch.streamio.videocall.ui.util.viewModelProviderFactory
import io.getstream.video.android.compose.theme.VideoTheme
import io.getstream.video.android.core.StreamVideo

class MainActivity : ComponentActivity() {

    val userDataSource by lazy {
        UserDataSource(datastore = this.applicationContext.userDataDataStore)
    }
    val streamVideoHelper by lazy {
        StreamVideoHelper(context = this.applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            GetStreamVideocallTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Destination.Login,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<Destination.Login> {
                            LoginRoute(
                                onNavigateToLobby = dropUnlessResumed {
                                    navController.navigate(Destination.VideocallLobby) {
                                        popUpTo(Destination.Login) {
                                            inclusive = true
                                        }
                                    }
                                },
                                viewModel = viewModel(
                                    factory = viewModelProviderFactory {
                                        LoginViewModel(
                                            userDataSource = userDataSource,
                                            streamVideoHelper = streamVideoHelper
                                        )
                                    }
                                )
                            )
                        }

                        composable<Destination.VideocallLobby> {
                            VideocallLobbyRoute(
                                onNavigateToVideocall = { callId ->
                                    if (lifecycle.currentState == Lifecycle.State.RESUMED) {
                                        navController.navigate(Destination.Videocall(callId = callId))
                                    }
                                }
                            )
                        }

                        composable<Destination.Videocall> {
                            VideoTheme {
                                VideocallRoute(
                                    onNavigateBack = dropUnlessResumed {
                                        navController.popBackStack()
                                    },
                                    viewModel = viewModel(
                                        factory = viewModelProviderFactory {
                                            VideocallViewModel(
                                                savedStateHandle = it.savedStateHandle,
                                                streamClient = StreamVideo.instance()
                                            )
                                        }
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

val Context.userDataDataStore: DataStore<UserData> by dataStore(
    fileName = "user_data.pb",
    serializer = UserDataProtoSerializer
)
