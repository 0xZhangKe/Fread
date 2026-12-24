package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.ext.toEntity
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.activitypub.app.internal.repo.account.ActivityPubLoggedAccountRepo
import com.zhangke.fread.common.push.PushEndpoint
import com.zhangke.fread.status.uri.FormalUri

class HandleNewEndpointUseCase(
    private val pushSettingRepo: PushSettingRepo,
    private val accountRepo: ActivityPubLoggedAccountRepo,
    private val clientManager: ActivityPubClientManager,
    private val getPushSettings: GetAccountPushSettingsUseCase,
    private val pushChannelManager: PushChannelManager,
    private val removeSubscription: RemoveSubscriptionUseCase,
) {

    suspend operator fun invoke(accountUri: FormalUri, endpoint: PushEndpoint) {
        val currentChannelType = pushChannelManager.getCurrentChannel()
        val account = accountRepo.queryByUri(accountUri.toString())
        val enabled = pushSettingRepo.isAccountPushEnabled(accountUri.toString())
        if (currentChannelType == null || account == null || !enabled) {
            removeSubscription(
                accountUri = accountUri,
                channelType = endpoint.channelType,
                quiteCall = true,
            )
            return
        }
        if (endpoint.channelType != currentChannelType) {
            pushChannelManager.getChannel(endpoint.channelType)
                ?.unregister(accountUri.toString())
            pushSettingRepo.deleteByAccountUriAndChannel(
                accountUri = accountUri.toString(),
                channelType = endpoint.channelType,
            )
            return
        }
        val setting = getPushSettings(account).getOrElse { return } ?: return
        clientManager.getClient(account.locator)
            .pushRepo
            .subscribePush(setting.toEntity(endpoint))
            .onSuccess {
                pushSettingRepo.updateEndpoint(
                    accountUri = accountUri.toString(),
                    endpoint = endpoint.url,
                    channelType = endpoint.channelType,
                )
                pushSettingRepo.deletePushSetting(accountUri.toString())
            }
    }
}
