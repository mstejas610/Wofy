package com.example.wofy.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.wofy.data.ColorThemes
import com.example.wofy.data.model.GridStyle
import com.example.wofy.data.model.TextOverlay
import com.example.wofy.data.model.TextPosition
import com.example.wofy.data.model.WofyConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wofy_preferences")

class WofyPreferencesRepository(private val context: Context) {

    companion object {
        private val BIRTH_YEAR = intPreferencesKey("birth_year")
        private val BIRTH_MONTH = intPreferencesKey("birth_month")
        private val BIRTH_DAY = intPreferencesKey("birth_day")
        private val GRID_STYLE = stringPreferencesKey("grid_style")
        private val THEME_ID = stringPreferencesKey("theme_id")
        private val LIFE_EXPECTANCY = intPreferencesKey("life_expectancy")
        private val SET_LOCK_SCREEN = booleanPreferencesKey("set_lock_screen")
        private val SET_HOME_SCREEN = booleanPreferencesKey("set_home_screen")
        private val SHOW_DAYS_LIVED = booleanPreferencesKey("show_days_lived")
        private val SHOW_DAYS_REMAINING = booleanPreferencesKey("show_days_remaining")
        private val SHOW_PERCENTAGE = booleanPreferencesKey("show_percentage")
        private val TEXT_POSITION = stringPreferencesKey("text_position")
        private val MIGRATED_FROM_SHARED_PREFS = booleanPreferencesKey("migrated_from_shared_prefs")
    }

    init {
        // Migration will be handled on first access
    }

    suspend fun migrateFromSharedPreferencesIfNeeded() {
        val prefs = context.dataStore.data.first()
        if (prefs[MIGRATED_FROM_SHARED_PREFS] == true) {
            return
        }

        val sharedPref = context.getSharedPreferences("WofY_Prefs", Context.MODE_PRIVATE)
        if (sharedPref.contains("start_year")) {
            val year = sharedPref.getInt("start_year", 2000)
            val month = sharedPref.getInt("start_month", 0)
            val day = sharedPref.getInt("start_day", 1)

            context.dataStore.edit { preferences ->
                preferences[BIRTH_YEAR] = year
                preferences[BIRTH_MONTH] = month + 1 // Convert from 0-indexed to 1-indexed
                preferences[BIRTH_DAY] = day
                preferences[MIGRATED_FROM_SHARED_PREFS] = true
            }
        } else {
            context.dataStore.edit { preferences ->
                preferences[MIGRATED_FROM_SHARED_PREFS] = true
            }
        }
    }

    val configFlow: Flow<WofyConfig> = context.dataStore.data.map { preferences ->
        val birthDate = LocalDate.of(
            preferences[BIRTH_YEAR] ?: 2000,
            preferences[BIRTH_MONTH] ?: 1,
            preferences[BIRTH_DAY] ?: 1
        )

        val gridStyle = preferences[GRID_STYLE]?.let {
            try { GridStyle.valueOf(it) } catch (e: Exception) { GridStyle.WEEKS_OF_LIFE }
        } ?: GridStyle.WEEKS_OF_LIFE

        val colorTheme = ColorThemes.getById(preferences[THEME_ID] ?: "default_dark")

        val textPosition = preferences[TEXT_POSITION]?.let {
            try { TextPosition.valueOf(it) } catch (e: Exception) { TextPosition.BOTTOM_CENTER }
        } ?: TextPosition.BOTTOM_CENTER

        val textOverlay = TextOverlay(
            showDaysLived = preferences[SHOW_DAYS_LIVED] ?: false,
            showDaysRemaining = preferences[SHOW_DAYS_REMAINING] ?: false,
            showPercentage = preferences[SHOW_PERCENTAGE] ?: false,
            position = textPosition
        )

        WofyConfig(
            birthDate = birthDate,
            gridStyle = gridStyle,
            colorTheme = colorTheme,
            textOverlay = textOverlay,
            lifeExpectancy = preferences[LIFE_EXPECTANCY] ?: 80,
            setLockScreen = preferences[SET_LOCK_SCREEN] ?: true,
            setHomeScreen = preferences[SET_HOME_SCREEN] ?: false
        )
    }

    suspend fun getConfig(): WofyConfig {
        return configFlow.first()
    }

    suspend fun saveBirthDate(date: LocalDate) {
        context.dataStore.edit { preferences ->
            preferences[BIRTH_YEAR] = date.year
            preferences[BIRTH_MONTH] = date.monthValue
            preferences[BIRTH_DAY] = date.dayOfMonth
        }
    }

    suspend fun saveGridStyle(style: GridStyle) {
        context.dataStore.edit { preferences ->
            preferences[GRID_STYLE] = style.name
        }
    }

    suspend fun saveTheme(themeId: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_ID] = themeId
        }
    }

    suspend fun saveLifeExpectancy(years: Int) {
        context.dataStore.edit { preferences ->
            preferences[LIFE_EXPECTANCY] = years
        }
    }

    suspend fun saveWallpaperTargets(lockScreen: Boolean, homeScreen: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SET_LOCK_SCREEN] = lockScreen
            preferences[SET_HOME_SCREEN] = homeScreen
        }
    }

    suspend fun saveTextOverlay(overlay: TextOverlay) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_DAYS_LIVED] = overlay.showDaysLived
            preferences[SHOW_DAYS_REMAINING] = overlay.showDaysRemaining
            preferences[SHOW_PERCENTAGE] = overlay.showPercentage
            preferences[TEXT_POSITION] = overlay.position.name
        }
    }

    suspend fun saveConfig(config: WofyConfig) {
        context.dataStore.edit { preferences ->
            preferences[BIRTH_YEAR] = config.birthDate.year
            preferences[BIRTH_MONTH] = config.birthDate.monthValue
            preferences[BIRTH_DAY] = config.birthDate.dayOfMonth
            preferences[GRID_STYLE] = config.gridStyle.name
            preferences[THEME_ID] = config.colorTheme.id
            preferences[LIFE_EXPECTANCY] = config.lifeExpectancy
            preferences[SET_LOCK_SCREEN] = config.setLockScreen
            preferences[SET_HOME_SCREEN] = config.setHomeScreen
            preferences[SHOW_DAYS_LIVED] = config.textOverlay.showDaysLived
            preferences[SHOW_DAYS_REMAINING] = config.textOverlay.showDaysRemaining
            preferences[SHOW_PERCENTAGE] = config.textOverlay.showPercentage
            preferences[TEXT_POSITION] = config.textOverlay.position.name
        }
    }
}
