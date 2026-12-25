package com.zhangke.framework.version

data class VersionDescriptor(
    val versionName: String,
    val major: Int,
    val minor: Int,
) {

    fun isAtLeast(major: Int, minor: Int): Boolean {
        return this.major > major || (this.major == major && this.minor >= minor)
    }
}
