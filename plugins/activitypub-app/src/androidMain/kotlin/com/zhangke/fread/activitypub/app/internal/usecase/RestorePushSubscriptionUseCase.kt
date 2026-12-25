package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.activitypub.exception.ActivityPubHttpException
import com.zhangke.fread.activitypub.app.internal.auth.ActivityPubClientManager
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.activitypub.app.internal.repo.account.ActivityPubLoggedAccountRepo
import com.zhangke.fread.common.push.PushChannelType

class RestorePushSubscriptionUseCase(
    private val pushSettingRepo: PushSettingRepo,
    private val accountRepo: ActivityPubLoggedAccountRepo,
    private val clientManager: ActivityPubClientManager,
    private val syncPushSubscription: SyncPushSubscriptionUseCase,
    private val buildAccountPushSettings: BuildAccountPushSettingsUseCase,
    private val getOrSelectDefaultChannel: GetOrSelectDefaultChannelUseCase,
    private val cleanLegacyPushRelay: CleanLegacyPushRelayUseCase,
) {

    suspend operator fun invoke() {
        cleanLegacyPushRelay()
        if (!pushSettingRepo.isPushEnabled()) return
        val channel = getOrSelectDefaultChannel().getOrNull() ?: return
        channel.onAppStart()
        val accountToSettings = accountRepo.queryAll()
            .filter { checkAccountNeedRestore(it, channel.type) }
            .mapNotNull { account ->
                val settings = pushSettingRepo.getPushSetting(account.uri.toString())
                    ?: buildAccountPushSettings(account).getOrNull()
                    ?: return@mapNotNull null
                account to settings
            }
        accountToSettings.forEach { (account, settings) ->
            syncPushSubscription(
                account = account,
                channel = channel.type,
                settings = settings,
            )
        }
    }

    private suspend fun checkAccountNeedRestore(
        account: ActivityPubLoggedAccount,
        channel: PushChannelType
    ): Boolean {
        val accountUri = account.uri.toString()
        if (!pushSettingRepo.isAccountPushEnabled(accountUri)) return false
        if (pushSettingRepo.getPushSetting(accountUri) != null) {
            return true
        }
        val savedEndpoint = pushSettingRepo.getEndpoint(accountUri)
        if (savedEndpoint != null && savedEndpoint.channelType == channel.name) {
            val serverEndpoint = getServerSubscribeEndpoint(account).getOrElse { return false }
            if (serverEndpoint != null && savedEndpoint.endpoint == serverEndpoint) {
                return false
            }
        }
        return true
    }

    private suspend fun getServerSubscribeEndpoint(account: ActivityPubLoggedAccount): Result<String?> {
        val client = clientManager.getClient(account.locator)
        return client.pushRepo.getSubscription()
            .map { it.endpoint }
            .recoverCatching {
                if (it is ActivityPubHttpException.NotFoundException) {
                    null
                } else {
                    throw it
                }
            }
    }
}
