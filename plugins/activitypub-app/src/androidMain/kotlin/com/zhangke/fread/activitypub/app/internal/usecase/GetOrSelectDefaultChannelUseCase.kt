package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.framework.utils.appContext
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.common.push.PushChannel
import com.zhangke.fread.common.push.PushChannelType

class GetOrSelectDefaultChannelUseCase(
    private val pushSettingRepo: PushSettingRepo,
    private val pushChannelManager: PushChannelManager,
) {

    suspend operator fun invoke(): Result<PushChannel> {
        val type = pushSettingRepo.getSelectedChannelType()
        val channel = when (type) {
            PushChannelType.UNIFIED -> pushChannelManager.getUnifiedChannel()
            PushChannelType.FCM -> pushChannelManager.getFcmChannel()
                ?: return Result.failure(IllegalStateException("FCM channel is not available"))

            null -> {
                val fcmChannel = pushChannelManager.getFcmChannel()
                if (fcmChannel != null) {
                    pushSettingRepo.updateChannelType(PushChannelType.FCM)
                    fcmChannel
                } else {
                    val unifiedChannel = pushChannelManager.getUnifiedChannel()
                    if (unifiedChannel.isAvailable(appContext)) {
                        if (unifiedChannel.ensureDistributorSelected()) {
                            pushSettingRepo.updateChannelType(PushChannelType.UNIFIED)
                            unifiedChannel
                        } else {
                            return Result.failure(IllegalStateException("UnifiedPush distributor is not selected"))
                        }
                    } else {
                        return Result.failure(IllegalStateException("No available push channel"))
                    }
                }
            }
        }
        return Result.success(channel)
    }
}
