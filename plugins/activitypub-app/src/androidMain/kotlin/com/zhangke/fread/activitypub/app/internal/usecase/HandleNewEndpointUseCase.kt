package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.ext.encodedPushAccountId
import com.zhangke.fread.activitypub.app.internal.ext.toEntity
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.uri.isActivityPubUri
import com.zhangke.fread.common.config.FreadConfigManager
import com.zhangke.fread.common.push.PushEndpoint
import com.zhangke.fread.status.uri.FormalUri

class HandleNewEndpointUseCase(
    private val accountManager: ActivityPubAccountManager,
    private val clientManager: ActivityPubClientManager,
    private val getPushSettings: GetAccountPushSettingsUseCase,
    private val pushChannelManager: PushChannelManager,
    private val removeSubscription: RemoveSubscriptionUseCase,
    private val freadConfigManager: FreadConfigManager,
) {

    suspend operator fun invoke(instance: String, endpoint: PushEndpoint) {
        val accountUri = FormalUri.from(instance) ?: return
        if (!accountUri.isActivityPubUri) return
        val currentChannelType = pushChannelManager.getCurrentChannel()
        val account = accountManager.getAccount(accountUri)
        if (currentChannelType == null || account == null) {
            removeSubscription(
                accountUri = accountUri,
                channelType = endpoint.channelType,
                quiteCall = true,
            )
            return
        }
        if (endpoint.channelType != currentChannelType) {
            pushChannelManager.getChannel(endpoint.channelType)
                ?.unregister(
                    instance = instance,
                    encodedAccountId = account.id.encodedPushAccountId,
                    deviceId = freadConfigManager.getDeviceId(),
                )
            return
        }
        val setting = getPushSettings(account).getOrElse { return } ?: return
        clientManager.getClient(account.locator)
            .pushRepo
            .subscribePush(setting.toEntity(endpoint))
    }
}
