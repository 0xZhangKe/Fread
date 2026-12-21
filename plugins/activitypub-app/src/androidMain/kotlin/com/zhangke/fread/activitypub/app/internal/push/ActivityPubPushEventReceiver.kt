package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.PushEndpoint
import com.zhangke.fread.common.push.PushEventReceiver
import org.koin.core.context.GlobalContext

class ActivityPubPushEventReceiver : PushEventReceiver {

    private val pushManager: ActivityPubPushManager by lazy {
        GlobalContext.get().get()
    }

    override fun onMessage(
        instance: String,
        content: ByteArray,
        decrypted: Boolean,
    ) {

    }

    override suspend fun onNewEndpoint(
        instance: String,
        endpoint: PushEndpoint,
    ) {
        pushManager.onNewEndpoint(instance, endpoint)
    }

    override suspend fun onEndpointRequestFailed(
        instance: String,
        channel: PushChannelType,
        error: Throwable
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun onEndpointInvalidated(
        instance: String,
        channel: PushChannelType
    ) {
        TODO("Not yet implemented")
    }
}
