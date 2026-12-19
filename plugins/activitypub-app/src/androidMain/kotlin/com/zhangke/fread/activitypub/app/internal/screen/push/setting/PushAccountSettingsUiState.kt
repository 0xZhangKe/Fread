package com.zhangke.fread.activitypub.app.internal.screen.push.setting

import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.screen.push.PushAccountSettingState

data class PushAccountSettingsUiState(
    val account: ActivityPubLoggedAccount? = null,
    val pushSettingsState: PushAccountSettingState,
    val pushSettingLoadState: LoadState = LoadState.Idle,
    val pageLoadingDialogVisible: Boolean = false,
)
