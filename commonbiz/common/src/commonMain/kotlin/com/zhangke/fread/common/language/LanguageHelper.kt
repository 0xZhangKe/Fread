package com.zhangke.fread.common.language

import androidx.compose.runtime.staticCompositionLocalOf

internal const val LOCAL_KEY_LANGUAGE = "app_language_code"

expect class ActivityLanguageHelper {

    val currentLanguage: LanguageSettingItem

    fun setLanguage(item: LanguageSettingItem)
}

val LocalActivityLanguageHelper =
    staticCompositionLocalOf<ActivityLanguageHelper> { error("No ActivityLanguageHelper provided") }
