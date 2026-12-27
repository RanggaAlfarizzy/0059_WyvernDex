package com.example.wyverndex.remote

import com.example.wyverndex.local.SessionManager
import com.example.wyverndex.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Route
import okhttp3.Response as OkHttpResponse

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val getUnauthenticatedApiService: () -> ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: OkHttpResponse): Request? {
        if (responseCount(response) >= 2) {
            runBlocking { sessionManager.clearSession() }
            return null
        }

        val refreshToken = runBlocking { sessionManager.getRefreshToken() }
        if (refreshToken.isNullOrBlank()) {
            runBlocking { sessionManager.clearSession() }
            return null
        }

        return try {
            val apiService = getUnauthenticatedApiService()
            val tokenResponse = apiService.refreshTokenSync(RefreshTokenRequest(refreshToken)).execute()

            if (tokenResponse.isSuccessful && tokenResponse.body() != null) {
                val authResponse = tokenResponse.body()!!
                val newAccessToken = authResponse.accessToken
                val newRefreshToken = authResponse.refreshToken

                runBlocking {
                    sessionManager.saveSession(
                        accessToken = newAccessToken,
                        refreshToken = newRefreshToken,
                        userId = authResponse.user.id,
                        role = authResponse.user.role
                    )
                }

                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            } else {
                runBlocking { sessionManager.clearSession() }
                null
            }
        } catch (e: Exception) {
            runBlocking { sessionManager.clearSession() }
            null
        }
    }

    private fun responseCount(response: OkHttpResponse): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}
