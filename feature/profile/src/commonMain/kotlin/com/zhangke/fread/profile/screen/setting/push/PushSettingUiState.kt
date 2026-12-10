package com.zhangke.fread.profile.screen.setting.push

import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.status.account.LoggedAccount

data class PushSettingUiState(
    val accountList: List<LoggedAccount> = emptyList(),
    val pageLoadingState: LoadState = LoadState.Idle,
)
