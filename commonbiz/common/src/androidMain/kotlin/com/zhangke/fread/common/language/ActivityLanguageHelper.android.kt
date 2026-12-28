package com.zhangke.fread.common.language

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.mutableStateOf
import androidx.core.os.LocaleListCompat
import com.zhangke.framework.architect.coroutines.ApplicationScope
import com.zhangke.framework.utils.Log
import com.zhangke.fread.common.config.LocalConfigManager
import com.zhangke.fread.localization.LanguageCode
import com.zhangke.fread.localization.fromLocale
import com.zhangke.fread.localization.languageTag
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

actual class ActivityLanguageHelper(
    private val localConfigManager: LocalConfigManager,
) {
    private val languageState = mutableStateOf<LanguageSettingItem>(
        LanguageSettingItem.FollowSystem
    )

    actual val currentLanguage: LanguageSettingItem
        get() = languageState.value

    private val migration = ApplicationScope.launch(
        start = CoroutineStart.LAZY,
    ) {
        try {
            migrateLegacyLanguage()
        } catch (e: Throwable) {
            Log.d("ActivityLanguageHelper") { "Failed to migrate legacy language(${e.message}): ${e.stackTraceToString()}" }
        }
    }

    fun initialize() {
        refreshLanguage()
        migration.start()
    }

    actual fun setLanguage(item: LanguageSettingItem) {
        val locales = when (item) {
            is LanguageSettingItem.FollowSystem ->
                LocaleListCompat.getEmptyLocaleList()

            is LanguageSettingItem.Language ->
                LocaleListCompat.forLanguageTags(item.code.languageTag)
        }

        if (AppCompatDelegate.getApplicationLocales() != locales) {
            AppCompatDelegate.setApplicationLocales(locales)
        }
        refreshLanguage()
    }

    fun refreshLanguage() {
        languageState.value = readCurrentLanguage()
    }

    private fun readCurrentLanguage(): LanguageSettingItem {
        val locale = AppCompatDelegate.getApplicationLocales()[0]
            ?: return LanguageSettingItem.FollowSystem

        return LanguageCode.fromLocale(locale)
            ?.let { LanguageSettingItem.Language(it) }
            ?: LanguageSettingItem.FollowSystem
    }

    private suspend fun migrateLegacyLanguage() {
        val languageId = localConfigManager.getString(LOCAL_KEY_LANGUAGE)
            ?: return

        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            val language = LanguageSettingItem.fromLocalId(languageId)
            if (language is LanguageSettingItem.Language) {
                setLanguage(language)
            }
        }

        localConfigManager.removeKey(LOCAL_KEY_LANGUAGE)
    }
}
