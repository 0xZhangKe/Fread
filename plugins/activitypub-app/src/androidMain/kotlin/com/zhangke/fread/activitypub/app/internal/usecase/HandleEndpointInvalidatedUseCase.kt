package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.status.uri.FormalUri

class HandleEndpointInvalidatedUseCase(
    private val pushChannelManager: PushChannelManager,
    private val removeSubscription: RemoveSubscriptionUseCase,
) {

    suspend operator fun invoke(accountUri: FormalUri, channel: PushChannelType) {
        val currentChannel = pushChannelManager.getCurrentChannel()
        if (currentChannel != channel) return
        removeSubscription(
            accountUri = accountUri,
            account = null,
            channelType = null,
            quiteCall = true,
        )
    }
}
