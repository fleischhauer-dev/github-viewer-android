package de.fhe.wla_app.utils.auth

import android.content.Intent
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.TokenRequest

interface AuthRepository {
    fun acceptConfig()
    fun initializeAppAuth()
    fun getAuthorizationRequestIntent(): Intent
    suspend fun performTokenRequest(tokenRequest: TokenRequest)
    fun isAuthorized(): Boolean
    fun isConfigurationValid(): Boolean
    fun hasConfigurationChanged(): Boolean?
    fun resetAuthorizationState()
    fun updateAfterAuthorization(response: AuthorizationResponse?, exception: AuthorizationException?)
    fun getEndSessionIntent(): Intent
    fun signOut()
    fun getAccessToken(): String?
    fun isAccessTokenExpired(): Boolean
    suspend fun refreshToken()
    fun getConfigurationError(): String?
    fun disposeAuthService()
}