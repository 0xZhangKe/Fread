package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.status.uri.FormalUri

class AndroidActivityPubPushManager(
    private val androidPushManager: AndroidPushManager,
) : ActivityPubPushManager {

    override suspend fun restorePushSubscription() {
        androidPushManager.restorePushSubscription()
    }

    override suspend fun onAccountLogout(
        accountUri: FormalUri,
        account: ActivityPubLoggedAccount?
    ) {
        androidPushManager.onAccountLogout(accountUri, account)
    }
}
