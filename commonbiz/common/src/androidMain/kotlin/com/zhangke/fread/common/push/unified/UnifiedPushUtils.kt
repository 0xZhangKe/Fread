package com.zhangke.fread.common.push.unified

import android.content.Context
import org.unifiedpush.android.connector.UnifiedPush
import org.unifiedpush.android.connector.data.ResolvedDistributor

object UnifiedPushUtils {

    fun isAvailable(context: Context): Boolean {
        return UnifiedPush.resolveDefaultDistributor(context) != ResolvedDistributor.NoneAvailable
    }
}
