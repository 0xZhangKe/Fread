package com.zhangke.fread.activitypub.app.internal.screen.push.setting

import androidx.lifecycle.ViewModel
import com.zhangke.framework.composable.textOf
import com.zhangke.framework.ext.launchInViewModel
import com.zhangke.framework.toast.toast
import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.push.ActivityPubPushManager
import com.zhangke.fread.activitypub.app.internal.screen.push.PushAccountSettingState
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class PushAccountSettingsViewModel(
    private val accountManager: ActivityPubAccountManager,
    private val pushManager: ActivityPubPushManager,
    private val accountUri: FormalUri,
    pushSettingsState: PushAccountSettingState,
) : ViewModel() {

    private var pushSettingSnapshot: PushSettings? =
        (pushSettingsState as? PushAccountSettingState.TurnOn)?.pushSettings

    val uiState: StateFlow<PushAccountSettingsUiState>
        field = MutableStateFlow(PushAccountSettingsUiState(pushSettingsState = pushSettingsState))

    val finishPageFlow: SharedFlow<Unit>
        field = MutableSharedFlow()

    init {
        launchInViewModel {
            val account = accountManager.getAccount(accountUri)
            if (account == null) {
                finishPageFlow.emit(Unit)
                toast("Account not found")
                return@launchInViewModel
            }
            uiState.update { it.copy(account = account) }
        }
    }

    fun onPushToggle(enabled: Boolean) {
        launchInViewModel {
            if (!enabled) {
                uiState.update { it.copy(pushSettingsState = PushAccountSettingState.TurnOff) }
                return@launchInViewModel
            }
            val account = uiState.value.account ?: return@launchInViewModel
            loadPushSettingsAndOpenPush(account)
        }
    }

    fun onPushSettingsChange(transform: (PushSettings) -> PushSettings) {
        val current = uiState.value.pushSettingsState as? PushAccountSettingState.TurnOn ?: return
        val settings = transform(current.pushSettings)
        pushSettingSnapshot = settings
        uiState.update { it.copy(pushSettingsState = PushAccountSettingState.TurnOn(settings)) }
    }

    fun onPushSettingsRetryClick() {
        val account = uiState.value.account ?: return
        launchInViewModel { loadPushSettingsAndOpenPush(account) }
    }

    private suspend fun loadPushSettingsAndOpenPush(account: ActivityPubLoggedAccount) {
        uiState.update { it.copy(pushSettingLoadState = LoadState.loading()) }
        getPushSettings(account)
            .onFailure { t ->
                val errorMessage = t.message?.let { textOf(it) }
                uiState.update { it.copy(pushSettingLoadState = LoadState.failed(errorMessage)) }
            }.onSuccess { settings ->
                pushSettingSnapshot = settings
                uiState.update {
                    it.copy(
                        pushSettingsState = PushAccountSettingState.TurnOn(settings),
                        pushSettingLoadState = LoadState.idle(),
                    )
                }
            }
    }

    private suspend fun getPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings> {
        if (pushSettingSnapshot != null) {
            return Result.success(pushSettingSnapshot!!)
        }
        val settings = pushManager.getPushSettings(account)
            .getOrElse { return Result.failure(it) }
            ?: return pushManager.buildPushSettings(account)
        return Result.success(settings)
    }
}
