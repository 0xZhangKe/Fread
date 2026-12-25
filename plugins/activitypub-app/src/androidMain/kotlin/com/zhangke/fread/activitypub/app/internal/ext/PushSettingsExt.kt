package com.zhangke.fread.activitypub.app.internal.ext

import com.zhangke.activitypub.entities.SubscribePushRequestEntity
import com.zhangke.activitypub.entities.SubscriptionAlertsEntity
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.PushEndpoint

fun PushSettings.toEntity(endpoint: PushEndpoint): SubscribePushRequestEntity {
    return SubscribePushRequestEntity(
        subscription = endpoint.toSubscriptionEntity(),
        data = this.toSubscribeDataEntity(),
    )
}

fun PushEndpoint.toSubscriptionEntity(): SubscribePushRequestEntity.Subscription {
    return SubscribePushRequestEntity.Subscription(
        endpoint = this.url,
        standard = channelType == PushChannelType.UNIFIED,
        keys = SubscribePushRequestEntity.Subscription.Keys(
            p256dh = this.p256dh,
            auth = this.auth,
        ),
    )
}

fun PushSettings.toSubscribeDataEntity(): SubscribePushRequestEntity.Data {
    return SubscribePushRequestEntity.Data(
        policy = this.policy.toApiName(),
        alerts = this.toSubscriptionAlertsEntity(),
    )
}

fun PushSettings.toSubscriptionAlertsEntity(): SubscriptionAlertsEntity {
    return SubscriptionAlertsEntity(
        mention = mention,
        status = status,
        reblog = reblog,
        follow = follow,
        followRequest = followRequest,
        favourite = favourite,
        poll = poll,
        update = updateAvailable && update,
        quote = quoteAvailable && quote,
        quotedUpdate = quotedUpdateAvailable && quotedUpdate,
        adminSignUp = adminAvailable && adminSignUp,
        adminReport = adminAvailable && adminReport,
    )
}
