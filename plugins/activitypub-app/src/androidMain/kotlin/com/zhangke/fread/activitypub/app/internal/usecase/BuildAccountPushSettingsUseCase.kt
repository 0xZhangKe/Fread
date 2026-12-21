package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.activitypub.exception.ActivityPubHttpException
import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.repo.platform.ActivityPubPlatformRepo

class BuildAccountPushSettingsUseCase(
    private val platformRepo: ActivityPubPlatformRepo,
    private val clientManager: ActivityPubClientManager,
) {

    suspend operator fun invoke(account: ActivityPubLoggedAccount): Result<PushSettings> {
        val instanceInfoResult = platformRepo.getInstanceEntity(account.baseUrl)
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

}
