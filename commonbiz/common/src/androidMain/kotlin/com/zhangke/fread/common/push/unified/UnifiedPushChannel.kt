package com.zhangke.fread.common.push.unified

import android.content.Context
import com.zhangke.fread.common.push.PushChannel
import com.zhangke.fread.common.push.PushChannelType
import org.unifiedpush.android.connector.UnifiedPush

class UnifiedPushChannel : PushChannel {

    override val type: PushChannelType = PushChannelType.UNIFIED

    override fun isAvailable(context: Context): Boolean {
        return UnifiedPush.getDistributors(context).isNotEmpty()
    }

    override fun requestEndpoint(instance: String) {}

    override suspend fun unregister(instance: String): Result<Unit> =
        Result.failure(Exception("not implemented"))
}
