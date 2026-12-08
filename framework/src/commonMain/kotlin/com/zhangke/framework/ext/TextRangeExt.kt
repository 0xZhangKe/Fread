package com.zhangke.framework.ext

import androidx.compose.ui.text.TextRange

fun TextRange.toIntRang(): IntRange{
    return this.start until this.end
}
