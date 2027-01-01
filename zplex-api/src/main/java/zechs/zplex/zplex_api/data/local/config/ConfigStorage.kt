package zechs.zplex.zplex_api.data.local.config

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import zechs.zplex.zplex_api.data.remote.api.config.model.Capability
import zechs.zplex.zplex_api.data.remote.api.config.model.ConfigResponse
import javax.inject.Inject
import javax.inject.Named

class ConfigStorage @Inject constructor(
    @ApplicationContext context: Context,
    @Named("storageJson") private val json: Json
) {

    private val dataStore = context.dataStore

    suspend fun saveConfig(config: ConfigResponse) {
        dataStore.edit {
            it[CONFIG_KEY] = json.encodeToString(config)
        }
    }

    suspend fun getConfig(): ConfigResponse? {
        val payload = dataStore.data.first()[CONFIG_KEY] ?: return null
        return json.decodeFromString<ConfigResponse>(payload)
    }

    suspend fun saveCapabilities(capabilities: List<Capability>) {
        dataStore.edit {
            it[CAPABILITIES_KEY] = json.encodeToString(capabilities)
        }
    }

    suspend fun getCapabilities(): List<Capability>? {
        val payload = dataStore.data.first()[CAPABILITIES_KEY] ?: return null
        return json.decodeFromString<List<Capability>>(payload)
    }

    companion object {
        private val Context.dataStore by preferencesDataStore("config")
        private val CONFIG_KEY = stringPreferencesKey("config")
        private val CAPABILITIES_KEY = stringPreferencesKey("capabilities")
    }
}