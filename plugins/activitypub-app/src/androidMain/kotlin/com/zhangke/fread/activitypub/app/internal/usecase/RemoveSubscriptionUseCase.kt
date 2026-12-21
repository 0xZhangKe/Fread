package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.ext.encodedPushAccountId
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.common.config.FreadConfigManager
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.status.uri.FormalUri

class RemoveSubscriptionUseCase(
    private val clientManager: ActivityPubClientManager,
    private val pushSettingRepo: PushSettingRepo,
    private val pushChannelManager: PushChannelManager,
    private val accountManager: ActivityPubAccountManager,
    private val freadConfigManager: FreadConfigManager,
) {

    suspend operator fun invoke(
        accountUri: FormalUri,
        account: ActivityPubLoggedAccount?,
        channelType: PushChannelType?,
        quiteCall: Boolean,
    ): Result<Unit> {
        val fixedAccount = account ?: accountManager.getAccount(accountUri)
        if (fixedAccount != null) {
            val mastodonUnsubscribeResult = clientManager.getClient(fixedAccount.locator)
                .pushRepo
                .removeSubscription()
                .map { }
            if (mastodonUnsubscribeResult.isFailure && !quiteCall) {
                return Result.failure(mastodonUnsubscribeResult.exceptionOrThrow())
            }
        }
        pushSettingRepo.deletePushSetting(accountUri.toString())
        channelType?.let { pushChannelManager.getChannel(it) }
            ?.unregister(
                instance = accountUri.toString(),
                encodedAccountId = fixedAccount?.id?.encodedPushAccountId,
                deviceId = freadConfigManager.getDeviceId(),
            )
        return Result.success(Unit)
    }

    suspend operator fun invoke(
        accountUri: FormalUri,
        channelType: PushChannelType?,
        quiteCall: Boolean,
    ): Result<Unit> {
        val account = accountManager.getAccount(accountUri)
        return invoke(
            accountUri = accountUri,
            account = account,
            channelType = channelType,
            quiteCall = quiteCall,
        )
    }
}
