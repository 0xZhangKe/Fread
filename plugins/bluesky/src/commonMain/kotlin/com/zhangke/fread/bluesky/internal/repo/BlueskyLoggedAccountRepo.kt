package com.zhangke.fread.bluesky.internal.repo

import app.bsky.actor.ProfileViewDetailed
import com.atproto.server.RefreshSessionResponse
import com.zhangke.fread.bluesky.internal.account.BlueskyLoggedAccount
import com.zhangke.fread.bluesky.internal.adapter.BlueskyAccountAdapter
import com.zhangke.fread.bluesky.internal.db.BlueskyLoggedAccountDao
import com.zhangke.fread.bluesky.internal.db.BlueskyLoggedAccountEntity
import com.zhangke.fread.common.utils.getCurrentTimeMillis
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlueskyLoggedAccountRepo(
    private val dao: BlueskyLoggedAccountDao,
    private val accountAdapter: BlueskyAccountAdapter,
) {

    fun queryAllFlow(): Flow<List<BlueskyLoggedAccount>> {
        return dao.queryAllFlow().map { list -> list.map { it.account } }
    }

    suspend fun queryByUri(uri: String): BlueskyLoggedAccount? {
        return dao.queryByUri(uri)?.account
    }

    suspend fun queryAll(): List<BlueskyLoggedAccount> {
        return dao.queryAll().map { it.account }
    }

    suspend fun insert(account: BlueskyLoggedAccount) {
        val addedTimestamp =
            dao.queryByUri(account.uri.toString())?.addedTimestamp ?: getCurrentTimeMillis()
        val entity = BlueskyLoggedAccountEntity(
            uri = account.uri.toString(),
            account = account,
            addedTimestamp = addedTimestamp,
        )
        dao.insert(entity)
    }

    suspend fun updateProfile(uri: FormalUri, profile: ProfileViewDetailed): BlueskyLoggedAccount? {
        return dao.updateAccount(uri.toString()) { current ->
            if (current.did != profile.did.did) return@updateAccount null
            accountAdapter.updateProfile(current, profile)
        }
    }

    suspend fun updateSession(uri: FormalUri, session: RefreshSessionResponse) {
        dao.updateAccount(uri.toString()) { current ->
            accountAdapter.updateNewSession(current, session)
        }
    }

    suspend fun deleteByUri(uri: String) {
        dao.deleteByUri(uri)
    }
}
