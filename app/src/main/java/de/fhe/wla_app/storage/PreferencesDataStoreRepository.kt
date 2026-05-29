package de.fhe.wla_app.storage

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// atm, just as reference
class PreferencesDataStoreRepository @Inject constructor(
    private val preferencesDataStore: DataStore<Preferences>
) {
    suspend fun writeAuthState(authState: String) {
        Result.runCatching {
            preferencesDataStore.edit { preferences ->
                preferences[KEY_AUTH_STATE] = authState
            }
        }
    }

    // Methode zum Lesen des AuthState
    val readAuthState: Flow<String?> = preferencesDataStore.data
        .map { preferences ->
            preferences[KEY_AUTH_STATE]
        }

    private companion object {
        val KEY_AUTH_STATE = stringPreferencesKey(
            name = "auth_state"
        )
    }
}