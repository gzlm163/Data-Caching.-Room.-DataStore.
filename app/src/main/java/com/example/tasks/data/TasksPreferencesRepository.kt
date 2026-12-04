package com.example.tasks.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class TasksPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val SELECTED_DATE = stringPreferencesKey("selected_date")
        val SORT_ORDER = stringPreferencesKey("sort_order")
    }

    val selectedDate: Flow<String> = dataStore.data.map { preferences ->
        preferences[SELECTED_DATE] ?: LocalDate.now().toString()
    }

    val sortOrder: Flow<String> = dataStore.data.map { preferences ->
        preferences[SORT_ORDER] ?: "DATE_ASC"
    }

    suspend fun saveSelectedDate(date: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_DATE] = date
        }
    }

    suspend fun saveSortOrder(sortOrder: String) {
        dataStore.edit { preferences ->
            preferences[SORT_ORDER] = sortOrder
        }
    }
}
