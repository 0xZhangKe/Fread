package com.zhangke.fread.activitypub.app.internal.db.push

import androidx.room.TypeConverter
import com.zhangke.framework.architect.json.globalJson
import com.zhangke.fread.activitypub.app.internal.model.PushSettings

class PushSettingsConverter {

    @TypeConverter
    fun toBlogAuthorString(blogAuthor: PushSettings): String {
        return globalJson.encodeToString(blogAuthor)
    }

    @TypeConverter
    fun toBlogAuthor(jsonString: String): PushSettings {
        return globalJson.decodeFromString(jsonString)
    }
}
