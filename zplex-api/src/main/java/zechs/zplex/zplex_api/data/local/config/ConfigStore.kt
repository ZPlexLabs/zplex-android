package zechs.zplex.zplex_api.data.local.config

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Named
import zechs.zplex.zplex_api.data.remote.api.config.model.ConfigResponse
import javax.inject.Inject
import javax.inject.Singleton

private val Context.configDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "zplex_config"
)

/** Persists the server [ConfigResponse] so filters and the streaming host survive offline. */
@Singleton
class ConfigStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @Named("networkJson") private val json: Json
) {
    val config: Flow<ConfigResponse?> = context.configDataStore.data.map { prefs ->
        prefs[CONFIG_KEY]?.let { runCatching { json.decodeFromString<ConfigResponse>(it) }.getOrNull() }
    }

    suspend fun save(config: ConfigResponse) {
        val payload = json.encodeToString(config)
        context.configDataStore.edit { prefs -> prefs[CONFIG_KEY] = payload }
    }

    private companion object {
        val CONFIG_KEY = stringPreferencesKey("config_json")
    }
}
