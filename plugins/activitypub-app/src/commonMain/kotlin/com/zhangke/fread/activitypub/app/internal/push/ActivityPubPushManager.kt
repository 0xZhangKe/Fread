package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.status.push.IPushManager
import com.zhangke.fread.status.uri.FormalUri

interface ActivityPubPushManager : IPushManager {

    suspend fun onAccountLogout(accountUri: FormalUri, account: ActivityPubLoggedAccount?)
}

