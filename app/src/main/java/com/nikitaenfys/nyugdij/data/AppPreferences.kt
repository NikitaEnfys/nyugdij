package com.nikitaenfys.nyugdij.data

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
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
        val DEFAULT_FUEL_CONSUMPTION = doublePreferencesKey("default_fuel_consumption")
        val DEFAULT_FUEL_PRICE = doublePreferencesKey("default_fuel_price")
    }

    val retirementDate: Flow<LocalDate?> = context.dataStore.data.map { preferences ->
        preferences[RETIREMENT_DATE_EPOCH_DAY]?.let(LocalDate::ofEpochDay)
    }

    val defaultFuelConsumption: Flow<Double?> = context.dataStore.data.map { preferences ->
        preferences[DEFAULT_FUEL_CONSUMPTION]
    }

    val defaultFuelPrice: Flow<Double?> = context.dataStore.data.map { preferences ->
        preferences[DEFAULT_FUEL_PRICE]
    }

    suspend fun setRetirementDate(date: LocalDate) {
        context.dataStore.edit { preferences ->
            preferences[RETIREMENT_DATE_EPOCH_DAY] = date.toEpochDay()
        }
    }

    suspend fun setDefaultFuelConsumption(value: Double?) {
        context.dataStore.edit { preferences ->
            if (value == null) {
                preferences.remove(DEFAULT_FUEL_CONSUMPTION)
            } else {
                preferences[DEFAULT_FUEL_CONSUMPTION] = value
            }
        }
    }

    suspend fun setDefaultFuelPrice(value: Double?) {
        context.dataStore.edit { preferences ->
            if (value == null) {
                preferences.remove(DEFAULT_FUEL_PRICE)
            } else {
                preferences[DEFAULT_FUEL_PRICE] = value
            }
        }
    }
}
