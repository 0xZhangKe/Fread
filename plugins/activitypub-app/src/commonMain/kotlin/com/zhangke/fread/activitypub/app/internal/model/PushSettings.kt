package com.zhangke.fread.activitypub.app.internal.model

import androidx.compose.runtime.Composable
import com.zhangke.activitypub.entities.ActivityPubInstanceEntity
import com.zhangke.activitypub.entities.WebPushSubscriptionEntity
import com.zhangke.fread.activitypub.app.internal.ext.versionDescriptor
import com.zhangke.fread.localization.LocalizedString
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource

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

    val mentionLabelName: String
        @Composable get() = stringResource(LocalizedString.notificationsTabMention)

    val favouriteLabelName: String
        @Composable get() = stringResource(LocalizedString.statusUiLikes)

    val reblogLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_type_reblog)

    val followLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_type_follow)

    val followRequestLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_type_follow_request)

    val pollLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_type_poll)

    val statusLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_type_status)

    val updateLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_policy_update)

    val quoteLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_policy_quote)

    val quotedUpdateLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_policy_quoted_update)

    val adminSignUpLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_policy_admin_sign_up)

    val adminReportLabelName: String
        @Composable get() = stringResource(LocalizedString.setting_push_policy_admin_report)

    @Composable
    fun enabledTypesName(): List<String> {
        val names = mutableListOf<String>()
        if (mention) names.add(mentionLabelName)
        if (favourite) names.add(favouriteLabelName)
        if (reblog) names.add(reblogLabelName)
        if (follow) names.add(followLabelName)
        if (followRequest) names.add(followRequestLabelName)
        if (poll) names.add(pollLabelName)
        if (status) names.add(statusLabelName)
        if (updateAvailable && update) names.add(updateLabelName)
        if (quoteAvailable && quote) names.add(quoteLabelName)
        if (quotedUpdateAvailable && quotedUpdate) names.add(quotedUpdateLabelName)
        if (adminAvailable && adminSignUp) names.add(adminSignUpLabelName)
        if (adminAvailable && adminReport) names.add(adminReportLabelName)
        return names
    }

    @Composable
    fun disabledTypesName(): List<String> {
        val names = mutableListOf<String>()
        if (!mention) names.add(mentionLabelName)
        if (!favourite) names.add(favouriteLabelName)
        if (!reblog) names.add(reblogLabelName)
        if (!follow) names.add(followLabelName)
        if (!followRequest) names.add(followRequestLabelName)
        if (!poll) names.add(pollLabelName)
        if (!status) names.add(statusLabelName)
        if (updateAvailable && !update) names.add(updateLabelName)
        if (quoteAvailable && !quote) names.add(quoteLabelName)
        if (quotedUpdateAvailable && !quotedUpdate) names.add(quotedUpdateLabelName)
        if (adminAvailable && !adminSignUp) names.add(adminSignUpLabelName)
        if (adminAvailable && !adminReport) names.add(adminReportLabelName)
        return names
    }

    @Serializable
    enum class Policy {
        All,
        Followed,
        Follower,
        None;

        @Composable
        fun displayName(): String {
            return when (this) {
                All -> stringResource(LocalizedString.setting_push_policy_all)
                Followed -> stringResource(LocalizedString.sharedPublishInteractionDialogFollowing)
                Follower -> stringResource(LocalizedString.sharedPublishInteractionDialogFollower)
                None -> stringResource(LocalizedString.setting_push_policy_none)
            }
        }

        fun toApiName(): String {
            return when (this) {
                All -> "all"
                Followed -> "followed"
                Follower -> "follower"
                None -> "none"
            }
        }

        companion object {

            fun fromApiName(name: String): Policy {
                return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: All
            }
        }
    }

    companion object {

        fun build(
            account: ActivityPubLoggedAccount,
            instance: ActivityPubInstanceEntity,
            subscription: WebPushSubscriptionEntity?,
        ): PushSettings {
            val versionDescriptor = instance.versionDescriptor()
            val major = versionDescriptor.major
            val minor = versionDescriptor.minor
            val supportsQuotes = instance.supportsQuotePost

            val permissions = account.role?.permissions?.toULongOrNull() ?: 0uL
            val administrator = 1uL
            val manageReports = 1uL shl 4
            val manageUsers = 1uL shl 10
            val adminPermissions = administrator or manageReports or manageUsers

            val alerts = subscription?.alerts
            val policy = subscription?.policy?.let { Policy.fromApiName(it) } ?: Policy.All

            return PushSettings(
                mention = alerts?.mention ?: true,
                favourite = alerts?.favourite ?: true,
                reblog = alerts?.reblog ?: true,
                follow = alerts?.follow ?: true,
                followRequest = alerts?.followRequest ?: true,
                poll = alerts?.poll ?: true,
                status = alerts?.status ?: true,
                updateAvailable = major >= 4,
                update = alerts?.update ?: true,
                policyAvailable = major >= 4 || (major == 3 && minor >= 4),
                policy = policy,
                quoteAvailable = supportsQuotes,
                quote = alerts?.quote ?: true,
                quotedUpdateAvailable = supportsQuotes,
                quotedUpdate = alerts?.quotedUpdate ?: true,
                adminAvailable = major >= 4 && (permissions and adminPermissions) != 0uL,
                adminSignUp = alerts?.adminSignUp ?: true,
                adminReport = alerts?.adminReport ?: true,
            )
        }
    }
}
