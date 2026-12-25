package com.zhangke.fread.bluesky.internal.account

import app.bsky.actor.GetProfileQueryParams
import app.bsky.actor.ProfileViewDetailed
import com.atproto.server.CreateSessionRequest
import com.zhangke.framework.architect.coroutines.ApplicationScope
import com.zhangke.framework.network.FormalBaseUrl
import com.zhangke.framework.utils.exceptionOrThrow
import com.zhangke.fread.bluesky.internal.adapter.BlueskyAccountAdapter
import com.zhangke.fread.bluesky.internal.client.BlueskyClient
import com.zhangke.fread.bluesky.internal.client.BlueskyClientManager
import com.zhangke.fread.bluesky.internal.repo.BlueskyLoggedAccountRepo
import com.zhangke.fread.bluesky.internal.repo.BlueskyPlatformRepo
import com.zhangke.fread.localization.LocalizedString
import com.zhangke.fread.status.account.AccountRefreshResult
import com.zhangke.fread.status.model.PlatformLocator
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import sh.christian.ozone.api.Did

class BlueskyLoggedAccountManager(
    private val clientManager: BlueskyClientManager,
    private val accountAdapter: BlueskyAccountAdapter,
    private val platformRepo: BlueskyPlatformRepo,
    private val accountRepo: BlueskyLoggedAccountRepo,
) {

    suspend fun login(
        baseUrl: FormalBaseUrl,
        identifier: String,
        password: String,
        factorToken: String? = null,
    ): Result<BlueskyLoggedAccount> {
        val noAccountClient = clientManager.getClientNoAccount(baseUrl)
        val sessionResult =
            noAccountClient.createSessionCatching(
                CreateSessionRequest(
                    identifier = identifier,
                    password = password,
                    authFactorToken = factorToken,
                )
            )
        if (sessionResult.isFailure) {
            return Result.failure(sessionResult.exceptionOrThrow())
        }
        val session = sessionResult.getOrThrow()
        val platform = platformRepo.getPlatform(baseUrl)
        val account = accountAdapter.createBlueskyAccount(
            profileViewDetailed = null,
            createSessionResponse = session,
            platform = platform,
        )
        accountRepo.insert(account)
        val locator = PlatformLocator(baseUrl = baseUrl, accountUri = account.uri)
        val profileResult = clientManager.getClient(locator).getProfile(session.did.did)
        if (profileResult.isFailure) {
            return Result.failure(profileResult.exceptionOrThrow())
        }
        val updated = accountRepo.updateProfile(account.uri, profileResult.getOrThrow())
            ?: return Result.failure(IllegalStateException(getString(LocalizedString.authFailed)))
        return Result.success(updated)
    }

    suspend fun logout(uri: FormalUri) {
        val account = accountRepo.queryByUri(uri.toString())
        val client = account?.let { clientManager.getClient(it.locator).copyForLogout(it) }
        accountRepo.deleteByUri(uri.toString())
        clientManager.clearCacheByAccount(uri)
        client?.let {
            ApplicationScope.launch {
                it.deleteSessionCatching()
            }
        }
    }

    suspend fun getAllAccount(): List<BlueskyLoggedAccount> {
        return accountRepo.queryAll()
    }

    fun getAllAccountFlow(): Flow<List<BlueskyLoggedAccount>> {
        return accountRepo.queryAllFlow()
    }

    fun getAccountFlow(uri: FormalUri): Flow<BlueskyLoggedAccount> {
        return getAllAccountFlow().mapNotNull { it.firstOrNull { it.uri == uri } }
    }

    suspend fun getAccount(locator: PlatformLocator): BlueskyLoggedAccount? {
        val allAccount = getAllAccount()
        if (locator.accountUri != null) {
            allAccount.firstOrNull { it.uri == locator.accountUri }?.let { return it }
        }
        return allAccount.firstOrNull()
    }

    suspend fun updateAccountProfile(
        locator: PlatformLocator,
        profile: ProfileViewDetailed,
    ) {
        val uri = locator.accountUri ?: getAccount(locator)?.uri ?: return
        accountRepo.updateProfile(uri, profile)
    }

    suspend fun refreshAccountProfile(): List<AccountRefreshResult> {
        return accountRepo.queryAll().mapNotNull { account ->
            val locator =
                PlatformLocator(accountUri = account.uri, baseUrl = account.platform.baseUrl)
            val result = clientManager.getClient(locator = locator).getProfile(account.did)
            if (result.isFailure) {
                AccountRefreshResult.Failure(account, result.exceptionOrThrow())
            } else {
                accountRepo.updateProfile(account.uri, result.getOrThrow())
                    ?.let { AccountRefreshResult.Success(it) }
            }
        }
    }

    private suspend fun BlueskyClient.getProfile(did: String): Result<ProfileViewDetailed> {
        return this.getProfileCatching(GetProfileQueryParams(Did(did)))
    }
}
