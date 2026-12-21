package com.zhangke.fread.common.push

import android.content.Context

interface PushChannel {

    val type: PushChannelType

    fun isAvailable(context: Context): Boolean

    suspend fun requestEndpoint(
        instance: String,
        encodedAccountId: String,
        deviceId: String,
        vapid: String?,
    ): Result<Unit>

    suspend fun unregister(
        instance: String,
        encodedAccountId: String?,
        deviceId: String,
    ): Result<Unit>
}

enum class PushChannelType {
    UNIFIED,
    FCM,
}
