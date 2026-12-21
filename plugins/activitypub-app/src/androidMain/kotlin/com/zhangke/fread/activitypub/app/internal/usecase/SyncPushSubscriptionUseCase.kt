package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.internal.ext.encodedPushAccountId
import com.zhangke.fread.activitypub.app.internal.ext.pushInstance
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.activitypub.app.internal.repo.platform.ActivityPubPlatformRepo
import com.zhangke.fread.common.config.FreadConfigManager
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.unified.UnifiedPushChannel
import kotlin.io.encoding.Base64

class SyncPushSubscriptionUseCase(
    private val pushChannelManager: PushChannelManager,
    private val pushSettingRepo: PushSettingRepo,
    private val platformRepo: ActivityPubPlatformRepo,
    private val freadConfigManager: FreadConfigManager,
) {

    suspend operator fun invoke(
        account: ActivityPubLoggedAccount,
        channel: PushChannelType,
        settings: PushSettings,
    ): Result<Unit> {
        val channel = pushChannelManager.getChannel(channel)
            ?: return Result.failure(IllegalStateException("Push channel is not available"))
        val oldSettings = pushSettingRepo.getPushSetting(account.uri.toString())
        pushSettingRepo.updatePushSetting(account.uri.toString(), settings)
        val vapid = if (channel is UnifiedPushChannel) {
            platformRepo.getInstanceEntity(account.baseUrl)
                .getOrNull()
                ?.configuration
                ?.vapid
                ?.publicKey
        } else {
            null
        }
        val endpointResult = channel.requestEndpoint(
            instance = account.pushInstance,
            encodedAccountId = account.id.encodedPushAccountId,
            deviceId = freadConfigManager.getDeviceId(),
            vapid = vapid,
        )
        if (endpointResult.isFailure) {
            pushSettingRepo.updatePushSetting(account.uri.toString(), oldSettings)
            return Result.failure(endpointResult.exceptionOrThrow())
        }
        return Result.success(Unit)
    }
}
