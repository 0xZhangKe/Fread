package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.fread.activitypub.app.internal.db.push.PushEndpointDao
import com.zhangke.fread.activitypub.app.internal.db.push.PushEndpointEntity
import com.zhangke.fread.activitypub.app.internal.db.push.PushSettingDao
import com.zhangke.fread.activitypub.app.internal.db.push.PushSettingDatabases
import com.zhangke.fread.activitypub.app.internal.db.push.PushSettingEntity
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.common.config.LocalConfigManager
import com.zhangke.fread.common.push.PushChannelType

class PushSettingRepo(
    pushSettingDatabases: PushSettingDatabases,
    private val configManager: LocalConfigManager,
) {

    companion object {
        private const val KEY_SELECTED_PUSH_CHANNEL = "selected_push_channel"
    }

    private val settingDao: PushSettingDao = pushSettingDatabases.getSettingDao()

    private val pushEndpointDao: PushEndpointDao = pushSettingDatabases.getEndpointDao()

    suspend fun getSelectedChannelType(): PushChannelType? {
        val selectedChannel = configManager.getString(KEY_SELECTED_PUSH_CHANNEL)
        return PushChannelType.entries.find { it.name == selectedChannel }
    }

    suspend fun updateChannelType(selectedChannel: PushChannelType?) {
        if (selectedChannel == null) {
            configManager.removeKey(KEY_SELECTED_PUSH_CHANNEL)
            return
        }
        configManager.putString(KEY_SELECTED_PUSH_CHANNEL, selectedChannel.name)
    }

    suspend fun getPushSetting(accountUri: String): PushSettings? {
        return settingDao.queryPushConfigByUri(accountUri)?.pushSettings
    }

    suspend fun updatePushSetting(accountUri: String, pushSettings: PushSettings?) {
        if (pushSettings == null) {
            settingDao.deleteByUserUri(accountUri)
            return
        }
        settingDao.insert(PushSettingEntity(userUri = accountUri, pushSettings = pushSettings))
    }

    suspend fun deletePushSetting(accountUri: String) {
        settingDao.deleteByUserUri(accountUri)
    }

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
