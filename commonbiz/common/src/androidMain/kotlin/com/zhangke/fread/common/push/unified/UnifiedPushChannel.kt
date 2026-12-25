package com.zhangke.fread.common.push.unified

import android.content.Context
import com.zhangke.framework.utils.Log
import com.zhangke.framework.utils.appContext
import com.zhangke.fread.common.push.PushChannel
import com.zhangke.fread.common.push.PushChannelType
import org.unifiedpush.android.connector.UnifiedPush
import org.unifiedpush.android.connector.data.ResolvedDistributor

class UnifiedPushChannel : PushChannel {

    override val type: PushChannelType = PushChannelType.UNIFIED

    override fun isAvailable(context: Context): Boolean {
        return UnifiedPushUtils.isAvailable(context)
    }

    override suspend fun requestEndpoint(
        instance: String,
        vapid: String?,
    ): Result<Unit> {
        if (!isAvailable(appContext)) {
            return Result.failure(Exception("UnifiedPush is not available"))
        }
        if (!ensureDistributorSelected()) {
            return Result.failure(
                IllegalStateException("UnifiedPush distributor is not selected")
            )
        }
        return runCatching {
            Log.d("Push") {
                "UnifiedPushChannel requestEndpoint: instance=$instance, vapid=$vapid"
            }
            UnifiedPush.register(
                context = appContext,
                instance = instance,
                vapid = vapid?.takeIf { it.isNotBlank() },
            )
        }
    }

    fun ensureDistributorSelected(): Boolean {
        if (UnifiedPush.getSavedDistributor(appContext) != null) return true
        return when (val distributor = UnifiedPush.resolveDefaultDistributor(appContext)) {
            is ResolvedDistributor.Found -> {
                UnifiedPush.saveDistributor(appContext, distributor.packageName)
                true
            }

            ResolvedDistributor.ToSelect -> false

            ResolvedDistributor.NoneAvailable -> false
        }
    }

    override suspend fun unregister(
        instance: String,
    ): Result<Unit> {
        return runCatching {
            Log.d("Push") { "UnifiedPushChannel unregister: instance=$instance" }
            UnifiedPush.unregister(appContext, instance)
        }
    }
}
