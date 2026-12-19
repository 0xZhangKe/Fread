package com.zhangke.fread.activitypub.app.internal.db.push

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

private const val TABLE_NAME = "endpoints"

@Entity(tableName = TABLE_NAME)
data class PushEndpointEntity(
    @PrimaryKey val userId: String,
    val endpoint: String,
)

@Dao
interface PushEndpointDao {

    @Query("SELECT * FROM $TABLE_NAME")
    suspend fun queryAllConfigs(): List<PushEndpointEntity>

    @Query("SELECT * FROM $TABLE_NAME WHERE userId = :userId")
    suspend fun queryPushConfigById(userId: String): PushEndpointEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PushEndpointEntity)

    @Query("DELETE FROM $TABLE_NAME WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String)
}
