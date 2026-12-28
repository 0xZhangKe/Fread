package com.zhangke.fread.activitypub.app.internal.screen.push

import androidx.lifecycle.ViewModel
import com.zhangke.framework.composable.TextString
import com.zhangke.framework.composable.textOf
import com.zhangke.framework.ext.launchInViewModel
import com.zhangke.framework.utils.LoadState
import com.zhangke.framework.utils.appContext
import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.ext.isSupportUnifiedPush
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.push.AndroidPushManager
import com.zhangke.fread.activitypub.app.internal.repo.platform.ActivityPubPlatformRepo
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.localization.LocalizedString
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class PushSettingViewModel(
    private val accountManager: ActivityPubAccountManager,
    private val pushManager: AndroidPushManager,
    private val platformRepo: ActivityPubPlatformRepo,
) : ViewModel() {

    val uiState: StateFlow<PushSettingUiState>
        field = MutableStateFlow(PushSettingUiState())

    val snackbarMessage: SharedFlow<TextString>
        field = MutableSharedFlow<TextString>()

    init {
        loadAccountPushSettings(false)
        launchInViewModel {
            val fcmAvailable = pushManager.isFcmAvailable(appContext)
            uiState.update {
                it.copy(fcmAvailable = fcmAvailable)
            }
        }
    }

    fun onRefresh(showRefreshIndicator: Boolean) {
        if (uiState.value.pageLoadingState is LoadState.Loading) return
        loadAccountPushSettings(showRefreshIndicator)
    }

    private fun loadAccountPushSettings(showRefreshIndicator: Boolean) {
        uiState.update {
            it.copy(
                pageLoadingState = LoadState.loading(),
                showRefreshIndicator = showRefreshIndicator,
            )
        }
        launchInViewModel {
            val enabled = pushManager.isPushEnabled()
            val channel = pushManager.getCurrentChannel()?.takeIf { enabled }
            uiState.update { it.copy(selectChannelType = channel) }
            val allAccounts = accountManager.getAllLoggedAccount()
            val allResults = allAccounts.map {
                async { getAccountPushSettings(it, enabled) }
            }.awaitAll()
            if (allResults.any { it.isFailure }) {
                if (allResults.none { it.isSuccess }) {
                    val message = allResults.first { it.isFailure }.exceptionOrThrow()
                        .message?.let(::textOf)
                    uiState.update {
                        it.copy(
                            pageLoadingState = LoadState.failed(message),
                            showRefreshIndicator = false,
                        )
                    }
                    return@launchInViewModel
                }
                snackbarMessage.emit(textOf(LocalizedString.accountInfoPartialLoadFailed))
            }
            val allSettings = allResults.mapNotNull { it.getOrNull() }
            uiState.update {
                it.copy(
                    accountList = allSettings, pageLoadingState = LoadState.idle(),
                    showRefreshIndicator = false,
                )
            }
        }
    }

    fun onPushChannelSelect(channel: PushChannelType?) {
        launchInViewModel {
            uiState.update { it.copy(pageLoadingDialogVisible = true) }
            pushManager.updatePushChannel(channel, false)
                .onSuccess {
                    uiState.update {
                        it.copy(
                            selectChannelType = channel,
                            pageLoadingDialogVisible = false,
                        )
                    }
                    loadAccountPushSettings(false)
                }.onFailure { t ->
                    t.message?.let {
                        snackbarMessage.emit(textOf(it))
                    }
                    uiState.update { it.copy(pageLoadingDialogVisible = false) }
                }
        }
    }

    private suspend fun getAccountPushSettings(
        account: ActivityPubLoggedAccount,
        globalPushEnabled: Boolean,
    ): Result<PushAccountSettingUiState> {
        val enabled = pushManager.isAccountPushEnabled(account.uri.toString())
        val instanceResult = platformRepo.getInstanceEntity(account.baseUrl)
        if (instanceResult.isFailure) {
            return Result.failure(instanceResult.exceptionOrThrow())
        }
        val isSupportUnifiedPush = instanceResult.getOrThrow().isSupportUnifiedPush
        if (!globalPushEnabled || !enabled) {
            return Result.success(
                PushAccountSettingUiState(
                    account = account,
                    isSupportUnifiedPushChannel = isSupportUnifiedPush,
                    pushSettingsState = PushAccountSettingState.TurnOff,
                )
            )
        }
        return pushManager.getPushSettings(account)
            .map { pushSettings ->
                PushAccountSettingUiState(
                    account = account,
                    isSupportUnifiedPushChannel = isSupportUnifiedPush,
                    pushSettingsState = if (pushSettings == null) {
                        PushAccountSettingState.TurnOff
                    } else {
                        PushAccountSettingState.TurnOn(pushSettings)
                    },
                )
            }
    }
}
