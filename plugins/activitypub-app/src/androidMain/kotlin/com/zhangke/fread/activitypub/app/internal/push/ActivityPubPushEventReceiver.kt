package com.zhangke.fread.activitypub.app.internal.push

import android.content.Context
import android.util.Log
import com.zhangke.framework.architect.json.fromJson
import com.zhangke.framework.architect.json.getLongOrNull
import com.zhangke.framework.architect.json.getStringOrNull
import com.zhangke.framework.architect.json.globalJson
import com.zhangke.framework.coroutines.runCatchingCancellable
import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.push.notification.ActivityPubPushMessage
import com.zhangke.fread.activitypub.app.internal.push.notification.PushNotificationManager
import com.zhangke.fread.activitypub.app.internal.uri.isActivityPubUri
import com.zhangke.fread.common.di.ApplicationCoroutineScope
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.PushEndpoint
import com.zhangke.fread.common.push.PushEventReceiver
import com.zhangke.fread.status.account.LoggedAccount
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import org.koin.core.context.GlobalContext

class ActivityPubPushEventReceiver : PushEventReceiver {

    private val pushManager: AndroidPushManager by lazy {
        GlobalContext.get().get()
    }
    private val accountManager: ActivityPubAccountManager by lazy {
        GlobalContext.get().get()
    }
    private val scope: ApplicationCoroutineScope by lazy {
        GlobalContext.get().get()
    }
    private val pushNotificationManager: PushNotificationManager by lazy {
        GlobalContext.get().get()
    }

    override fun onMessage(
        context: Context,
        instance: String,
        content: ByteArray,
        decrypted: Boolean,
        channelType: PushChannelType,
    ) {
        if (!decrypted) return
        val accountUri = FormalUri.from(instance) ?: return
        if (!accountUri.isActivityPubUri) return
        scope.launch {
            val account = accountManager.getAccount(accountUri)
            if (account == null) {
                pushManager.onAccountNotFound(accountUri, channelType)
                return@launch
            }
            if (!pushManager.isPushEnabled()) return@launch
            if (!pushManager.isAccountPushEnabled(accountUri.toString())) return@launch
            val message = runCatchingCancellable {
                convertDataToNotification(content.decodeToString(), account)
            }.getOrNull() ?: return@launch
            pushNotificationManager.onReceiveNewMessage(context, message)
        }
    }

    private fun convertDataToNotification(
        data: String,
        account: LoggedAccount,
    ): ActivityPubPushMessage? {
        val jsonObject = globalJson.fromJson<JsonObject>(data)
        return ActivityPubPushMessage(
            accessToken = jsonObject.getStringOrNull("access_token"),
            preferredLocale = jsonObject.getStringOrNull("preferred_locale"),
            notificationId = jsonObject.getLongOrNull("notification_id"),
            notificationType = jsonObject.getStringOrNull("notification_type")
                ?.let { ActivityPubPushMessage.Type.fromName(it) }
                ?: return null,
            icon = jsonObject.getStringOrNull("icon") ?: return null,
            title = jsonObject.getStringOrNull("title") ?: return null,
            body = jsonObject.getStringOrNull("body") ?: return null,
            account = account,
        )
    }

    override suspend fun onNewEndpoint(
        instance: String,
        endpoint: PushEndpoint,
    ) {
        val accountUri = FormalUri.from(instance) ?: return
        if (!accountUri.isActivityPubUri) return
        pushManager.onNewEndpoint(accountUri, endpoint)
    }

    override suspend fun onEndpointRequestFailed(
        instance: String,
        channel: PushChannelType,
        error: Throwable
    ) {
        val accountUri = FormalUri.from(instance) ?: return
        if (!accountUri.isActivityPubUri) return
        Log.e("PushManager", "Endpoint request failed: $channel, ${error.message}")
    }

    override suspend fun onEndpointInvalidated(
        instance: String,
        channel: PushChannelType
    ) {
        val accountUri = FormalUri.from(instance) ?: return
        if (!accountUri.isActivityPubUri) return
        pushManager.onEndpointInvalidated(accountUri = accountUri, channel = channel)
    }
}
