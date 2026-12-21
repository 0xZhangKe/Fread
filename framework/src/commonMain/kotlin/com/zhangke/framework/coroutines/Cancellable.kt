package com.zhangke.framework.coroutines

import kotlin.coroutines.cancellation.CancellationException

inline fun <T> runCatchingCancellable(block: () -> T): Result<T> {
    return runCatching(block).onFailure {
        if (it is CancellationException) throw it
    }
}
