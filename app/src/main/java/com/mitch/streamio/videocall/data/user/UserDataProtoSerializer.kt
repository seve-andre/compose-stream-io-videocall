package com.mitch.streamio.videocall.data.user

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.mitch.streamio.videocall.proto.UserData
import kotlinx.serialization.SerializationException
import java.io.InputStream
import java.io.OutputStream

object UserDataProtoSerializer : Serializer<UserData> {
    override val defaultValue: UserData = UserData.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): UserData {
        return try {
            // readFrom is already called on the data store background thread
            UserData.parseFrom(input)
        } catch (exception: SerializationException) {
            throw CorruptionException("Cannot read proto. $exception")
        }
    }

    override suspend fun writeTo(t: UserData, output: OutputStream) {
        // writeTo is already called on the data store background thread
        t.writeTo(output)
    }
}
