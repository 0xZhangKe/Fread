package com.zhangke.fread.activitypub.app

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.zhangke.framework.nav.NavEntryProvider
import com.zhangke.fread.common.push.ActivityPubPushSettingNavKey
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass

actual class PlatformProfileNavEntryProvider actual constructor() : NavEntryProvider {

    actual override fun EntryProviderScope<NavKey>.build() {
        entry<ActivityPubPushSettingNavKey> { }
    }

    actual override fun PolymorphicModuleBuilder<NavKey>.polymorph() {
        subclass(ActivityPubPushSettingNavKey::class)
    }
}
