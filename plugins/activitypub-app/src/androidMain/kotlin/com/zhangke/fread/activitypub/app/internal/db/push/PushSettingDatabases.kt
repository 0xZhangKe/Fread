package com.zhangke.fread.activitypub.app.internal.db.push

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

private const val DB_VERSION = 1

@Database(
    entities = [
        PushSettingEntity::class,
        PushEndpointEntity::class,
        AccountPushPreferenceEntity::class,
    ],
    version = DB_VERSION,
    exportSchema = false,
)
@TypeConverters(PushSettingsConverter::class)
abstract class PushSettingDatabases : RoomDatabase() {

    abstract fun getSettingDao(): PushSettingDao

    abstract fun getEndpointDao(): PushEndpointDao

    abstract fun getAccountPushPreferenceDao(): AccountPushPreferenceDao

    companion object {

        const val DB_NAME = "MastodonPushConfig.db"
    }
}
