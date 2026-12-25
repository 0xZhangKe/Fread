package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.fread.activitypub.app.internal.push.PushInfoRepo
import com.zhangke.fread.common.config.FreadConfigManager
import com.zhangke.fread.common.repo.FreadPushRepo
import kotlin.io.encoding.Base64

class CleanLegacyPushRelayUseCase(
    private val pushInfoRepo: PushInfoRepo,
    private val freadPushRepo: FreadPushRepo,
    private val freadConfigManager: FreadConfigManager,
) {

    suspend operator fun invoke() {
        val legacyPushInfos = pushInfoRepo.queryAll()
        if (legacyPushInfos.isEmpty()) return
        val deviceId = freadConfigManager.getDeviceId()
        legacyPushInfos.forEach { info ->
            val encodedAccountId = Base64.UrlSafe.encode(info.accountId.encodeToByteArray())
            freadPushRepo.unregisterRelay(
                encodedInstance = encodedAccountId,
                deviceId = deviceId,
            ).onSuccess {
                pushInfoRepo.delete(info.accountId)
            }
        }
    }
}
