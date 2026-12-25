package com.zhangke.fread.common.repo

import com.zhangke.framework.architect.http.sharedHttpClient
import com.zhangke.framework.coroutines.runCatchingCancellable
import com.zhangke.framework.utils.Log
import com.zhangke.fread.commonbiz.Res
import io.ktor.client.call.body
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.http.takeFrom

class FreadPushRepo {

    companion object {

        private const val BASE_URL = "https://api.fread.xyz/push"
        private const val ENDPOINT_URL = "$BASE_URL/relay/send"
        private const val API_RELAY_TOKEN = "$BASE_URL/relay/token"
        private const val API_RELAY_TOKEN_REFRESH = "$BASE_URL/relay/token/refresh"
    }

    fun getEndpointUrl(encodedInstance: String, deviceId: String): String {
        return "$ENDPOINT_URL/$deviceId/$encodedInstance"
    }

    suspend fun registerRelay(
        accountId: String,
        deviceId: String,
        token: String,
    ): Result<Unit> {
        return runCatchingCancellable {
            Log.d("Push") { "FreadRelay registerToRelay: $accountId, $deviceId" }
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
        encodedInstance: String,
        deviceId: String,
    ): Result<Unit> {
        return runCatchingCancellable {
            Log.d("Push") { "FreadRelay unregisterToRelay: $encodedInstance, $deviceId" }
            sharedHttpClient.delete {
                expectSuccess = true
                url {
                    takeFrom(API_RELAY_TOKEN)
                    parameters.append("accountId", encodedInstance)
                    parameters.append("deviceId", deviceId)
                }
            }.body()
        }
    }

    suspend fun refreshToken(
        deviceId: String,
        token: String,
    ): Result<Unit> {
        return runCatchingCancellable {
            Log.d("Push") { "FreadRelay refreshToken: $deviceId" }
            sharedHttpClient.post {
                expectSuccess = true
                url {
                    takeFrom(API_RELAY_TOKEN_REFRESH)
                    parameters.append("deviceId", deviceId)
                    parameters.append("token", token)
                }
            }.body()
        }
    }
}
