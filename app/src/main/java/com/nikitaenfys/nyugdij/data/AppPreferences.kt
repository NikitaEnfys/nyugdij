package com.nikitaenfys.nyugdij.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "nyugdij_settings")

class AppPreferences(private val context: Context) {

    private companion object {
        val DEFAULT_RETIREMENT_DATE: LocalDate = LocalDate.of(2028, 9, 2)
        val RETIREMENT_DATE_EPOCH_DAY = longPreferencesKey("retirement_date_epoch_day")
        val DEFAULT_FUEL_CONSUMPTION = doublePreferencesKey("default_fuel_consumption")
        val DEFAULT_FUEL_PRICE = doublePreferencesKey("default_fuel_price")
        val INITIAL_CONTENT_SEEDED = booleanPreferencesKey("initial_content_seeded")
        val INTRO_COMPLETED = booleanPreferencesKey("intro_completed")
    }

    val retirementDate: Flow<LocalDate?> = context.dataStore.data.map { preferences ->
        preferences[RETIREMENT_DATE_EPOCH_DAY]
            ?.let(LocalDate::ofEpochDay)
            ?: DEFAULT_RETIREMENT_DATE
    }

    val defaultFuelConsumption: Flow<Double?> = context.dataStore.data.map { preferences ->
        preferences[DEFAULT_FUEL_CONSUMPTION]
    }

    val defaultFuelPrice: Flow<Double?> = context.dataStore.data.map { preferences ->
        preferences[DEFAULT_FUEL_PRICE]
    }

    val introCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[INTRO_COMPLETED] ?: false
    }

    suspend fun initialContentSeeded(): Boolean {
        return context.dataStore.data.map { preferences ->
            preferences[INITIAL_CONTENT_SEEDED] ?: false
        }.first()
    }

    suspend fun isIntroCompleted(): Boolean {
        return context.dataStore.data.map { preferences ->
            preferences[INTRO_COMPLETED] ?: false
        }.first()
    }

    suspend fun markInitialContentSeeded() {
        context.dataStore.edit { preferences ->
            preferences[INITIAL_CONTENT_SEEDED] = true
        }
    }

    suspend fun markIntroCompleted() {
        context.dataStore.edit { preferences ->
            preferences[INTRO_COMPLETED] = true
        }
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
