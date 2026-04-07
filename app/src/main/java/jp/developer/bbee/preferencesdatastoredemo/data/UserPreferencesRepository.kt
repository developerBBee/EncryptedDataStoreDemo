package jp.developer.bbee.preferencesdatastoredemo.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
    val counter: Int = 0,
    val username: String = "",
    val darkMode: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val COUNTER = intPreferencesKey("counter")
        val USERNAME = stringPreferencesKey("username")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserPreferences(
                counter = preferences[Keys.COUNTER] ?: 0,
                username = preferences[Keys.USERNAME] ?: "",
                darkMode = preferences[Keys.DARK_MODE] ?: false,
            )
        }

    suspend fun incrementCounter() {
        context.dataStore.edit { preferences ->
            preferences[Keys.COUNTER] = (preferences[Keys.COUNTER] ?: 0) + 1
        }
    }

    suspend fun decrementCounter() {
        context.dataStore.edit { preferences ->
            preferences[Keys.COUNTER] = (preferences[Keys.COUNTER] ?: 0) - 1
        }
    }

    suspend fun setUsername(name: String) {
        context.dataStore.edit { preferences ->
            preferences[Keys.USERNAME] = name
        }
    }

    suspend fun toggleDarkMode() {
        context.dataStore.edit { preferences ->
            preferences[Keys.DARK_MODE] = !(preferences[Keys.DARK_MODE] ?: false)
        }
    }
}