package com.zhangke.fread.profile.screen.setting.push

import androidx.lifecycle.ViewModel
import com.zhangke.framework.ext.launchInViewModel
import com.zhangke.fread.status.StatusProvider
import com.zhangke.fread.status.model.isActivityPub
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class PushSettingViewModel(
    private val statusProvider: StatusProvider,
) : ViewModel() {

    val uiState: StateFlow<PushSettingUiState>
        field = MutableStateFlow(PushSettingUiState())

    init {
        launchInViewModel {
            val allAccounts = statusProvider.accountManager.getAllLoggedAccount()
                .filter { it.platform.protocol.isActivityPub }
            uiState.update { it.copy(accountList = allAccounts) }
        }
    }
}
