package com.logicmaze.educativo.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.progressStore by preferencesDataStore(name = "logicmaze_progress")
class ProgressRepository(private val context: Context) {
    private val completedKey = stringSetPreferencesKey("completed")
    val completed: Flow<Set<Int>> = context.progressStore.data.map { prefs ->
        prefs[completedKey].orEmpty().mapNotNull(String::toIntOrNull).toSet()
    }
    suspend fun finish(id: Int) {
        context.progressStore.edit { prefs ->
            prefs[completedKey] = prefs[completedKey].orEmpty() + id.toString()
        }
    }
    suspend fun clear() { context.progressStore.edit { it.remove(completedKey) } }
}
