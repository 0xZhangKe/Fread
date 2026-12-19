package com.zhangke.fread.common.push

import android.content.Context

interface PushChannel {

    val type: PushChannelType

    fun isAvailable(context: Context): Boolean

    fun requestEndpoint(
        instance: String,
        encodedAccountId: String,
        deviceId: String,
        vapid: String?,
    ): Result<Unit>

    suspend fun unregister(instance: String): Result<Unit>
}

enum class PushChannelType {
    UNIFIED,
    FCM,
}
