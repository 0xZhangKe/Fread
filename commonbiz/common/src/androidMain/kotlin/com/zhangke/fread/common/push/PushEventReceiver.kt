package com.zhangke.fread.common.push

import org.unifiedpush.android.connector.data.PushMessage

interface PushEventReceiver {

    fun onMessage(message: PushMessage, instance: String)

    suspend fun onNewEndpoint(
        instance: String,
        endpoint: PushEndpoint,
    )

    suspend fun onEndpointRequestFailed(
        instance: String,
        channel: PushChannelType,
        error: Throwable,
    )

    suspend fun onEndpointInvalidated(
        instance: String,
        channel: PushChannelType,
    )
}

sealed interface PushEndpoint {

    data class Fcm(
        val token: String,
    ) : PushEndpoint

    data class Unified(
        val url: String,
        val p256dh: String,
        val auth: String,
    ) : PushEndpoint
}
