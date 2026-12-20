package com.zhangke.fread.activitypub.app.internal.ext

import com.zhangke.activitypub.entities.ActivityPubInstanceEntity
import com.zhangke.framework.version.VersionDescriptor

fun ActivityPubInstanceEntity.versionDescriptor(): VersionDescriptor {
    val version = Regex("""^[vV]?(\d+)\.(\d+)""").find(this.version.trim())
        ?.groupValues
    val major = version?.get(1)?.toIntOrNull() ?: 0
    val minor = version?.get(2)?.toIntOrNull() ?: 0
    return VersionDescriptor(
        versionName = this.version,
        major = major,
        minor = minor
    )
}

val ActivityPubInstanceEntity.isSupportUnifiedPush: Boolean
    get() = this.versionDescriptor().isAtLeast(4, 4)
