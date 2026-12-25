package com.zhangke.fread.activitypub.app.internal.ext

import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount

val ActivityPubLoggedAccount.pushInstance: String
    get() = uri.toString()
