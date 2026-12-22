package com.zhangke.fread.activitypub.app.internal.db.push

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

private const val TABLE_NAME = "account_push_preferences"

@Entity(tableName = TABLE_NAME)
data class AccountPushPreferenceEntity(
    @PrimaryKey val accountUri: String,
    val enabled: Boolean,
)

@Dao
interface AccountPushPreferenceDao {

    @Query("SELECT enabled FROM $TABLE_NAME WHERE accountUri = :accountUri")
    suspend fun getEnabled(accountUri: String): Boolean?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AccountPushPreferenceEntity)

    @Query("DELETE FROM $TABLE_NAME WHERE accountUri = :accountUri")
    suspend fun deleteByAccountUri(accountUri: String)
}
