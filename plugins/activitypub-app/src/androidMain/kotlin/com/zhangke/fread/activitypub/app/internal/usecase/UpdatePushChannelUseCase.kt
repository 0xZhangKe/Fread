package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.ext.encodedPushAccountId
import com.zhangke.fread.activitypub.app.internal.ext.pushInstance
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.common.config.FreadConfigManager
import com.zhangke.fread.common.push.PushChannelType

class UpdatePushChannelUseCase(
    private val pushSettingRepo: PushSettingRepo,
    private val freadConfigManager: FreadConfigManager,
    private val channelManager: PushChannelManager,
    private val accountManager: ActivityPubAccountManager,
    private val getAccountPushSettings: GetAccountPushSettingsUseCase,
    private val syncPushSubscription: SyncPushSubscriptionUseCase,
    private val removeSubscription: RemoveSubscriptionUseCase,
) {

    suspend operator fun invoke(channelType: PushChannelType?, quiteCall: Boolean): Result<Unit> {
        val oldChannelType = pushSettingRepo.getSelectedChannelType()
        if (oldChannelType == channelType) {
            return Result.success(Unit)
        }
        val accounts = accountManager.getAllLoggedAccount()
        if (accounts.isEmpty()) {
            pushSettingRepo.updateChannelType(channelType)
            return Result.success(Unit)
        }
        if (channelType == null) {
            val results = accounts.map { removeSubscription(it.uri, oldChannelType, quiteCall) }
            if (results.all { it.isFailure }) {
                return Result.failure(IllegalStateException("Failed to remove push subscription for all accounts"))
            }
            pushSettingRepo.updateChannelType(channelType)
            return Result.success(Unit)
        }
        val accountAndSettings = accounts.mapNotNull { account ->
            val settingsResult = getAccountPushSettings(account)
            if (settingsResult.isFailure) {
                return Result.failure(settingsResult.exceptionOrThrow())
            }
            val settings = settingsResult.getOrThrow()
            if (settings == null) {
                null
            } else {
                account to settings
            }
        }
        pushSettingRepo.updateChannelType(channelType)
        if (accountAndSettings.isEmpty()) {
            return Result.success(Unit)
        }
        val results = accountAndSettings.map { (account, settings) ->
            syncPushSubscription(
                account = account,
                channel = channelType,
                settings = settings,
            )
        }
        if (results.all { it.isFailure }) {
            pushSettingRepo.updateChannelType(oldChannelType)
            return Result.failure(IllegalStateException("Failed to update push channel for all accounts"))
        }
        if (oldChannelType != null) {
            accounts.forEach { account ->
                channelManager.getChannel(oldChannelType)?.unregister(
                    instance = account.pushInstance,
                    encodedAccountId = account.id.encodedPushAccountId,
                    deviceId = freadConfigManager.getDeviceId(),
                )
            }
        }
        return Result.success(Unit)
    }
}
