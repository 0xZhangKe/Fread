package com.zhangke.fread.common.language

import com.zhangke.framework.ext.removeRanges
import com.zhangke.framework.ext.toIntRang
import com.zhangke.fread.common.utils.LinkTextUtils
import com.zhangke.fread.common.utils.MentionTextUtil
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class DetectPostLanguageUseCase(
    private val languageDetector: LanguageDetector,
) {

    /**
     * Mirrors bsky-social-app's `SuggestedLanguage` heuristic: only attempt
     * detection once the user has typed enough text. The [LanguageDetector]
     * filters out predictions below its confidence threshold.
     */
    suspend operator fun invoke(
        text: String,
        selectedLanguages: Collection<String>,
        dismissedLanguages: Collection<String>,
    ): String? {
        if (text.isBlank() || text.none { it.isLetter() }) return null
        delay(DETECT_DEBOUNCE_MS.milliseconds)
        var normalizedText = text.trim()
        LinkTextUtils.findLinks(normalizedText)
            .map { it.toIntRang() }
            .let { normalizedText = normalizedText.removeRanges(it) }
        MentionTextUtil.findMentionList(normalizedText)
            .map { it.toIntRang() }
            .let { normalizedText = normalizedText.removeRanges(it) }
        normalizedText = normalizedText.trim()
        if (normalizedText.length < MIN_DETECT_LENGTH) return null
        val detected =
            languageDetector.detect(normalizedText)?.normalizeLanguageTag() ?: return null
        val normalizedSelectedLanguages =
            selectedLanguages.map { it.normalizeLanguageTag() }.toSet()
        val normalizedDismissedLanguages =
            dismissedLanguages.map { it.normalizeLanguageTag() }.toSet()
        return detected
            .takeIf { it !in normalizedSelectedLanguages }
            ?.takeIf { it !in normalizedDismissedLanguages }
    }

    private fun String.normalizeLanguageTag(): String {
        return lowercase().substringBefore('-')
    }

    private companion object {
        const val MIN_DETECT_LENGTH = 20
        const val DETECT_DEBOUNCE_MS = 350L
    }
}
