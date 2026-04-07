package jp.developer.bbee.preferencesdatastoredemo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val DATASTORE_FILE_NAME = "user_preferences.preferences_pb"

private val lock = Any()

@Volatile
private var _dataStore: DataStore<Preferences>? = null

private fun getDataStore(context: Context): DataStore<Preferences> =
    _dataStore ?: synchronized(lock) {
        _dataStore ?: buildEncryptedDataStore(context.applicationContext).also {
            _dataStore = it
        }
    }

private fun buildEncryptedDataStore(context: Context): DataStore<Preferences> {
    AeadConfig.register()
    val keysetHandle = AndroidKeysetManager.Builder()
        .withSharedPref(context, "user_prefs_keyset", "user_prefs_keyset_prefs")
        .withKeyTemplate(KeyTemplate.createFrom(PredefinedAeadParameters.AES256_GCM))
        .withMasterKeyUri("android-keystore://user_prefs_master_key")
        .build()
        .keysetHandle
    val aead = keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    val encryptedSerializer = AeadSerializer(
        aead = aead,
        wrappedSerializer = PreferencesFileSerializer,
        associatedData = DATASTORE_FILE_NAME.encodeToByteArray(),
    )
    return DataStore.Builder(
        storage = FileStorage(encryptedSerializer) { context.dataStoreFile(DATASTORE_FILE_NAME) },
        context = Dispatchers.IO + SupervisorJob(),
    )
        .setCorruptionHandler(ReplaceFileCorruptionHandler { emptyPreferences() })
        .build()
}

data class UserPreferences(
    val counter: Int = 0,
    val username: String = "",
    val darkMode: Boolean = false,
)

class UserPreferencesRepository(private val context: Context) {

    private val dataStore = getDataStore(context.applicationContext)

    private object Keys {
        val COUNTER = intPreferencesKey("counter")
        val USERNAME = stringPreferencesKey("username")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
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
        dataStore.edit { preferences ->
            preferences[Keys.COUNTER] = (preferences[Keys.COUNTER] ?: 0) + 1
        }
    }

    suspend fun decrementCounter() {
        dataStore.edit { preferences ->
            preferences[Keys.COUNTER] = (preferences[Keys.COUNTER] ?: 0) - 1
        }
    }

    suspend fun setUsername(name: String) {
        dataStore.edit { preferences ->
            preferences[Keys.USERNAME] = name
        }
    }

    suspend fun toggleDarkMode() {
        dataStore.edit { preferences ->
            preferences[Keys.DARK_MODE] = !(preferences[Keys.DARK_MODE] ?: false)
        }
    }
}
