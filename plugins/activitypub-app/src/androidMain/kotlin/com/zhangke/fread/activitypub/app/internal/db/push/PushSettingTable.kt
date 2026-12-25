package com.zhangke.fread.activitypub.app.internal.db.push

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.zhangke.fread.activitypub.app.internal.model.PushSettings

private const val TABLE_NAME = "push_settings"

/**
 * 本地存储的设置仅用于用户设置完成后但订阅接口尚未调用成功的情况的缓存。
 * 这是因为 Unified Push 接口的 endpoint 是异步获取的，获取成功后才会调用 Mastodon 的订阅接口。
 * 当 mastodon 订阅接口调用成功后应当清楚地存储的设置写入数据库。
 */
@Entity(tableName = TABLE_NAME)
data class PushSettingEntity(
    @PrimaryKey val userUri: String,
    val pushSettings: PushSettings,
)

@Dao
interface PushSettingDao {

    @Query("SELECT * FROM $TABLE_NAME")
    suspend fun queryAllConfigs(): List<PushSettingEntity>

    @Query("SELECT * FROM $TABLE_NAME WHERE userUri = :userUri")
    suspend fun queryPushConfigByUri(userUri: String): PushSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PushSettingEntity)

    @Query("DELETE FROM $TABLE_NAME WHERE userUri = :userUri")
    suspend fun deleteByUserUri(userUri: String)
}
