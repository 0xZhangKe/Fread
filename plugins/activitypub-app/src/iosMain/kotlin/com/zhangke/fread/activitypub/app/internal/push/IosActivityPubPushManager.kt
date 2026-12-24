package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.status.uri.FormalUri

class IosActivityPubPushManager : ActivityPubPushManager {

    override suspend fun restorePushSubscription() {

    }

    override suspend fun onAccountLogout(
        accountUri: FormalUri,
        account: ActivityPubLoggedAccount?
    ) {

    }
}
