package com.zhangke.fread.status.push

class PushManager(
    private val pushManagerList: List<IPushManager>,
) {

    suspend fun restorePushSubscription() {
        for (manager in pushManagerList) {
            manager.restorePushSubscription()
        }
    }
}

interface IPushManager {

    suspend fun restorePushSubscription()
}
