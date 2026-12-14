package com.zhangke.fread.activitypub.app.internal.push

import android.content.Context
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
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

    fun isUnifiedPushAvailable(context: Context): Boolean{
        return getUnifiedChannel().isAvailable(context)
    }

    fun isFcmAvailable(context: Context): Boolean{
        return getFcmChannel()?.isAvailable(context) == true
    }

    private fun getUnifiedChannel(): PushChannel {
        return UnifiedPushChannel()
    }

    private fun getFcmChannel(): PushChannel? {
        return KRouter.getServices<PushChannel>().firstOrNull { it.type == PushChannelType.FCM }
    }
}
