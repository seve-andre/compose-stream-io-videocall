package com.mitch.streamio.videocall.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mitch.streamio.videocall.data.user.UserDataSource
import com.mitch.streamio.videocall.startup.StreamVideoHelper
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userDataSource: UserDataSource,
    private val streamVideoHelper: StreamVideoHelper
) : ViewModel() {

    fun login() {
        viewModelScope.launch {
            userDataSource.saveUser(id = "my_user_id", name = "MyName")
            streamVideoHelper.initClient()
        }
    }
}
