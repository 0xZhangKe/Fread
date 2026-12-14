package com.zhangke.fread.activitypub.app.internal.model

data class PushConfig(
    val mention: Boolean,
    val status: Boolean,
    val reblog: Boolean,
    val follow: Boolean,
    val followRequest: Boolean,
    val favourite: Boolean,
    val poll: Boolean,
    val update: Boolean,
    val policy: String,
    val quote: Boolean,
    val quotedUpdate: Boolean,
    val adminSignUp: Boolean,
    val adminReport: Boolean,
)
