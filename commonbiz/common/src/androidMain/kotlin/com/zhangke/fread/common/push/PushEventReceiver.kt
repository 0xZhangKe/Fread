package com.zhangke.fread.common.push

import android.content.Context

interface PushEventReceiver {

    fun onMessage(
        context: Context,
        instance: String,
        content: ByteArray,
        decrypted: Boolean,
        channelType: PushChannelType,
    )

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

data class PushEndpoint(
    val channelType: PushChannelType,
    val url: String,
    val p256dh: String,
    val auth: String,
)
