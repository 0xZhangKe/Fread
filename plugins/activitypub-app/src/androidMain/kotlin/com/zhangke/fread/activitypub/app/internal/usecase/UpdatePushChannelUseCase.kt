package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.internal.ext.pushInstance
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.activitypub.app.internal.repo.account.ActivityPubLoggedAccountRepo
import com.zhangke.fread.common.push.PushChannelType

class UpdatePushChannelUseCase(
    private val pushSettingRepo: PushSettingRepo,
    private val channelManager: PushChannelManager,
    private val accountRepo: ActivityPubLoggedAccountRepo,
    private val getAccountPushSettings: GetAccountPushSettingsUseCase,
    private val syncPushSubscription: SyncPushSubscriptionUseCase,
    private val removeSubscription: RemoveSubscriptionUseCase,
    private val buildAccountPushSettings: BuildAccountPushSettingsUseCase,
) {

    suspend operator fun invoke(channelType: PushChannelType?, quiteCall: Boolean): Result<Unit> {
        val oldEnabledPush = pushSettingRepo.isPushEnabled()
        val oldChannelType = pushSettingRepo.getSelectedChannelType()
        val enablePush = channelType != null
        if (oldEnabledPush == enablePush && oldChannelType == channelType) {
            return Result.success(Unit)
        }
        val accounts = accountRepo.queryAll()
        if (accounts.isEmpty()) {
            pushSettingRepo.updateChannelSetting(enablePush, channelType)
            return Result.success(Unit)
        }
        if (!enablePush) {
            val results = accounts.map { removeSubscription(it.uri, oldChannelType, quiteCall) }
            if (results.all { it.isFailure }) {
                return Result.failure(IllegalStateException("Failed to remove push subscription for all accounts"))
            }
            pushSettingRepo.updateChannelSetting(false, null)
            return Result.success(Unit)
        }
        val accountAndSettings = accounts.mapNotNull { account ->
            val enabled = pushSettingRepo.isAccountPushEnabled(account.uri.toString())
            if (!enabled) {
                return@mapNotNull null
            }
            val settingsResult = getAccountPushSettings(account)
            if (settingsResult.isFailure) {
                return Result.failure(settingsResult.exceptionOrThrow())
            }
            val settings = settingsResult.getOrThrow()
            if (settings == null) {
                val defaultSettingsResult = buildAccountPushSettings(account)
                if (defaultSettingsResult.isFailure) {
                    return Result.failure(defaultSettingsResult.exceptionOrThrow())
                }
                account to defaultSettingsResult.getOrThrow()
            } else {
                account to settings
            }
        }
        pushSettingRepo.updateChannelSetting(true, channelType)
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
            pushSettingRepo.updateChannelSetting(oldEnabledPush, oldChannelType)
            return Result.failure(IllegalStateException("Failed to update push channel for all accounts"))
        }
        if (oldChannelType != null) {
            accounts.forEach { account ->
                pushSettingRepo.deleteByAccountUriAndChannel(
                    accountUri = account.uri.toString(),
                    channelType = oldChannelType,
                )
                channelManager.getChannel(oldChannelType)?.unregister(account.pushInstance)
            }
        }
        return Result.success(Unit)
    }
}
