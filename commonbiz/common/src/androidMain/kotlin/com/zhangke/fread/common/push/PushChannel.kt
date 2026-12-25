package com.zhangke.fread.common.push

import android.content.Context

interface PushChannel {

    val type: PushChannelType

    suspend fun onAppStart() {}

    fun isAvailable(context: Context): Boolean

    suspend fun requestEndpoint(
        instance: String,
        vapid: String?,
    ): Result<Unit>

    suspend fun unregister(
        instance: String,
    ): Result<Unit>
}

enum class PushChannelType {
    UNIFIED,
    FCM,
}
