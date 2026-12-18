package com.zhangke.fread.common.push.unified

import android.content.Context
import com.zhangke.framework.utils.appContext
import com.zhangke.fread.common.push.PushChannel
import com.zhangke.fread.common.push.PushChannelType
import org.unifiedpush.android.connector.UnifiedPush
import org.unifiedpush.android.connector.data.ResolvedDistributor

class UnifiedPushChannel : PushChannel {

    override val type: PushChannelType = PushChannelType.UNIFIED

    override fun isAvailable(context: Context): Boolean {
        return UnifiedPush.getDistributors(context).isNotEmpty()
    }

    override fun requestEndpoint(instance: String): Result<Unit> {
        if (isAvailable(appContext)) {
            return Result.failure(Exception("UnifiedPush is available, no need to request endpoint"))
        }
//        UnifiedPush.tryUseCurrentOrDefaultDistributor
        return runCatching {
            if (UnifiedPush.getSavedDistributor(appContext) == null) {
                when (val distributor = UnifiedPush.resolveDefaultDistributor(appContext)) {
                    is ResolvedDistributor.Found -> {
                        UnifiedPush.saveDistributor(appContext, distributor.packageName)
                    }

                    ResolvedDistributor.ToSelect -> {
                        error("Please select a UnifiedPush distributor")
                    }

                    ResolvedDistributor.NoneAvailable -> {
                        error("No UnifiedPush distributor available")
                    }
                }
            }
            UnifiedPush.register(
                context = appContext,
                instance = instance,
            )
        }

    }

    private fun ensureDistributorSelected() {
        if (UnifiedPush.getSavedDistributor(appContext) == null) {
            when (val distributor = UnifiedPush.resolveDefaultDistributor(appContext)) {
                is ResolvedDistributor.Found -> {
                    UnifiedPush.saveDistributor(appContext, distributor.packageName)
                }

                ResolvedDistributor.ToSelect -> {
//                    UnifiedPush.tryUseDefaultDistributor()
                }

                ResolvedDistributor.NoneAvailable -> {
                }
            }
        }
    }

    override suspend fun unregister(instance: String): Result<Unit> =
        Result.failure(Exception("not implemented"))
}
