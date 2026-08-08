package com.balajiceramics.pricesearch.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {
    private val SHOW_SDP_NRP = booleanPreferencesKey("show_sdp_nrp")

    val showSdpNrp: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SHOW_SDP_NRP] ?: false
    }

    suspend fun setShowSdpNrp(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_SDP_NRP] = show
        }
    }
}
