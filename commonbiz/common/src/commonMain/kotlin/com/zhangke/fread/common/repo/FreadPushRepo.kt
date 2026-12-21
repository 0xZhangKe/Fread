package com.zhangke.fread.common.repo

import com.zhangke.framework.architect.http.sharedHttpClient
import com.zhangke.framework.coroutines.runCatchingCancellable
import com.zhangke.framework.utils.Log
import io.ktor.client.call.body
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.http.takeFrom

class FreadPushRepo {

    companion object {

        private const val ENDPOINT_URL = "https://api.fread.xyz/push/relay/send"
        private const val API_RELAY_TOKEN = "https://api.fread.xyz/push/relay/token"
    }

    fun getEndpointUrl(encodedAccountId: String, deviceId: String): String {
        return "$ENDPOINT_URL/$deviceId/$encodedAccountId"
    }

    suspend fun registerRelay(
        accountId: String,
        deviceId: String,
        token: String,
    ): Result<Unit> {
        return runCatchingCancellable {
            Log.d("PushManager") { "registerToRelay: $accountId, $deviceId" }
            sharedHttpClient.post {
                expectSuccess = true
                url {
                    takeFrom(API_RELAY_TOKEN)
                    parameters.append("accountId", accountId)
                    parameters.append("deviceId", deviceId)
                    parameters.append("token", token)
                }
            }.body()
        }
    }

    suspend fun unregisterRelay(
        accountId: String,
        deviceId: String,
    ): Result<Unit> {
        return runCatchingCancellable {
            Log.d("PushManager") { "unregisterToRelay: $accountId, $deviceId" }
            sharedHttpClient.delete {
                expectSuccess = true
                url {
                    takeFrom(API_RELAY_TOKEN)
                    parameters.append("accountId", accountId)
                    parameters.append("deviceId", deviceId)
                }
            }.body()
        }
    }
}
