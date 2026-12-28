package com.zhangke.fread.bluesky.internal.client

import com.atproto.server.RefreshSessionResponse
import com.zhangke.framework.architect.coroutines.ApplicationScope
import com.zhangke.framework.architect.http.createHttpClientEngine
import com.zhangke.framework.architect.json.globalJson
import com.zhangke.framework.network.FormalBaseUrl
import com.zhangke.framework.utils.throwInDebug
import com.zhangke.fread.bluesky.internal.account.BlueskyLoggedAccount
import com.zhangke.fread.bluesky.internal.repo.BlueskyLoggedAccountRepo
import com.zhangke.fread.status.model.PlatformLocator
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.coroutines.launch

class BlueskyClientManager(
    private val loggedAccountRepo: BlueskyLoggedAccountRepo,
    private val labelersCache: BlueskyLabelersCache,
) {

    private val cachedClient = mutableMapOf<PlatformLocator, BlueskyClient>()
    private val cachedAccount = mutableMapOf<PlatformLocator, BlueskyLoggedAccount>()

    private val httpClientEngine by lazy {
        createHttpClientEngine()
    }

    private val publicClient: BlueskyClient by lazy {
        getClientNoAccount(
            baseUrl = FormalBaseUrl.parse("https://public.api.bsky.app")!!
        )
    }

    init {
        ApplicationScope.launch {
            loggedAccountRepo.queryAllFlow().collect {
                clearCache()
            }
        }
    }

    fun clearCache() {
        cachedClient.clear()
        cachedAccount.clear()
    }

    fun getClient(locator: PlatformLocator): BlueskyClient {
        cachedClient[locator]?.let { return it }
        val loggedAccountProvider = suspend { getLoggedAccount(locator) }
        return createClient(locator, loggedAccountProvider).also { cachedClient[locator] = it }
    }

    fun getClientNoAccount(baseUrl: FormalBaseUrl): BlueskyClient {
        return BlueskyClient(
            baseUrl = baseUrl,
            engine = httpClientEngine,
            json = globalJson,
            loggedAccountProvider = { null },
            newSessionUpdater = { },
            onLoginRequest = {},
            labelersCache = labelersCache,
        )
    }

    suspend fun getMixedContentClient(
        locator: PlatformLocator,
    ): BlueskyClient {
        if (loggedAccountRepo.queryAll().isEmpty()) {
            return publicClient
        }
        return getClient(locator)
    }

    private fun createClient(
        locator: PlatformLocator,
        loggedAccountProvider: suspend () -> BlueskyLoggedAccount?,
    ): BlueskyClient {
        return BlueskyClient(
            baseUrl = locator.baseUrl,
            engine = httpClientEngine,
            json = globalJson,
            loggedAccountProvider = loggedAccountProvider,
            newSessionUpdater = { updateNewSession(locator, it) },
            onLoginRequest = {
//                GlobalScreenNavigation.navigate(AddBlueskyContentScreen(role.baseUrl!!, true))
            },
            labelersCache = labelersCache,
        )
    }

    suspend fun updateNewSession(locator: PlatformLocator, session: RefreshSessionResponse) {
        val uri = locator.accountUri ?: getLoggedAccount(locator)?.uri ?: return
        loggedAccountRepo.updateSession(uri, session)
        cachedAccount.clear()
    }

    fun clearCacheByAccount(uri: FormalUri) {
        cachedAccount.entries.removeAll { it.value.uri == uri }
        cachedClient.entries.removeAll { it.key.accountUri == uri }
    }

    private suspend fun getLoggedAccount(locator: PlatformLocator): BlueskyLoggedAccount? {
        cachedAccount[locator]?.let { return it }
        if (locator.accountUri != null) {
            return loggedAccountRepo.queryByUri(locator.accountUri.toString())
                ?.also { cachedAccount[locator] = it }
        }
        val thisPlatformAccounts = loggedAccountRepo.queryAll()
            .filter { it.platform.baseUrl.equalsDomain(locator.baseUrl) }

        return thisPlatformAccounts.firstOrNull()
    }
}
