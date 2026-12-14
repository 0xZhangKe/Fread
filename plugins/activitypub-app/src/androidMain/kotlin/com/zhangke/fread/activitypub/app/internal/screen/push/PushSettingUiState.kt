package com.zhangke.fread.activitypub.app.internal.screen.push

import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.status.account.LoggedAccount

data class PushSettingUiState(
    val selectChannelType: PushChannelType? = null,
    val accountList: List<ActivityPubLoggedAccount> = emptyList(),
    val pageLoadingState: LoadState = LoadState.Idle,
    val fcmAvailable: Boolean = false,
    val unifiedPushAvailable: Boolean = false,
)
