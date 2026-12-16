package com.zhangke.fread.activitypub.app.internal.push

import android.content.Context
import com.zhangke.activitypub.exception.ActivityPubHttpException
import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.common.push.PushChannel
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.unified.UnifiedPushChannel
import com.zhangke.krouter.KRouter

class ActivityPubPushManager(
    private val pushSettingRepo: PushSettingRepo,
    private val clientManager: ActivityPubClientManager,
) {

    suspend fun getCurrentChannel(): PushChannelType? {
        return pushSettingRepo.getSelectedChannelType()
    }

    suspend fun updatePushChannel(channelType: PushChannelType): Result<Unit> {
        return Result.success(Unit)
    }

    suspend fun updatePushConfig(
        account: ActivityPubLoggedAccount,
    ): Result<Unit> {
//        clientManager.getClient(account.locator)
//            .pushRepo
//            .subscribePush()
        return Result.success(Unit)
    }

    fun isUnifiedPushAvailable(context: Context): Boolean {
        return getUnifiedChannel().isAvailable(context)
    }

    fun isFcmAvailable(context: Context): Boolean {
        return getFcmChannel()?.isAvailable(context) == true
    }

    /**
     * @return null is not enabled, otherwise return the push settings.
     */
    suspend fun getPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings?> {
        val pushSettings = pushSettingRepo.getPushSetting(account.id)
        if (pushSettings != null) {
            return Result.success(pushSettings)
        }
        val instanceInfoResult = clientManager.getClient(account.locator).instanceRepo
            .getInstanceInformation()
        if (instanceInfoResult.isFailure) {
            return Result.failure(instanceInfoResult.exceptionOrThrow())
        }
        val instanceInfo = instanceInfoResult.getOrThrow()
        return clientManager.getClient(account.locator)
            .pushRepo
            .getSubscription()
            .recoverCatching { t ->
                if (t is ActivityPubHttpException.NotFoundException) null else throw t
            }
            .map {
                if (it == null) {
                    null
                } else {
                    PushSettings.build(
                        account = account,
                        instance = instanceInfo,
                        subscription = it
                    )
                }
            }
    }

    suspend fun buildPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings> {
        val instanceInfoResult = clientManager.getClient(account.locator).instanceRepo
            .getInstanceInformation()
        if (instanceInfoResult.isFailure) {
            return Result.failure(instanceInfoResult.exceptionOrThrow())
        }
        val instanceInfo = instanceInfoResult.getOrThrow()
        return clientManager.getClient(account.locator)
            .pushRepo
            .getSubscription()
            .recoverCatching { t -> if (t is ActivityPubHttpException.NotFoundException) null else throw t }
            .map {
                PushSettings.build(
                    account = account,
                    instance = instanceInfo,
                    subscription = it
                )
            }
    }

    private fun getUnifiedChannel(): PushChannel {
        return UnifiedPushChannel()
    }

    private fun getFcmChannel(): PushChannel? {
        return KRouter.getServices<PushChannel>().firstOrNull { it.type == PushChannelType.FCM }
    }
}
