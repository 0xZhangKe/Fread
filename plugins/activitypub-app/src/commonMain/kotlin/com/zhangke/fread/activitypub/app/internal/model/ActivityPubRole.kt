package com.zhangke.fread.activitypub.app.internal.model

import com.zhangke.activitypub.entities.ActivityPubRoleEntity
import kotlinx.serialization.Serializable

@Serializable
data class ActivityPubRole(
    val id: String,
    val name: String,
    val color: String,
    val permissions: String,
    val highlighted: Boolean,
    val collectionLimit: Int?,
) {

    companion object {

        fun fromRole(role: ActivityPubRoleEntity): ActivityPubRole {
            return ActivityPubRole(
                id = role.id,
                name = role.name,
                color = role.color,
                permissions = role.permissions,
                highlighted = role.highlighted,
                collectionLimit = role.collectionLimit,
            )
        }
    }
}
