package com.zhangke.fread.activitypub.app.internal.repo.account

import com.zhangke.fread.activitypub.app.internal.db.ActivityPubDatabases
import com.zhangke.fread.activitypub.app.internal.db.ActivityPubLoggedAccountDao
import com.zhangke.fread.activitypub.app.internal.db.ActivityPubLoggedAccountDatabase
import com.zhangke.fread.activitypub.app.internal.db.ActivityPubLoggedAccountEntity
import com.zhangke.fread.activitypub.app.internal.db.old.OldActivityPubLoggerAccountDao
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

class ActivityPubLoggedAccountRepo(
    private val oldDatabases: ActivityPubDatabases,
    private val accountDatabase: ActivityPubLoggedAccountDatabase,
) {

    private val _onNewAccountFlow = MutableSharedFlow<ActivityPubLoggedAccount>()
    val onNewAccountFlow: Flow<ActivityPubLoggedAccount> = _onNewAccountFlow

    private val oldAccountDao: OldActivityPubLoggerAccountDao
        get() = oldDatabases.getLoggedAccountDao()

    private val accountDao: ActivityPubLoggedAccountDao
        get() = accountDatabase.getDao()

    suspend fun initialize() {
        LoggedAccountMigrateUtil.migrate(
            oldDao = oldAccountDao,
            accountDao = accountDao,
        )
    }

    fun getAllAccountFlow(): Flow<List<ActivityPubLoggedAccount>> {
        return accountDao.queryAllFlow().map { list ->
            list.map { it.account }
        }
    }

    fun observeAccount(uri: String): Flow<ActivityPubLoggedAccount?> {
        return accountDao.observeAccount(uri)
            .map { it?.account }
    }

    suspend fun queryAll(): List<ActivityPubLoggedAccount> =
        accountDao.queryAll().map { it.account }

    suspend fun queryByUri(uri: String): ActivityPubLoggedAccount? =
        accountDao.queryByUri(uri)?.account

    suspend fun insert(
        account: ActivityPubLoggedAccount,
        addedTimestamp: Long,
    ) {
        val fixedAccount = accountDao.queryByUri(account.uri.toString())?.account?.role
            ?.takeIf { account.role == null }
            ?.let { account.copy(role = it) }
            ?: account
        val entity = buildAccountEntity(fixedAccount, addedTimestamp)
        accountDao.insert(entity)
        _onNewAccountFlow.emit(fixedAccount)
    }

    suspend fun update(account: ActivityPubLoggedAccount) {
        val existAccount = accountDao.queryByUri(account.uri.toString()) ?: return
        val existRole = existAccount.account.role
        val fixedAccount = if (account.role == null && existRole != null) {
            account.copy(role = existRole)
        } else {
            account
        }
        val addedTimestamp = existAccount.addedTimestamp
        val entity = buildAccountEntity(fixedAccount, addedTimestamp)
        accountDao.insert(entity)
    }

    private fun buildAccountEntity(
        account: ActivityPubLoggedAccount,
        addedTimestamp: Long,
    ): ActivityPubLoggedAccountEntity {
        return ActivityPubLoggedAccountEntity(
            uri = account.uri.toString(),
            account = account,
            addedTimestamp = addedTimestamp,
        )
    }

    suspend fun deleteByUri(uri: FormalUri) {
        accountDao.deleteByUri(uri.toString())
        oldAccountDao.deleteByUri(uri.toString())
    }

    suspend fun clear() = accountDao.nukeTable()
}