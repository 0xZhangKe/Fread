package com.zhangke.fread.activitypub.app.internal.model

import com.zhangke.activitypub.entities.ActivityPubInstanceEntity
import com.zhangke.activitypub.entities.WebPushSubscriptionEntity
import kotlinx.serialization.Serializable

@Serializable
data class PushSettings(
    val mention: Boolean,
    val favourite: Boolean,
    val reblog: Boolean,
    val follow: Boolean,
    val followRequest: Boolean,
    val poll: Boolean,
    val status: Boolean,
    val updateAvailable: Boolean,
    val update: Boolean,
    val policyAvailable: Boolean,
    val policy: Policy,
    val quoteAvailable: Boolean,
    val quote: Boolean,
    val quotedUpdateAvailable: Boolean,
    val quotedUpdate: Boolean,
    val adminAvailable: Boolean,
    val adminSignUp: Boolean,
    val adminReport: Boolean,
) {

    @Serializable
    enum class Policy {
        All,
        Followed,
        Follower,
        None,
    }

    companion object {

        fun build(
            account: ActivityPubLoggedAccount,
            instance: ActivityPubInstanceEntity,
            subscription: WebPushSubscriptionEntity,
        ): PushSettings {
            val version = Regex("""^[vV]?(\d+)\.(\d+)""").find(instance.version.trim())?.groupValues
            val major = version?.get(1)?.toIntOrNull() ?: 0
            val minor = version?.get(2)?.toIntOrNull() ?: 0
            val supportsQuotes = instance.supportsQuotePost

            val permissions = account.role?.permissions?.toULongOrNull() ?: 0uL
            val administrator = 1uL
            val manageReports = 1uL shl 4
            val manageUsers = 1uL shl 10
            val adminPermissions = administrator or manageReports or manageUsers

            val alerts = subscription.alerts
            val policy = Policy.entries.firstOrNull {
                it.name.equals(subscription.policy, ignoreCase = true)
            } ?: Policy.All

            return PushSettings(
                mention = alerts.mention,
                favourite = alerts.favourite,
                reblog = alerts.reblog,
                follow = alerts.follow,
                followRequest = alerts.followRequest,
                poll = alerts.poll,
                status = alerts.status,
                updateAvailable = major >= 4,
                update = alerts.update,
                policyAvailable = major >= 4 || (major == 3 && minor >= 4),
                policy = policy,
                quoteAvailable = supportsQuotes,
                quote = alerts.quote,
                quotedUpdateAvailable = supportsQuotes,
                quotedUpdate = alerts.quotedUpdate,
                adminAvailable = major >= 4 && (permissions and adminPermissions) != 0uL,
                adminSignUp = alerts.adminSignUp,
                adminReport = alerts.adminReport,
            )
        }
    }
}
