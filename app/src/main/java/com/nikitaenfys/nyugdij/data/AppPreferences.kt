package com.nikitaenfys.nyugdij.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "nyugdij_settings")

class AppPreferences(private val context: Context) {

    private companion object {
        val RETIREMENT_DATE_EPOCH_DAY = longPreferencesKey("retirement_date_epoch_day")
    }

    val retirementDate: Flow<LocalDate?> = context.dataStore.data.map { preferences ->
        preferences[RETIREMENT_DATE_EPOCH_DAY]?.let(LocalDate::ofEpochDay)
    }

    suspend fun setRetirementDate(date: LocalDate) {
        context.dataStore.edit { preferences ->
            preferences[RETIREMENT_DATE_EPOCH_DAY] = date.toEpochDay()
        }
    }
}
