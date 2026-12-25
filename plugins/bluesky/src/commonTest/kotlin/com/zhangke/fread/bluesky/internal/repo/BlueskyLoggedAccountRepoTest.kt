package com.zhangke.fread.bluesky.internal.repo

import app.bsky.actor.ProfileViewDetailed
import com.atproto.server.CreateSessionResponse
import com.atproto.server.RefreshSessionResponse
import com.zhangke.fread.bluesky.internal.adapter.BlueskyAccountAdapter
import com.zhangke.fread.bluesky.internal.db.BlueskyLoggedAccountDao
import com.zhangke.fread.bluesky.internal.db.BlueskyLoggedAccountEntity
import com.zhangke.fread.bluesky.internal.uri.platform.PlatformUriTransformer
import com.zhangke.fread.bluesky.internal.uri.user.UserUriTransformer
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import sh.christian.ozone.api.Did
import sh.christian.ozone.api.Handle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BlueskyLoggedAccountRepoTest {

    private val adapter = BlueskyAccountAdapter(UserUriTransformer())
    private val profile = ProfileViewDetailed(
        did = Did("did:plc:abcdefghijklmnopqrstuvwx"),
        handle = Handle("alice.example.com"),
        displayName = "Alice",
    )
    private val account = adapter.createBlueskyAccount(
        profileViewDetailed = null,
        createSessionResponse = CreateSessionResponse(
            accessJwt = "old-access",
            refreshJwt = "old-refresh",
            did = profile.did,
            handle = profile.handle,
        ),
        platform = BlueskyPlatformRepo(PlatformUriTransformer()).getAllPlatform().single(),
    )
    private val original = BlueskyLoggedAccountEntity(account.uri.toString(), account, 123L)
    private val dao = InMemoryDao(original)
    private val repo = BlueskyLoggedAccountRepo(dao, adapter)

    @Test
    fun profileReceivedAfterSessionRefreshKeepsNewTokens() = runTest {
        val beforeRequest = repo.queryAll().single()
        repo.updateSession(
            beforeRequest.uri,
            RefreshSessionResponse(
                accessJwt = "new-access",
                refreshJwt = "new-refresh",
                did = profile.did,
                handle = profile.handle,
                active = true,
            ),
        )

        val updated = repo.updateProfile(beforeRequest.uri, profile)

        val expected = account.copy(
            user = account.user.copy(name = "Alice"),
            accessJwt = "new-access",
            refreshJwt = "new-refresh",
            active = true,
        )
        assertEquals(expected, updated)
        assertEquals(original.copy(account = expected), dao.queryByUri(original.uri))
    }

    @Test
    fun profileReceivedAfterLogoutDoesNotRestoreAccount() = runTest {
        repo.deleteByUri(original.uri)
        assertNull(repo.updateProfile(account.uri, profile))
        assertEquals(emptyList(), repo.queryAll())
    }

    @Test
    fun profileForDifferentDidLeavesAccountUntouched() = runTest {
        val other = profile.copy(did = Did("did:plc:zyxwvutsrqponmlkjihgfedc"))
        assertNull(repo.updateProfile(account.uri, other))
        assertEquals(listOf(original), dao.queryAll())
    }

    private class InMemoryDao(initial: BlueskyLoggedAccountEntity) : BlueskyLoggedAccountDao {
        private val rows = mutableMapOf(initial.uri to initial)

        override fun queryAllFlow() = flowOf(rows.values.toList())

        override suspend fun queryByUri(uri: String) = rows[uri]

        override suspend fun queryAll() = rows.values.toList()

        override suspend fun insert(account: BlueskyLoggedAccountEntity) {
            rows[account.uri] = account
        }

        override suspend fun deleteByUri(uri: String) {
            rows.remove(uri)
        }
    }
}
