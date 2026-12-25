package com.zhangke.fread.common.push.unified

import com.zhangke.framework.utils.Log
import com.zhangke.fread.common.di.ApplicationCoroutineScope
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.PushEventReceiver
import kotlinx.coroutines.launch
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.android.inject
import org.unifiedpush.android.connector.FailedReason
import org.unifiedpush.android.connector.PushService
import org.unifiedpush.android.connector.data.PushEndpoint
import org.unifiedpush.android.connector.data.PushMessage

class UnifiedPushService : PushService() {

    private val scope: ApplicationCoroutineScope by inject()

    private val receivers by lazy {
        getKoin().getAll<PushEventReceiver>()
    }

    override fun onMessage(
        message: PushMessage,
        instance: String,
    ) {
        Log.d("Push") {
            "UnifiedPushService onMessage: instance=$instance, content=${message.content}, decrypted=${message.decrypted}"
        }
        receivers.onEach {
            it.onMessage(
                context = this,
                instance = instance,
                content = message.content,
                decrypted = message.decrypted,
                channelType = PushChannelType.UNIFIED,
            )
        }
    }

    override fun onNewEndpoint(
        endpoint: PushEndpoint,
        instance: String,
    ) {
        Log.d("Push") {
            "UnifiedPushService onNewEndpoint: instance=$instance, endpoint=$endpoint"
        }
        val keys = endpoint.pubKeySet
        if (keys == null) {
            onRegistrationFailed(FailedReason.INTERNAL_ERROR, instance)
            return
        }

        val pushEndpoint = com.zhangke.fread.common.push.PushEndpoint(
            channelType = PushChannelType.UNIFIED,
            url = endpoint.url,
            p256dh = keys.pubKey,
            auth = keys.auth,
        )

        scope.launch {
            receivers.forEach {
                it.onNewEndpoint(instance, pushEndpoint)
            }
        }
    }

    override fun onRegistrationFailed(
        reason: FailedReason,
        instance: String,
    ) {
        Log.d("Push") {
            "UnifiedPushService onRegistrationFailed: instance=$instance, reason=$reason"
        }
        scope.launch {
            receivers.forEach {
                it.onEndpointRequestFailed(
                    instance = instance,
                    channel = PushChannelType.UNIFIED,
                    error = IllegalStateException(reason.name),
                )
            }
        }
    }

    override fun onUnregistered(instance: String) {
        Log.d("Push") {
            "UnifiedPushService onUnregistered: instance=$instance"
        }
        scope.launch {
            receivers.forEach {
                it.onEndpointInvalidated(
                    instance = instance,
                    channel = PushChannelType.UNIFIED,
                )
            }
        }
    }
}
