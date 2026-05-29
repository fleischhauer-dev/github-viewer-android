package de.fhe.wla_app.view.viewmodel

import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.fhe.wla_app.di.IoDispatcher
import de.fhe.wla_app.storage.PaidGitHubRepository
import de.fhe.wla_app.storage.models.RemoteGitHubUser
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.utils.auth.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.openid.appauth.*
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gitHubRepository: PaidGitHubRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {
    private val toastEventChannel = MutableStateFlow<String?>(null)
    private val loadingMutableStateFlow = MutableStateFlow(false)
    private val openAuthPageEventChannel = MutableStateFlow<Intent?>(null)
    private val logoutPageEventChannel = MutableStateFlow<Intent?>(null)
    private val _isAuthenticated = MutableStateFlow(false)
    private val _remoteUser = MutableStateFlow<PageState<RemoteGitHubUser>>(
        PageState.Empty()
    )

    val toastFlow = toastEventChannel.asStateFlow()
    val loadingFlow = loadingMutableStateFlow.asStateFlow()
    val openAuthPageFlow = openAuthPageEventChannel.asStateFlow()
    val logoutPageFlow = logoutPageEventChannel.asStateFlow()
    val remoteUser = _remoteUser.asStateFlow()
    val isAuthenticated = _isAuthenticated.asStateFlow()

    init {
        viewModelScope.launch(ioDispatcher) {
            authRepository.initializeAppAuth()
            val hasConfigChanged = authRepository.hasConfigurationChanged()
            val isConfigValid = authRepository.isConfigurationValid()

            when (hasConfigChanged) {
                // is initial config state
                null -> {
                    if (isConfigValid) {
                        authRepository.acceptConfig()
                    } else {
                        onConfigNotValid()
                        return@launch
                    }
                }
                // last config exists
                true -> {
                    // Discard any existing authorization state due to configuration change
                    authRepository.resetAuthorizationState()

                    if (isConfigValid) {
                        authRepository.acceptConfig()
                        toastEventChannel.value = "config has changed"
                    } else {
                        onConfigNotValid()
                        return@launch
                    }
                }
                else -> Unit
            }

            if (authRepository.isAuthorized()) {
                _isAuthenticated.value = true
                getCurrentUserInfo()
            }
        }
    }

    private fun onConfigNotValid() {
        val configurationError = authRepository.getConfigurationError() ?: "unknown config error"
        toastEventChannel.value = configurationError
        Log.e("", "ERROR: $configurationError")
    }

    private fun onAuthCodeFailed(exception: AuthorizationException) {
        toastEventChannel.value = "auth failed: " + exception.message
    }

    private fun onAuthCodeReceived(tokenRequest: TokenRequest) {
        // .launch before
        viewModelScope.launch(ioDispatcher) {
            loadingMutableStateFlow.value = true
            runCatching {
                authRepository.performTokenRequest(tokenRequest)
            }.onSuccess {
                _isAuthenticated.value = true
                getCurrentUserInfo()
            }.onFailure {
                toastEventChannel.value = "token exchange failed"
            }
            loadingMutableStateFlow.value = false
        }
    }

    private fun getCurrentUserInfo() {
        if (!isAuthenticated.value) return

        _remoteUser.value = PageState.Loading()
        viewModelScope.launch(ioDispatcher) {
            val client = gitHubRepository.fetchCurrentUserInfo()

            _remoteUser.value = if (client.isSuccessful) {
                PageState.Success(
                    client.body()!!
                )
            } else {
                val errorMessage = client.errorBody()?.string() ?: "Unknown Error"
                PageState.Error(
                    message = errorMessage
                )
            }
        }
    }

    fun toastAuthorizationCanceled() {
        toastEventChannel.value = "Authorization canceled"
    }

    fun handleAuthResponseIntent(intent: Intent) {
        val exception = AuthorizationException.fromIntent(intent)
        val response = AuthorizationResponse.fromIntent(intent)

        if (response != null || exception != null) {
            authRepository.updateAfterAuthorization(response, exception)
        }

        when {
            // Authorization was successful, exchange code for token
            response?.authorizationCode != null -> {
                val tokenExchangeRequest = response.createTokenExchangeRequest()
                onAuthCodeReceived(tokenExchangeRequest)
            }

            // Authorization failed with an exception
            exception != null -> {
                onAuthCodeFailed(exception)  // Event method for handling authorization failure
            }

            // No authorization state retained - reauthorization required
            else -> {
                // Handle the case where there is no retained authorization state
                // Display a message or prompt for reauthorization
                toastEventChannel.value = "No authorization state retained - reauthorization required"
                // Optionally, you might want to trigger a reauthorization process here
            }
        }
    }

    fun startLogin() {
        openAuthPageEventChannel.value = authRepository.getAuthorizationRequestIntent()
    }

    fun logout() {
        logoutPageEventChannel.value = authRepository.getEndSessionIntent()
    }

    /*
    logout in browser
    try to query user info again to check if logout was completed, or not
    doesnt seem to work, despite web logout its still possible to query user info successfully
    private suspend fun isLoggedOut(): Boolean {
        val client = gitHubRepository.fetchCurrentUserInfo()
        return if (client.isSuccessful) {
            false
        } else {
            val toastMessage = if (client.code() == 401) {
                "successful logout"
            } else {
                client.errorBody()?.string() ?: "Unknown Logout Error"
            }
            toastEventChannel.value = toastMessage
            true
        }
    }
     */
    fun handleWebLogoutCompletion() {
        authRepository.signOut()
        _isAuthenticated.value = false
        _remoteUser.value = PageState.Empty()
    }

    fun resetToastMessage() {
        toastEventChannel.value = null
    }

    fun resetOpenAuthPageIntent() {
        openAuthPageEventChannel.value = null
    }

    fun resetLogoutPageIntent() {
        logoutPageEventChannel.value = null
    }

    override fun onCleared() {
        super.onCleared()
        authRepository.disposeAuthService()
    }
}
