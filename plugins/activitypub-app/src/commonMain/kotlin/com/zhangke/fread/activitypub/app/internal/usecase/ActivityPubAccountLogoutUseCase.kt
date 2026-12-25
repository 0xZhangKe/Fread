package com.zhangke.fread.activitypub.app.internal.usecase

import com.zhangke.fread.activitypub.app.internal.auth.LoggedAccountProvider
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.push.ActivityPubPushManager
import com.zhangke.fread.activitypub.app.internal.repo.account.ActivityPubLoggedAccountRepo

class ActivityPubAccountLogoutUseCase(
    private val accountRepo: ActivityPubLoggedAccountRepo,
    private val loggedAccountProvider: LoggedAccountProvider,
    private val activityPubPushManager: ActivityPubPushManager,
) {

    suspend operator fun invoke(account: ActivityPubLoggedAccount) {
        activityPubPushManager.onAccountLogout(account.uri, account)
        accountRepo.deleteByUri(account.uri)
        loggedAccountProvider.removeAccount(account.uri)
    }
}
