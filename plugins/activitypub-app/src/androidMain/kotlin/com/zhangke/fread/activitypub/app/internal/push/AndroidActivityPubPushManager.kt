package com.zhangke.fread.activitypub.app.internal.push

class AndroidActivityPubPushManager(
    private val androidPushManager: AndroidPushManager,
) : ActivityPubPushManager {

    override suspend fun restorePushSubscription() {
        androidPushManager.restorePushSubscription()
    }
}
