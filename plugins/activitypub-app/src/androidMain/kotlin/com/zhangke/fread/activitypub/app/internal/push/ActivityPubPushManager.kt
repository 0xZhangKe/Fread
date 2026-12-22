package com.zhangke.fread.activitypub.app.internal.push

import android.content.Context
import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.usecase.BuildAccountPushSettingsUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.GetAccountPushSettingsUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.GetOrSelectDefaultChannelUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.HandleEndpointInvalidatedUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.HandleNewEndpointUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.RemoveSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.SyncPushSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.UpdatePushChannelUseCase
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.PushEndpoint
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ActivityPubPushManager(
    private val pushSettingRepo: PushSettingRepo,
    private val getAccountPushSettingsUseCase: GetAccountPushSettingsUseCase,
    private val buildAccountPushSettings: BuildAccountPushSettingsUseCase,
    private val pushChannelManager: PushChannelManager,
    private val syncPushSubscription: SyncPushSubscriptionUseCase,
    private val getOrSelectDefaultChannel: GetOrSelectDefaultChannelUseCase,
    private val updatePushChannelUseCase: UpdatePushChannelUseCase,
    private val removeSubscription: RemoveSubscriptionUseCase,
    private val handleNewEndpoint: HandleNewEndpointUseCase,
    private val handleEndpointInvalidate: HandleEndpointInvalidatedUseCase,
) {

    private val mutex = Mutex()

    suspend fun getCurrentChannel(): PushChannelType? {
        return pushChannelManager.getCurrentChannel()
    }

    suspend fun onAccountLogin(account: ActivityPubLoggedAccount): Result<Unit> = mutex.withLock {
        val channelResult = getOrSelectDefaultChannel()
        if (channelResult.isFailure) {
            return Result.failure(channelResult.exceptionOrThrow())
        }
        val channel = channelResult.getOrThrow()
        val pushSettingsResult = buildAccountPushSettings(account)
        if (pushSettingsResult.isFailure) {
            return Result.failure(pushSettingsResult.exceptionOrThrow())
        }
        val pushSettings = pushSettingsResult.getOrThrow()
        return syncPushSubscription(
            account = account,
            channel = channel.type,
            settings = pushSettings,
        )
    }

    suspend fun onAccountLogout(account: ActivityPubLoggedAccount): Result<Unit> = mutex.withLock {
        val channelType = pushSettingRepo.getSelectedChannelType()
        return removeSubscription(
            accountUri = account.uri,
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
        quiteCall: Boolean,
    ): Result<Unit> = mutex.withLock {
        val channelType = pushSettingRepo.getSelectedChannelType()
        if (settings == null) {
            return removeSubscription(account.uri, channelType, quiteCall)
        }
        if (channelType == null) {
            return Result.failure(IllegalStateException("Push channel is not selected"))
        }
        return syncPushSubscription(
            account = account,
            channel = channelType,
            settings = settings,
        )
    }

    suspend fun getPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings?> {
        return getAccountPushSettingsUseCase(account)
    }

    suspend fun buildPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings> {
        return buildAccountPushSettings(account)
    }

    fun isFcmAvailable(context: Context): Boolean {
        return pushChannelManager.getFcmChannel()?.isAvailable(context) == true
    }

    suspend fun onNewEndpoint(accountUri: FormalUri, endpoint: PushEndpoint) = mutex.withLock {
        handleNewEndpoint(accountUri, endpoint)
    }

    suspend fun onEndpointInvalidated(accountUri: FormalUri, channel: PushChannelType) =
        mutex.withLock {
            handleEndpointInvalidate(accountUri, channel)
        }
}
