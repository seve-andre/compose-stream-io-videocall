package com.mitch.streamio.videocall.data.user

import androidx.datastore.core.DataStore
import com.mitch.streamio.videocall.proto.UserData
import com.mitch.streamio.videocall.proto.copy
import kotlinx.coroutines.flow.Flow

class UserDataSource(
    private val datastore: DataStore<UserData>
) {
    val userData: Flow<UserData> = datastore.data

    suspend fun saveUser(id: String, name: String) {
        datastore.updateData { data ->
            data.copy {
                this.id = id
                this.name = name
            }
        }
    }

    suspend fun deleteUser() {
        datastore.updateData {
            it.toBuilder().clear().build()
        }
    }
}
