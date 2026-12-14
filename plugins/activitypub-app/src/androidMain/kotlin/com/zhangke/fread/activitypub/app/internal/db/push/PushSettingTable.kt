package com.zhangke.fread.activitypub.app.internal.db.push

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

private const val TABLE_NAME = "push_settings"

@Entity(tableName = TABLE_NAME)
data class PushSettingEntity(
    @PrimaryKey val userId: String,
    val mention: Boolean,
    val favourite: Boolean,
    val reblog: Boolean,
    val follow: Boolean,
    val followRequest: Boolean,
    val poll: Boolean,
    val update: Boolean,
    val status: Boolean,
)

@Dao
interface PushSettingDao {

    @Query("SELECT * FROM $TABLE_NAME")
    suspend fun queryAllConfigs(): List<PushSettingEntity>

    @Query("SELECT * FROM $TABLE_NAME WHERE userId = :userId")
    suspend fun queryPushConfigById(userId: String): PushSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PushSettingEntity)

    @Query("DELETE FROM $TABLE_NAME WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String)
}
