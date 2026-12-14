package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.fread.activitypub.app.internal.db.push.PushEndpointDao
import com.zhangke.fread.activitypub.app.internal.db.push.PushEndpointEntity
import com.zhangke.fread.activitypub.app.internal.db.push.PushSettingDao
import com.zhangke.fread.activitypub.app.internal.db.push.PushSettingDatabases
import com.zhangke.fread.common.config.LocalConfigManager
import com.zhangke.fread.common.push.PushChannelType

class PushSettingRepo(
    pushSettingDatabases: PushSettingDatabases,
    private val configManager: LocalConfigManager,
) {

    companion object {

        private const val KEY_SELECTED_PUSH_CHANNEL = "selected_push_channel"
        private const val KEY_SAVED_ENDPOINT = "saved_endpoint"

    }

    suspend fun getSelectedChannelType(): PushChannelType? {
        val selectedChannel = configManager.getString(KEY_SELECTED_PUSH_CHANNEL)
        return PushChannelType.entries.find { it.name == selectedChannel }
    }

    suspend fun updateChannelType(selectedChannel: PushChannelType) {
        configManager.putString(KEY_SELECTED_PUSH_CHANNEL, selectedChannel.name)
    }

    suspend fun getSavedEndpoint(): String? {
        return configManager.getString(KEY_SAVED_ENDPOINT)
    }

    suspend fun saveEndpoint(endpoint: String) {
        configManager.putString(KEY_SAVED_ENDPOINT, endpoint)
    }

    private val settingDao: PushSettingDao = pushSettingDatabases.getSettingDao()

    private val pushEndpointDao: PushEndpointDao = pushSettingDatabases.getEndpointDao()

    suspend fun getEndpoint(accountId: String): String? {
        return pushEndpointDao.queryPushConfigById(accountId)?.endpoint
    }

    suspend fun updateEndpoint(accountId: String, endpoint: String) {
        pushEndpointDao.insert(PushEndpointEntity(userId = accountId, endpoint = endpoint))
    }

    suspend fun deleteEndpoint(accountId: String) {
        pushEndpointDao.deleteByUserId(accountId)
    }
}
