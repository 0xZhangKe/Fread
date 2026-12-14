package com.zhangke.fread.activitypub.app

import androidx.compose.runtime.Composable
import com.zhangke.fread.activitypub.app.internal.screen.push.PushSettingScreen

actual class PlatformProfileNavEntryProvider actual constructor() {

    actual fun getPushSettingScreen(): @Composable (() -> Unit) {
        return { PushSettingScreen() }
    }
}
