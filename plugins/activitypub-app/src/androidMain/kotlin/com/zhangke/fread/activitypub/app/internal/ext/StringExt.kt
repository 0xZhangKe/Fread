package com.zhangke.fread.activitypub.app.internal.ext

import kotlin.io.encoding.Base64

val String.encodedPushAccountId: String
    get() = Base64.UrlSafe.encode(this.encodeToByteArray())
