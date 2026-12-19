package com.zhangke.fread.activitypub.app.internal.push

import android.content.Context
import com.zhangke.activitypub.exception.ActivityPubHttpException
import com.zhangke.framework.utils.appContext
import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.activitypub.app.ActivityPubAccountManager
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.repo.platform.ActivityPubPlatformRepo
import com.zhangke.fread.common.config.FreadConfigManager
import com.zhangke.fread.common.push.PushChannel
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.unified.UnifiedPushChannel
import com.zhangke.krouter.KRouter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.io.encoding.Base64

class ActivityPubPushManager(
    private val pushSettingRepo: PushSettingRepo,
    private val clientManager: ActivityPubClientManager,
    private val accountManager: ActivityPubAccountManager,
    private val freadConfigManager: FreadConfigManager,
    private val platformRepo: ActivityPubPlatformRepo,
) {

    private val mutex = Mutex()

    suspend fun getCurrentChannel(): PushChannelType? {
        return pushSettingRepo.getSelectedChannelType()
    }

    suspend fun onAccountLogin(account: ActivityPubLoggedAccount): Result<Unit> = mutex.withLock {
        val channelResult = getOrSelectDefaultChannel()
        if (channelResult.isFailure) {
            return Result.failure(channelResult.exceptionOrThrow())
        }
        val channel = channelResult.getOrThrow()
        val pushSettingsResult = buildPushSettings(account)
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

    suspend fun updatePushChannel(channelType: PushChannelType?): Result<Unit> = mutex.withLock {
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
            val results = accounts.map { removeSubscription(account = it) }
            if (results.all { it.isFailure }) {
                return Result.failure(IllegalStateException("Failed to remove push subscription for all accounts"))
            }
            pushSettingRepo.updateChannelType(channelType)
            return Result.success(Unit)
        }
        val accountAndSettings = accounts.mapNotNull { account ->
            val settingsResult = getPushSettings(account)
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
        return Result.success(Unit)
    }

    suspend fun updatePushSettings(
        account: ActivityPubLoggedAccount,
        settings: PushSettings?,
    ): Result<Unit> = mutex.withLock {
        if (settings == null) {
            return removeSubscription(account)
        }
        val channelType = pushSettingRepo.getSelectedChannelType()
            ?: return Result.failure(IllegalStateException("Push channel is not selected"))
        return syncPushSubscription(
            account = account,
            channel = channelType,
            settings = settings,
        )
    }

    private suspend fun syncPushSubscription(
        account: ActivityPubLoggedAccount,
        channel: PushChannelType,
        settings: PushSettings,
    ): Result<Unit> {
        val channel = getChannel(channel)
            ?: return Result.failure(IllegalStateException("Push channel is not available"))
        val oldSettings = pushSettingRepo.getPushSetting(account.uri.toString())
        pushSettingRepo.updatePushSetting(account.uri.toString(), settings)
        val vapid = if (channel is UnifiedPushChannel) {
            platformRepo.getInstanceEntity(account.baseUrl)
                .getOrNull()
                ?.configuration
                ?.vapid
                ?.publicKey
        } else {
            null
        }
        val endpointResult = channel.requestEndpoint(
            instance = account.pushInstance,
            encodedAccountId = Base64.UrlSafe.encode(account.id.encodeToByteArray()),
            deviceId = freadConfigManager.getDeviceId(),
            vapid = vapid,
        )
        if (endpointResult.isFailure) {
            pushSettingRepo.updatePushSetting(account.uri.toString(), oldSettings)
            return Result.failure(endpointResult.exceptionOrThrow())
        }
        return Result.success(Unit)
    }

    private suspend fun removeSubscription(account: ActivityPubLoggedAccount): Result<Unit> {
        val channelType = pushSettingRepo.getSelectedChannelType()
        val mastodonUnsubscribeResult = clientManager.getClient(account.locator)
            .pushRepo
            .removeSubscription()
            .map { }
        if (mastodonUnsubscribeResult.isFailure) {
            return Result.failure(mastodonUnsubscribeResult.exceptionOrThrow())
        }
        pushSettingRepo.deletePushSetting(account.uri.toString())
        val channel = channelType?.let(::getChannel) ?: return Result.success(Unit)
        channel.unregister(account.pushInstance)
        return Result.success(Unit)
    }

    private val ActivityPubLoggedAccount.pushInstance: String
        get() = uri.toString()

    fun isUnifiedPushAvailable(context: Context): Boolean {
        return getUnifiedChannel().isAvailable(context)
    }

    fun isFcmAvailable(context: Context): Boolean {
        return getFcmChannel()?.isAvailable(context) == true
    }

    private suspend fun getOrSelectDefaultChannel(): Result<PushChannel> {
        val type = pushSettingRepo.getSelectedChannelType()
        val channel = when (type) {
            PushChannelType.UNIFIED -> getUnifiedChannel()
            PushChannelType.FCM -> getFcmChannel()
                ?: return Result.failure(IllegalStateException("FCM channel is not available"))

            null -> {
                val fcmChannel = getFcmChannel()
                if (fcmChannel != null) {
                    pushSettingRepo.updateChannelType(PushChannelType.FCM)
                    fcmChannel
                } else {
                    val unifiedChannel = getUnifiedChannel()
                    if (unifiedChannel.isAvailable(appContext)) {
                        if (unifiedChannel.ensureDistributorSelected()) {
                            pushSettingRepo.updateChannelType(PushChannelType.UNIFIED)
                            unifiedChannel
                        } else {
                            return Result.failure(IllegalStateException("UnifiedPush distributor is not selected"))
                        }
                    } else {
                        return Result.failure(IllegalStateException("No available push channel"))
                    }
                }
            }
        }
        return Result.success(channel)
    }

    /**
     * @return null is not enabled, otherwise return the push settings.
     */
    suspend fun getPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings?> {
        val pushSettings = pushSettingRepo.getPushSetting(account.uri.toString())
        if (pushSettings != null) {
            return Result.success(pushSettings)
        }
        val instanceInfoResult = platformRepo.getInstanceEntity(account.baseUrl)
        if (instanceInfoResult.isFailure) {
            return Result.failure(instanceInfoResult.exceptionOrThrow())
        }
        val instanceInfo = instanceInfoResult.getOrThrow()
        return clientManager.getClient(account.locator)
            .pushRepo
            .getSubscription()
            .recoverCatching { t ->
                if (t is ActivityPubHttpException.NotFoundException) null else throw t
            }
            .map {
                if (it == null) {
                    null
                } else {
                    PushSettings.build(
                        account = account,
                        instance = instanceInfo,
                        subscription = it
                    )
                }
            }
    }

    suspend fun buildPushSettings(account: ActivityPubLoggedAccount): Result<PushSettings> {
        val instanceInfoResult = platformRepo.getInstanceEntity(account.baseUrl)
        if (instanceInfoResult.isFailure) {
            return Result.failure(instanceInfoResult.exceptionOrThrow())
        }
        val instanceInfo = instanceInfoResult.getOrThrow()
        return clientManager.getClient(account.locator)
            .pushRepo
            .getSubscription()
            .recoverCatching { t -> if (t is ActivityPubHttpException.NotFoundException) null else throw t }
            .map {
                PushSettings.build(
                    account = account,
                    instance = instanceInfo,
                    subscription = it
                )
            }
    }

    private fun getChannel(type: PushChannelType): PushChannel? {
        return when (type) {
            PushChannelType.UNIFIED -> getUnifiedChannel()
            PushChannelType.FCM -> getFcmChannel()
        }.takeIf { it?.isAvailable(appContext) == true }
    }

    private fun getUnifiedChannel(): UnifiedPushChannel {
        return UnifiedPushChannel()
    }

    private fun getFcmChannel(): PushChannel? {
        return KRouter.getServices<PushChannel>().firstOrNull { it.type == PushChannelType.FCM }
    }
}
