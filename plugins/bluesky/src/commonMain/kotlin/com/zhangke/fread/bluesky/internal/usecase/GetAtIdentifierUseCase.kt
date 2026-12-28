package com.zhangke.fread.bluesky.internal.usecase

import sh.christian.ozone.api.AtIdentifier
import sh.christian.ozone.api.Did
import sh.christian.ozone.api.Handle

class GetAtIdentifierUseCase {

    private val profileUrl = Regex(
        """(?:https?://)?bsky\.app/profile/([^/?#\s]+)/?(?:[?#]\S*)?""",
        RegexOption.IGNORE_CASE,
    )

    operator fun invoke(text: String): AtIdentifier? {
        val query = text.trim()
        val actor = profileUrl.matchEntire(query)?.groupValues?.get(1) ?: query
        if (Did.Regex.matches(actor)) return Did(actor)

        val handle = actor.removePrefix("@")
        if (handle.length > 253 || !Handle.Regex.matches(handle)) return null
        return Handle(handle.lowercase())
    }
}
