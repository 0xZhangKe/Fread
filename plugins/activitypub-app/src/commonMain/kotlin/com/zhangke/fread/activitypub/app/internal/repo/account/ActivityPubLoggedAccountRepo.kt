package com.zhangke.fread.activitypub.app.internal.repo.account

import com.zhangke.fread.activitypub.app.internal.auth.LoggedAccountProvider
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
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ActivityPubLoggedAccountRepo(
    private val oldDatabases: ActivityPubDatabases,
    private val accountDatabase: ActivityPubLoggedAccountDatabase,
    private val loggedAccountProvider: LoggedAccountProvider,
) {

    private val _onNewAccountFlow = MutableSharedFlow<ActivityPubLoggedAccount>()
    val onNewAccountFlow: Flow<ActivityPubLoggedAccount> = _onNewAccountFlow

    private val oldAccountDao: OldActivityPubLoggerAccountDao
        get() = oldDatabases.getLoggedAccountDao()

    private val accountDao: ActivityPubLoggedAccountDao
        get() = accountDatabase.getDao()

    private val mutex = Mutex()

    private var initialized = false

    suspend fun initialize() = mutex.withLock {
        ensureInitializedLocked()
    }

    private suspend fun ensureInitializedLocked() {
        if (initialized) return
        LoggedAccountMigrateUtil.migrate(
            oldDao = oldAccountDao,
            accountDao = accountDao,
        )
        syncAccountCache()
        initialized = true
    }

    private suspend fun syncAccountCache() {
        val accounts = accountDao.queryAll().map { it.account }
        loggedAccountProvider.updateAccounts(accounts)
    }

    fun getAllAccountFlow(): Flow<List<ActivityPubLoggedAccount>> {
        return accountDao.queryAllFlow()
            .onStart { initialize() }
            .map { list -> list.map { it.account } }
    }

    fun observeAccount(uri: String): Flow<ActivityPubLoggedAccount?> {
        return accountDao.observeAccount(uri)
            .onStart { initialize() }
            .map { it?.account }
    }

    suspend fun queryAll(): List<ActivityPubLoggedAccount> = mutex.withLock {
        ensureInitializedLocked()
        accountDao.queryAll().map { it.account }
    }

    suspend fun queryByUri(uri: String): ActivityPubLoggedAccount? = mutex.withLock {
        ensureInitializedLocked()
        accountDao.queryByUri(uri)?.account
    }

    suspend fun insert(
        account: ActivityPubLoggedAccount,
        addedTimestamp: Long,
    ) {
        val savedAccount = mutex.withLock {
            ensureInitializedLocked()
            val fixedAccount = accountDao.queryByUri(account.uri.toString())?.account?.role
                ?.takeIf { account.role == null }
                ?.let { account.copy(role = it) }
                ?: account
            val entity = buildAccountEntity(fixedAccount, addedTimestamp)
            accountDao.insert(entity)
            syncAccountCache()
            fixedAccount
        }
        _onNewAccountFlow.emit(savedAccount)
    }

    suspend fun update(account: ActivityPubLoggedAccount) = mutex.withLock {
        ensureInitializedLocked()
        val existAccount = accountDao.queryByUri(account.uri.toString()) ?: return@withLock
        val existRole = existAccount.account.role
        val fixedAccount = if (account.role == null && existRole != null) {
            account.copy(role = existRole)
        } else {
            account
        }
        val entity = buildAccountEntity(fixedAccount, existAccount.addedTimestamp)
        accountDao.insert(entity)
        syncAccountCache()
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

    suspend fun deleteByUri(uri: FormalUri) = mutex.withLock {
        ensureInitializedLocked()
        accountDao.deleteByUri(uri.toString())
        syncAccountCache()
        oldAccountDao.deleteByUri(uri.toString())
    }

    suspend fun clear() = mutex.withLock {
        ensureInitializedLocked()
        accountDao.nukeTable()
        syncAccountCache()
    }
}
