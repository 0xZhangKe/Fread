package com.zhangke.fread.activitypub.app.internal.push

import com.zhangke.fread.activitypub.app.internal.db.push.AccountPushPreferenceDao
import com.zhangke.fread.activitypub.app.internal.db.push.AccountPushPreferenceEntity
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
        private const val KEY_PUSH_ENABLED = "push_enabled"
        private const val KEY_SELECTED_PUSH_CHANNEL = "selected_push_channel"
    }

    private val settingDao: PushSettingDao = pushSettingDatabases.getSettingDao()

    private val pushEndpointDao: PushEndpointDao = pushSettingDatabases.getEndpointDao()

    private val accountPushPreferenceDao: AccountPushPreferenceDao =
        pushSettingDatabases.getAccountPushPreferenceDao()

    suspend fun isPushEnabled(): Boolean {
        return configManager.getBoolean(KEY_PUSH_ENABLED) != false
    }

    suspend fun updatePushEnabled(enabled: Boolean) {
        configManager.putBoolean(KEY_PUSH_ENABLED, enabled)
    }

    suspend fun updateChannelSetting(enabled: Boolean, channelType: PushChannelType? = null) {
        updatePushEnabled(enabled)
        if (enabled && channelType != null) {
            updateChannelType(channelType)
        }
    }

    suspend fun getSelectedChannelType(): PushChannelType? {
        if (!isPushEnabled()) return null
        return getLastSelectedChannelType()
    }

    suspend fun getLastSelectedChannelType(): PushChannelType? {
        val selectedChannel = configManager.getString(KEY_SELECTED_PUSH_CHANNEL)
        return PushChannelType.entries.find { it.name == selectedChannel }
    }

    suspend fun updateChannelType(selectedChannel: PushChannelType) {
        configManager.putString(KEY_SELECTED_PUSH_CHANNEL, selectedChannel.name)
    }

    suspend fun isAccountPushEnabled(accountUri: String): Boolean {
        return accountPushPreferenceDao.getEnabled(accountUri) ?: true
    }

    suspend fun updateAccountPushEnabled(accountUri: String, enabled: Boolean) {
        accountPushPreferenceDao.insert(
            AccountPushPreferenceEntity(accountUri = accountUri, enabled = enabled)
        )
    }

    suspend fun deleteAccountPushPreference(accountUri: String) {
        accountPushPreferenceDao.deleteByAccountUri(accountUri)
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

    suspend fun getEndpoint(accountUri: String): PushEndpointEntity? {
        return pushEndpointDao.queryEndpointByAccountUri(accountUri)
    }

    suspend fun updateEndpoint(
        accountUri: String,
        endpoint: String,
        channelType: PushChannelType,
    ) {
        pushEndpointDao.insert(
            PushEndpointEntity(
                accountUri = accountUri,
                endpoint = endpoint,
                channelType = channelType.name,
            )
        )
    }

    suspend fun deleteEndpoint(accountUri: String) {
        pushEndpointDao.deleteByAccountUri(accountUri)
    }

    suspend fun deleteByAccountUriAndChannel(accountUri: String, channelType: PushChannelType) {
        pushEndpointDao.deleteByAccountUriAndChannel(accountUri, channelType.name)
    }
}
