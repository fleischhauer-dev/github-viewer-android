package de.fhe.wla_app.utils.auth

import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ClientAuthentication
import net.openid.appauth.ClientSecretPost
import net.openid.appauth.EndSessionRequest
import net.openid.appauth.ResponseTypeValues
import net.openid.appauth.TokenRequest
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class AuthRepositoryImpl @Inject constructor(
    private val authStateManager: AuthStateManager,
    private val authConfiguration: AuthConfiguration,
    private val authService: AuthorizationService
) : AuthRepository {
    private var clientId: String? = null
    private var authRequest: AuthorizationRequest? = null
    private var authIntent: CustomTabsIntent? = null

    /**
     * Initializes the authorization service configuration if necessary, either from the local
     * static values or by retrieving an OpenID discovery document.
     */
    override fun initializeAppAuth() {
        recreateAuthorizationService()
        if (authStateManager.current.authorizationServiceConfiguration != null) {
            // configuration is already created, skip to client initialization
            initializeClient()
            return
        }

        // if we are not using discovery, build the authorization service configuration directly
        // from the static configuration values.
        if (authConfiguration.discoveryUri == null) {
            // Log.i(TAG, "Creating auth config from res/raw/auth_config.json")
            val config = AuthorizationServiceConfiguration(
                authConfiguration.authEndpointUri!!,
                authConfiguration.tokenEndpointUri!!,
                null,
                authConfiguration.endSessionEndpoint
            )
            authStateManager.replace(AuthState(config))
            initializeClient()
            return
        }
    }

    /**
     * Initiates a dynamic registration request if a client ID is not provided by the static
     * configuration.
     */
    private fun initializeClient() {
        if (authConfiguration.clientId != null) {
            // use a statically configured client ID
            clientId = authConfiguration.clientId
            initializeAuthRequest()
        }
        // check documentation for other options, when applicable
    }

    private fun initializeAuthRequest() {
        createAuthRequest()
        createAuthIntent()
    }

    private fun recreateAuthorizationService() {
        // Log.i(TAG, "Discarding existing AuthService instance")
        // authService.dispose()
        // authService = createAuthorizationService()
        authRequest = null
        authIntent = null
    }

    private fun createAuthIntent() {
        // Log.i(TAG, "Warming up browser instance for auth request")
        val intentBuilder =
            authService.createCustomTabsIntentBuilder(authRequest!!.toUri())
        authIntent = intentBuilder.build()
    }

    private fun createAuthRequest() {
        val authRequestBuilder = AuthorizationRequest.Builder(
            authStateManager.current.authorizationServiceConfiguration!!,
            clientId!!,
            ResponseTypeValues.CODE,
            authConfiguration.redirectUri!!
        )
            .setScope(authConfiguration.scope)
        authRequest = authRequestBuilder.build()
    }

    override fun getAuthorizationRequestIntent(): Intent {
        return authService.getAuthorizationRequestIntent(
            authRequest!!,
            authIntent!!
        )
    }

    override suspend fun performTokenRequest(tokenRequest: TokenRequest) {
        return suspendCoroutine { continuation ->
            authService.performTokenRequest(tokenRequest, getClientAuthentication()) { response, exception ->
                authStateManager.updateAfterTokenResponse(response, exception)

                when {
                    response != null -> continuation.resume(Unit)
                    exception != null -> continuation.resumeWithException(exception)
                    else -> error("unreachable")
                }
            }
        }
    }

    private fun getClientAuthentication(): ClientAuthentication {
        val clientSecret = authConfiguration.clientSecret ?: ""
        return ClientSecretPost(clientSecret)
    }

    override fun acceptConfig() {
        authConfiguration.acceptConfiguration()
    }

    override fun isAuthorized(): Boolean = authStateManager.current.isAuthorized

    override fun isConfigurationValid(): Boolean {
        return authConfiguration.isValid
    }

    override fun hasConfigurationChanged() = authConfiguration.hasConfigurationChanged()

    override fun resetAuthorizationState() {
        authStateManager.replace(AuthState())
        authConfiguration.acceptConfiguration()
    }

    override fun updateAfterAuthorization(response: AuthorizationResponse?, exception: AuthorizationException?) {
        authStateManager.updateAfterAuthorization(response, exception)
    }

    private fun getEndSessionRequest(): EndSessionRequest {
        val currentAuthState = authStateManager.current
        val idTokenFromAuthState = currentAuthState.idToken
        val idToken = if (idTokenFromAuthState.isNullOrBlank()) {
            "no_id_token_by_api"
        } else {
            idTokenFromAuthState
        }
        val builder = EndSessionRequest.Builder(currentAuthState.authorizationServiceConfiguration!!)

        // redirect is used despite being not supported by github; gets ignored, but good practice
        return builder
            .setIdTokenHint(idToken)
            .setPostLogoutRedirectUri(authConfiguration.endSessionUri)
            .build()
    }

    override fun getEndSessionIntent(): Intent {
        val customTabsIntent = CustomTabsIntent.Builder().build()
        return authService.getEndSessionRequestIntent(
            getEndSessionRequest(),
            customTabsIntent
        )
    }

    override fun signOut() {
        val currentState = authStateManager.current
        val clearedState = AuthState(currentState.authorizationServiceConfiguration!!)
        if (currentState.lastRegistrationResponse != null) {
            clearedState.update(currentState.lastRegistrationResponse)
        }
        authStateManager.replace(clearedState)
    }

    override fun getAccessToken(): String? {
        return authStateManager.current.accessToken
    }

    override fun isAccessTokenExpired(): Boolean {
        val isTokenExpirationSupported = authConfiguration.isTokenExpirationSupported ?: false
        if (!isTokenExpirationSupported) {
            return false
        }

        val expirationTime = authStateManager.current.accessTokenExpirationTime
            ?: return true // Wenn kein Ablaufdatum vorhanden, gehe davon aus, dass der Token abgelaufen ist

        val currentTime = System.currentTimeMillis()
        return currentTime >= expirationTime
    }

    override suspend fun refreshToken() {
        performTokenRequest(
            authStateManager.current.createTokenRefreshRequest()
        )
    }

    override fun getConfigurationError(): String? {
        return authConfiguration.configurationError
    }

    override fun disposeAuthService() {
        authService.dispose()
    }
}