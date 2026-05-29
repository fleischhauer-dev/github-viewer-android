package de.fhe.wla_app.utils.auth

import android.content.SharedPreferences
import org.json.JSONException
import net.openid.appauth.*
import javax.inject.Inject

class AuthStateManager (
    private val preferences: SharedPreferences
) {
    private var currentAuthState: AuthState? = null

    val current: AuthState
        get() {
            currentAuthState?.let {
                return it
            }

            val state = readState()
            currentAuthState = state
            return state
        }

    fun replace(state: AuthState): AuthState {
        writeState(state)
        currentAuthState = state
        return state
    }

    fun updateAfterAuthorization(
        response: AuthorizationResponse?,
        ex: AuthorizationException?
    ): AuthState {
        val current = current
        current.update(response, ex)
        return replace(current)
    }

    fun updateAfterTokenResponse(
        response: TokenResponse?,
        ex: AuthorizationException?
    ): AuthState {
        val current = current
        current.update(response, ex)
        return replace(current)
    }

    fun updateAfterRegistration(
        response: RegistrationResponse?,
        ex: AuthorizationException?
    ): AuthState {
        val current = current
        if (ex != null) {
            return current
        }
        current.update(response)
        return replace(current)
    }

    private fun readState(): AuthState {
        // Lese den gespeicherten Zustand ohne Locking.
        val currentState = preferences.getString(KEY_STATE, null) ?: return AuthState()
        return try {
            AuthState.jsonDeserialize(currentState)
        } catch (ex: JSONException) {
            // Log.w(TAG, "Failed to deserialize stored auth state - discarding")
            AuthState()
        }
    }

    private fun writeState(state: AuthState?) {
        // Schreibe den Zustand ohne Locking.
        val editor = preferences.edit()
        if (state == null) {
            editor.remove(KEY_STATE)
        } else {
            editor.putString(KEY_STATE, state.jsonSerializeString())
        }
        check(editor.commit()) { "Failed to write state to shared prefs" }
    }

    companion object {
        private const val KEY_STATE = "state"
    }
}