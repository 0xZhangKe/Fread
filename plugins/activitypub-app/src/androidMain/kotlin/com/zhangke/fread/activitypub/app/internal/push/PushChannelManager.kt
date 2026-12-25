package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.framework.utils.appContext
import com.zhangke.fread.common.push.PushChannel
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.unified.UnifiedPushChannel
import com.zhangke.krouter.KRouter

class PushChannelManager(
    private val pushSettingRepo: PushSettingRepo,
) {

    suspend fun getCurrentChannel(): PushChannelType? {
        return pushSettingRepo.getSelectedChannelType()
    }

    fun getChannel(type: PushChannelType): PushChannel? {
        return when (type) {
            PushChannelType.UNIFIED -> getUnifiedChannel()
            PushChannelType.FCM -> getFcmChannel()
        }.takeIf { it?.isAvailable(appContext) == true }
    }

    fun getUnifiedChannel(): UnifiedPushChannel {
        return UnifiedPushChannel()
    }

    fun getFcmChannel(): PushChannel? {
        return KRouter.getServices<PushChannel>().firstOrNull { it.type == PushChannelType.FCM }
    }
}
