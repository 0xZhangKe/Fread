package com.zhangke.fread.common.action

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

val LocalComposableActions = staticCompositionLocalOf { ComposableActions }

object ComposableActions {

    val actionFlow: SharedFlow<String>
        field = MutableSharedFlow<String>(replay = 1)

    suspend fun post(uri: String) {
        actionFlow.emit(uri)
    }

    fun resetReplayCache() {
        actionFlow.resetReplayCache()
    }
}
