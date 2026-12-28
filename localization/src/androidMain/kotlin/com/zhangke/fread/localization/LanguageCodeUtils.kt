package com.zhangke.fread.localization

import java.util.Locale

val LanguageCode.languageTag: String
    get() = when (this) {
        LanguageCode.ZH_CN,
        LanguageCode.ZH_HK,
        LanguageCode.ZH_TW -> code

        else -> code.substringBefore('-')
    }

fun LanguageCode.Companion.fromLocale(locale: Locale): LanguageCode? {
    val tag = when (locale.language) {
        "zh" -> when {
            locale.country == "HK" -> "zh-HK"
            locale.country == "TW" -> "zh-TW"
            locale.country == "CN" -> "zh-CN"
            locale.script == "Hant" -> "zh-TW"
            else -> "zh-CN"
        }
        else -> locale.language
    }
    return LanguageCode.entries.firstOrNull { it.languageTag == tag }
}
