package de.fhe.wla_app.utils.auth

import de.fhe.wla_app.BuildConfig
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import javax.inject.Inject

class AuthInterceptor (
    private val authRepository: AuthRepository,
    private val mutex: Mutex
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if (authRepository.isAuthorized()) {
            if (authRepository.isAccessTokenExpired()) {
                val tokenRefreshSuccessful = runBlocking {
                    mutex.withLock {
                        // Double-check if token is still expired inside the lock
                        if (authRepository.isAccessTokenExpired()) {
                            runCatching {
                                authRepository.refreshToken() // Try refreshing the token
                            }.isSuccess
                        } else {
                            true // Token is already refreshed by another thread
                        }
                    }
                }

                if (!tokenRefreshSuccessful) {
                    // Token refresh failed, handle the failure (e.g., log out user)
                    handleTokenRefreshFailure()
                    return createErrorResponse(chain) // Optionally return an error response
                }
            }
        }

        return chain.request()
        .addTokenHeader()
        .let { chain.proceed(it) }
    }

    private fun Request.addTokenHeader(): Request {
        val authHeaderName = "Authorization"
        return newBuilder()
            .apply {
                val token = if (authRepository.isAuthorized()) {
                    authRepository.getAccessToken()
                } else {
                    BuildConfig.GITHUB_API_KEY
                }

                if (token != null) {
                    header(authHeaderName, token.withBearer())
                }
            }
            .build()
    }

    private fun String.withBearer() = "Bearer $this"

    private fun handleTokenRefreshFailure() {
        authRepository.signOut()
    }

    private fun createErrorResponse(chain: Interceptor.Chain): Response {
        return Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(401) // Unauthorized
            .message("Token refresh failed")
            .body(ResponseBody.create(null, "")) // Empty response body
            .build()
    }
}