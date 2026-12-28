package com.zhangke.fread.activitypub.app.internal.screen.push

import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.common.push.PushChannelType
import kotlinx.serialization.Serializable

data class PushSettingUiState(
    val selectChannelType: PushChannelType? = null,
    val accountList: List<PushAccountSettingUiState> = emptyList(),
    val pageLoadingState: LoadState = LoadState.Idle,
    val showRefreshIndicator: Boolean = false,
    val fcmAvailable: Boolean = false,
    val pageLoadingDialogVisible: Boolean = false,
)

data class PushAccountSettingUiState(
    val account: ActivityPubLoggedAccount,
    val isSupportUnifiedPushChannel: Boolean,
    val pushSettingsState: PushAccountSettingState,
)

@Serializable
sealed interface PushAccountSettingState {

    @Serializable
    data object TurnOff : PushAccountSettingState

    @Serializable
    data class TurnOn(
        val pushSettings: PushSettings,
    ) : PushAccountSettingState
}
