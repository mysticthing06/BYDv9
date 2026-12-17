package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DrivingMode
import com.example.model.SoundProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cockpitDataStore by preferencesDataStore(name = "dilink_cockpit_prefs")

data class PersistedCockpitSettings(
    val isDarkMode: Boolean = false,
    val batteryPercent: Int = 78,
    val chargeLimitPercent: Int = 90,
    val acCurrentLimitAmps: Int = 32,
    val drivingMode: DrivingMode = DrivingMode.NORMAL,
    val soundProfile: SoundProfile = SoundProfile.DRIVER_FOCUS,
    val homeName: String = "Ev (Kadıköy)",
    val homeLat: Double = 40.9906,
    val homeLon: Double = 29.0292,
    val workName: String = "Levent Ofis",
    val workLat: Double = 41.0782,
    val workLon: Double = 29.0112
)

class CockpitPreferences(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val BATTERY_PERCENT = intPreferencesKey("battery_percent")
        val CHARGE_LIMIT = intPreferencesKey("charge_limit")
        val AC_AMPS = intPreferencesKey("ac_amps")
        val DRIVING_MODE = stringPreferencesKey("driving_mode")
        val SOUND_PROFILE = stringPreferencesKey("sound_profile")
        val HOME_NAME = stringPreferencesKey("home_name")
        val HOME_LAT = doublePreferencesKey("home_lat")
        val HOME_LON = doublePreferencesKey("home_lon")
        val WORK_NAME = stringPreferencesKey("work_name")
        val WORK_LAT = doublePreferencesKey("work_lat")
        val WORK_LON = doublePreferencesKey("work_lon")
    }

    val settingsFlow: Flow<PersistedCockpitSettings> = context.cockpitDataStore.data.map { prefs ->
        PersistedCockpitSettings(
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            batteryPercent = prefs[Keys.BATTERY_PERCENT] ?: 78,
            chargeLimitPercent = prefs[Keys.CHARGE_LIMIT] ?: 90,
            acCurrentLimitAmps = prefs[Keys.AC_AMPS] ?: 32,
            drivingMode = prefs[Keys.DRIVING_MODE]?.let { name ->
                DrivingMode.entries.firstOrNull { it.name == name }
            } ?: DrivingMode.NORMAL,
            soundProfile = prefs[Keys.SOUND_PROFILE]?.let { name ->
                SoundProfile.entries.firstOrNull { it.name == name }
            } ?: SoundProfile.DRIVER_FOCUS,
            homeName = prefs[Keys.HOME_NAME] ?: "Ev (Kadıköy)",
            homeLat = prefs[Keys.HOME_LAT] ?: 40.9906,
            homeLon = prefs[Keys.HOME_LON] ?: 29.0292,
            workName = prefs[Keys.WORK_NAME] ?: "Levent Ofis",
            workLat = prefs[Keys.WORK_LAT] ?: 41.0782,
            workLon = prefs[Keys.WORK_LON] ?: 29.0112
        )
    }

    suspend fun saveDarkMode(isDark: Boolean) {
        context.cockpitDataStore.edit { it[Keys.DARK_MODE] = isDark }
    }

    suspend fun saveBatteryPercent(percent: Int) {
        context.cockpitDataStore.edit { it[Keys.BATTERY_PERCENT] = percent.coerceIn(1, 100) }
    }

    suspend fun saveChargeLimit(limit: Int) {
        context.cockpitDataStore.edit { it[Keys.CHARGE_LIMIT] = limit }
    }

    suspend fun saveAcAmps(amps: Int) {
        context.cockpitDataStore.edit { it[Keys.AC_AMPS] = amps }
    }

    suspend fun saveDrivingMode(mode: DrivingMode) {
        context.cockpitDataStore.edit { it[Keys.DRIVING_MODE] = mode.name }
    }

    suspend fun saveSoundProfile(profile: SoundProfile) {
        context.cockpitDataStore.edit { it[Keys.SOUND_PROFILE] = profile.name }
    }

    suspend fun saveHomeLocation(name: String, lat: Double, lon: Double) {
        context.cockpitDataStore.edit {
            it[Keys.HOME_NAME] = name
            it[Keys.HOME_LAT] = lat
            it[Keys.HOME_LON] = lon
        }
    }
}
