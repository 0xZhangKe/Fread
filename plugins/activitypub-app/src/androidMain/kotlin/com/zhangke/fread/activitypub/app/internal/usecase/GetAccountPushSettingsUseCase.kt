package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.activitypub.exception.ActivityPubHttpException
import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.activitypub.app.internal.repo.platform.ActivityPubPlatformRepo

class GetAccountPushSettingsUseCase(
    private val platformRepo: ActivityPubPlatformRepo,
    private val pushSettingRepo: PushSettingRepo,
    private val clientManager: ActivityPubClientManager,
) {

    /**
     * @return null is not enabled, otherwise return the push settings.
     */
    suspend operator fun invoke(account: ActivityPubLoggedAccount): Result<PushSettings?> {
        val pushSettings = pushSettingRepo.getPushSetting(account.uri.toString())
        if (pushSettings != null) {
            return Result.success(pushSettings)
        }
        val instanceInfoResult = platformRepo.getInstanceEntity(account.baseUrl)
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
}
