package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.framework.network.FormalBaseUrl
import com.zhangke.fread.activitypub.app.internal.auth.LoggedAccountProvider
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.push.ActivityPubPushManager
import com.zhangke.fread.activitypub.app.internal.repo.account.ActivityPubLoggedAccountRepo
import com.zhangke.fread.status.model.PlatformLocator
import com.zhangke.fread.status.uri.FormalUri

class ActivityPubAccountLogoutUseCase(
    private val accountRepo: ActivityPubLoggedAccountRepo,
    private val loggedAccountProvider: LoggedAccountProvider,
    private val activityPubPushManager: ActivityPubPushManager,
) {

    suspend operator fun invoke(account: ActivityPubLoggedAccount) {
        invoke(
            baseUrl = account.platform.baseUrl,
            accountUri = account.uri,
            userId = account.userId,
            account = account,
        )
    }

    suspend operator fun invoke(
        baseUrl: FormalBaseUrl,
        accountUri: FormalUri,
        userId: String,
        account: ActivityPubLoggedAccount? = null,
    ) {
        val role = PlatformLocator(baseUrl = baseUrl, accountUri = accountUri)
        activityPubPushManager.onAccountLogout(accountUri, account)
        accountRepo.deleteByUri(accountUri)
        loggedAccountProvider.removeAccount(accountUri)
    }
}
