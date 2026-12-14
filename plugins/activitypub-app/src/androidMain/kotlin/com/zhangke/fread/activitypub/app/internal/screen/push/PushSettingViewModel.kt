package com.zhangke.fread.activitypub.app.internal.screen.push

import androidx.lifecycle.ViewModel
import com.zhangke.framework.ext.launchInViewModel
import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.push.ActivityPubPushManager
import com.zhangke.fread.common.push.PushChannelType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class PushSettingViewModel(
    private val accountManager: ActivityPubAccountManager,
    private val pushManager: ActivityPubPushManager,
) : ViewModel() {

    val uiState: StateFlow<PushSettingUiState>
        field = MutableStateFlow(PushSettingUiState())

    init {
        launchInViewModel {
            val allAccounts = accountManager.getAllLoggedAccount()
            uiState.update { it.copy(accountList = allAccounts) }
        }
        launchInViewModel {
            val channel = pushManager.getCurrentChannel()
            uiState.update { it.copy(selectChannelType = channel) }
        }
    }

    fun onPushChannelSelect(channel: PushChannelType?){

    }
}
