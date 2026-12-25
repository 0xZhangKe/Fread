package com.zhangke.fread.activitypub.app.internal.push

import android.content.Context
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.repo.account.ActivityPubLoggedAccountRepo
import com.zhangke.fread.activitypub.app.internal.usecase.BuildAccountPushSettingsUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.GetAccountPushSettingsUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.GetOrSelectDefaultChannelUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.HandleEndpointInvalidatedUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.HandleNewEndpointUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.RemoveSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.RestorePushSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.SyncPushSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.UpdatePushChannelUseCase
import com.zhangke.fread.common.di.ApplicationCoroutineScope
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.PushEndpoint
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AndroidPushManager(
    private val pushSettingRepo: PushSettingRepo,
    private val accountRepo: ActivityPubLoggedAccountRepo,
    private val applicationCoroutineScope: ApplicationCoroutineScope,
    private val getAccountPushSettingsUseCase: GetAccountPushSettingsUseCase,
    private val buildAccountPushSettings: BuildAccountPushSettingsUseCase,
    private val pushChannelManager: PushChannelManager,
    private val syncPushSubscription: SyncPushSubscriptionUseCase,
    private val getOrSelectDefaultChannel: GetOrSelectDefaultChannelUseCase,
    private val updatePushChannelUseCase: UpdatePushChannelUseCase,
    private val removeSubscription: RemoveSubscriptionUseCase,
    private val handleNewEndpoint: HandleNewEndpointUseCase,
    private val handleEndpointInvalidate: HandleEndpointInvalidatedUseCase,
    private val restorePushSubscriptionUseCase: RestorePushSubscriptionUseCase,
) {

    private val mutex = Mutex()

    init {
        // TODO: waiting for account token
        applicationCoroutineScope.launch {
            accountRepo.onNewAccountFlow.collect { account ->
                onAccountLogin(account)
            }
        }
    }

    suspend fun getCurrentChannel(): PushChannelType? = mutex.withLock {
        return pushChannelManager.getCurrentChannel()
    }

    suspend fun isPushEnabled(): Boolean = mutex.withLock {
        return pushSettingRepo.isPushEnabled()
    }

    suspend fun updatePushEnabled(enabled: Boolean) = mutex.withLock {
        pushSettingRepo.updatePushEnabled(enabled)
    }

    suspend fun onAccountLogin(account: ActivityPubLoggedAccount) = mutex.withLock {
        if (!pushSettingRepo.isPushEnabled()) {
            return@withLock
        }
        if (!pushSettingRepo.isAccountPushEnabled(account.uri.toString())) {
            return@withLock
        }
        val channelResult = getOrSelectDefaultChannel()
        if (channelResult.isFailure) {
            return@withLock
        }
        val channel = channelResult.getOrThrow()
        val pushSettingsResult = buildAccountPushSettings(account)
        if (pushSettingsResult.isFailure) {
            return@withLock
        }
        val pushSettings = pushSettingsResult.getOrThrow()
        syncPushSubscription(
            account = account,
            channel = channel.type,
            settings = pushSettings,
        )
    }

    suspend fun onAccountLogout(
        accountUri: FormalUri,
        account: ActivityPubLoggedAccount?,
    ): Result<Unit> = mutex.withLock {
        if (!pushSettingRepo.isAccountPushEnabled(accountUri.toString())) {
            return@withLock Result.success(Unit)
        }
        val channelType = pushSettingRepo.getLastSelectedChannelType()
        return removeSubscription(
            accountUri = accountUri,
            account = account,
            channelType = channelType,
            quiteCall = true,
        )
    }

    suspend fun updatePushChannel(channelType: PushChannelType?, quiteCall: Boolean): Result<Unit> =
        mutex.withLock {
            return updatePushChannelUseCase(channelType, quiteCall)
        }

    suspend fun updatePushSettings(
        account: ActivityPubLoggedAccount,
        settings: PushSettings?,
        enabled: Boolean,
        quiteCall: Boolean,
    ): Result<Unit> = mutex.withLock {
        val channelType = pushSettingRepo.getSelectedChannelType()
        if (!enabled || settings == null) {
            return removeSubscription(account.uri, channelType, quiteCall)
                .onSuccess {
                    pushSettingRepo.updateAccountPushEnabled(account.uri.toString(), false)
                }
        }
        if (channelType == null) {
            return Result.failure(IllegalStateException("Push channel is not selected"))
        }
        return syncPushSubscription(
            account = account,
            channel = channelType,
            settings = settings,
        ).onSuccess {
            pushSettingRepo.updateAccountPushEnabled(account.uri.toString(), true)
        }
    }

    suspend fun getPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings?> {
        return getAccountPushSettingsUseCase(account)
    }

    suspend fun buildPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings> {
        return buildAccountPushSettings(account)
    }

    suspend fun isAccountPushEnabled(accountUri: String): Boolean = mutex.withLock {
        return pushSettingRepo.isAccountPushEnabled(accountUri)
    }

    suspend fun updateAccountPushEnabled(accountUri: String, enabled: Boolean) = mutex.withLock {
        pushSettingRepo.updateAccountPushEnabled(accountUri, enabled)
    }

    suspend fun deleteAccountPushPreference(accountUri: String) = mutex.withLock {
        pushSettingRepo.deleteAccountPushPreference(accountUri)
    }

    fun isFcmAvailable(context: Context): Boolean {
        return pushChannelManager.getFcmChannel()?.isAvailable(context) == true
    }

    suspend fun onNewEndpoint(accountUri: FormalUri, endpoint: PushEndpoint) = mutex.withLock {
        handleNewEndpoint(accountUri, endpoint)
    }

    suspend fun restorePushSubscription() = mutex.withLock {
        restorePushSubscriptionUseCase()
    }

    suspend fun onAccountNotFound(accountUri: FormalUri, channelType: PushChannelType) {
        mutex.withLock {
            if (accountRepo.queryByUri(accountUri.toString()) != null) {
                return@withLock
            }
            pushChannelManager.getChannel(channelType)?.unregister(accountUri.toString())
            pushSettingRepo.deletePushSetting(accountUri.toString())
            pushSettingRepo.deleteEndpoint(accountUri.toString())
        }
    }

    suspend fun onEndpointInvalidated(accountUri: FormalUri, channel: PushChannelType) =
        mutex.withLock {
            handleEndpointInvalidate(accountUri, channel)
        }
}
