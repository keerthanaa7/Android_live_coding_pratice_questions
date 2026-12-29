/**
 * Data layer repository managing persistent key-value disk storage using Preferences DataStore & SharedPreferences.
 */
package com.example.practice1

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cleanDataStore by preferencesDataStore(name = "clean_state_demo")

class StateRepository(context: Context) {
    private val appContext = context.applicationContext

    companion object {
        private val PERSISTENT_TEXT_KEY = stringPreferencesKey("persistent_text")
    }

    // 1. DataStore (Modern Flow-based persistence)
    val persistentTextFlow: Flow<String> = appContext.cleanDataStore.data
        .map { preferences -> preferences[PERSISTENT_TEXT_KEY] ?: "" }

    suspend fun savePersistentText(value: String) {
        appContext.cleanDataStore.edit { preferences ->
            preferences[PERSISTENT_TEXT_KEY] = value
        }
    }

    // 2. SharedPreferences (Legacy synchronous disk persistence)
    private val sharedPreferences = appContext.getSharedPreferences("legacy_demo_prefs", Context.MODE_PRIVATE)

    fun getSharedPrefsText(): String {
        return sharedPreferences.getString("prefs_text", "") ?: ""
    }

    fun saveSharedPrefsText(value: String) {
        sharedPreferences.edit().putString("prefs_text", value).apply()
    }
}
